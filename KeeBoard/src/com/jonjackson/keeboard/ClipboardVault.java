// SPDX-License-Identifier: GPL-3.0-only
// KeeBoard – Copyright (C) 2026 Jonathan Jackson – torusapps.com
// Forks must keep the torusapps.com credit. See NOTICE.
package com.jonjackson.keeboard;
import android.content.*;
import android.net.Uri;
import org.json.*;
import java.io.*;
import java.util.*;
import java.util.regex.*;
public final class ClipboardVault {
 private final Context context;private final SecureStore store;private final Prefs prefs;
 public ClipboardVault(Context c){context=c;store=SecureStore.get(c);prefs=new Prefs(c);}
 public synchronized JSONArray items(){
  JSONArray old=store.array("clipboard"),out=new JSONArray();long cutoff=System.currentTimeMillis()-prefs.n("clipboard_expiry")*60000L;
  for(int i=0;i<old.length();i++){JSONObject o=old.optJSONObject(i);if(o==null)continue;if(o.optBoolean("pin")||o.optLong("time")>=cutoff)out.put(o);else deleteFile(o);}
  if(out.length()!=old.length())store.put("clipboard",out);return out;
 }
 public synchronized void capture(ClipData clip){
  if(!prefs.b("clipboard_history")||clip==null||clip.getItemCount()==0)return;
  if(clip.getDescription().getExtras()!=null&&clip.getDescription().getExtras().getBoolean("android.content.extra.IS_SENSITIVE",false))return;
  ClipData.Item item=clip.getItemAt(0);try{
   String text=item.getText()==null?"":item.getText().toString();
   if(text.length()>0&&text.length()<=20000){add(text,"");return;}
   Uri uri=item.getUri();String mime=uri==null?null:context.getContentResolver().getType(uri);
   if(uri!=null&&"content".equals(uri.getScheme())&&mime!=null&&mime.startsWith("image/")){
    String name=MediaProvider.importUri(context,uri,"clip_");add("",name);
   }
  }catch(Exception ignored){}
 }
 private void add(String text,String file)throws JSONException{
  JSONArray a=items(),out=new JSONArray();JSONObject o=new JSONObject();o.put("id",UUID.randomUUID().toString());o.put("text",text);o.put("file",file);o.put("time",System.currentTimeMillis());o.put("pin",false);out.put(o);
  for(int i=0;i<a.length();i++){JSONObject old=a.getJSONObject(i);if(!text.isEmpty()&&text.equals(old.optString("text"))){if(old.optBoolean("pin")){o.put("pin",true);}continue;}if(out.length()<100||old.optBoolean("pin"))out.put(old);else deleteFile(old);}
  store.put("clipboard",out);
 }
 public synchronized void pin(String id){JSONArray a=items();for(int i=0;i<a.length();i++){JSONObject o=a.optJSONObject(i);if(o!=null&&id.equals(o.optString("id")))try{o.put("pin",!o.optBoolean("pin"));}catch(Exception ignored){}}store.put("clipboard",a);}
 public synchronized void remove(String id){JSONArray a=items(),out=new JSONArray();for(int i=0;i<a.length();i++){JSONObject o=a.optJSONObject(i);if(o!=null){if(id.equals(o.optString("id")))deleteFile(o);else out.put(o);}}store.put("clipboard",out);}
 public synchronized void clear(){JSONArray a=store.array("clipboard");for(int i=0;i<a.length();i++){JSONObject o=a.optJSONObject(i);if(o!=null)deleteFile(o);}store.clear("clipboard");}
 private void deleteFile(JSONObject o){String name=o.optString("file");if(name.startsWith("clip_")&&name.matches("[a-zA-Z0-9_.-]+"))new File(MediaProvider.directory(context),name).delete();}
 public List<String> extract(String text){LinkedHashSet<String> found=new LinkedHashSet<>();String[] patterns={"https?://[^\\s<>]+","[\\w.+-]+@[\\w.-]+\\.[A-Za-z]{2,}","(?<!\\w)(?:\\+?\\d[\\d ()-]{7,}\\d)(?!\\w)","\\b\\d+[A-Za-z]?\\s+[\\w ]{2,50}\\s(?:Road|Street|Lane|Avenue|Drive|Close|Way|Court)\\b","\\b[A-Z]{1,2}[0-9][A-Z0-9]?\\s?[0-9][A-Z]{2}\\b"};
  for(String p:patterns){Matcher m=Pattern.compile(p,Pattern.CASE_INSENSITIVE).matcher(text);while(m.find()&&found.size()<12)found.add(m.group());}return new ArrayList<>(found);
 }
}
