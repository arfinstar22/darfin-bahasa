package id.darfin.lingo.studio;
import android.content.Context;
import android.util.AtomicFile;
import org.json.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.regex.Pattern;
/** App-private local workspaces, isolated by verified Supabase user UUID. */
final class LocalStore {
 static final Pattern UUID=Pattern.compile("^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}$");
 static final Pattern AUDIO=Pattern.compile("^[0-9a-f-]{36}/[0-9a-f-]{36}/[0-9a-f-]{36}\\.wav$");
 final File dir;
 LocalStore(Context ctx,String user){if(!UUID.matcher(user).matches())throw new IllegalArgumentException("Akun tidak valid.");dir=new File(ctx.getFilesDir(),"workspace/"+user);if(!dir.isDirectory()&&!dir.mkdirs())throw new IllegalStateException("Penyimpanan lokal tidak tersedia.");}
 static String uid(){return java.util.UUID.randomUUID().toString();}
 static byte[] read(InputStream in,int limit)throws IOException{try(InputStream source=in;ByteArrayOutputStream out=new ByteArrayOutputStream()){byte[] b=new byte[16384];int n,total=0;while((n=source.read(b))!=-1){if((total+=n)>limit)throw new IOException("Berkas terlalu besar.");out.write(b,0,n);}return out.toByteArray();}}
 static void write(File path,byte[] content)throws IOException{File parent=path.getParentFile();if(!parent.isDirectory()&&!parent.mkdirs())throw new IOException("Folder tidak dapat dibuat.");AtomicFile file=new AtomicFile(path);FileOutputStream out=file.startWrite();try{out.write(content);file.finishWrite(out);}catch(IOException e){file.failWrite(out);throw e;}}
 File draftFile(String id){if(!UUID.matcher(id).matches())throw new IllegalArgumentException("ID draf tidak valid.");return new File(dir,"drafts/"+id+".json");}
 void save(JSONObject d)throws Exception{write(draftFile(d.getString("id")),d.toString().getBytes(StandardCharsets.UTF_8));}
 ArrayList<JSONObject> list()throws Exception{ArrayList<JSONObject> out=new ArrayList<>();File[] files=new File(dir,"drafts").listFiles();if(files!=null)for(File f:files){if(!f.getName().endsWith(".json"))continue;out.add(new JSONObject(new String(read(new AtomicFile(f).openRead(),4*1024*1024),StandardCharsets.UTF_8)));}out.sort((a,b)->Long.compare(b.optLong("local_at"),a.optLong("local_at")));return out;}
 void delete(String id)throws IOException{new AtomicFile(draftFile(id)).delete();if(draftFile(id).exists())throw new IOException("Draf tidak terhapus.");}
 File audio(String path){if(!AUDIO.matcher(path).matches())throw new IllegalArgumentException("Path audio tidak valid.");for(String s:path.substring(0,path.length()-4).split("/"))if(!UUID.matcher(s).matches())throw new IllegalArgumentException("Path audio tidak valid.");return new File(dir,"audio/"+path);}
 void clip(String path,byte[] bytes)throws IOException{if(bytes.length>524288)throw new IOException("Rekaman terlalu besar.");write(audio(path),bytes);}
}
