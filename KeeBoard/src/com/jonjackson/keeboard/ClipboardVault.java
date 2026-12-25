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
 // Every read-and-write of the saved list holds the store's own lock: the keyboard and the settings each have a vault object,
 // and one must not write back a list read before the other changed it.
 public ClipboardVault(Context c){context=c.getApplicationContext();store=SecureStore.get(context);prefs=new Prefs(context);}
 public JSONArray items(){synchronized(store){
  JSONArray old=store.array("clipboard"),out=new JSONArray();long now=System.currentTimeMillis(),cutoff=now-prefs.n("clipboard_expiry")*60000L;
  for(int i=0;i<old.length();i++){JSONObject o=old.optJSONObject(i);if(o==null)continue;
   // Copied "in the future": the phone's clock was moved back. Count from now, or it would outlive its timer.
   if(o.optLong("time")>now+60_000)try{o.put("time",now);store.put("clipboard",old);}catch(JSONException ignored){}
   if(o.optBoolean("pin")||o.optLong("time")>=cutoff)out.put(o);else deleteFile(o);}
  if(out.length()!=old.length())store.putRemoving("clipboard",out);return out;
 }}
 /** Only when history is on and the copy isn't marked sensitive. */
 public void capture(ClipData clip){if(prefs.b("clipboard_history")&&!sensitive(clip))save(clip);}
 private static boolean sensitive(ClipData clip){return clip!=null&&clip.getDescription().getExtras()!=null&&clip.getDescription().getExtras().getBoolean("android.content.extra.IS_SENSITIVE",false);}
 /** Saves a copy to the encrypted store, every part of it. A copy that can't be kept whole is left out. */
 private void save(ClipData clip){
  if(clip==null||clip.getItemCount()==0)return;
  List<String> files=new ArrayList<>();try{
   StringBuilder text=new StringBuilder();List<Uri> pictures=new ArrayList<>();
   for(int i=0;i<clip.getItemCount();i++){ClipData.Item item=clip.getItemAt(i);String part=plain(item);if(!part.isEmpty()){if(text.length()>0)text.append('\n');text.append(part);continue;}
    Uri uri=item.getUri();if(uri==null){if(item.getIntent()!=null)return;continue;}
    String mime="content".equals(uri.getScheme())?context.getContentResolver().getType(uri):null;if(mime==null||!mime.startsWith("image/"))return;pictures.add(uri);}
   if(text.length()>20000||(text.length()==0&&pictures.isEmpty()))return;
   for(Uri uri:pictures)files.add(MediaProvider.importUri(context,uri,"clip_"));
   synchronized(store){for(int i=files.size()-1;i>=0;i--)add("",files.get(i));if(text.length()>0)add(text.toString(),"");}
  }catch(Exception e){for(String f:files)new File(MediaProvider.directory(context),f).delete();}
 }
 /** Plain text of a copy: its text, or the words of copied HTML. */
 private static String plain(ClipData.Item item){if(item.getText()!=null&&item.getText().length()>0)return item.getText().toString();if(item.getHtmlText()!=null)return android.text.Html.fromHtml(item.getHtmlText(),android.text.Html.FROM_HTML_MODE_COMPACT).toString().trim();return "";}
 private void add(String text,String file)throws JSONException{
  JSONArray a=items(),out=new JSONArray();JSONObject o=new JSONObject();o.put("id",UUID.randomUUID().toString());o.put("text",text);o.put("file",file);o.put("time",System.currentTimeMillis());o.put("pin",false);out.put(o);
  for(int i=0;i<a.length();i++){JSONObject old=a.getJSONObject(i);if(!text.isEmpty()&&text.equals(old.optString("text"))){if(old.optBoolean("pin")){o.put("pin",true);}continue;}if(out.length()<100||old.optBoolean("pin"))out.put(old);else deleteFile(old);}
  store.put("clipboard",out);
 }
 public void pin(String id){synchronized(store){JSONArray a=items();for(int i=0;i<a.length();i++){JSONObject o=a.optJSONObject(i);if(o!=null&&id.equals(o.optString("id")))try{o.put("pin",!o.optBoolean("pin"));}catch(Exception ignored){}}store.put("clipboard",a);}}
 public void remove(String id){synchronized(store){JSONArray a=items(),out=new JSONArray();for(int i=0;i<a.length();i++){JSONObject o=a.optJSONObject(i);if(o!=null){if(id.equals(o.optString("id")))deleteFile(o);else out.put(o);}}store.putRemoving("clipboard",out);}}
 public void clear(){synchronized(store){JSONArray a=store.array("clipboard");for(int i=0;i<a.length();i++){JSONObject o=a.optJSONObject(i);if(o!=null)deleteFile(o);}store.clear("clipboard");}}
 private void deleteFile(JSONObject o){String name=o.optString("file");if(name.startsWith("clip_")&&name.matches("[a-zA-Z0-9_.-]+"))new File(MediaProvider.directory(context),name).delete();}
 public List<String> extract(String text){LinkedHashSet<String> found=new LinkedHashSet<>();String[] patterns={"https?://[^\\s<>]+","(?<![\\w.+-])[\\w.+-]{1,64}@[\\w.-]+\\.[A-Za-z]{2,}","(?<!\\w)(?:\\+?\\d[\\d ()-]{7,}\\d)(?!\\w)","\\b\\d+[A-Za-z]?\\s+[\\w ]{2,50}\\s(?:Road|Street|Lane|Avenue|Drive|Close|Way|Court)\\b","\\b[A-Z]{1,2}[0-9][A-Z0-9]?\\s?[0-9][A-Z]{2}\\b"};
  for(String p:patterns){Matcher m=Pattern.compile(p,Pattern.CASE_INSENSITIVE).matcher(text);while(m.find()&&found.size()<12)found.add(m.group());}return new ArrayList<>(found);
 }
}
