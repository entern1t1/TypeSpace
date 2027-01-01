package com.xz1.typespace;
import java.net.URI;
import java.util.Locale;
import java.util.regex.*;
/** Pure validation for the public, stable GitHub release-page fallback. */
final class ReleaseFallback {
 static final String GH="https://github.com/entern1t1/";static final String RAW="https://raw.githubusercontent.com/entern1t1/";
 static final long MINUTE=60000L,HOUR=60*MINUTE;
 static boolean validRepo(String r){return r!=null&&r.matches("[A-Za-z0-9-]{1,60}");}
 static boolean validTag(String s){return s!=null&&s.matches("[vV]?[0-9]{1,6}([.][0-9]{1,6}){1,3}");}
 static String number(String s){return s.replaceFirst("^[vV]","");}
 static String tag(String repo,String location){if(!validRepo(repo)||location==null)return null;try{URI u=URI.create(GH+repo+"/releases/latest").resolve(location);String base="/entern1t1/"+repo+"/releases/tag/";String path=u.getRawPath();if(!"https".equals(u.getScheme())||!"github.com".equals(u.getHost())||u.getPort()!=-1||u.getRawUserInfo()!=null||u.getRawQuery()!=null||u.getRawFragment()!=null||path==null||!path.startsWith(base))return null;String t=path.substring(base.length());return validTag(t)?t:null;}catch(Exception e){return null;}}
 static String apkName(String repo,String tag){if(!validRepo(repo)||!validTag(tag))throw new IllegalArgumentException();return repo+(repo.equals("TransferSpace")?"-Android-":"-")+number(tag)+".apk";}
 static boolean validAssetRedirect(String location){try{URI u=URI.create(location);String h=u.getHost();return "https".equals(u.getScheme())&&u.getPort()==-1&&u.getRawUserInfo()==null&&u.getRawFragment()==null&&u.getRawPath()!=null&&!u.getRawPath().isEmpty()&&("release-assets.githubusercontent.com".equals(h)||"objects.githubusercontent.com".equals(h)||"github-releases.githubusercontent.com".equals(h));}catch(Exception e){return false;}}
 static boolean equalVersion(String a,String b){if(!validTag(a)||!validTag(b))return false;String[] x=number(a).split("\\."),y=number(b).split("\\.");for(int i=0;i<4;i++)if((i<x.length?Integer.parseInt(x[i]):0)!=(i<y.length?Integer.parseInt(y[i]):0))return false;return true;}
 static final Pattern HEADER=Pattern.compile("^\\s{0,3}#{1,6}\\s+.*?(?<![0-9.])([vV]?[0-9]{1,6}(?:\\.[0-9]{1,6}){1,3})(?![0-9.])(?:[^0-9.]|$).*$");
 static String cleanNotes(String n){if(n==null)return "";String s=n.replaceAll("[\\p{Cc}&&[^\\n\\t]]","").trim();return s.length()>1000?s.substring(0,1000)+"…":s;}
 static String tagNotes(String raw,String tag){if(raw==null||!validTag(tag))return "";StringBuilder n=new StringBuilder();boolean found=false;for(String line:raw.split("\\r?\\n")){Matcher m=HEADER.matcher(line);if(m.matches()){if(found)break;if(equalVersion(m.group(1),tag)){found=true;continue;}}if(found){n.append(line).append('\n');if(n.length()>1200)break;}}return cleanNotes(n.toString());}
 static long retryAt(long now,String remaining,String reset,String retryAfter){long wait=HOUR;try{long seconds=Long.parseLong(retryAfter);if(seconds>=0&&seconds<=86400)wait=seconds*1000L;}catch(Exception ignored){if("0".equals(remaining))try{long epoch=Long.parseLong(reset);if(epoch>0&&epoch<=Long.MAX_VALUE/1000L)wait=epoch*1000L-now;}catch(Exception ignored2){}}return now+Math.max(MINUTE,Math.min(24*HOUR,wait));}
 interface Source<T>{T get()throws Exception;}
 static final class Resolution<T>{final T value;final String source;Resolution(T v,String s){value=v;source=s;}}
 static <T> Resolution<T> resolve(boolean allowApi,Source<T> api,Source<T> web)throws Exception {Exception primary=null;if(allowApi)try{return new Resolution<>(api.get(),"api");}catch(Exception e){primary=e;}try{return new Resolution<>(web.get(),"official-web");}catch(Exception e){if(primary!=null)e.addSuppressed(primary);throw e;}}
}
