package id.darfin.lingo.studio;
import android.content.*;
import android.security.keystore.*;
import android.util.Base64;
import org.json.*;
import javax.crypto.*;
import javax.crypto.spec.GCMParameterSpec;
import java.security.KeyStore;
import java.net.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

/** Only the publishable key is bundled; all writes use the authenticated admin JWT. */
final class Cloud {
 static final String BASE="https://gpsomkaytcbqzaffprka.supabase.co",KEY="sb_publishable_c_VEL9zim5sNED8cnOxFfw_nOQsUhZ-";
 final SharedPreferences prefs; JSONObject session;
 Cloud(Context ctx){prefs=ctx.getSharedPreferences("studio_session",Context.MODE_PRIVATE);try{String s=prefs.getString("cipher",null);if(s!=null){byte[] all=Base64.decode(s,Base64.NO_WRAP);Cipher c=Cipher.getInstance("AES/GCM/NoPadding");c.init(Cipher.DECRYPT_MODE,key(),new GCMParameterSpec(128,Arrays.copyOfRange(all,0,12)));session=new JSONObject(new String(c.doFinal(Arrays.copyOfRange(all,12,all.length)),StandardCharsets.UTF_8));}}catch(Exception e){session=null;}}
 private javax.crypto.SecretKey key()throws Exception{
  KeyStore ks=KeyStore.getInstance("AndroidKeyStore");ks.load(null);String alias="darfin-studio-auth-v1";
  if(!ks.containsAlias(alias)){KeyGenerator g=KeyGenerator.getInstance("AES","AndroidKeyStore");g.init(new KeyGenParameterSpec.Builder(alias,KeyProperties.PURPOSE_ENCRYPT|KeyProperties.PURPOSE_DECRYPT).setBlockModes(KeyProperties.BLOCK_MODE_GCM).setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE).build());g.generateKey();}
  return (javax.crypto.SecretKey)ks.getKey(alias,null);
 }
 private void remember(JSONObject next)throws Exception{
  Cipher c=Cipher.getInstance("AES/GCM/NoPadding");c.init(Cipher.ENCRYPT_MODE,key());byte[] iv=c.getIV(),encrypted=c.doFinal(next.toString().getBytes(StandardCharsets.UTF_8));ByteArrayOutputStream out=new ByteArrayOutputStream();out.write(iv);out.write(encrypted);
  if(!prefs.edit().putString("cipher",Base64.encodeToString(out.toByteArray(),Base64.NO_WRAP)).commit())throw new IOException("Sesi tidak dapat disimpan.");session=next;
 }
 static JSONObject obj(Object... entries)throws JSONException{JSONObject j=new JSONObject();for(int i=0;i<entries.length;i+=2)j.put((String)entries[i],entries[i+1]);return j;}
 static String enc(String s)throws Exception{return URLEncoder.encode(s,"UTF-8");}
 static final class HttpError extends IOException{final int status;HttpError(int code){super("Server menolak permintaan (HTTP "+code+").");status=code;}}
 byte[] request(String method,String path,String auth,byte[] body,String mime,String prefer,int max)throws Exception{
  if(!path.startsWith("/")||path.startsWith("//"))throw new IOException("Path tidak valid.");
  HttpURLConnection h=(HttpURLConnection)new URL(BASE+path).openConnection();
  try{h.setRequestMethod(method);h.setConnectTimeout(12000);h.setReadTimeout(20000);h.setInstanceFollowRedirects(false);h.setRequestProperty("apikey",KEY);h.setRequestProperty("Accept","application/json");if(auth!=null)h.setRequestProperty("Authorization","Bearer "+auth);if(prefer!=null)h.setRequestProperty("Prefer",prefer);
   if(body!=null){h.setDoOutput(true);h.setRequestProperty("Content-Type",mime);if("audio/wav".equals(mime))h.setRequestProperty("x-upsert","false");h.setFixedLengthStreamingMode(body.length);try(OutputStream o=h.getOutputStream()){o.write(body);}}
   int code=h.getResponseCode();if(code<200||code>=300)throw new HttpError(code);return "HEAD".equals(method)?new byte[0]:LocalStore.read(h.getInputStream(),max);
  }finally{h.disconnect();}
 }
 String json(String method,String path,String token,JSONObject body,String prefer)throws Exception{return new String(request(method,path,token,body==null?null:body.toString().getBytes(StandardCharsets.UTF_8),"application/json",prefer,8*1024*1024),StandardCharsets.UTF_8);}
 private JSONObject sessionFrom(JSONObject auth,String oldUser)throws Exception{
  String id=auth.optJSONObject("user")!=null?auth.getJSONObject("user").getString("id"):oldUser;
  if(id==null||!LocalStore.UUID.matcher(id).matches()||(oldUser!=null&&!oldUser.equals(id)))throw new IOException("Akun tidak cocok.");
  return obj("user",id,"access",auth.getString("access_token"),"refresh",auth.getString("refresh_token"),"expires",System.currentTimeMillis()/1000+auth.optLong("expires_in",3600));
 }
 String user(){return session==null?null:session.optString("user");}
 void login(String email,String password)throws Exception{
  JSONObject a=new JSONObject(json("POST","/auth/v1/token?grant_type=password",null,obj("email",email,"password",password),null));
  JSONObject next=sessionFrom(a,null);
  if(!"true".equals(json("POST","/rest/v1/rpc/dl_admin_status",next.getString("access"),obj(),null).trim()))throw new IOException("Akses khusus admin yang terverifikasi.");
  remember(next);
 }
 String token()throws Exception{
  if(session==null)throw new IOException("Masuk terlebih dahulu.");
  if(session.optLong("expires")>System.currentTimeMillis()/1000+90)return session.getString("access");
  JSONObject a=new JSONObject(json("POST","/auth/v1/token?grant_type=refresh_token",null,obj("refresh_token",session.getString("refresh")),null));remember(sessionFrom(a,user()));return session.getString("access");
 }
 String admin()throws Exception{String t=token();if(!"true".equals(json("POST","/rest/v1/rpc/dl_admin_status",t,obj(),null).trim()))throw new IOException("Akses admin sudah tidak diizinkan.");return t;}
 void logout(){try{if(session!=null)json("POST","/auth/v1/logout",session.optString("access"),obj(),null);}catch(Exception ignored){}finally{session=null;prefs.edit().remove("cipher").commit();}}
 JSONArray rows(String table,String token)throws Exception{
  if(!table.equals("dl_studio_drafts")&&!table.equals("dl_published"))throw new IllegalArgumentException();
  JSONArray out=new JSONArray();for(int offset=0;offset<200;offset+=20){JSONArray page=new JSONArray(json("GET","/rest/v1/"+table+"?select=id,document,updated_at&order=id.asc&limit=20&offset="+offset,token,null,null));for(int i=0;i<page.length();i++)out.put(page.getJSONObject(i));if(page.length()<20)break;}return out;
 }
 JSONObject row(String table,String id,String token)throws Exception{
  JSONArray r=new JSONArray(json("GET","/rest/v1/"+table+"?id=eq."+id+"&select=id,document,updated_at",token,null,null));return r.length()==0?null:r.getJSONObject(0);
 }
 String saveForPublish(String id,JSONObject document,String expected,String token)throws Exception{
  // Never clobber a newer Studio web draft. POST is unique; PATCH is a compare-and-swap.
  JSONObject data=obj("id",id,"document",document,"updated_at",new java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'",Locale.US){{setTimeZone(TimeZone.getTimeZone("UTC"));}}.format(new Date()));
  String path="/rest/v1/dl_studio_drafts?select=id,updated_at";
  JSONArray result=new JSONArray(json(expected.isEmpty()?"POST":"PATCH",path+(expected.isEmpty()?"":"&id=eq."+id+"&updated_at=eq."+enc(expected)),token,data,"return=representation"));
  if(result.length()!=1||!id.equals(result.getJSONObject(0).getString("id")))throw new IOException("Draf cloud berubah. Impor ulang atau selesaikan konflik di Studio web.");
  return result.getJSONObject(0).getString("updated_at");
 }
 boolean exists(String bucket,String path,String token)throws Exception{
  try{request("dl-audio".equals(bucket)?"HEAD":"GET","/storage/v1/object/"+("dl-audio".equals(bucket)?"public/":"authenticated/")+bucket+"/"+path,token,null,null,null,524288);return true;}catch(HttpError e){if(e.status==404||e.status==400)return false;throw e;}
 }
 void ship(String path,File file,String token)throws Exception{
  if(exists("dl-audio",path,token))return;
  if(file.isFile()&&!exists("dl-drafts",path,token)){
   try{request("POST","/storage/v1/object/dl-drafts/"+path,token,LocalStore.read(new FileInputStream(file),524288),"audio/wav",null,65536);}catch(HttpError e){if(!exists("dl-drafts",path,token))throw e;}
  }
  try{json("POST","/storage/v1/object/copy",token,obj("bucketId","dl-drafts","sourceKey",path,"destinationBucket","dl-audio","destinationKey",path),null);}catch(HttpError e){if(!exists("dl-audio",path,token))throw e;}
 }
 byte[] audio(String path)throws Exception{try{return request("GET","/storage/v1/object/authenticated/dl-drafts/"+path,admin(),null,null,null,524288);}catch(HttpError e){if(e.status!=404&&e.status!=400)throw e;return request("GET","/storage/v1/object/public/dl-audio/"+path,null,null,null,null,524288);}}
 void publish(String id,boolean builtin,String token)throws Exception{
  JSONObject result=new JSONObject(json("POST","/rest/v1/rpc/"+(builtin?"dl_publish_builtin":"dl_publish"),token,obj("p_id",id,"p_consent",true),null));if(!id.equals(result.optString("id")))throw new IOException("Publikasi tidak dikonfirmasi server.");
 }
}
