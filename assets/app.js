(() => {
  const $ = (s) => document.querySelector(s);
  const signup = $("#signupForm"), login = $("#loginForm"), otp = $("#otpForm");
  const notice = $("#notice");
  let pendingEmail = "";
  let mode = "signup";
  const cfg = window.DIMA_ONE_CONFIG || {};
  const api = (path, body) => fetch((cfg.apiBase || "") + path, {
    method: "POST", headers: {"Content-Type":"application/json"},
    credentials: "include", body: JSON.stringify(body || {})
  }).then(async r => { const data = await r.json().catch(()=>({})); if(!r.ok) throw new Error(data.error || "Something went wrong. Please try again."); return data; });
  function message(text, kind="info") { notice.hidden=false; notice.className="notice "+kind; notice.textContent=text; }
  function show(which) {
    signup.hidden = which !== "signup"; login.hidden = which !== "login"; otp.hidden = which !== "otp";
    $("#signupTab").classList.toggle("active",which==="signup"); $("#loginTab").classList.toggle("active",which==="login");
    $("#signupTab").hidden = which==="otp"; $("#loginTab").hidden = which==="otp";
    $("#formTitle").textContent = which==="signup" ? "Create your account" : which==="login" ? "Welcome back" : "Verify your email";
    if(which!=="otp") notice.hidden=true;
    mode=which;
  }
  function callbackParams() {
    const p = new URLSearchParams(location.search);
    return ["client_id","redirect_uri","state","code_challenge","code_challenge_method"].reduce((o,k)=>{if(p.has(k))o[k]=p.get(k);return o;},{});
  }
  async function finishSignIn() {
    const params = callbackParams();
    if(params.client_id && params.redirect_uri) {
      const result = await api("/oauth/authorize", params);
      if(result.redirect) { location.assign(result.redirect); return; }
    }
    location.assign("account.html");
  }
  $("#signupTab").addEventListener("click",()=>show("signup"));
  $("#loginTab").addEventListener("click",()=>show("login"));
  signup.addEventListener("submit",async e=>{
    e.preventDefault(); const f=new FormData(signup);
    try {
      const r=await api("/api/register",{fullName:f.get("fullName"),email:f.get("email"),password:f.get("password")});
      pendingEmail=String(f.get("email")).trim().toLowerCase(); $("#otpEmail").textContent=pendingEmail;
      show("otp"); message(r.message || "We sent a verification code to your email.","success");
    } catch(err) { message(err.message,"error"); }
  });
  login.addEventListener("submit",async e=>{
    e.preventDefault(); const f=new FormData(login);
    try { await api("/api/login",{email:f.get("email"),password:f.get("password")}); await finishSignIn(); }
    catch(err) { message(err.message,"error"); }
  });
  otp.addEventListener("submit",async e=>{
    e.preventDefault(); const f=new FormData(otp);
    try { await api("/api/verify-email-otp",{email:pendingEmail,otp:f.get("otp")}); message("Email verified. Your DIMA ONE account is ready.","success"); await finishSignIn(); }
    catch(err) { message(err.message,"error"); }
  });
  $("#resendBtn").addEventListener("click",async()=>{
    try { await api("/api/resend-otp",{email:pendingEmail}); message("A new verification code has been sent.","success"); }
    catch(err) { message(err.message,"error"); }
  });
  $("#forgotBtn").addEventListener("click",()=>message("Password recovery will be available when email delivery is configured."));
  $("#year").textContent=new Date().getFullYear();
  // Preserve the originating app's SSO request while showing the sign-up/sign-in screen.
  const p=new URLSearchParams(location.search);
  if(p.get("screen")==="login") show("login");
  // The API is intentionally not treated as live until its Worker and Resend secrets are configured.
  if(!cfg.apiBase) message("Authentication setup is not complete yet. Please check back soon.");
})();