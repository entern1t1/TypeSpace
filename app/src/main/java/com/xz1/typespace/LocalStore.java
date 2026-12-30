package com.xz1.typespace;

import android.content.*;
import android.os.PersistableBundle;
import android.text.InputType;
import android.view.inputmethod.EditorInfo;
import org.json.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

/** Explicit local data actions. No network, background clipboard listeners or editor text capture. */
final class LocalStore {
    static final int MAX_PHRASES=200, MAX_CLIPS=30, MAX_PINS=10, MAX_CLIP_LENGTH=4096, MAX_BACKUP=256*1024;
    static final long CLIP_TTL=24L*60*60*1000;
    final Context context;
    final SharedPreferences settings, learned, phrases, history;
    static final String[] BOOL_KEYS={"haptic","predict","learn","chinese","numberRow","fuzzy","mixed"};
    static final String[] INT_KEYS={"theme","height","oneHanded"};
    LocalStore(Context c) {
        context=c.getApplicationContext();
        settings=context.getSharedPreferences("settings",0);
        learned=context.getSharedPreferences("learned_words",0);
        phrases=context.getSharedPreferences("custom_phrases",0);
        history=context.getSharedPreferences("clipboard_history",0);
    }
    static final class Phrase {
        final String code,text;
        Phrase(String c,String t){code=c;text=t;}
        @Override public String toString(){return code+" · "+text;}
    }
    static final class Clip {
        final String text; final boolean pinned; final long time;
        Clip(String t,boolean p,long at){text=t;pinned=p;time=at;}
    }
    static String phraseCode(String raw) {
        if(raw==null)return "";
        String code=raw.trim().toLowerCase(Locale.ROOT).replace("ü","v").replace("'","");
        return code.matches("[a-z]{1,48}")?code:"";
    }
    static boolean validText(String text,int limit){
        if(text==null||text.length()<1||text.length()>limit||text.trim().isEmpty()||text.indexOf(0)>=0)return false;
        return true;
    }
    private String cachedPhraseData=null;
    private List<Phrase> cachedPhrases=Collections.emptyList();
    private synchronized List<Phrase> phraseCache(){
        String serialized=phrases.getString("data","[]");
        if(serialized.equals(cachedPhraseData))return cachedPhrases;
        ArrayList<Phrase> out=new ArrayList<>();
        try {
            JSONArray array=new JSONArray(serialized);
            for(int i=0;i<array.length()&&out.size()<MAX_PHRASES;i++){
                JSONObject p=array.getJSONObject(i);String code=phraseCode(p.getString("code")),text=p.getString("text");
                if(!code.isEmpty()&&validText(text,120))out.add(new Phrase(code,text));
            }
        }catch(Exception ignored){}
        cachedPhraseData=serialized;cachedPhrases=Collections.unmodifiableList(out);return cachedPhrases;
    }
    List<Phrase> phrases(){return new ArrayList<>(phraseCache());}
    List<String> custom(String code){
        String key=phraseCode(code);ArrayList<String> out=new ArrayList<>();
        if(!key.isEmpty())for(Phrase p:phraseCache())if(key.equals(p.code)&&!out.contains(p.text)&&out.size()<12)out.add(p.text);
        return out;
    }
    synchronized boolean putPhrase(String code,String text){
        String key=phraseCode(code);if(key.isEmpty()||!validText(text,120))return false;
        List<Phrase> all=phrases();
        for(Phrase p:all)if(p.code.equals(key)&&p.text.equals(text))return true;
        if(all.size()>=MAX_PHRASES)return false;
        all.add(new Phrase(key,text));savePhrases(all);return true;
    }
    synchronized void removePhrase(String code,String text){
        List<Phrase> all=phrases();all.removeIf(p->p.code.equals(code)&&p.text.equals(text));savePhrases(all);
    }
    static JSONArray phraseJson(List<Phrase> all)throws JSONException{
        JSONArray result=new JSONArray();for(Phrase p:all)result.put(new JSONObject().put("code",p.code).put("text",p.text));return result;
    }
    void savePhrases(List<Phrase> all){
        try{phrases.edit().putString("data",phraseJson(all).toString()).apply();}catch(JSONException ignored){}
    }

