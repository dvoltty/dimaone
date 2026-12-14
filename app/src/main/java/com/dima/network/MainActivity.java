package com.dima.network;

import android.app.Activity;
import android.os.Bundle;
import android.os.Handler;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.content.Context;
import android.text.Editable;
import android.text.TextWatcher;
import android.animation.ObjectAnimator;
import android.view.animation.DecelerateInterpolator;
import android.widget.*;
import org.json.JSONObject;
import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import android.content.SharedPreferences;
import java.util.ArrayList;
import java.util.List;

public class MainActivity extends Activity {
    private static final String AUTH_API="https://dima-one-auth.dvoltty.workers.dev";
    private static final int BG=Color.rgb(7,17,31), PANEL=Color.rgb(16,30,49), LINE=Color.rgb(35,55,81), GOLD=Color.rgb(245,196,94), BLUE=Color.rgb(85,166,255), WHITE=Color.rgb(246,248,252), MUTED=Color.rgb(159,176,199);
    private LinearLayout list,root,body;
    private EditText search;
    private final Handler handler=new Handler();
    private final ExecutorService worker=Executors.newSingleThreadExecutor();
    private SharedPreferences prefs;
    private String sessionToken="";
    private Platform activePlatform;
    private final List<Platform> platforms=new ArrayList<>();
    private static class Platform {
        String name,description,icon;String[] features;
        Platform(String n,String d,String i,String[] f){name=n;description=d;icon=i;features=f;}
    }
    @Override public void onCreate(Bundle state){super.onCreate(state);getWindow().setStatusBarColor(BG);getWindow().setNavigationBarColor(BG);prefs=getSharedPreferences("dimaone_identity",MODE_PRIVATE);sessionToken=prefs.getString("session_token","");loadPlatforms();showSplash();}
    private int dp(float n){return (int)(n*getResources().getDisplayMetrics().density+0.5f);}
    private GradientDrawable shape(int color,int radius){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(radius));d.setStroke(dp(1),LINE);return d;}
    private TextView label(String value,int size,int color,boolean bold){TextView t=new TextView(this);t.setText(value);t.setTextSize(size);t.setTextColor(color);if(bold)t.setTypeface(Typeface.DEFAULT,Typeface.BOLD);return t;}
    private LinearLayout column(){LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.VERTICAL);return l;}
    private LinearLayout row(){LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.HORIZONTAL);l.setGravity(Gravity.CENTER_VERTICAL);return l;}
    private void loadPlatforms(){
        platforms.add(new Platform("DE’ Immaculate Model Academy","School learning, admissions, exam preparation and CBT resources.","🎓",new String[]{"School overview","Admissions information","JAMB and UTME preparation","WAEC and NECO preparation","CBT learning centre","Student support"}));
        platforms.add(new Platform("DIMA Students","A student community for learning resources, tutors, networking and entrepreneurship.","👥",new String[]{"Student community","Learning resources","Find tutors","Student opportunities","Entrepreneurship hub","Community guidelines"}));
        platforms.add(new Platform("RIPPLE by DIMA","Creative media, branding, social content and digital promotion services.","✦",new String[]{"Creative services","Brand identity","Graphics and design","Video and content production","Social media promotion","Request a project"}));
        platforms.add(new Platform("CONCORD AI","An intelligent assistant for learning, explanations and examination preparation.","✧",new String[]{"AI chat assistant","Teach me a topic","AI search and research","Exam preparation","Conversation history","Account and profile"}));
        platforms.add(new Platform("DIMA Register","Online examinations, CBT practice, assessments and academic progress.","📝",new String[]{"Exam dashboard","Practice assessments","CBT instructions","Results and progress","Registration information","Student support"}));
        platforms.add(new Platform("DIMA GROOM","Learning and collaboration for students, teachers, tutors and schools.","🌱",new String[]{"Learning dashboard","Teacher resources","Tutor collaboration","School workspace","Learning communities","Help centre"}));
        platforms.add(new Platform("DIMA Campus","A digital community for students, universities, tutors and young entrepreneurs.","🏛",new String[]{"Campus community","Student profiles","Campus opportunities","Clubs and groups","Entrepreneurship","Campus announcements"}));
        platforms.add(new Platform("DIMA Trees","Smart link-in-bio pages for creators, businesses and brands.","🔗",new String[]{"Create a profile page","Manage profile links","Creator and brand pages","Contact links","Page appearance","Share your page"}));
        platforms.add(new Platform("DIMA ONE","Central identity and account access for connected DIMA apps.","🛡",new String[]{"Account overview","Connected services","Sign-in and security","Account preferences","Help and support"}));
        platforms.add(new Platform("ATLAS","Academic search and student resources for research and learning materials.","⌕",new String[]{"Academic search","Research topics","Learning resources","Study references","Search history","Research tips"}));
        platforms.add(new Platform("DIMA Pay","Payment gateway tools and merchant services for digital businesses.","₦",new String[]{"Payment overview","Merchant services","Transaction records","Payment support","Security and verification","Business information"}));
    }
    private void showSplash(){
        LinearLayout splash=column();splash.setGravity(Gravity.CENTER);splash.setPadding(dp(28),dp(28),dp(28),dp(28));splash.setBackgroundColor(BG);
        TextView mark=label("D",52,GOLD,true);mark.setGravity(Gravity.CENTER);mark.setBackground(shape(PANEL,26));splash.addView(mark,new LinearLayout.LayoutParams(dp(100),dp(100)));
        TextView name=label("DIMA ONE",25,WHITE,true);name.setGravity(Gravity.CENTER);name.setPadding(0,dp(22),0,dp(6));splash.addView(name);
        TextView tagline=label("ONE NATIVE HOME FOR DIMA",10,MUTED,true);tagline.setGravity(Gravity.CENTER);splash.addView(tagline);
        ProgressBar progress=new ProgressBar(this);progress.setIndeterminateTintList(android.content.res.ColorStateList.valueOf(GOLD));LinearLayout.LayoutParams pp=new LinearLayout.LayoutParams(dp(42),dp(42));pp.topMargin=dp(30);splash.addView(progress,pp);
        TextView by=label("BY DIMA",10,GOLD,true);by.setGravity(Gravity.CENTER);by.setPadding(0,dp(24),0,0);splash.addView(by);
        setContentView(splash);
        ObjectAnimator sx=ObjectAnimator.ofFloat(mark,"scaleX",.72f,1.1f,1f);sx.setDuration(950);sx.setInterpolator(new DecelerateInterpolator());sx.start();
        ObjectAnimator sy=ObjectAnimator.ofFloat(mark,"scaleY",.72f,1.1f,1f);sy.setDuration(950);sy.start();
        ObjectAnimator fade=ObjectAnimator.ofFloat(name,"alpha",0f,1f);fade.setStartDelay(180);fade.setDuration(700);fade.start();
        handler.postDelayed(this::showHome,1550);
    }
    private void shell(String title){
        root=column();root.setBackgroundColor(BG);setContentView(root);
        LinearLayout top=row();top.setPadding(dp(16),dp(12),dp(16),dp(12));top.setBackgroundColor(BG);
        TextView brand=label("DIMA ONE",18,WHITE,true);brand.setGravity(Gravity.CENTER);top.addView(brand,new LinearLayout.LayoutParams(0,-2,1));
        TextView home=label("⌂",24,GOLD,true);home.setGravity(Gravity.CENTER);home.setOnClickListener(v->showHome());top.addView(home,new LinearLayout.LayoutParams(dp(42),dp(42)));root.addView(top);
        ScrollView scroll=new ScrollView(this);scroll.setFillViewport(true);body=column();body.setPadding(dp(20),dp(12),dp(20),dp(28));scroll.addView(body);root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        LinearLayout nav=row();nav.setPadding(dp(8),dp(7),dp(8),dp(7));nav.setBackgroundColor(PANEL);
        String[][] tabs={{"Home","⌂"},{"Explore","▦"},{"Search","⌕"}};
        for(String[] tab:tabs){TextView b=label(tab[1]+"\n"+tab[0],11,WHITE,true);b.setGravity(Gravity.CENTER);b.setPadding(dp(12),dp(7),dp(12),dp(7));nav.addView(b,new LinearLayout.LayoutParams(0,-2,1));b.setOnClickListener(v->{if(tab[0].equals("Home"))showHome();else if(tab[0].equals("Explore"))showHome();else showSearch();});}
        root.addView(nav);
    }
    private void showHome(){
        shell("Home");
        LinearLayout hero=column();hero.setPadding(dp(18),dp(20),dp(18),dp(20));hero.setBackground(shape(PANEL,20));
        TextView eyebrow=label("WELCOME TO DIMA",10,GOLD,true);hero.addView(eyebrow);
        TextView title=label("Everything DIMA.\nOne native place.",32,WHITE,true);title.setPadding(0,dp(12),0,dp(8));hero.addView(title);
        TextView intro=label("Explore DIMA learning, research, creativity, community, identity and payment services without leaving this app.",13,MUTED,false);intro.setLineSpacing(dp(3),1f);hero.addView(intro);body.addView(hero);
        TextView heading=label("YOUR DIMA PLATFORMS  ·  "+platforms.size()+" SERVICES",10,GOLD,true);heading.setPadding(0,dp(24),0,dp(12));body.addView(heading);
        search=new EditText(this);search.setSingleLine(true);search.setTextColor(WHITE);search.setHintTextColor(MUTED);search.setHint("Search DIMA services…");search.setTextSize(14);search.setPadding(dp(15),dp(13),dp(15),dp(13));search.setBackground(shape(PANEL,14));body.addView(search,new LinearLayout.LayoutParams(-1,dp(52)));
        list=column();LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.topMargin=dp(16);body.addView(list,lp);renderPlatforms("");
        search.addTextChangedListener(new TextWatcher(){public void beforeTextChanged(CharSequence s,int st,int c,int a){}public void onTextChanged(CharSequence s,int st,int before,int count){renderPlatforms(s.toString());}public void afterTextChanged(Editable e){}});
        TextView footer=label("DIMA ONE  •  Connected by DIMA",10,MUTED,true);footer.setGravity(Gravity.CENTER);footer.setPadding(0,dp(28),0,dp(8));body.addView(footer);
    }
    private void renderPlatforms(String query){
        if(list==null)return;list.removeAllViews();String q=query==null?"":query.trim().toLowerCase();int shown=0;
        for(Platform p:platforms){if(!q.isEmpty()&&!(p.name+" "+p.description+" "+String.join(" ",p.features)).toLowerCase().contains(q))continue;shown++;
            LinearLayout card=column();card.setPadding(dp(16),dp(15),dp(16),dp(15));card.setBackground(shape(PANEL,17));
            LinearLayout top=row();TextView icon=label(p.icon,24,WHITE,true);icon.setGravity(Gravity.CENTER);icon.setBackground(shape(Color.rgb(28,53,82),13));top.addView(icon,new LinearLayout.LayoutParams(dp(48),dp(48)));
            LinearLayout copy=column();copy.setPadding(dp(12),0,0,0);copy.addView(label(p.name,16,WHITE,true));TextView tag=label("NATIVE DIMA SERVICE",9,BLUE,true);tag.setPadding(0,dp(4),0,0);copy.addView(tag);top.addView(copy,new LinearLayout.LayoutParams(0,-2,1));top.addView(label("›",24,GOLD,true));card.addView(top);
            TextView desc=label(p.description,12,MUTED,false);desc.setPadding(0,dp(12),0,dp(10));card.addView(desc);
            card.addView(label("OPEN NATIVE INTERFACE  →",11,BLUE,true));
            LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(-1,-2);cp.bottomMargin=dp(12);list.addView(card,cp);card.setClickable(true);card.setFocusable(true);card.setOnClickListener(v->openPlatform(p));
        }
        if(shown==0)list.addView(label("No service matches your search.",13,MUTED,false));
    }
    private void openPlatform(Platform p){
        activePlatform=p;
        if(sessionToken.isEmpty()){showPlatformAuth(p,false);return;}
        showPlatformDashboard(p);
    }
    private void showPlatformAuth(Platform p,boolean signup){
        activePlatform=p;shell(p.name);
        TextView icon=label(p.icon,36,GOLD,true);icon.setGravity(Gravity.CENTER);icon.setBackground(shape(PANEL,18));body.addView(icon,new LinearLayout.LayoutParams(dp(72),dp(72)));
        TextView title=label(signup?"Create your DIMA account":"Sign in to continue",25,WHITE,true);title.setPadding(0,dp(17),0,dp(7));body.addView(title);
        TextView subtitle=label("Sign in or create one secure DIMA ONE account to open your "+p.name+" dashboard. Authentication stays inside this app.",13,MUTED,false);subtitle.setPadding(0,0,0,dp(18));body.addView(subtitle);
        EditText name=signup?new EditText(this):null;
        if(name!=null){name.setSingleLine(true);name.setHint("Full name");name.setTextColor(WHITE);name.setHintTextColor(MUTED);name.setPadding(dp(14),dp(13),dp(14),dp(13));name.setBackground(shape(PANEL,12));body.addView(name,new LinearLayout.LayoutParams(-1,dp(52)));addSpace(body,10);}
        EditText email=new EditText(this);email.setSingleLine(true);email.setHint("Email address");email.setInputType(android.text.InputType.TYPE_CLASS_TEXT|android.text.InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS);email.setTextColor(WHITE);email.setHintTextColor(MUTED);email.setPadding(dp(14),dp(13),dp(14),dp(13));email.setBackground(shape(PANEL,12));body.addView(email,new LinearLayout.LayoutParams(-1,dp(52)));addSpace(body,10);
        EditText password=new EditText(this);password.setSingleLine(true);password.setHint("Password");password.setInputType(android.text.InputType.TYPE_CLASS_TEXT|android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD);password.setTextColor(WHITE);password.setHintTextColor(MUTED);password.setPadding(dp(14),dp(13),dp(14),dp(13));password.setBackground(shape(PANEL,12));body.addView(password,new LinearLayout.LayoutParams(-1,dp(52)));addSpace(body,12);
        TextView status=label("",12,Color.rgb(255,177,130),false);body.addView(status);
        TextView submit=label(signup?"Create account":"Sign in",14,WHITE,true);submit.setGravity(Gravity.CENTER);submit.setPadding(dp(16),dp(15),dp(16),dp(15));submit.setBackground(shape(BLUE,13));LinearLayout.LayoutParams bp=new LinearLayout.LayoutParams(-1,-2);bp.topMargin=dp(12);body.addView(submit,bp);
        submit.setOnClickListener(v->{String n=name==null?"":name.getText().toString().trim(),em=email.getText().toString().trim().toLowerCase(java.util.Locale.ROOT),pw=password.getText().toString();
            if(!em.matches("^[^\\\\s@]+@[^\\\\s@]+\\\\.[^\\\\s@]+$")){status.setText("Enter a valid email address.");return;}
            if(pw.isEmpty()||(signup&&(n.length()<2||pw.length()<12))){status.setText(signup?"Enter your name and use a password of at least 12 characters.":"Enter your password.");return;}
            submit.setEnabled(false);status.setText("Connecting securely…");
            worker.execute(()->{try{JSONObject data=new JSONObject().put("email",em).put("password",pw);if(signup)data.put("fullName",n);JSONObject result=authRequest(signup?"/api/register":"/api/login",data,null);String token=result.optString("sessionToken");if(token.length()<20)throw new Exception("The account service did not return a valid sign-in session. Please try again.");runOnUiThread(()->{sessionToken=token;prefs.edit().putString("session_token",token).apply();showPlatformDashboard(p);Toast.makeText(this,signup?"Your DIMA account is ready.":"Welcome back.",Toast.LENGTH_LONG).show();});}
            catch(Exception e){String message=e.getMessage()==null?"We couldn't reach the sign-in service. Check your connection and try again.":e.getMessage();runOnUiThread(()->{status.setText(message);submit.setEnabled(true);});}});
        });
        TextView toggle=label(signup?"Already have an account? Sign in":"New to DIMA? Create an account",12,BLUE,true);toggle.setGravity(Gravity.CENTER);toggle.setPadding(0,dp(18),0,dp(16));body.addView(toggle);toggle.setOnClickListener(v->showPlatformAuth(p,!signup));
        TextView back=label("← Back to all platforms",12,GOLD,true);back.setGravity(Gravity.CENTER);body.addView(back);back.setOnClickListener(v->showHome());
    }
    private void addSpace(LinearLayout parent,int h){View spacer=new View(this);parent.addView(spacer,new LinearLayout.LayoutParams(1,dp(h)));}
    private JSONObject authRequest(String path,JSONObject payload,String bearer)throws Exception{
        HttpURLConnection c=(HttpURLConnection)new URL(AUTH_API+path).openConnection();c.setRequestMethod("POST");c.setConnectTimeout(20000);c.setReadTimeout(30000);c.setDoOutput(true);c.setUseCaches(false);c.setRequestProperty("Content-Type","application/json; charset=utf-8");c.setRequestProperty("Accept","application/json");if(bearer!=null)c.setRequestProperty("Authorization","Bearer "+bearer);
        try(OutputStream out=c.getOutputStream()){out.write(payload.toString().getBytes(StandardCharsets.UTF_8));}
        int code=c.getResponseCode();InputStream in=code>=200&&code<300?c.getInputStream():c.getErrorStream();ByteArrayOutputStream out=new ByteArrayOutputStream();if(in!=null){try{byte[] buffer=new byte[4096];int n;while((n=in.read(buffer))!=-1)out.write(buffer,0,n);}finally{in.close();}}
        String raw=out.toString("UTF-8");c.disconnect();JSONObject result;try{result=raw.trim().isEmpty()?new JSONObject():new JSONObject(raw);}catch(Exception ex){throw new Exception("The account service returned an invalid response. Please try again.");}
        if(code<200||code>=300){String detail=result.optString("error",result.optString("message",""));if(detail.isEmpty())detail="Sign-in failed (HTTP "+code+").";throw new Exception(detail);}return result;
    }
    private void showPlatformDashboard(Platform p){
        activePlatform=p;shell(p.name);
        LinearLayout banner=column();banner.setPadding(dp(18),dp(18),dp(18),dp(18));banner.setBackground(shape(PANEL,18));
        banner.addView(label("SIGNED IN · DIMA ONE",10,GOLD,true));
        TextView title=label(p.name+" dashboard",25,WHITE,true);title.setPadding(0,dp(10),0,dp(7));banner.addView(title);
        banner.addView(label("Your secure DIMA identity is active. Choose a workspace section below.",13,MUTED,false));body.addView(banner);
        TextView section=label("YOUR WORKSPACE",10,GOLD,true);section.setPadding(0,dp(22),0,dp(12));body.addView(section);
        for(String feature:p.features){LinearLayout card=column();card.setPadding(dp(15),dp(14),dp(15),dp(14));card.setBackground(shape(PANEL,14));card.addView(label("›  "+feature,14,WHITE,true));card.addView(label("Open this section inside DIMA ONE",11,MUTED,false));LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.bottomMargin=dp(9);body.addView(card,lp);card.setOnClickListener(v->openFeature(p,feature));}
        TextView signout=label("Sign out of DIMA ONE",12,Color.rgb(255,150,150),true);signout.setGravity(Gravity.CENTER);signout.setPadding(0,dp(20),0,dp(12));body.addView(signout);signout.setOnClickListener(v->{sessionToken="";prefs.edit().remove("session_token").apply();showPlatformAuth(p,false);});
        TextView back=label("← All DIMA platforms",12,GOLD,true);back.setGravity(Gravity.CENTER);back.setPadding(0,dp(10),0,dp(12));body.addView(back);back.setOnClickListener(v->showHome());
    }
    private void openFeature(Platform p,String feature){
        TextView icon=label(p.icon,38,GOLD,true);icon.setGravity(Gravity.CENTER);icon.setBackground(shape(PANEL,20));body.addView(icon,new LinearLayout.LayoutParams(dp(76),dp(76)));
        TextView title=label(p.name,27,WHITE,true);title.setPadding(0,dp(17),0,dp(7));body.addView(title);
        TextView desc=label(p.description,14,MUTED,false);desc.setLineSpacing(dp(3),1f);desc.setPadding(0,0,0,dp(20));body.addView(desc);
        TextView section=label("NATIVE WORKSPACE",10,GOLD,true);section.setPadding(0,dp(6),0,dp(12));body.addView(section);
        for(String feature:p.features){LinearLayout card=column();card.setPadding(dp(15),dp(14),dp(15),dp(14));card.setBackground(shape(PANEL,14));TextView name=label("›  "+feature,14,WHITE,true);card.addView(name);TextView note=label("Open this section inside DIMA ONE",11,MUTED,false);note.setPadding(dp(20),dp(5),0,0);card.addView(note);LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.bottomMargin=dp(9);body.addView(card,lp);card.setOnClickListener(v->openFeature(p,feature));}
        TextView back=label("←  All DIMA services",12,GOLD,true);back.setGravity(Gravity.CENTER);back.setPadding(0,dp(20),0,dp(12));body.addView(back);back.setOnClickListener(v->showHome());
    }
    private void openFeature(Platform p,String feature){
        shell(feature);
        TextView eyebrow=label(p.name.toUpperCase(),10,GOLD,true);body.addView(eyebrow);
        TextView title=label(feature,27,WHITE,true);title.setPadding(0,dp(12),0,dp(8));body.addView(title);
        TextView desc=label("This is the native "+p.name+" workspace inside DIMA ONE. Use the sections here to explore the service without opening an external browser.",14,MUTED,false);desc.setLineSpacing(dp(4),1f);desc.setPadding(0,0,0,dp(20));body.addView(desc);
        LinearLayout panel=column();panel.setPadding(dp(16),dp(16),dp(16),dp(16));panel.setBackground(shape(PANEL,16));
        panel.addView(label("SERVICE INFORMATION",10,GOLD,true));
        TextView info=label(p.description,13,WHITE,false);info.setPadding(0,dp(9),0,dp(8));panel.addView(info);
        panel.addView(label("This native section is ready as an in-app interface. Live account records, transactions, admissions, or learning data will appear here when the corresponding service API is connected.",11,MUTED,false));
        body.addView(panel);
        TextView back=label("←  Back to "+p.name,12,GOLD,true);back.setPadding(0,dp(24),0,dp(12));back.setGravity(Gravity.CENTER);body.addView(back);back.setOnClickListener(v->openPlatform(p));
    }
    private void showSearch(){
        shell("Search");TextView title=label("Find a DIMA service",27,WHITE,true);body.addView(title);EditText q=new EditText(this);q.setTextColor(WHITE);q.setHintTextColor(MUTED);q.setHint("Search platforms and features…");q.setSingleLine(true);q.setBackground(shape(PANEL,13));q.setPadding(dp(14),dp(12),dp(14),dp(12));body.addView(q, new LinearLayout.LayoutParams(-1,dp(52)));
        LinearLayout results=column();LinearLayout.LayoutParams rp=new LinearLayout.LayoutParams(-1,-2);rp.topMargin=dp(15);body.addView(results,rp);
        q.addTextChangedListener(new TextWatcher(){public void beforeTextChanged(CharSequence s,int st,int c,int a){}public void onTextChanged(CharSequence s,int st,int before,int count){results.removeAllViews();String query=s.toString().toLowerCase();for(Platform p:platforms)if((p.name+" "+p.description+" "+String.join(" ",p.features)).toLowerCase().contains(query)){TextView item=label(p.icon+"  "+p.name+"  ›",15,WHITE,true);item.setPadding(dp(14),dp(16),dp(14),dp(16));item.setBackground(shape(PANEL,13));LinearLayout.LayoutParams ip=new LinearLayout.LayoutParams(-1,-2);ip.bottomMargin=dp(8);results.addView(item,ip);item.setOnClickListener(v->openPlatform(p));}}public void afterTextChanged(Editable e){}});
    }
    // Native pull-to-refresh gesture: only triggers when the main screen is already at the top.
    private float pullStartY=0f; private boolean pullTracking=false;
    @Override public boolean dispatchTouchEvent(android.view.MotionEvent ev){
        if(ev.getAction()==android.view.MotionEvent.ACTION_DOWN){pullStartY=ev.getY();pullTracking=true;}
        else if(ev.getAction()==android.view.MotionEvent.ACTION_MOVE && pullTracking){
            float dy=ev.getY()-pullStartY;
            if(dy>dp(105) && pullStartY<dp(180)){
                pullTracking=false; Toast.makeText(this,"Refreshing DIMA ONE…",Toast.LENGTH_SHORT).show();
                if(root!=null){root.animate().alpha(0.65f).setDuration(90).withEndAction(()->{showHome();root.setAlpha(1f);}).start();} else showHome();
            }
        } else if(ev.getAction()==android.view.MotionEvent.ACTION_UP||ev.getAction()==android.view.MotionEvent.ACTION_CANCEL){pullTracking=false;}
        return super.dispatchTouchEvent(ev);
    }
    @Override public void onBackPressed(){showHome();}
}
