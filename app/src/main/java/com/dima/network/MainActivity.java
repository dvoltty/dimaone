package com.dima.network;

import android.app.Activity;
import android.os.Bundle;
import android.os.Handler;
import android.content.Intent;
import android.net.Uri;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.content.Context;
import android.widget.*;
import android.text.Editable;
import android.text.TextWatcher;
import java.util.ArrayList;
import java.util.List;

public class MainActivity extends Activity {
    private static final int BG=Color.rgb(7,17,31), PANEL=Color.rgb(16,30,49), LINE=Color.rgb(35,55,81), GOLD=Color.rgb(245,196,94), BLUE=Color.rgb(85,166,255), WHITE=Color.rgb(246,248,252), MUTED=Color.rgb(159,176,199);
    private LinearLayout list;
    private EditText search;
    private final List<Platform> platforms=new ArrayList<>();
    private static class Platform {
        String name,description,icon,url,keywords;
        Platform(String n,String d,String i,String u,String k){name=n;description=d;icon=i;url=u;keywords=k;}
    }
    @Override public void onCreate(Bundle state){super.onCreate(state);getWindow().setStatusBarColor(BG);getWindow().setNavigationBarColor(BG);loadPlatforms();showSplash();}
    private int dp(float n){return (int)(n*getResources().getDisplayMetrics().density+0.5f);}
    private GradientDrawable shape(int color,int radius){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(radius));d.setStroke(dp(1),LINE);return d;}
    private TextView label(String value,int size,int color,boolean bold){TextView t=new TextView(this);t.setText(value);t.setTextSize(size);t.setTextColor(color);if(bold)t.setTypeface(Typeface.DEFAULT,Typeface.BOLD);return t;}
    private LinearLayout column(){LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.VERTICAL);return l;}
    private void loadPlatforms(){
        platforms.add(new Platform("DE’ Immaculate Model Academy","School learning, admissions, exam preparation and CBT resources.","🎓","https://dvoltty.github.io/-DE-Immaculate-Model-Academy/","academy school jamb waec neco cbt"));
        platforms.add(new Platform("DIMA Students","Student community for learning resources, tutors, networking and entrepreneurship.","👥","https://dvoltty.github.io/dima-students/","students community education tutors"));
        platforms.add(new Platform("RIPPLE by DIMA","Creative media, branding, social content and digital promotion services.","✦","https://dvoltty.github.io/ripple-by-dima/","ripple creative media branding marketing"));
        platforms.add(new Platform("CONCORD AI","Intelligent assistant for learning, explanations and examination preparation.","✧","https://dvoltty.github.io/concord-ai-by-dima/","concord ai assistant education"));
        platforms.add(new Platform("DIMA Register","Online examinations, CBT practice, assessments and academic progress.","📝","https://dvoltty.github.io/dima-register/","register examination cbt tests assignments"));
        platforms.add(new Platform("DIMA GROOM","Learning and collaboration for students, teachers, tutors and schools.","🌱","https://dvoltty.github.io/dima-groom/","groom learning collaboration schools tutors"));
        platforms.add(new Platform("DIMA Campus","Digital community for students, universities, tutors and young entrepreneurs.","🏛","https://dvoltty.github.io/DIMA-CAMPUS-/","campus community university"));
        platforms.add(new Platform("DIMA Trees","Smart link-in-bio pages for creators, businesses and brands.","🔗","https://dvoltty.github.io/dimatr.ee/","trees links bio creator profile"));
        platforms.add(new Platform("DIMA ONE","Central identity and account access for connected DIMA apps.","🛡","https://dvoltty.github.io/dimaone/","dima one identity login account"));
        platforms.add(new Platform("ATLAS","Academic search and student resources for research and learning materials.","⌕","https://dvoltty.github.io/Atlas/","atlas academic search research"));
        platforms.add(new Platform("DIMA Pay","Payment gateway tools and merchant services for digital businesses.","₦","https://dvoltty.github.io/dimapay/","pay payment gateway merchant transactions"));
    }
    private void showSplash(){
        LinearLayout splash=column();splash.setGravity(Gravity.CENTER);splash.setPadding(dp(28),dp(28),dp(28),dp(28));splash.setBackgroundColor(BG);
        TextView mark=label("D",48,GOLD,true);mark.setGravity(Gravity.CENTER);mark.setBackground(shape(PANEL,24));splash.addView(mark,new LinearLayout.LayoutParams(dp(92),dp(92)));
        TextView name=label("DIMA ONE",24,WHITE,true);name.setGravity(Gravity.CENTER);name.setPadding(0,dp(22),0,dp(6));splash.addView(name);
        TextView tagline=label("ALL YOUR DIMA PLATFORMS IN ONE PLACE",10,MUTED,true);tagline.setGravity(Gravity.CENTER);splash.addView(tagline);
        ProgressBar progress=new ProgressBar(this);progress.setIndeterminateTintList(android.content.res.ColorStateList.valueOf(GOLD));LinearLayout.LayoutParams pp=new LinearLayout.LayoutParams(dp(44),dp(44));pp.topMargin=dp(30);splash.addView(progress,pp);
        TextView by=label("BY DIMA",10,GOLD,true);by.setGravity(Gravity.CENTER);by.setPadding(0,dp(24),0,0);splash.addView(by);
        setContentView(splash);new Handler().postDelayed(this::showHome,1100);
    }
    private void showHome(){
        LinearLayout root=column();root.setBackgroundColor(BG);
        ScrollView scroll=new ScrollView(this);scroll.setFillViewport(true);LinearLayout body=column();body.setPadding(dp(20),dp(20),dp(20),dp(28));scroll.addView(body);root.addView(scroll,new LinearLayout.LayoutParams(-1,-1));setContentView(root);
        LinearLayout brand=new LinearLayout(this);brand.setGravity(Gravity.CENTER_VERTICAL);TextView mark=label("D",25,GOLD,true);mark.setGravity(Gravity.CENTER);mark.setBackground(shape(PANEL,13));brand.addView(mark,new LinearLayout.LayoutParams(dp(48),dp(48)));
        LinearLayout copy=column();copy.setPadding(dp(12),0,0,0);copy.addView(label("DIMA ONE",17,WHITE,true));copy.addView(label("CONNECTED DIGITAL ECOSYSTEM",9,MUTED,true));brand.addView(copy,new LinearLayout.LayoutParams(0,-2,1));body.addView(brand);
        TextView eyebrow=label("WELCOME TO DIMA",11,GOLD,true);eyebrow.setPadding(0,dp(32),0,dp(9));body.addView(eyebrow);
        TextView title=label("Everything DIMA.\nOne place.",34,WHITE,true);body.addView(title);
        TextView intro=label("Explore the digital platforms built across the DIMA ecosystem — for learning, research, creativity, intelligent assistance, identity and payments.",14,MUTED,false);intro.setPadding(0,dp(10),0,dp(20));body.addView(intro);
        search=new EditText(this);search.setSingleLine(true);search.setTextColor(WHITE);search.setHintTextColor(MUTED);search.setHint("Search DIMA platforms…");search.setTextSize(14);search.setPadding(dp(15),dp(13),dp(15),dp(13));search.setBackground(shape(PANEL,14));body.addView(search,new LinearLayout.LayoutParams(-1,dp(52)));
        TextView count=label("YOUR DIMA PLATFORMS  ·  11 SERVICES",10,GOLD,true);count.setPadding(0,dp(24),0,dp(12));body.addView(count);
        list=column();body.addView(list);renderPlatforms("");
        search.addTextChangedListener(new TextWatcher(){public void beforeTextChanged(CharSequence s,int st,int c,int a){}public void onTextChanged(CharSequence s,int st,int before,int count){renderPlatforms(s.toString());}public void afterTextChanged(Editable e){}});
        TextView footer=label("DIMA ONE  •  A connected digital ecosystem\nBY DIMA",10,MUTED,true);footer.setGravity(Gravity.CENTER);footer.setPadding(0,dp(28),0,dp(8));body.addView(footer);
    }
    private void renderPlatforms(String query){
        if(list==null)return;list.removeAllViews();String q=query==null?"":query.trim().toLowerCase();int shown=0;
        for(Platform p:platforms){String all=(p.name+" "+p.description+" "+p.keywords).toLowerCase();if(!q.isEmpty()&&!all.contains(q))continue;shown++;
            LinearLayout card=column();card.setPadding(dp(16),dp(15),dp(16),dp(15));card.setBackground(shape(PANEL,17));
            LinearLayout top=new LinearLayout(this);top.setGravity(Gravity.CENTER_VERTICAL);TextView icon=label(p.icon,24,WHITE,true);icon.setGravity(Gravity.CENTER);icon.setBackground(shape(Color.rgb(28,53,82),13));top.addView(icon,new LinearLayout.LayoutParams(dp(48),dp(48)));
            LinearLayout titleCol=column();titleCol.setPadding(dp(12),0,0,0);titleCol.addView(label(p.name,16,WHITE,true));TextView small=label("DIMA PLATFORM",9,BLUE,true);small.setPadding(0,dp(4),0,0);titleCol.addView(small);top.addView(titleCol,new LinearLayout.LayoutParams(0,-2,1));TextView arrow=label("↗",22,GOLD,true);top.addView(arrow);card.addView(top);
            TextView desc=label(p.description,12,MUTED,false);desc.setPadding(0,dp(12),0,dp(10));card.addView(desc);
            TextView open=label("OPEN PLATFORM  →",11,BLUE,true);card.addView(open);
            LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(-1,-2);cp.bottomMargin=dp(12);list.addView(card,cp);card.setClickable(true);card.setFocusable(true);card.setOnClickListener(v->openPlatform(p));
        }
        if(shown==0){TextView empty=label("No platform matches that search. Try another name.",13,MUTED,false);empty.setPadding(dp(12),dp(22),dp(12),dp(22));list.addView(empty);}
    }
    private void openPlatform(Platform p){try{Intent i=new Intent(Intent.ACTION_VIEW, Uri.parse(p.url));startActivity(i);}catch(Exception e){Toast.makeText(this,"Unable to open "+p.name,Toast.LENGTH_LONG).show();}}
    @Override public void onBackPressed(){if(search!=null&&search.length()>0){search.setText("");return;}super.onBackPressed();}
}
