package id.darfin.lingo.studio;
import org.json.*;
import java.util.*;
final class StudioModel {
 static JSONObject document(JSONObject wrapper){return wrapper.optJSONObject("document");}
 static JSONArray entries(JSONObject wrapper){return document(wrapper).optJSONArray("entries");}
 static boolean builtin(JSONObject wrapper){return document(wrapper).has("builtin_id");}
 static JSONObject find(JSONArray arr,String id){if(arr!=null)for(int i=0;i<arr.length();i++){JSONObject e=arr.optJSONObject(i);if(e!=null&&id.equals(e.optString("id")))return e;}return null;}
 static JSONObject newEntry(String category,String meaning)throws JSONException{return Cloud.obj("id",LocalStore.uid(),"category",category,"meaning",meaning,"term","","roman","","audio_path","");}
 static JSONArray restore(JSONArray entries,JSONObject template,String only)throws JSONException{
  JSONArray result=new JSONArray(entries.toString());Iterator<String> keys=template.keys();
  while(keys.hasNext()){String category=keys.next();if(only!=null&&!only.equals(category))continue;Set<String> existing=new HashSet<>();for(int i=0;i<result.length();i++){JSONObject e=result.getJSONObject(i);if(category.equals(e.optString("category")))existing.add(e.optString("meaning"));}
   for(String term:template.getString(category).split("\\|"))if(existing.add(term))result.put(newEntry(category,term));
  }
  if(result.length()>400)throw new IllegalArgumentException("Maksimal 400 kosakata.");return result;
 }
 static JSONObject create(JSONObject template)throws JSONException{
  return Cloud.obj("id",LocalStore.uid(),"document",Cloud.obj("name","","native","","region","","variety","","speaker","","entries",restore(new JSONArray(),template,"Anggota tubuh")),"cloud_at","","public_at","","local_at",System.currentTimeMillis(),"dirty",true);
 }
 static JSONObject builtinDraft(JSONObject course)throws JSONException{
  return Cloud.obj("id",course.getString("rowId"),"document",Cloud.obj("builtin_id",course.getString("id"),"speaker","","entries",new JSONArray()),"cloud_at","","public_at","","local_at",System.currentTimeMillis(),"dirty",false);
 }
 static JSONObject imported(JSONObject draft,JSONObject pub)throws JSONException{
  JSONObject source=draft!=null?draft:pub;
  JSONObject d=new JSONObject(source.getJSONObject("document").toString());
  if(!d.has("speaker")){JSONArray e=d.optJSONArray("entries");if(e!=null)for(int i=0;i<e.length();i++){String speaker=e.getJSONObject(i).optString("speaker");if(!speaker.isEmpty()){d.put("speaker",speaker);break;}}}
  if(!d.has("builtin_id")){JSONArray imported=d.optJSONArray("entries");if(imported!=null)for(int i=0;i<imported.length();i++){JSONObject e=imported.getJSONObject(i);if(!e.optString("audio_path").isEmpty()&&!e.has("spoken_term"))e.put("spoken_term",e.optString("term").trim());}}
  return Cloud.obj("id",source.getString("id"),"document",d,"cloud_at",draft==null?"":draft.optString("updated_at"),"public_at",pub==null?"":pub.optString("updated_at"),"local_at",System.currentTimeMillis(),"dirty",false);
 }
 static JSONObject effective(JSONObject base,JSONObject patch)throws JSONException{
  JSONObject result=new JSONObject(base.toString());if(patch!=null){for(String key:new String[]{"term","meaning"})if(!patch.optString(key).isEmpty())result.put(key,patch.getString(key));result.put("audio_path",patch.optString("audio_path"));}
  return result;
 }
 static JSONObject payload(JSONObject wrapper)throws JSONException{
  JSONObject d=new JSONObject(document(wrapper).toString());JSONArray e=d.getJSONArray("entries"),out=new JSONArray();boolean builtin=builtin(wrapper);
  for(int i=0;i<e.length();i++){
   JSONObject item=e.getJSONObject(i);String path=item.optString("audio_path");
   if(builtin){if(item.optString("term").isEmpty()&&item.optString("meaning").isEmpty()&&path.isEmpty())continue;item.put("speaker",path.isEmpty()?"":d.optString("speaker"));}
   out.put(item);
  }d.put("entries",out);return d;
 }
 static String validate(JSONObject w,JSONObject base)throws JSONException{
  JSONObject d=document(w);JSONArray entries=d.getJSONArray("entries");boolean builtin=builtin(w);
  if(!builtin&&(d.optString("name").trim().length()<2||d.optString("region").trim().length()<2))return "Isi nama bahasa dan wilayah.";
  if(!builtin&&(entries.length()<8||entries.length()>400))return "Isi 8–400 kosakata.";
  if(builtin&&entries.length()>2000)return "Maksimal 2.000 perubahan.";
  Set<String> terms=new HashSet<>(),meanings=new HashSet<>();int count=0;
  for(int i=0;i<entries.length();i++){
   JSONObject e=entries.getJSONObject(i);String term=e.optString("term").trim(),meaning=e.optString("meaning").trim(),path=e.optString("audio_path");
   JSONObject b=builtin?find(base.optJSONArray("items"),e.optString("id")):null;
   if(builtin&&b==null)return "ID materi tidak valid.";
   if(builtin&&term.isEmpty()&&meaning.isEmpty()&&path.isEmpty())continue;
   count++;if(!builtin&&(term.isEmpty()||meaning.isEmpty()||e.optString("category").trim().isEmpty()))return "Lengkapi semua padanan bahasa.";
   if(!path.isEmpty()&&d.optString("speaker").trim().isEmpty())return "Isi nama penutur.";
   if(builtin&&!term.isEmpty()&&path.isEmpty())return "Rekam ulang ejaan yang diubah: "+term;
   String spoken=!builtin||!term.isEmpty()?term:b.optString("term").trim();
   if(!path.isEmpty()&&e.has("spoken_term")&&!spoken.equals(e.optString("spoken_term").trim()))return "Rekam ulang kata: "+spoken;
   if(!path.isEmpty()&&builtin&&!term.isEmpty()&&!spoken.equals(e.optString("spoken_term").trim()))return "Rekam ulang kata: "+spoken;
   terms.add(term.toLowerCase(Locale.ROOT));meanings.add(meaning.toLowerCase(Locale.ROOT));
  }
  if(builtin&&count==0)return "Belum ada perubahan untuk diterbitkan.";
  if(!builtin&&(terms.size()<8||meanings.size()<8))return "Minimal 8 kata dan arti berbeda.";
  return "";
 }
}
