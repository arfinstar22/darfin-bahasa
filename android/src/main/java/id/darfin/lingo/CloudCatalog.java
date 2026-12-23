package id.darfin.lingo;

import android.content.Context;
import org.json.*;
import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.regex.Pattern;

/** Public, read-only catalog. No admin key or user account travels with the APK. */
final class CloudCatalog {
    static final String BASE="https://gpsomkaytcbqzaffprka.supabase.co";
    static final String KEY="sb_publishable_c_VEL9zim5sNED8cnOxFfw_nOQsUhZ-";
    static final String AUDIO=BASE+"/storage/v1/object/public/dl-audio/";
    static final Pattern UUID=Pattern.compile("^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}$");
    static final String FILE="studio-public-catalog-v1.json";
    static final int MAX_BYTES=8*1024*1024;
    private static String read(InputStream in) throws IOException {
        try(ByteArrayOutputStream out=new ByteArrayOutputStream()){byte[] buf=new byte[16384];int n,total=0;while((n=in.read(buf))!=-1){if((total+=n)>MAX_BYTES)throw new IOException("Catalog too large");out.write(buf,0,n);}return new String(out.toByteArray(),StandardCharsets.UTF_8);}
    }
    static JSONArray cached(Context ctx){try(InputStream in=ctx.openFileInput(FILE)){return new JSONArray(read(in));}catch(Exception e){return new JSONArray();}}
    static JSONArray fetch(Context ctx) throws IOException,JSONException {
        JSONArray rows=new JSONArray();
        for(int offset=0;offset<200;offset+=20){
            URL url=new URL(BASE+"/rest/v1/dl_published?select=id,document,updated_at&order=id.asc&limit=20&offset="+offset);
            HttpURLConnection c=(HttpURLConnection)url.openConnection();
            c.setConnectTimeout(7000);c.setReadTimeout(9000);c.setInstanceFollowRedirects(false);c.setRequestProperty("apikey",KEY);c.setRequestProperty("Accept","application/json");c.setUseCaches(false);
            try{if(c.getResponseCode()!=200)throw new IOException("Catalog HTTP "+c.getResponseCode());JSONArray part;try(InputStream in=c.getInputStream()){part=new JSONArray(read(in));}for(int i=0;i<part.length()&&rows.length()<200;i++)rows.put(part.get(i));if(part.length()<20)break;}
            finally{c.disconnect();}
            if(rows.toString().length()>MAX_BYTES)throw new IOException("Catalog too large");
        }
        // A successful response replaces cache atomically; a connection failure
        // leaves the previous catalog and bundled languages untouched.
        byte[] bytes=rows.toString().getBytes(StandardCharsets.UTF_8);
        if(bytes.length<=MAX_BYTES){File tmp=new File(ctx.getFilesDir(),FILE+".tmp");try(FileOutputStream out=new FileOutputStream(tmp)){out.write(bytes);}if(!tmp.renameTo(new File(ctx.getFilesDir(),FILE)))tmp.delete();}
        return rows;
    }
    static String text(JSONObject x,String key,int max){String s=x.optString(key,"").trim();return s.length()>max?s.substring(0,max):s;}
    static String norm(String s){return java.text.Normalizer.normalize(s,java.text.Normalizer.Form.NFKC).trim().toLowerCase(Locale.ROOT);}
    static boolean uuid(String s){return UUID.matcher(s).matches();}
    static boolean safeAudio(String url){if(!url.startsWith(AUDIO))return false;String[] p=url.substring(AUDIO.length()).split("/");return p.length==3&&uuid(p[0])&&uuid(p[1])&&p[2].endsWith(".wav")&&uuid(p[2].substring(0,p[2].length()-4));}
    static JSONObject applyBuiltin(JSONObject language,JSONObject row){
        if(row==null)return language;
        try{
            JSONObject d=row.getJSONObject("document");JSONArray raw=d.getJSONArray("entries"),original=language.getJSONArray("items");
            Map<String,JSONObject> byId=new HashMap<>();for(int i=0;i<raw.length();i++){JSONObject p=raw.optJSONObject(i);if(p!=null)byId.put(p.optString("id"),p);}
            ArrayList<JSONObject> items=new ArrayList<>();boolean textChanged=false;
            for(int i=0;i<original.length();i++){
                JSONObject base=original.getJSONObject(i),p=byId.get(base.optString("id")),c=new JSONObject(base.toString());
                if(p!=null){
                    String term=text(p,"term",1000),meaning=text(p,"meaning",1000),path=text(p,"audio_path",200),url=AUDIO+path;
                    boolean audio=path.startsWith(row.optString("id")+"/")&&safeAudio(url)&&(term.isEmpty()||term.equals(text(p,"spoken_term",1000)));
                    if(!term.isEmpty()&&audio){c.put("term",term);textChanged=true;}
                    if(!meaning.isEmpty()){c.put("meaning",meaning);c.put("typedEligible",!c.optString("source").equals("asjp")&&meaning.length()<=30&&meaning.split("\\s+").length<=4&&!meaning.matches(".*[;|/()\\[\\]].*"));textChanged=true;}
                    if(audio){String speaker=text(d,"speaker",80),accent=text(p,"accent",80);if(speaker.isEmpty())speaker=text(p,"speaker",80);c.put("audio",new JSONObject().put("kind","recorded").put("studio",true).put("url",url).put("speaker",speaker.isEmpty()?"Penutur":speaker).put("accent",accent.isEmpty()?language.optString("name"):accent).put("license","Izin publikasi penutur"));}
                }
                items.add(c);
            }
            // Recompute distractors only when the edited text could invalidate bundled options.
            if(textChanged)for(JSONObject c:items){
                String term=norm(c.optString("term"));Set<String> correct=new HashSet<>(),chosen=new HashSet<>(),chosenTerms=new HashSet<>();
                for(JSONObject x:items)if(norm(x.optString("term")).equals(term))correct.add(norm(x.optString("meaning")));
                JSONArray picks=new JSONArray();for(int pass=0;pass<2&&picks.length()<5;pass++)for(JSONObject other:items){if(picks.length()>=5)break;boolean same=c.optString("category").equals(other.optString("category"));if((pass==0)!=same)continue;String m=norm(other.optString("meaning")),t=norm(other.optString("term"));if(t.equals(term)||correct.contains(m)||chosen.contains(m)||chosenTerms.contains(t))continue;chosen.add(m);chosenTerms.add(t);picks.put(other.optString("meaning"));}
                c.put("picks",picks);
            }
            JSONObject result=new JSONObject(language.toString());result.put("items",new JSONArray(items));return result;
        }catch(Exception invalid){return language;}
    }
    static JSONArray merge(JSONArray bundled,JSONArray rows){
        JSONArray out=new JSONArray();Set<String> languageIds=new HashSet<>();
        Map<String,JSONObject> patches=new HashMap<>();
        for(int i=0;i<Math.min(rows.length(),200);i++){
            JSONObject row=rows.optJSONObject(i),d=row==null?null:row.optJSONObject("document");if(d==null)continue;
            String lang=d.optString("builtin_id");JSONArray entries=d.optJSONArray("entries");
            if(!lang.isEmpty()&&uuid(row.optString("id"))&&entries!=null&&entries.length()<=2000)patches.put(lang,row);
        }
        for(int i=0;i<bundled.length();i++){JSONObject l=bundled.optJSONObject(i);if(l!=null){out.put(applyBuiltin(l,patches.get(l.optString("id"))));languageIds.add(l.optString("id"));}}
        for(int i=0;i<Math.min(rows.length(),200);i++){
            try{JSONObject row=rows.optJSONObject(i);if(row==null)continue;String rid=row.optString("id");if(!uuid(rid))continue;String lid="studio-"+rid;if(languageIds.contains(lid))continue;
                JSONObject d=row.optJSONObject("document");if(d==null||d.has("builtin_id"))continue;String name=text(d,"name",80),region=text(d,"region",120);if(name.isEmpty()||region.isEmpty())continue;
                JSONArray raw=d.optJSONArray("entries");if(raw==null||raw.length()<8||raw.length()>400)continue;
                ArrayList<JSONObject> entries=new ArrayList<>();Set<String> ids=new HashSet<>(),terms=new HashSet<>(),meanings=new HashSet<>();
                String variety=text(d,"variety",80);if(variety.isEmpty())variety=region;
                for(int j=0;j<raw.length();j++){
                    JSONObject e=raw.optJSONObject(j);if(e==null)continue;String eid=e.optString("id");if(!uuid(eid)||!ids.add(eid))continue;
                    String term=text(e,"term",160),meaning=text(e,"meaning",160),category=text(e,"category",80);if(term.isEmpty()||meaning.isEmpty()||category.isEmpty())continue;
                    JSONObject card=new JSONObject().put("id",lid+"-"+eid).put("term",term).put("meaning",meaning).put("category",category).put("roman",text(e,"roman",160)).put("variety",variety).put("source","studio").put("typedEligible",meaning.length()<=30&&meaning.split("\\s+").length<=4&&!meaning.matches(".*[;|/()\\[\\]].*"));
                    String path=text(e,"audio_path",200),url=AUDIO+path;
                    if(path.startsWith(rid+"/"+eid+"/")&&safeAudio(url)){String speaker=text(d,"speaker",80);card.put("audio",new JSONObject().put("kind","recorded").put("studio",true).put("url",url).put("speaker",speaker.isEmpty()?"Penutur":speaker).put("accent",variety).put("license","Izin publikasi penutur"));}
                    entries.add(card);terms.add(norm(term));meanings.add(norm(meaning));
                }
                if(entries.size()<8||terms.size()<8||meanings.size()<8)continue;
                JSONArray items=new JSONArray();
                for(JSONObject card:entries){
                    Set<String> correct=new HashSet<>();String term=norm(card.optString("term"));
                    for(JSONObject x:entries)if(norm(x.optString("term")).equals(term))correct.add(norm(x.optString("meaning")));
                    JSONArray picks=new JSONArray();Set<String> chosen=new HashSet<>(),chosenTerms=new HashSet<>();
                    for(int pass=0;pass<2&&picks.length()<5;pass++)for(JSONObject other:entries){if(picks.length()>=5)break;boolean same=card.optString("category").equals(other.optString("category"));if((pass==0)!=same)continue;String m=norm(other.optString("meaning")),t=norm(other.optString("term"));if(t.equals(term)||correct.contains(m)||chosen.contains(m)||chosenTerms.contains(t))continue;chosen.add(m);chosenTerms.add(t);picks.put(other.optString("meaning"));}
                    card.put("picks",picks);items.put(card);
                }
                String nativeName=text(d,"native",80);JSONObject l=new JSONObject().put("id",lid).put("name",name).put("native",nativeName.isEmpty()?name:nativeName).put("group","Nusantara").put("description",region+" · Materi komunitas").put("glyph",name.substring(0,Math.min(2,name.length())).toUpperCase(Locale.ROOT)).put("locale","").put("items",items);
                out.put(l);languageIds.add(lid);
            }catch(Exception malformed){/* Ignore invalid cloud rows, not bundled courses. */}
        }
        return out;
    }
}