    static boolean clipboardAllowed(EditorInfo info){
        if(info==null)return false;
        return clipboardAllowed(info.inputType,info.imeOptions);
    }
    static boolean clipboardAllowed(int inputType,int imeOptions){
        int cls=inputType&InputType.TYPE_MASK_CLASS,variation=inputType&InputType.TYPE_MASK_VARIATION;
        if((imeOptions&EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING)!=0)return false;
        if(cls==InputType.TYPE_CLASS_TEXT){
            return variation!=InputType.TYPE_TEXT_VARIATION_PASSWORD&&variation!=InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD&&variation!=InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD;
        }
        return cls!=InputType.TYPE_NULL&&!(cls==InputType.TYPE_CLASS_NUMBER&&variation==InputType.TYPE_NUMBER_VARIATION_PASSWORD);
    }
    boolean historyEnabled(){return settings.getBoolean("clipboardHistory",false);}
    synchronized void setHistoryEnabled(boolean on){
        settings.edit().putBoolean("clipboardHistory",on).apply();
        if(!on)clearClips();
    }
    static boolean markedSensitive(ClipDescription description){
        PersistableBundle extras=description==null?null:description.getExtras();
        return extras!=null&&(extras.getBoolean("android.content.extra.IS_SENSITIVE",false)||extras.getBoolean("androidx.core.content.extra.IS_SENSITIVE",false));
    }
    // Opened only in response to an explicit clipboard button. Sensitive clips aren't even previewed here.
    synchronized String captureClipboard(EditorInfo info){
        if(!clipboardAllowed(info))return "";
        try{
            ClipboardManager cm=(ClipboardManager)context.getSystemService(Context.CLIPBOARD_SERVICE);
            if(cm==null||markedSensitive(cm.getPrimaryClipDescription()))return "";
            ClipData data=cm.getPrimaryClip();
            if(data==null||data.getItemCount()<1)return "";
            if(markedSensitive(data.getDescription()))return "";
            CharSequence raw=data.getItemAt(0).getText();
            if(raw==null)return "";
            String text=raw.toString();
            if(text.length()>MAX_CLIP_LENGTH)return ""; // Never cut and store partial credentials/content.
            if(historyEnabled()&&validText(text,MAX_CLIP_LENGTH))rememberClip(text);
            return text;
        }catch(Exception ignored){return "";}
    }
    synchronized List<Clip> clips(EditorInfo info){
        if(!clipboardAllowed(info)||!historyEnabled())return new ArrayList<>();
        return readClips();
    }
    synchronized List<Clip> readClips(){
        ArrayList<Clip> out=new ArrayList<>();long now=System.currentTimeMillis();boolean stale=false;
        try{
            JSONArray a=new JSONArray(history.getString("data","[]"));
            for(int i=0;i<a.length()&&out.size()<MAX_CLIPS;i++){
                JSONObject o=a.getJSONObject(i);String t=o.getString("text");boolean p=o.optBoolean("pinned",false);long time=o.optLong("time",0);
                if(!validText(t,MAX_CLIP_LENGTH)||time<=0||(!p&&now-time>CLIP_TTL)){stale=true;continue;}
                out.add(new Clip(t,p,time));
            }
        }catch(Exception e){stale=true;out.clear();}
        out.sort((a,b)->a.pinned==b.pinned?Long.compare(b.time,a.time):a.pinned?-1:1);
        if(stale)saveClips(out);return out;
    }
    synchronized void rememberClip(String text){
        if(!historyEnabled()||!validText(text,MAX_CLIP_LENGTH))return;
        List<Clip> all=readClips();boolean pinned=false;
        Iterator<Clip> it=all.iterator();while(it.hasNext()){Clip e=it.next();if(e.text.equals(text)){pinned=e.pinned;it.remove();break;}}
        all.add(new Clip(text,pinned,System.currentTimeMillis()));
        all.sort((a,b)->a.pinned==b.pinned?Long.compare(b.time,a.time):a.pinned?-1:1);
        while(all.size()>MAX_CLIPS)all.remove(all.size()-1);
        saveClips(all);
    }
    synchronized boolean pinClip(String text,boolean pinned){
        if(!historyEnabled())return false;
        List<Clip> all=readClips();int pins=0;for(Clip c:all)if(c.pinned)pins++;
        for(int i=0;i<all.size();i++){Clip c=all.get(i);if(c.text.equals(text)){if(pinned&&!c.pinned&&pins>=MAX_PINS)return false;all.set(i,new Clip(c.text,pinned,System.currentTimeMillis()));saveClips(all);return true;}}
        return false;
    }
    synchronized void removeClip(String text){
        List<Clip> all=readClips();all.removeIf(c->c.text.equals(text));saveClips(all);
    }
    synchronized void clearClips(){history.edit().clear().apply();}
    void saveClips(List<Clip> all){
        try{JSONArray array=new JSONArray();for(Clip c:all)array.put(new JSONObject().put("text",c.text).put("pinned",c.pinned).put("time",c.time));history.edit().putString("data",array.toString()).apply();}catch(JSONException ignored){}
    }

