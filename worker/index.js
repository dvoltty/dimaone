const ITERATIONS = 100000;
const SESSION_DAYS = 7;
const ALLOWED_ORIGIN = "https://dvoltty.github.io";
const b64url = bytes => btoa(String.fromCharCode(...new Uint8Array(bytes))).replace(/\+/g,"-").replace(/\//g,"_").replace(/=+$/,"");
const fromB64url = value => Uint8Array.from(atob(value.replace(/-/g,"+").replace(/_/g,"/")),c=>c.charCodeAt(0));
const randomToken = (n=32) => { const bytes=new Uint8Array(n); crypto.getRandomValues(bytes); return b64url(bytes); };
const hex = bytes => Array.from(new Uint8Array(bytes)).map(v=>v.toString(16).padStart(2,"0")).join("");
const sha256 = async value => hex(await crypto.subtle.digest("SHA-256",new TextEncoder().encode(value)));
const hmac = async (secret,value) => { const key=await crypto.subtle.importKey("raw",new TextEncoder().encode(secret),{name:"HMAC",hash:"SHA-256"},false,["sign"]); return hex(await crypto.subtle.sign("HMAC",key,new TextEncoder().encode(value))); };
const json = (data,status=200,headers={}) => new Response(JSON.stringify(data),{status,headers:{"Content-Type":"application/json; charset=utf-8","Cache-Control":"no-store",...headers}});
const cors = origin => ({"Access-Control-Allow-Origin":origin,"Access-Control-Allow-Methods":"GET,POST,OPTIONS","Access-Control-Allow-Headers":"Content-Type,Authorization","Access-Control-Max-Age":"86400","Vary":"Origin"});
const err = (message,status=400) => Object.assign(new Error(message),{status});
async function readBody(request){const n=Number(request.headers.get("Content-Length")||0);if(n>12000)throw err("Request too large",413);try{return await request.json()}catch{throw err("Invalid JSON request",400)}}
async function passwordHash(password,salt=randomToken(16)){const key=await crypto.subtle.importKey("raw",new TextEncoder().encode(password),"PBKDF2",false,["deriveBits"]);const bits=await crypto.subtle.deriveBits({name:"PBKDF2",salt:fromB64url(salt),iterations:ITERATIONS,hash:"SHA-256"},key,256);return {salt,hash:hex(bits)}}
async function verifyPassword(password,user){const candidate=await passwordHash(password,user.password_salt);if(candidate.hash.length!==user.password_hash.length)return false;let diff=0;for(let i=0;i<candidate.hash.length;i++)diff|=candidate.hash.charCodeAt(i)^user.password_hash.charCodeAt(i);return diff===0}
async function makeSession(env,userId){const token=randomToken(32),expires=new Date(Date.now()+SESSION_DAYS*86400000).toISOString();await env.DB.prepare("INSERT INTO sessions (id,user_id,token_hash,expires_at,created_at,last_seen_at) VALUES (?,?,?,?,?,?)").bind(crypto.randomUUID(),userId,await hmac(env.SESSION_PEPPER,token),expires,new Date().toISOString(),new Date().toISOString()).run();return token}
async function getUserByToken(request,env){const header=request.headers.get("Authorization")||"";const token=header.startsWith("Bearer ")?header.slice(7):"";if(!token)return null;const row=await env.DB.prepare("SELECT u.id,u.email,u.full_name,u.display_name,u.avatar_key,u.email_verified_at,u.status FROM sessions s JOIN users u ON u.id=s.user_id WHERE s.token_hash=? AND s.expires_at>? AND u.status='active'").bind(await hmac(env.SESSION_PEPPER,token),new Date().toISOString()).first();return row?{...row,_token:token}:null}
function safeUser(u){return {id:u.id,email:u.email,name:u.display_name||u.full_name,fullName:u.full_name,avatarKey:u.avatar_key||null,emailVerified:!!u.email_verified_at}}
async function sendOtp(env,email,fullName,userId,purpose="verify_email"){
 if(!env.RESEND_API_KEY||!env.EMAIL_FROM)return {ok:false,missingEmailSetup:true};
 const recent=await env.DB.prepare("SELECT COUNT(*) AS n FROM otp_challenges WHERE email=? AND purpose=? AND created_at>=?").bind(email,purpose,new Date(Date.now()-3600000).toISOString()).first();
 if((recent?.n||0)>=4)throw err("Too many verification emails. Please wait before requesting another.",429);
 const id=crypto.randomUUID(),digits=String(crypto.getRandomValues(new Uint32Array(1))[0]%1000000).padStart(6,"0"),expires=new Date(Date.now()+10*60000).toISOString();
 const otpHash=await hmac(env.OTP_PEPPER,id+":"+digits);
 await env.DB.prepare("INSERT INTO otp_challenges (id,user_id,email,purpose,otp_hash,expires_at,attempts,created_at) VALUES (?,?,?,?,?,?,0,?)").bind(id,userId,email,purpose,otpHash,expires,new Date().toISOString()).run();
 const name=String(fullName||"there").replace(/[<>]/g,"");
 const response=await fetch("https://api.resend.com/emails",{method:"POST",headers:{"Authorization":"Bearer "+env.RESEND_API_KEY,"Content-Type":"application/json"},body:JSON.stringify({from:env.EMAIL_FROM,to:[email],subject:"Your DIMA ONE verification code",html:'<div style="font-family:Arial,sans-serif;max-width:520px;margin:auto;padding:28px;color:#17264a"><h2>Verify your DIMA ONE account</h2><p>Hello '+name+',</p><p>Use this one-time code to verify your email address:</p><div style="font-size:32px;font-weight:700;letter-spacing:10px;padding:18px;background:#f1f4ff;border-radius:12px;text-align:center">'+digits+'</div><p>This code expires in 10 minutes. If you did not request it, you can ignore this email.</p><p>DIMA ONE · One account. Every possibility.</p></div>'})});
 if(!response.ok){
  const providerError=await response.json().catch(()=>({}));
  const providerMessage=String(providerError?.message||providerError?.error?.message||"").slice(0,180);
  const testRecipientOnly=response.status===403&&/testing emails to your own email address|verify a domain/i.test(providerMessage);
  console.error("DIMA_ONE_EMAIL_SEND_FAILED",{status:response.status,type:String(providerError?.name||providerError?.type||providerError?.error?.name||"provider_error").slice(0,80),message:providerMessage||"No provider message returned",testRecipientOnly});
  await env.DB.prepare("DELETE FROM otp_challenges WHERE id=?").bind(id).run();
  return {ok:false,emailError:true,testRecipientOnly};
 }
 return {ok:true};
}
async function audit(env,userId,event,clientId=null){await env.DB.prepare("INSERT INTO audit_logs (id,user_id,event,client_id,created_at) VALUES (?,?,?,?,?)").bind(crypto.randomUUID(),userId,event,clientId,new Date().toISOString()).run()}
async function route(request,env){
 const url=new URL(request.url),path=url.pathname,origin=request.headers.get("Origin")||"";
 if(path==="/health"&&request.method==="GET")return json({ok:true,service:"dima-one-auth",emailConfigured:!!(env.RESEND_API_KEY&&env.EMAIL_FROM)});
 if(origin!==ALLOWED_ORIGIN)return json({error:"Origin not allowed"},403);
 const headers=cors(origin);
 if(request.method==="OPTIONS")return new Response(null,{status:204,headers});
 if(request.method==="POST"&&path==="/api/register"){
  if(!env.RESEND_API_KEY||!env.EMAIL_FROM)return json({error:"Email verification is not configured yet. DIMA ONE needs a Resend sending API key and a verified sender address before registration can be completed."},503,headers);
  const d=await readBody(request),name=String(d.fullName||"").trim(),email=String(d.email||"").trim().toLowerCase(),password=String(d.password||"");
  if(name.length<2||name.length>100||!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email)||email.length>180||password.length<12||password.length>128)return json({error:"Enter a valid name and email. Password must contain at least 12 characters."},400,headers);
  let user=await env.DB.prepare("SELECT id,full_name,email,email_verified_at FROM users WHERE email=?").bind(email).first();
  if(user?.email_verified_at)return json({error:"An account with this email already exists. Please sign in."},409,headers);
  if(!user){const pw=await passwordHash(password);user={id:crypto.randomUUID(),full_name:name,email};await env.DB.prepare("INSERT INTO users (id,email,password_hash,password_salt,full_name,display_name,status,created_at,updated_at) VALUES (?,?,?,?,?,?,'active',?,?)").bind(user.id,email,pw.hash,pw.salt,name,name,new Date().toISOString(),new Date().toISOString()).run();}
  const sent=await sendOtp(env,email,name,user.id);
  if(!sent.ok)return json({error:sent.missingEmailSetup?"Email delivery is not configured.":sent.testRecipientOnly?"The temporary Resend test sender can only deliver to the email address registered to your Resend account. Use that inbox for testing; public signups to other email addresses require a verified sending domain.":"DIMA ONE could not send the verification email. Please try again later. The email provider failure has been logged for diagnosis."},503,headers);
  return json({ok:true,message:"A 6-digit verification code has been sent to your email."},201,headers);
 }
 if(request.method==="POST"&&path==="/api/resend-otp"){
  if(!env.RESEND_API_KEY||!env.EMAIL_FROM)return json({error:"Email verification is not configured yet."},503,headers);
  const d=await readBody(request),email=String(d.email||"").trim().toLowerCase(),user=await env.DB.prepare("SELECT id,full_name,email_verified_at FROM users WHERE email=?").bind(email).first();
  if(!user||user.email_verified_at)return json({error:"No pending email verification was found."},404,headers);
  const sent=await sendOtp(env,email,user.full_name,user.id);
  if(!sent.ok)return json({error:sent.testRecipientOnly?"The temporary Resend test sender can only deliver to the email address registered to your Resend account. Public signups to other email addresses require a verified sending domain.":"DIMA ONE could not send a new code. Please try again later."},503,headers);
  return json({ok:true,message:"A new verification code has been sent."},200,headers);
 }
 if(request.method==="POST"&&path==="/api/verify-email-otp"){
  const d=await readBody(request),email=String(d.email||"").trim().toLowerCase(),otp=String(d.otp||"").trim();
  if(!/^\d{6}$/.test(otp))return json({error:"Enter the 6-digit code."},400,headers);
  const challenge=await env.DB.prepare("SELECT * FROM otp_challenges WHERE email=? AND purpose='verify_email' AND consumed_at IS NULL AND expires_at>? ORDER BY created_at DESC LIMIT 1").bind(email,new Date().toISOString()).first();
  if(!challenge)return json({error:"That code has expired. Request a new one."},400,headers);
  if(challenge.attempts>=5)return json({error:"Too many incorrect attempts. Request a new code."},429,headers);
  const valid=await hmac(env.OTP_PEPPER,challenge.id+":"+otp)===challenge.otp_hash;
  if(!valid){await env.DB.prepare("UPDATE otp_challenges SET attempts=attempts+1 WHERE id=?").bind(challenge.id).run();return json({error:"That verification code is incorrect."},400,headers);}
  const now=new Date().toISOString();
  await env.DB.batch([env.DB.prepare("UPDATE otp_challenges SET consumed_at=? WHERE id=? AND consumed_at IS NULL").bind(now,challenge.id),env.DB.prepare("UPDATE users SET email_verified_at=?,updated_at=? WHERE id=?").bind(now,now,challenge.user_id)]);
  const token=await makeSession(env,challenge.user_id),user=await env.DB.prepare("SELECT id,email,full_name,display_name,avatar_key,email_verified_at FROM users WHERE id=?").bind(challenge.user_id).first();
  await audit(env,user.id,"auth.email_verified");
  return json({ok:true,sessionToken:token,user:safeUser(user)},200,headers);
 }
 if(request.method==="POST"&&path==="/api/login"){
  const d=await readBody(request),email=String(d.email||"").trim().toLowerCase(),password=String(d.password||"");
  const user=await env.DB.prepare("SELECT * FROM users WHERE email=? AND status='active'").bind(email).first();
  if(!user||!(await verifyPassword(password,user)))return json({error:"Invalid email or password."},401,headers);
  if(!user.email_verified_at)return json({error:"Please verify your email address before signing in. Use the resend verification option on DIMA ONE."},403,headers);
  const token=await makeSession(env,user.id);await audit(env,user.id,"auth.login");
  return json({ok:true,sessionToken:token,user:safeUser(user)},200,headers);
 }
 if(request.method==="POST"&&path==="/oauth/authorize"){
  const user=await getUserByToken(request,env);if(!user)return json({error:"Please sign in to DIMA ONE first."},401,headers);
  const d=await readBody(request),client=await env.DB.prepare("SELECT * FROM oauth_clients WHERE client_id=? AND status='active'").bind(String(d.client_id||"")).first();
  if(!client)return json({error:"This application is not registered with DIMA ONE."},400,headers);
  let redirects=[];try{redirects=JSON.parse(client.redirect_uris)}catch{}
  const redirectUri=String(d.redirect_uri||"");
  if(!redirects.includes(redirectUri)||client.origin!=="https://dvoltty.github.io")return json({error:"The redirect address is not registered for this application."},400,headers);
  if(!d.state||String(d.state).length<20||!d.code_challenge||d.code_challenge_method!=="S256")return json({error:"A valid PKCE S256 request is required."},400,headers);
  const code=randomToken(32),expires=new Date(Date.now()+5*60000).toISOString();
  await env.DB.prepare("INSERT INTO authorization_codes (code_hash,client_id,user_id,redirect_uri,code_challenge,expires_at,created_at) VALUES (?,?,?,?,?,?,?)").bind(await sha256(code),client.client_id,user.id,redirectUri,d.code_challenge,expires,new Date().toISOString()).run();
  await env.DB.prepare("INSERT OR IGNORE INTO user_apps (user_id,client_id,joined_at) VALUES (?,?,?)").bind(user.id,client.client_id,new Date().toISOString()).run();
  await audit(env,user.id,"oauth.authorize",client.client_id);
  const target=new URL(redirectUri);target.searchParams.set("code",code);target.searchParams.set("state",String(d.state));
  return json({ok:true,redirect:target.toString()},200,headers);
 }
 if(request.method==="POST"&&path==="/oauth/token"){
  const d=await readBody(request),client=await env.DB.prepare("SELECT * FROM oauth_clients WHERE client_id=? AND status='active'").bind(String(d.client_id||"")).first();
  if(!client)return json({error:"Unknown application client."},400,headers);
  const redirectUri=String(d.redirect_uri||"");let redirects=[];try{redirects=JSON.parse(client.redirect_uris)}catch{}
  if(!redirects.includes(redirectUri))return json({error:"Redirect address mismatch."},400,headers);
  const code=String(d.code||""),verifier=String(d.code_verifier||"");
  if(verifier.length<43||verifier.length>128)return json({error:"Invalid PKCE verifier."},400,headers);
  const challenge=b64url(await crypto.subtle.digest("SHA-256",new TextEncoder().encode(verifier)));
  const codeHash=await sha256(code),record=await env.DB.prepare("SELECT * FROM authorization_codes WHERE code_hash=? AND client_id=? AND redirect_uri=? AND consumed_at IS NULL AND expires_at>?").bind(codeHash,client.client_id,redirectUri,new Date().toISOString()).first();
  if(!record||record.code_challenge!==challenge)return json({error:"Authorization code is invalid, expired, or already used."},400,headers);
  const consumed=await env.DB.prepare("UPDATE authorization_codes SET consumed_at=? WHERE code_hash=? AND consumed_at IS NULL AND expires_at>?").bind(new Date().toISOString(),codeHash,new Date().toISOString()).run();
  if(!consumed.meta.changes)return json({error:"Authorization code has already been used."},400,headers);
  const user=await env.DB.prepare("SELECT id,email,full_name,display_name,avatar_key,email_verified_at FROM users WHERE id=? AND status='active'").bind(record.user_id).first();
  if(!user||!user.email_verified_at)return json({error:"Verified account required."},403,headers);
  const token=await makeSession(env,user.id);await audit(env,user.id,"oauth.token_issued",client.client_id);
  return json({access_token:token,token_type:"Bearer",expires_in:SESSION_DAYS*86400,user:safeUser(user)},200,headers);
 }
 if(request.method==="GET"&&path==="/api/me"){
  const user=await getUserByToken(request,env);if(!user)return json({error:"Not signed in."},401,headers);
  return json({user:safeUser(user)},200,headers);
 }
 if(request.method==="POST"&&path==="/api/logout"){
  const user=await getUserByToken(request,env);if(user)await env.DB.prepare("DELETE FROM sessions WHERE token_hash=?").bind(await hmac(env.SESSION_PEPPER,user._token)).run();
  return json({ok:true},200,headers);
 }
 return json({error:"Not found."},404,headers);
}
export default {async fetch(request,env){const origin=request.headers.get("Origin")||"";try{return await route(request,env)}catch(e){console.error("DIMA_ONE_AUTH_ERROR",{name:e?.name||"Error",message:String(e?.message||"Unknown error").slice(0,300),path:new URL(request.url).pathname});return json({error:e.status?e.message:"Authentication service error. Please try again."},e.status||500,origin===ALLOWED_ORIGIN?cors(origin):{})}}};
