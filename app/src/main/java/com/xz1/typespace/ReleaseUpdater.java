package com.xz1.typespace;
import android.app.*;import android.content.*;import android.net.Uri;import android.os.*;import android.widget.Toast;
import org.json.*;import java.io.*;import java.net.*;import java.nio.charset.StandardCharsets;import java.util.*;
/** User-triggered browser download, no automatic package installation. */
final class ReleaseUpdater{
 static final int LIMIT=256*1024;static final long PERIOD=12L*60*60*1000;static final Set<String> running=Collections.synchronizedSet(new HashSet<>());
 static final class Release{final String version,notes,url,page;Release(String v,String n,String u,String p){version=v;notes=n;url=u;page=p;}}
 static int[] parts(String s){if(s==null||!s.matches("[vV]?[0-9]{1,6}([.][0-9]{1,6}){1,3}"))return null;s=s.replaceFirst("^[vV]","");String[] a=s.split("[.]");int[] out=new int[4];for(int i=0;i<a.length;i++)out[i]=Integer.parseInt(a[i]);return out;}
 static int compare(String a,String b){int[] x=parts(a),y=parts(b);if(x==null||y==null)throw new IllegalArgumentException("invalid version");for(int i=0;i<x.length;i++)if(x[i]!=y[i])return Integer.compare(x[i],y[i]);return 0;}
 static Release parse(String json,String repo,String current)throws Exception{
  if(!repo.matches("[A-Za-z0-9-]{1,60}"))throw new IOException("invalid repository");JSONObject r=new JSONObject(json);if(r.optBoolean("draft",true)||r.optBoolean("prerelease",true))return null;String tag=r.optString("tag_name");if(parts(tag)==null||compare(tag,current)<=0)return null;
  String root="https://github.com/entern1t1/"+repo+"/releases/",page=root+"tag/"+tag;if(!page.equals(r.optString("html_url")))throw new IOException("unexpected release URL");
  String chosen=null;JSONArray assets=r.optJSONArray("assets");if(assets!=null)for(int i=0;i<assets.length()&&i<100;i++){JSONObject a=assets.optJSONObject(i);if(a==null)continue;String name=a.optString("name"),url=a.optString("browser_download_url");
   if(name.matches("[A-Za-z0-9][A-Za-z0-9._-]{0,150}[.]apk")&&name.toLowerCase(Locale.ROOT).startsWith(repo.toLowerCase(Locale.ROOT)+"-")&&url.equals(root+"download/"+tag+"/"+name)&&a.optString("state","uploaded").equals("uploaded")){if(chosen!=null)throw new IOException("multiple APK assets");chosen=url;}}
  String notes=r.optString("body","").replaceAll("[\\p{Cc}&&[^\\n\\t]]","").trim();if(notes.length()>1000)notes=notes.substring(0,1000)+"…";if(notes.isEmpty())notes="发布说明请查看 GitHub。";return new Release(tag,notes,chosen==null?page:chosen,page);
 }
 static String fetch(String repo)throws Exception{
  if(!repo.matches("[A-Za-z0-9-]{1,60}"))throw new IOException("invalid repository");URL u=new URL("https://api.github.com/repos/entern1t1/"+repo+"/releases/latest");HttpURLConnection c=(HttpURLConnection)u.openConnection();c.setConnectTimeout(5000);c.setReadTimeout(6000);c.setInstanceFollowRedirects(false);c.setUseCaches(false);c.setRequestProperty("Accept","application/vnd.github+json");c.setRequestProperty("User-Agent","entern1t1-Android-ReleaseUpdater");try{
   if(c.getResponseCode()!=200)throw new IOException("HTTP "+c.getResponseCode());if(c.getContentLength()>LIMIT)throw new IOException("response too large");try(InputStream in=c.getInputStream()){ByteArrayOutputStream out=new ByteArrayOutputStream();byte[] b=new byte[4096];int n;while((n=in.read(b))!=-1){if(out.size()+n>LIMIT)throw new IOException("response too large");out.write(b,0,n);}return new String(out.toByteArray(),StandardCharsets.UTF_8);}
  }finally{c.disconnect();}
 }
 static void open(Activity a,String url){try{a.startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse(url)));}catch(Exception e){Toast.makeText(a,"无法打开下载链接，请使用 GitHub 更新页。",Toast.LENGTH_LONG).show();}}
 static void check(Activity a,String repo,boolean manual){
  if(a.isFinishing()||a.isDestroyed())return;String current;try{current=a.getPackageManager().getPackageInfo(a.getPackageName(),0).versionName;if(parts(current)==null)return;}catch(Exception e){return;}
  SharedPreferences p=a.getSharedPreferences("release_update",0);long now=System.currentTimeMillis(),last=p.getLong("checked",0);if(!manual&&now>=last&&now-last<PERIOD)return;if(!running.add(repo))return;
  if(manual)Toast.makeText(a,"正在检查更新…",Toast.LENGTH_SHORT).show();
  final String v=current;new Thread(()->{Release r=null;boolean ok=false;try{r=parse(fetch(repo),repo,v);ok=true;}catch(Exception ignored){}finally{running.remove(repo);}
   final Release found=r;final boolean success=ok;a.runOnUiThread(()->{if(a.isFinishing()||a.isDestroyed())return;
   // Only prompt when the settings or normal Activity is currently visible. If user has left, next foreground check may try again.
   if(!a.hasWindowFocus())return;
   p.edit().putLong("checked",System.currentTimeMillis()).apply();
   if(!success){if(manual)Toast.makeText(a,"检查更新未完成，请稍后重试。",Toast.LENGTH_SHORT).show();return;}
   if(found==null){if(manual)Toast.makeText(a,"已经是最新版本。",Toast.LENGTH_SHORT).show();return;}
   if(!manual&&found.version.equals(p.getString("dismissed","")))return;
   AlertDialog d=new AlertDialog.Builder(a).setTitle("发现新版本 "+found.version).setMessage("当前版本 "+v+"\n\n"+found.notes).setNegativeButton("稍后提醒",(x,w)->{}).setNeutralButton("忽略此版本",(x,w)->p.edit().putString("dismissed",found.version).apply()).setPositiveButton(found.url.equals(found.page)?"查看发布页":"下载新版",(x,w)->{p.edit().putString("dismissed",found.version).apply();open(a,found.url);}).create();d.show();});
  },"release-check").start();
 }
 static void schedule(Activity a,String repo){new Handler(Looper.getMainLooper()).postDelayed(()->{if(!a.isFinishing()&&!a.isDestroyed()&&a.hasWindowFocus())check(a,repo,false);},1400);}
}
