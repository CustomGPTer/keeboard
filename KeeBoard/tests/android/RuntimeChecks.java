// SPDX-License-Identifier: GPL-3.0-only
// KeeBoard – Copyright (C) 2026 Jonathan Jackson – torusapps.com
// Forks must keep the torusapps.com credit. See NOTICE.
package com.jonjackson.keeboard.validation;
import android.app.*;
import android.content.*;
import android.content.pm.*;
import android.graphics.*;
import android.os.*;
import android.text.InputType;
import android.view.*;
import android.view.inputmethod.*;
import android.widget.*;
import java.io.*;
import java.lang.reflect.*;
import java.util.*;
import org.json.*;
import com.jonjackson.keeboard.*;

/** Instrumentation installed separately; it is never included in the user's APK. */
public final class RuntimeChecks extends Instrumentation {
 private final StringBuilder report=new StringBuilder();private int count;private Activity activity;private EditText editor;private Context context;private KeeBoardService service;
 private void check(boolean pass,String label){report.append(pass?"PASS ":"FAIL ").append(label).append('\n');if(!pass)throw new AssertionError(label);count++;}
 @Override public void onCreate(Bundle args){super.onCreate(args);start();}
 private void main(Runnable action){runOnMainSync(action);SystemClock.sleep(100);}
 private void waitFor(java.util.concurrent.Callable<Boolean> condition,long milliseconds)throws Exception{long until=SystemClock.uptimeMillis()+milliseconds;while(SystemClock.uptimeMillis()<until){if(condition.call())return;SystemClock.sleep(100);}throw new AssertionError("Timed out waiting for Android state");}
 private EditText findEditor(View v){if(v instanceof EditText)return (EditText)v;if(v instanceof ViewGroup){ViewGroup g=(ViewGroup)v;for(int i=0;i<g.getChildCount();i++){EditText e=findEditor(g.getChildAt(i));if(e!=null)return e;}}return null;}
 private void shell(String command)throws Exception{android.os.ParcelFileDescriptor fd=getUiAutomation().executeShellCommand(command);try(java.io.InputStream in=new android.os.ParcelFileDescriptor.AutoCloseInputStream(fd)){while(in.read()!=-1){}}}
 private boolean hasText(View v,String s){if(v instanceof TextView&&((TextView)v).getText().toString().contains(s))return true;if(v instanceof ViewGroup){ViewGroup g=(ViewGroup)v;for(int i=0;i<g.getChildCount();i++)if(hasText(g.getChildAt(i),s))return true;}return false;}
 private void clear(){main(()->editor.setText(""));}
 private String text(){final String[] s={""};main(()->s[0]=editor.getText().toString());return s[0];}
 private void keys(String... values){for(String v:values)main(()->service.key(v));SystemClock.sleep(150);}
 private View findText(View v,String s){if(v instanceof TextView&&((TextView)v).getText().toString().equals(s))return v;if(v instanceof ViewGroup){ViewGroup g=(ViewGroup)v;for(int i=0;i<g.getChildCount();i++){View f=findText(g.getChildAt(i),s);if(f!=null)return f;}}return null;}
 @SuppressWarnings("unchecked") private void fakeChip(String label)throws Exception{final java.util.List<View> inline=(java.util.List<View>)field("inlineViews");main(()->{TextView t=new TextView(context);t.setText(label);inline.clear();inline.add(t);});}
 private void restartAs(int type,String hint){main(()->{editor.setInputType(type);editor.setHint(hint);((InputMethodManager)context.getSystemService(Context.INPUT_METHOD_SERVICE)).restartInput(editor);});SystemClock.sleep(600);}
 private void privateCall(String method)throws Exception{Method m=KeeBoardService.class.getDeclaredMethod(method);m.setAccessible(true);final Throwable[] err={null};main(()->{try{m.invoke(service);}catch(Throwable e){err[0]=e;}});if(err[0]!=null)throw new RuntimeException(err[0]);}
 private Object field(String name)throws Exception{Field f=KeeBoardService.class.getDeclaredField(name);f.setAccessible(true);return f.get(service);}
 private void screenshot(String name)throws Exception{Bitmap b=getUiAutomation().takeScreenshot();if(b!=null){File d=new File(context.getExternalFilesDir(null),"validation");d.mkdirs();try(FileOutputStream out=new FileOutputStream(new File(d,name+".png"))){b.compress(Bitmap.CompressFormat.PNG,100,out);}b.recycle();}}
 @Override public void onStart(){
  Bundle result=new Bundle();context=getTargetContext();
  try{
   Prefs prefs=new Prefs(context);PackageInfo info=context.getPackageManager().getPackageInfo(context.getPackageName(),PackageManager.GET_PERMISSIONS);Set<String> permissions=new HashSet<>(Arrays.asList(info.requestedPermissions));check(!permissions.contains("android.permission.INTERNET"),"APK has no internet permission");check(permissions.size()==2,"Only audio and vibration permissions requested");
   check(!prefs.b("glide"),"Glide disabled by default");check(prefs.b("autocorrect"),"Auto-correct on by default");check(!prefs.b("clipboard_history"),"Clipboard history opt-in");check(prefs.s("language").equals("en_GB"),"UK English default");
   JSONObject bad=new JSONObject();bad.put("height","invalid");boolean rejected=false;try{prefs.importSettings(bad);}catch(JSONException e){rejected=true;}check(rejected&&prefs.n("height")==265,"Invalid theme setting rejected without changing height");
   LanguageEngine engine=Lexicons.get(context,"en_GB");check(engine.size()==120943+259,"Full bundled UK lexicon and the site words load on Android");
   SecureStore store=SecureStore.get(context);store.addWord("KeePrivateValidation");check(store.words().contains("KeePrivateValidation"),"Explicit personal dictionary write");byte[] encrypted=SecureStore.read(new File(context.getFilesDir(),"private.bin"),4*1024*1024);check(!new String(encrypted,java.nio.charset.StandardCharsets.ISO_8859_1).contains("KeePrivateValidation"),"Private dictionary encrypted at rest");store.removeWord("KeePrivateValidation");
   shell("settings put secure show_ime_with_hard_keyboard 1");shell("ime enable com.jonjackson.keeboard/.KeeBoardService");shell("ime set com.jonjackson.keeboard/.KeeBoardService");
   activity=startActivitySync(new Intent(context,SettingsActivity.class).putExtra("page","test").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));main(()->{editor=findEditor(activity.getWindow().getDecorView());editor.requestFocus();((InputMethodManager)context.getSystemService(Context.INPUT_METHOD_SERVICE)).showSoftInput(editor,InputMethodManager.SHOW_FORCED);});
   waitFor(()->KeeBoardService.currentInstance()!=null&&KeeBoardService.currentInstance().getCurrentInputConnection()!=null,60000);service=KeeBoardService.currentInstance();SystemClock.sleep(1500);screenshot("keyboard");
   clear();keys("h","e","l","l","o","SPACE","w","o","r","l","d");check(text().equals("Hello world"),"Letters, automatic sentence capitalisation and space through real InputConnection");keys("BACK");check(text().equals("Hello worl"),"Backspace through InputConnection");
   clear();keys("h","e","l","l","o","SPACE","SPACE");check(text().equals("Hello. "),"Double-space punctuation");
   clear();keys("MODE","£","MODE");check(text().equals("£"),"UK symbol layer and return to letters");
   clear();keys("SHIFT","SHIFT","a","b");check(text().endsWith("AB"),"Double-shift caps lock");keys("CAPS");
   clear();keys("👨‍👩‍👧‍👦");check(text().equals("👨‍👩‍👧‍👦"),"Joined emoji insertion");keys("BACK");check(text().isEmpty(),"Joined emoji removed as a complete grapheme");
   Method ep=KeeBoardService.class.getDeclaredMethod("emojiPanel",String.class);ep.setAccessible(true);main(()->{try{ep.invoke(service,"All");}catch(Exception e){throw new RuntimeException(e);}});screenshot("emoji");check(field("emojiCatalog") instanceof JSONArray&&((JSONArray)field("emojiCatalog")).length()==3963,"3,963 emoji catalog loads");
   privateCall("buildKeyboard");privateCall("clipboardPanel");check(field("panel").equals("Clipboard"),"Clipboard opt-in panel opens");screenshot("clipboard");
   ClipboardVault vault=new ClipboardVault(context);prefs.put("clipboard_history",true);vault.capture(ClipData.newPlainText("validation","Private copied validation text"));check(vault.items().length()==1,"Clipboard text history opt-in");ClipData secret=ClipData.newPlainText("sensitive","Never store this");PersistableBundle extras=new PersistableBundle();extras.putBoolean("android.content.extra.IS_SENSITIVE",true);secret.getDescription().setExtras(extras);vault.capture(secret);check(vault.items().length()==1,"Sensitive clipboard flag respected");vault.clear();prefs.put("clipboard_history",false);
   main(()->{editor.setInputType(InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_VARIATION_PASSWORD);editor.requestFocus();((InputMethodManager)context.getSystemService(Context.INPUT_METHOD_SERVICE)).restartInput(editor);});SystemClock.sleep(500);check((Boolean)field("secret"),"Password field recognised");check(field("suggestions")==null||((ViewGroup)field("suggestions")).getChildCount()==0,"Password field shows no suggestions");privateCall("clipboardPanel");screenshot("password");check(!new Prefs(context).b("clipboard_history"),"Private field does not enable clipboard");
   main(()->{editor.setInputType(InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_FLAG_MULTI_LINE|InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);((InputMethodManager)context.getSystemService(Context.INPUT_METHOD_SERVICE)).restartInput(editor);});SystemClock.sleep(300);
      // 1.0.0 checks
   check("1.1.1".equals(info.versionName)&&info.versionCode==11,"Version 1.1.1, versionCode 11");
   // 1.0.5 (KeeBoard 1.0.3): frequency- and context-ranked suggestions, next words, typo fixes, lone i.
   clear();keys("t","h","a","t","SPACE","s","h","o");SystemClock.sleep(600);check(hasText((View)field("suggestions"),"should"),"Typing 'that sho' offers should");
   clear();keys("m","e","SPACE","t","y","o","i","n","g");SystemClock.sleep(600);check(hasText((View)field("suggestions"),"typing"),"Typo 'tyoing' offers typing");
   clear();keys("t","h","a","n","k","SPACE");SystemClock.sleep(600);check(hasText((View)field("suggestions"),"you"),"Next word after 'thank' offers you");
   clear();keys("w","e","SPACE","c","s","n","SPACE");check(text().equals("We can "),"Auto-correct csn -> can on space: "+text());
   clear();keys("y","e","s","SPACE","i","SPACE");check(text().equals("Yes I "),"Lone i becomes I: "+text());
check(Arrays.stream(Prefs.PRESETS).anyMatch(t->t[0].equals("Torus")),"Torus theme preset");check(Arrays.stream(Prefs.PRESETS).anyMatch(t->t[0].equals("Torus Pro"))==false,"Torus Pro theme only in Pro");{Object fr=field("frame");java.lang.reflect.Field nc=fr.getClass().getDeclaredField("navColour");nc.setAccessible(true);int bg=((KeySurface)field("surface")).backgroundColour();check(nc.getInt(fr)==(bg|0xff000000),"Navigation strip painted in the keyboard background");}
   Intent tag=new Intent("uk.jj.torusapps.TORUS_APP").setPackage(context.getPackageName());check(!context.getPackageManager().queryIntentActivities(tag,0).isEmpty(),"Torus tag on the launcher activity");
   clear();keys("l","o","n","d","o");waitFor(()->{Object s=field("suggestions");if(!(s instanceof LinearLayout))return false;LinearLayout l=(LinearLayout)s;for(int i=0;i<l.getChildCount();i++)if(l.getChildAt(i) instanceof TextView&&"London".contentEquals(((TextView)l.getChildAt(i)).getText()))return true;return false;},15000);check(true,"Suggestions keep proper capitals (London)");
   clear();keys("i","m");waitFor(()->{Object s=field("suggestions");if(!(s instanceof LinearLayout))return false;LinearLayout l=(LinearLayout)s;for(int i=0;i<l.getChildCount();i++)if(l.getChildAt(i) instanceof TextView&&"I'm".contentEquals(((TextView)l.getChildAt(i)).getText()))return true;return false;},15000);check(true,"Missing apostrophe offered as I'm");
   prefs.put("autocorrect",true);
   clear();keys("t","e","h","SPACE");check(text().equals("The "),"Auto-correction still works in ordinary text");clear();keys("t","e","h","SPACE","BACK");check(text().equals("Teh"),"Backspace straight after undoes the correction");keys("SPACE");check(text().equals("Teh "),"Undone word is left alone");clear();keys("h","e","l","l","o","SPACE");check(text().equals("Hello "),"Real words are not changed");clear();keys("d","o","s","e","n","t","SPACE");check(text().equals("Dosent "),"Unclear misspellings are left alone");
   main(()->{editor.setInputType(InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_VARIATION_URI);((InputMethodManager)context.getSystemService(Context.INPUT_METHOD_SERVICE)).restartInput(editor);});SystemClock.sleep(500);
   clear();keys("t","e","h","SPACE","SPACE");check(text().equals("teh  "),"No auto-correction or double-space full stop in web addresses");
   prefs.put("autocorrect",false);
   main(()->{editor.setInputType(InputType.TYPE_CLASS_PHONE);((InputMethodManager)context.getSystemService(Context.INPUT_METHOD_SERVICE)).restartInput(editor);});SystemClock.sleep(500);
   check(((Integer)field("mode"))==4,"Phone fields open the phone pad");
   clear();keys("+","4","4","*","#");check(text().equals("+44*#"),"Phone pad types + * and #");
   main(()->{editor.setInputType(InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_FLAG_MULTI_LINE|InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);((InputMethodManager)context.getSystemService(Context.INPUT_METHOD_SERVICE)).restartInput(editor);});SystemClock.sleep(500);
   clear();keys("BACK","BACK");check(text().isEmpty(),"Backspace in an empty field is safe");
   prefs.put("layout","floating");prefs.put("float_offset",0);privateCall("buildKeyboard");SystemClock.sleep(600);
   float leftX=((View)field("root")).getTranslationX();
   prefs.put("float_offset",100);privateCall("buildKeyboard");SystemClock.sleep(600);
   float rightX=((View)field("root")).getTranslationX();
   check(leftX==0f&&rightX>0f,"Floating position: 0% is the left edge, 100% the right");
   prefs.put("layout","standard");prefs.put("float_offset",40);privateCall("buildKeyboard");SystemClock.sleep(300);
   Method nav=SettingsActivity.class.getDeclaredMethod("navigate",String.class);nav.setAccessible(true);Method back=SettingsActivity.class.getDeclaredMethod("goBack");back.setAccessible(true);Field pageField=SettingsActivity.class.getDeclaredField("page");pageField.setAccessible(true);
   main(()->{try{nav.invoke(activity,"about");}catch(Exception e){throw new RuntimeException(e);}});
   final boolean[] dev={false};main(()->dev[0]=hasText(activity.getWindow().getDecorView(),"Developed by Jonathan Jackson"));check(dev[0],"About says Developed by Jonathan Jackson");
   final boolean[] ver={false};main(()->ver[0]=hasText(activity.getWindow().getDecorView(),"KeeBoard 1.1.1"));check(ver[0],"About shows the installed version");
   screenshot("settings_about");
   main(()->{try{back.invoke(activity);}catch(Exception e){throw new RuntimeException(e);}});check("test".equals(pageField.get(activity)),"Back returns to the previous settings page");
   main(()->{try{back.invoke(activity);}catch(Exception e){throw new RuntimeException(e);}});check("home".equals(pageField.get(activity)),"Back from a page returns to the settings home");
   for(String name:new String[]{"languages","preferences","theme","corrections","glide","voice","media","clipboard","dictionary","privacy","backup","about","licences","help"}){final String page=name;Method show=SettingsActivity.class.getDeclaredMethod("show",String.class);show.setAccessible(true);main(()->{try{show.invoke(activity,page);}catch(Exception e){throw new RuntimeException(e);}});check(activity.getWindow().getDecorView().isShown(),"Settings page opens: "+name);if(name.equals("preferences")||name.equals("privacy"))screenshot("settings_"+name);}
   JSONArray media=new JSONArray(new String(SecureStore.read(context.getAssets().open("media.json"),1024*1024),java.nio.charset.StandardCharsets.UTF_8));check(media.length()==60,"60 original offline media items bundled");
   VoiceController voice=new VoiceController(context);Method unpack=VoiceController.class.getDeclaredMethod("unpack");unpack.setAccessible(true);File modelDirectory=(File)unpack.invoke(voice);check(new File(modelDirectory,"am/final.mdl").isFile(),"Bundled voice model unpacks without downloads");
   Class<?> modelClass=Class.forName("org.vosk.Model"),recognizerClass=Class.forName("org.vosk.Recognizer");Object model=modelClass.getConstructor(String.class).newInstance(modelDirectory.getAbsolutePath());Object recognizer=recognizerClass.getConstructor(modelClass,float.class).newInstance(model,16000f);short[] silence=new short[16000];recognizerClass.getMethod("acceptWaveForm",short[].class,int.class).invoke(recognizer,silence,silence.length);String recognised=(String)recognizerClass.getMethod("getFinalResult").invoke(recognizer);check(new JSONObject(recognised).has("text"),"Native offline speech engine loads and processes audio");recognizerClass.getMethod("close").invoke(recognizer);modelClass.getMethod("close").invoke(model);voice.close();
   // Autofill offers (chips never float; Form fields only / Everywhere / Off).
   {Method af=KeeBoardService.class.getDeclaredMethod("autofillField",EditorInfo.class);af.setAccessible(true);EditorInfo ei=new EditorInfo();
    ei.inputType=InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_FLAG_MULTI_LINE|InputType.TYPE_TEXT_FLAG_CAP_SENTENCES;ei.hintText="Write a message";check(!(Boolean)af.invoke(null,ei),"Autofill rule: chat box is not a form field");
    ei.hintText="Your name";check(!(Boolean)af.invoke(null,ei),"Autofill rule: a message box never counts from its wording");
    ei=new EditorInfo();ei.inputType=InputType.TYPE_CLASS_TEXT;ei.hintText="Search";check(!(Boolean)af.invoke(null,ei),"Autofill rule: search box is not a form field");
    ei.hintText="Shipping notes";check(!(Boolean)af.invoke(null,ei),"Autofill rule: shipping does not count as PIN");
    ei.hintText="Username";check((Boolean)af.invoke(null,ei),"Autofill rule: Username box");
    ei.hintText="Enter PIN";check((Boolean)af.invoke(null,ei),"Autofill rule: PIN box");
    ei.hintText=null;ei.inputType=InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS;check((Boolean)af.invoke(null,ei),"Autofill rule: email box");
    ei.inputType=InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_VARIATION_PASSWORD;check((Boolean)af.invoke(null,ei),"Autofill rule: password box");
    ei.inputType=InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_VARIATION_PERSON_NAME;check((Boolean)af.invoke(null,ei),"Autofill rule: name box");
    ei.inputType=InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_VARIATION_POSTAL_ADDRESS;check((Boolean)af.invoke(null,ei),"Autofill rule: address box");
    ei.inputType=InputType.TYPE_CLASS_PHONE;check((Boolean)af.invoke(null,ei),"Autofill rule: phone box");
    Prefs ap=new Prefs(context);check(ap.s("autofill").equals("forms"),"Autofill offers default to Form fields only");
    // Fresh test page with its box focused, whatever page earlier checks left open.
    activity=startActivitySync(new Intent(context,SettingsActivity.class).putExtra("page","test").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_CLEAR_TASK));main(()->{editor=findEditor(activity.getWindow().getDecorView());editor.requestFocus();((InputMethodManager)context.getSystemService(Context.INPUT_METHOD_SERVICE)).showSoftInput(editor,InputMethodManager.SHOW_FORCED);});
    waitFor(()->KeeBoardService.currentInstance()!=null&&KeeBoardService.currentInstance().getCurrentInputConnection()!=null&&KeeBoardService.currentInstance().isInputViewShown(),60000);service=KeeBoardService.currentInstance();SystemClock.sleep(1000);
    // Strip off: chips take the toolbar row, same height, with a cross.
    restartAs(InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS,"Email");ap.put("suggestions",false);privateCall("buildKeyboard");SystemClock.sleep(1000);
    final int toolbarHeight=((View)field("toolbar")).getHeight();fakeChip("Test chip");privateCall("refreshSuggestions");SystemClock.sleep(1000);
    check(field("suggestions")==null,"Strip off: no suggestion bar");
    check((Boolean)field("toolbarChips")&&hasText((View)field("toolbar"),"Test chip"),"Strip off: autofill chip shown in the toolbar row");
    final int chipHeight=((View)field("toolbar")).getHeight();check(toolbarHeight>0&&chipHeight==toolbarHeight,"Strip off: toolbar row keeps its height with chips ("+toolbarHeight+" px)");screenshot("autofill-toolbar");
    final View close=findText((View)field("toolbar"),"✕");check(close!=null,"Strip off: cross to hide offers");main(close::performClick);
    check(!(Boolean)field("toolbarChips")&&!hasText((View)field("toolbar"),"Test chip")&&((ViewGroup)field("toolbar")).getChildCount()>=5,"Cross hides offers and brings the tools back");
    fakeChip("Test chip");ap.put("autofill","off");privateCall("refreshSuggestions");check(!(Boolean)field("toolbarChips")&&!hasText((View)field("toolbar"),"Test chip"),"Off: offers never shown");
    // Strip on: chips in the suggestion bar.
    ap.put("autofill","forms");ap.p.edit().remove("suggestions").apply();privateCall("buildKeyboard");fakeChip("Test chip");privateCall("refreshSuggestions");
    check(field("suggestions")!=null&&hasText((View)field("suggestions"),"Test chip")&&!(Boolean)field("toolbarChips"),"Strip on: chip shown in the suggestion bar in an email box");screenshot("autofill-bar");
    // Form fields only: nothing in a message box; Everywhere: shown.
    restartAs(InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_FLAG_MULTI_LINE|InputType.TYPE_TEXT_FLAG_CAP_SENTENCES,"Message");fakeChip("Test chip");privateCall("refreshSuggestions");
    check(!hasText((View)field("suggestions"),"Test chip"),"Form fields only: no offers in a message box");
    ap.put("autofill","everywhere");privateCall("refreshSuggestions");check(hasText((View)field("suggestions"),"Test chip"),"Everywhere: offers shown in a message box");
    ap.p.edit().remove("autofill").apply();((java.util.List<?>)field("inlineViews")).clear();restartAs(InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_FLAG_MULTI_LINE|InputType.TYPE_TEXT_FLAG_CAP_SENTENCES,"");}
   report.append("TOTAL PASSED: ").append(count).append('\n');result.putString("stream",report.toString());finish(Activity.RESULT_OK,result);
  }catch(Throwable e){report.append("ERROR ").append(android.util.Log.getStackTraceString(e));result.putString("stream",report.toString());finish(Activity.RESULT_CANCELED,result);}
  finally{try{File d=new File(context.getExternalFilesDir(null),"validation");d.mkdirs();try(FileOutputStream out=new FileOutputStream(new File(d,"runtime-report.txt"))){out.write(report.toString().getBytes(java.nio.charset.StandardCharsets.UTF_8));}}catch(Exception ignored){}}
 }
}
