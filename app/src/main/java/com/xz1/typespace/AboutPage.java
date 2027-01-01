package com.xz1.typespace;

import android.app.Activity;
import android.app.Dialog;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.view.*;
import android.widget.*;

/** Small native about page. The avatar is bundled; only explicit taps open the system browser. */
final class AboutPage {
 static final String PROFILE="https://github.com/entern1t1", PROJECT=PROFILE+"/TypeSpace", RELEASES=PROJECT+"/releases", LICENSE=PROJECT+"/blob/main/LICENSE";
 static String version(Activity a){try{PackageInfo p=a.getPackageManager().getPackageInfo(a.getPackageName(),0);return p.versionName==null?"—":p.versionName;}catch(Exception ignored){return "—";}}
 static String build(Activity a){try{PackageInfo p=a.getPackageManager().getPackageInfo(a.getPackageName(),0);return String.valueOf(Build.VERSION.SDK_INT>=28?p.getLongVersionCode():p.versionCode);}catch(Exception ignored){return "—";}}
 static int dp(Activity a,float v){return Math.round(a.getResources().getDisplayMetrics().density*v);}
 static LinearLayout vertical(Activity a){LinearLayout v=new LinearLayout(a);v.setOrientation(LinearLayout.VERTICAL);return v;}
 static LinearLayout row(Activity a){LinearLayout v=new LinearLayout(a);v.setOrientation(LinearLayout.HORIZONTAL);v.setGravity(Gravity.CENTER_VERTICAL);return v;}
 static TextView text(Activity a,String value,int size,int color,boolean bold){TextView t=new TextView(a);t.setText(value);t.setTextSize(size);t.setTextColor(color);if(bold)t.setTypeface(null,1);return t;}
 static GradientDrawable shape(Activity a,int color,int corner){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(a,corner));return d;}
 static LinearLayout panel(Activity a,int card){LinearLayout box=vertical(a);box.setPadding(dp(a,18),dp(a,16),dp(a,18),dp(a,16));box.setBackground(shape(a,card,22));return box;}
 static void card(Activity a,LinearLayout parent,LinearLayout box){LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.bottomMargin=dp(a,14);parent.addView(box,lp);}
 static void open(Activity a,String url){try{a.startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse(url)).addCategory(Intent.CATEGORY_BROWSABLE));}catch(Exception e){Toast.makeText(a,"没有可用的浏览器",Toast.LENGTH_SHORT).show();}}
 static void link(Activity a,LinearLayout host,String title,String hint,String url,int ink,int muted,int accent){LinearLayout line=row(a);line.setMinimumHeight(dp(a,64));line.setPadding(0,dp(a,8),0,dp(a,8));LinearLayout content=vertical(a);content.addView(text(a,title,16,ink,true));TextView sub=text(a,hint,12,muted,false);sub.setMaxLines(2);content.addView(sub);line.addView(content,new LinearLayout.LayoutParams(0,-2,1));TextView arrow=text(a,"›",24,accent,false);arrow.setGravity(Gravity.CENTER);line.addView(arrow,dp(a,30),dp(a,44));line.setContentDescription(title+"，"+hint);line.setOnClickListener(v->open(a,url));host.addView(line,-1,-2);}
 static void show(Activity a,boolean dark,int paper,int card,int surface,int ink,int muted,int accent){
  Dialog dialog=new Dialog(a,dark?android.R.style.Theme_Material_NoActionBar:android.R.style.Theme_Material_Light_NoActionBar);
  LinearLayout page=vertical(a);page.setBackgroundColor(paper);page.setPadding(dp(a,18),dp(a,8),dp(a,18),dp(a,12));
  LinearLayout bar=row(a);TextView back=text(a,"‹",32,accent,false);back.setGravity(Gravity.CENTER);back.setContentDescription("返回");back.setOnClickListener(v->dialog.dismiss());bar.addView(back,dp(a,48),dp(a,52));TextView title=text(a,"关于字间",26,ink,true);bar.addView(title,new LinearLayout.LayoutParams(0,-2,1));page.addView(bar,-1,dp(a,60));
  ScrollView sc=new ScrollView(a);sc.setVerticalScrollBarEnabled(false);LinearLayout content=vertical(a);content.setPadding(0,dp(a,8),0,dp(a,14));sc.addView(content);page.addView(sc,new LinearLayout.LayoutParams(-1,0,1));
  LinearLayout profile=panel(a,card),person=row(a);ImageView avatar=new ImageView(a);avatar.setScaleType(ImageView.ScaleType.CENTER_CROP);GradientDrawable circle=new GradientDrawable();circle.setShape(GradientDrawable.OVAL);circle.setColor(surface);avatar.setBackground(circle);avatar.setClipToOutline(true);avatar.setImageResource(R.drawable.author_avatar);avatar.setContentDescription("作者 GitHub 头像");person.addView(avatar,dp(a,62),dp(a,62));LinearLayout name=vertical(a);name.setPadding(dp(a,15),0,0,0);name.addView(text(a,"entern1t1",20,ink,true));name.addView(text(a,"作者 · GitHub",13,muted,false));person.addView(name,new LinearLayout.LayoutParams(0,-2,1));profile.addView(person);link(a,profile,"个人主页","github.com/entern1t1",PROFILE,ink,muted,accent);card(a,content,profile);
  LinearLayout project=panel(a,card);project.addView(text(a,"字间·新版",24,ink,true));TextView version=text(a,"版本 "+version(a)+"  ·  Build "+build(a),13,muted,false);version.setPadding(0,dp(a,5),0,dp(a,8));project.addView(version);link(a,project,"项目主页","github.com/entern1t1/TypeSpace",PROJECT,ink,muted,accent);link(a,project,"版本更新","GitHub Releases",RELEASES,ink,muted,accent);project.addView(text(a,"设置页可检查新版；打开下载链接需用户确认，输入键盘离线工作。",12,muted,false));card(a,content,project);
  LinearLayout license=panel(a,card);license.addView(text(a,"使用许可",18,accent,true));TextView licenseName=text(a,"GPL-3.0",15,ink,true);licenseName.setPadding(0,dp(a,10),0,dp(a,6));license.addView(licenseName);TextView detail=text(a,"允许使用、修改和再分发，包括商业用途。分发时须遵守 GPL-3.0 的版权、许可证和相应源码义务。词库采用雾凇拼音 GPL-3.0 开源字词库。",14,muted,false);detail.setLineSpacing(dp(a,3),1f);license.addView(detail);link(a,license,"查看完整许可证","LICENSE",LICENSE,ink,muted,accent);card(a,content,license);
  dialog.setContentView(page);dialog.show();Window w=dialog.getWindow();if(w!=null){w.setLayout(-1,-1);w.setStatusBarColor(paper);w.setNavigationBarColor(paper);w.getDecorView().setSystemUiVisibility(dark?0:View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR|View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);}
 }
}