    static boolean validLearned(String key,int weight) {
        int at=key==null?-1:key.indexOf('|');return at>0&&at<=48&&key.substring(0,at).matches("[a-z]{1,48}")&&
            validText(key.substring(at+1),30)&&key.substring(at+1).matches(".*[\\u3400-\\u9fff].*")&&weight>=1&&weight<=10000;
    }
    static boolean allowedInt(String key,int value){
        if(key.equals("theme")||key.startsWith("one"))return value>=0&&value<=2;
        if(key.equals("height"))return value>=36&&value<=75;
        return value>=10&&value<=100;
    }
    synchronized void backup(OutputStream out)throws IOException{
        try{
            JSONObject root=new JSONObject().put("format","typespace-local").put("version",1),opts=new JSONObject(),words=new JSONObject();
            Map<String,?> all=settings.getAll();
            for(String key:BOOL_KEYS){Object v=all.get(key);if(v instanceof Boolean)opts.put(key,v);}
            for(String key:INT_KEYS){Object v=all.get(key);if(v instanceof Integer&&allowedInt(key,(Integer)v))opts.put(key,v);}
            int count=0;for(Map.Entry<String,?> e:learned.getAll().entrySet())if(count<800&&e.getValue() instanceof Integer&&validLearned(e.getKey(),(Integer)e.getValue())){words.put(e.getKey(),e.getValue());count++;}
            byte[] data=root.put("settings",opts).put("learned",words).put("phrases",phraseJson(phrases())).toString(2).getBytes(StandardCharsets.UTF_8);
            if(data.length>MAX_BACKUP)throw new IOException("备份文件太大");
            out.write(data);out.flush();
        }catch(JSONException e){throw new IOException("无法生成备份",e);}
    }
    static byte[] boundedRead(InputStream in)throws IOException{
        ByteArrayOutputStream b=new ByteArrayOutputStream();byte[] buf=new byte[4096];int n;while((n=in.read(buf))!=-1){if(n==0)continue;if(n>MAX_BACKUP-b.size())throw new IOException("备份文件太大");b.write(buf,0,n);}return b.toByteArray();
    }
    synchronized void restore(InputStream in)throws IOException{
        try{
            JSONObject root=new JSONObject(new String(boundedRead(in),StandardCharsets.UTF_8));
            if(!"typespace-local".equals(root.getString("format"))||root.getInt("version")!=1)throw new IOException("不支持的备份格式");
            JSONObject opts=root.getJSONObject("settings"),words=root.getJSONObject("learned");JSONArray ps=root.getJSONArray("phrases");
            if(words.length()>800||ps.length()>MAX_PHRASES)throw new IOException("备份条目太多");
            // Validate all before editing any preference.
            SharedPreferences.Editor se=settings.edit(),we=learned.edit().clear();
            for(String key:BOOL_KEYS)if(opts.has(key)){Object v=opts.get(key);if(!(v instanceof Boolean))throw new IOException("无效的设置");se.putBoolean(key,(Boolean)v);}
            for(String key:INT_KEYS)if(opts.has(key)){Object v=opts.get(key);if(!(v instanceof Integer)||!allowedInt(key,(Integer)v))throw new IOException("无效的设置");se.putInt(key,(Integer)v);}
            Iterator<String> names=words.keys();while(names.hasNext()){String key=names.next();Object v=words.get(key);if(!(v instanceof Integer)||!validLearned(key,(Integer)v))throw new IOException("无效的学习词");we.putInt(key,(Integer)v);}
            ArrayList<Phrase> parsed=new ArrayList<>();Set<String> unique=new HashSet<>();
            for(int i=0;i<ps.length();i++){JSONObject p=ps.getJSONObject(i);String code=phraseCode(p.getString("code")),text=p.getString("text");if(code.isEmpty()||!validText(text,120)||!unique.add(code+"\u0000"+text))throw new IOException("无效的自定义短语");parsed.add(new Phrase(code,text));}
            String payload=phraseJson(parsed).toString();if(!se.commit()||!we.commit()||!phrases.edit().putString("data",payload).commit())throw new IOException("无法保存备份");
            if(!historyEnabled())clearClips();
        }catch(JSONException e){throw new IOException("备份无效",e);}
    }
}
