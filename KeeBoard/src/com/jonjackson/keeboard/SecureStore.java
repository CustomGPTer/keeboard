// SPDX-License-Identifier: GPL-3.0-only
// KeeBoard – Copyright (C) 2026 Jonathan Jackson – torusapps.com
// Forks must keep the torusapps.com credit. See NOTICE.
package com.jonjackson.keeboard;
import android.content.*;
import android.security.keystore.*;
import org.json.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.security.*;
import java.util.*;
import javax.crypto.*;
import javax.crypto.spec.GCMParameterSpec;

/** KeeBoard private encrypted data. Android backup is excluded by the manifest. */
public final class SecureStore {
    private static SecureStore singleton;
    private final Context context;
    private JSONObject data;
    private String error="";
    /** The saved file is there but could not be opened. */
    private boolean locked;
    private static final String NOT_SAVED="Private data could not be saved. Please check free storage.";
    /** Larger than anything the keyboard writes: a file it has saved must always open again. */
    private static final int MAX_FILE=64*1024*1024;
    public static synchronized SecureStore get(Context c){if(singleton==null)singleton=new SecureStore(c.getApplicationContext());return singleton;}
    private SecureStore(Context c){context=c;load();}
    private SecretKey key()throws Exception{
        KeyStore ks=KeyStore.getInstance("AndroidKeyStore");ks.load(null);String alias="keeboard.local.v1";
        if(!ks.containsAlias(alias)){KeyGenerator kg=KeyGenerator.getInstance("AES","AndroidKeyStore");kg.init(new KeyGenParameterSpec.Builder(alias,KeyProperties.PURPOSE_ENCRYPT|KeyProperties.PURPOSE_DECRYPT).setBlockModes(KeyProperties.BLOCK_MODE_GCM).setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE).build());kg.generateKey();}
        return ((KeyStore.SecretKeyEntry)ks.getEntry(alias,null)).getSecretKey();
    }
    private File file(String name){return new File(context.getFilesDir(),name);}
    private void load(){data=new JSONObject();File f=file("private.bin");if(!f.exists())return;
        try{byte[] bytes=read(f,MAX_FILE);Cipher c=Cipher.getInstance("AES/GCM/NoPadding");c.init(Cipher.DECRYPT_MODE,key(),new GCMParameterSpec(128,Arrays.copyOf(bytes,12)));data=new JSONObject(new String(c.doFinal(bytes,12,bytes.length-12),StandardCharsets.UTF_8));}
        catch(Exception e){locked=true;error="Private data could not be unlocked. Restore an encrypted backup, or reset private data in Privacy.";}
    }
    /** Everything, encrypted: 12-byte IV, then the data. */
    private byte[] sealed()throws Exception{Cipher c=Cipher.getInstance("AES/GCM/NoPadding");c.init(Cipher.ENCRYPT_MODE,key());byte[] encrypted=c.doFinal(data.toString().getBytes(StandardCharsets.UTF_8));ByteArrayOutputStream o=new ByteArrayOutputStream(encrypted.length+12);o.write(c.getIV());o.write(encrypted);return o.toByteArray();}
    /** A failed save is reported but tried again next time. Data that could not be opened is never overwritten here. */
    private synchronized boolean save(){
        if(locked)return false;File tmp=file("private.tmp");try{byte[] b=sealed();try(FileOutputStream out=new FileOutputStream(tmp)){out.write(b);out.getFD().sync();}if(!tmp.renameTo(file("private.bin")))throw new IOException("Atomic save failed");error="";return true;}catch(Exception e){tmp.delete();error=NOT_SAVED;return false;}
    }
    /** No room for a second copy (storage full): writes over the old file where it is, so what was removed can't come back. */
    private boolean overwrite(){if(!file("private.bin").isFile())return false;try(RandomAccessFile r=new RandomAccessFile(file("private.bin"),"rws")){byte[] b=sealed();if(b.length>r.length())return false;r.write(b);r.setLength(b.length);error="";return true;}catch(Exception e){return false;}}
    /** Saves a list that has had something taken out of it. */
    public synchronized void putRemoving(String k,Object v){if(locked)return;try{data.put(k,v);}catch(JSONException ignored){}if(!save())overwrite();}
    /** Puts a restored backup in place, starting afresh if the saved data could not be opened. Returns false if it could not be saved. */
    public synchronized boolean restore(JSONArray words,JSONArray shortcuts){if(locked)reset();try{data.put("words",words);data.put("shortcuts",shortcuts);}catch(JSONException e){return false;}return save();}
    /** True when the saved data exists but could not be opened. */
    public synchronized boolean locked(){return locked;}
    public synchronized String error(){return error;}
    public synchronized List<String> words(){List<String> list=new ArrayList<>();JSONArray a=data.optJSONArray("words");if(a!=null)for(int i=0;i<a.length();i++)list.add(a.optString(i));return list;}
    /** Returns false when the word was not added: not letters and apostrophes, too long, dictionary full, or not saved. */
    public synchronized boolean addWord(String s){s=s.trim();if(!s.matches("[\\p{L}]+(?:['’][\\p{L}]+)?")||s.length()>40)return false;List<String>w=words();if(w.contains(s))return true;if(w.size()>=10000)return false;w.add(s);put("words",new JSONArray(w));return error.isEmpty();}
    public synchronized void removeWord(String s){List<String>w=words();w.remove(s);put("words",new JSONArray(w));}
    public synchronized JSONArray array(String k){try{return new JSONArray(data.optJSONArray(k)==null?"[]":data.optJSONArray(k).toString());}catch(JSONException e){return new JSONArray();}}
    public synchronized JSONObject object(String k){try{return new JSONObject(data.optJSONObject(k)==null?"{}":data.optJSONObject(k).toString());}catch(JSONException e){return new JSONObject();}}
    public synchronized void put(String k,Object v){try{data.put(k,v);save();}catch(JSONException ignored){}}
    public synchronized void clear(String k){data.remove(k);if(!locked&&!save())overwrite();}
    public synchronized void reset(){locked=false;error="";data=new JSONObject();if(!save()&&!overwrite())file("private.bin").delete();}
    public synchronized void remember(String key,String value,int limit){JSONArray a=array(key),out=new JSONArray();out.put(value);for(int i=0;i<a.length()&&out.length()<limit;i++)if(!value.equals(a.optString(i)))out.put(a.optString(i));put(key,out);}
    public synchronized void toggleFavourite(String value){JSONArray a=array("emoji_favourites"),out=new JSONArray();boolean found=false;for(int i=0;i<a.length();i++){String s=a.optString(i);if(s.equals(value))found=true;else out.put(s);}if(!found)out.put(value);put("emoji_favourites",out);}
    public static byte[] read(File f,int max)throws IOException{try(InputStream in=new FileInputStream(f)){return read(in,max);}}
    public static byte[] read(InputStream in,int max)throws IOException{ByteArrayOutputStream o=new ByteArrayOutputStream();byte[] b=new byte[8192];int n;while((n=in.read(b))!=-1){if(o.size()+n>max)throw new IOException("File exceeds the supported size");o.write(b,0,n);}return o.toByteArray();}
}
