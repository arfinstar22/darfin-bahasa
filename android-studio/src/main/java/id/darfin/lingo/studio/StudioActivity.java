package id.darfin.lingo.studio;

import android.Manifest;
import android.app.*;
import android.content.*;
import android.content.pm.PackageManager;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.media.*;
import android.os.*;
import android.text.*;
import android.view.*;
import android.view.inputmethod.InputMethodManager;
import android.widget.*;
import org.json.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;

public final class StudioActivity extends Activity {
 static final int BG=0xfff2f6f1, WHITE=0xffffffff, GREEN=0xff135a43, INK=0xff16392e, MUTE=0xff5e7469, MINT=0xffe2f1e6,LIME=0xffd9ef9d, RED=0xffb23b43, LINE=0xffd6e3d8;
 static final int REQ_MIC=21, PAGE=18;
 final Handler ui=new Handler(Looper.getMainLooper());
 final ExecutorService worker=Executors.newSingleThreadExecutor();
 Cloud cloud;LocalStore store;JSONArray catalog;JSONObject templates,active;
 String screen="home",category="",query="",entryId="";int page=0;
 boolean busy,foreground;LinearLayout root,content;TextView notice;MediaPlayer player;
 Dialog recordDialog;Wave wave;TextView recordTitle,recordTime;Button recordAction;int countdownGeneration;
 CaptureJob capture;String pendingMic;
 final class CaptureJob {final AtomicBoolean stop=new AtomicBoolean(),cancel=new AtomicBoolean();volatile float level;volatile long started;final String row;CaptureJob(String row){this.row=row;}}
 interface Work<T>{T run()throws Exception;}
 interface Done<T>{void run(T value)throws Exception;}
 interface TextChange{void change(String text)throws Exception;}
 int dp(float v){return Math.round(v*getResources().getDisplayMetrics().density);}
 GradientDrawable bg(int color,int radius){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(radius));return d;}
 LinearLayout vertical(){LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.VERTICAL);return l;}
 LinearLayout horizontal(){LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.HORIZONTAL);l.setGravity(Gravity.CENTER_VERTICAL);return l;}
 TextView label(String text,int size,int color,boolean bold){TextView t=new TextView(this);t.setText(text);t.setTextColor(color);t.setTextSize(size);t.setFontFeatureSettings("kern");if(bold)t.setTypeface(Typeface.create("sans-serif-medium",Typeface.NORMAL));return t;}
 void add(LinearLayout p,View v,int top){LinearLayout.LayoutParams l=new LinearLayout.LayoutParams(-1,-2);l.topMargin=dp(top);p.addView(v,l);}
 void pair(LinearLayout p,View a,View b){LinearLayout l=horizontal();LinearLayout.LayoutParams x=new LinearLayout.LayoutParams(0,-2,1);x.rightMargin=dp(6);l.addView(a,x);l.addView(b,new LinearLayout.LayoutParams(0,-2,1));add(p,l,9);}
 Button button(String title,int color,Runnable call){Button b=new Button(this);b.setAllCaps(false);b.setText(title);b.setTextSize(15);b.setTypeface(Typeface.create("sans-serif-medium",0));b.setTextColor(color==GREEN||color==RED?WHITE:INK);b.setBackground(bg(color,15));b.setMinHeight(dp(48));b.setPadding(dp(12),dp(9),dp(12),dp(9));b.setOnClickListener(v->{if(!busy)call.run();});return b;}
 LinearLayout panel(){LinearLayout p=vertical();p.setPadding(dp(17),dp(15),dp(17),dp(15));p.setBackground(bg(WHITE,20));return p;}
 void toast(String s){if(!isFinishing())Toast.makeText(this,s,Toast.LENGTH_LONG).show();}
 void hideKeyboard(){if(root!=null)((InputMethodManager)getSystemService(INPUT_METHOD_SERVICE)).hideSoftInputFromWindow(root.getWindowToken(),0);}
 void layout(String title,String caption,boolean back){
  root=vertical();root.setFitsSystemWindows(true);root.setBackgroundColor(BG);setContentView(root);
  LinearLayout header=horizontal();header.setPadding(dp(14),dp(10),dp(14),dp(10));
  if(back){Button b=button("‹",MINT,this::back);b.setTextSize(24);header.addView(b,new LinearLayout.LayoutParams(dp(48),dp(48)));}
  else{ImageView w=new ImageView(this);w.setImageResource(R.drawable.studio_launcher);header.addView(w,new LinearLayout.LayoutParams(dp(49),dp(49)));}
  LinearLayout heading=vertical();heading.setPadding(dp(11),0,0,0);heading.addView(label(title,21,INK,true));heading.addView(label(caption,11,MUTE,false));header.addView(heading,new LinearLayout.LayoutParams(0,-2,1));root.addView(header);
  ScrollView scroll=new ScrollView(this);scroll.setFillViewport(false);scroll.setClipToPadding(false);root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));content=vertical();content.setPadding(dp(16),dp(6),dp(16),dp(28));scroll.addView(content,new ScrollView.LayoutParams(-1,-2));
  notice=label("",13,MUTE,false);notice.setPadding(dp(16),dp(8),dp(16),dp(8));notice.setVisibility(View.GONE);root.addView(notice);
 }
 void status(String s){if(notice!=null){notice.setText(s);notice.setVisibility(s.isEmpty()?View.GONE:View.VISIBLE);}}
 void block(View v,boolean enable){if(v instanceof ViewGroup){ViewGroup g=(ViewGroup)v;for(int i=0;i<g.getChildCount();i++)block(g.getChildAt(i),enable);}if(v instanceof Button||v instanceof EditText)v.setEnabled(enable);}
 <T> void async(String message,Work<T> work,Done<T> done){
  if(busy)return;busy=true;hideKeyboard();block(root,false);status(message);
  worker.execute(()->{try{T value=work.run();ui.post(()->{if(isDestroyed())return;busy=false;block(root,true);status("");try{done.run(value);}catch(Exception e){toast(message(e));}});}catch(Exception e){ui.post(()->{if(isDestroyed())return;busy=false;block(root,true);status("Gagal · "+message(e));toast(message(e));});}});
 }
 String message(Exception e){return e.getMessage()==null?"Terjadi kesalahan.":e.getMessage();}
 JSONObject asset(String name)throws Exception{return new JSONObject(new String(LocalStore.read(getAssets().open(name),8*1024*1024),StandardCharsets.UTF_8));}
 @Override public void onCreate(Bundle state){
  super.onCreate(state);getWindow().setStatusBarColor(BG);getWindow().setNavigationBarColor(WHITE);
  cloud=new Cloud(this);try{templates=asset("template.json");catalog=new JSONArray(new String(LocalStore.read(getAssets().open("catalog.json"),8*1024*1024),StandardCharsets.UTF_8));if(cloud.user()!=null){store=new LocalStore(this,cloud.user());home();}else login();}catch(Exception e){layout("DarfinLingo Studio","Materi tidak dapat dibuka",false);add(content,label(message(e),16,RED,false),20);}
 }
 EditText field(LinearLayout p,String title,String value,int length,boolean password,TextChange change){
  add(p,label(title,13,MUTE,true),12);EditText input=new EditText(this);input.setTextSize(16);input.setTextColor(INK);input.setSingleLine(true);input.setPadding(dp(13),dp(10),dp(13),dp(10));input.setBackground(bg(BG,12));input.setMinHeight(dp(48));input.setFilters(new InputFilter[]{new InputFilter.LengthFilter(length)});input.setInputType(password?129:1);input.setText(value);add(p,input,5);
  if(change!=null)input.addTextChangedListener(new TextWatcher(){public void beforeTextChanged(CharSequence s,int a,int c,int f){}public void onTextChanged(CharSequence s,int a,int b,int c){if(busy)return;try{change.change(s.toString());}catch(Exception e){status("Belum tersimpan · "+message(e));}}public void afterTextChanged(Editable e){}});
  return input;
 }
 void login(){
  screen="login";layout("DarfinLingo Studio","Ruang kerja penutur",false);
  LinearLayout hero=panel();hero.setBackground(bg(GREEN,22));hero.setGravity(Gravity.CENTER_HORIZONTAL);ImageView icon=new ImageView(this);icon.setImageResource(R.drawable.studio_launcher);hero.addView(icon,new LinearLayout.LayoutParams(dp(94),dp(94)));add(hero,label("Rawat bahasa. Wariskan suara.",24,WHITE,true),12);add(hero,label("Draf dan rekaman tersimpan di perangkat sampai Publish.",14,LIME,false),8);add(content,hero,4);
  LinearLayout card=panel();add(card,label("Masuk admin",22,INK,true),0);EditText email=field(card,"Email","",254,false,null);
  email.setInputType(33);EditText pass=field(card,"Kata sandi","",128,true,null);
  add(card,button("Masuk",GREEN,()->{String e=email.getText().toString().trim(),p=pass.getText().toString();if(e.isEmpty()||p.isEmpty()){toast("Isi email dan kata sandi.");return;}async("Memverifikasi admin…",()->{cloud.login(e,p);return cloud.user();},id->{pass.setText("");store=new LocalStore(this,id);home();});}),16);
  add(card,label("Akses hanya untuk akun admin yang sudah diaktifkan. Masuk pertama memerlukan internet.",12,MUTE,false),10);add(content,card,14);
 }
 JSONObject doc(){return StudioModel.document(active);}
 JSONObject course(){return active!=null&&StudioModel.builtin(active)?StudioModel.find(catalog,doc().optString("builtin_id")):null;}
 String activeName(){JSONObject c=course();return c!=null?c.optString("name"):doc().optString("name","").trim().isEmpty()?"Bahasa baru":doc().optString("name");}
 void persist()throws Exception{active.put("local_at",System.currentTimeMillis()).put("dirty",true);store.save(active);status("Tersimpan lokal · belum dipublikasikan");}
 void home(){
  active=null;screen="home";layout("DarfinLingo Studio","Perekaman lokal · Admin",false);
  LinearLayout hero=panel();hero.setBackground(bg(GREEN,22));add(hero,label("Studio suara",27,WHITE,true),0);add(hero,label("Rekam bahasa daerah bersama penutur. Internet hanya diperlukan untuk login, impor dan Publish.",14,LIME,false),6);add(hero,button("＋ Bahasa baru",LIME,()->{try{active=StudioModel.create(templates);store.save(active);openEditor();}catch(Exception e){toast(message(e));}}),15);add(content,hero,3);
  pair(content,button("Bahasa bawaan",WHITE,this::builtinList),button("Impor cloud",WHITE,this::importCloud));
  add(content,label("Draf di perangkat",20,INK,true),20);
  try{ArrayList<JSONObject> list=store.list();if(list.isEmpty()){LinearLayout empty=panel();add(empty,label("Belum ada draf",17,INK,true),0);add(empty,label("Buat kelas baru atau impor kelas dari Studio web.",13,MUTE,false),6);add(content,empty,10);}
   for(JSONObject d:list){JSONObject c=StudioModel.document(d);JSONObject base=StudioModel.find(catalog,c.optString("builtin_id"));String name=base!=null?base.optString("name"):c.optString("name");if(name.isEmpty())name="Bahasa baru";
    LinearLayout item=panel();add(item,label(name,18,INK,true),0);add(item,label(StudioModel.entries(d).length()+" entri/perubahan · "+(d.optBoolean("dirty")?"Lokal, belum terbit":"Tersimpan"),13,MUTE,false),6);item.setOnClickListener(v->{if(!busy){active=d;openEditor();}});add(content,item,9);
   }
  }catch(Exception e){status("Draf lokal gagal dibaca · "+message(e));}
  add(content,button("Keluar dari akun",MINT,()->new AlertDialog.Builder(this).setTitle("Keluar?").setMessage("Draf tetap disimpan di HP dan hanya dapat dibuka kembali dengan akun yang sama.").setNegativeButton("Batal",null).setPositiveButton("Keluar",(d,w)->async("Keluar…",()->{cloud.logout();return null;},v->{active=null;store=null;login();})).show()),20);
 }
 void builtinList(){
  screen="builtin";layout("Bahasa bawaan","31 kelas · Materi di perangkat",true);
  add(content,label("Pilih bahasa untuk merekam atau memperbarui kata.",15,MUTE,false),4);
  for(int i=0;i<catalog.length();i++){JSONObject c=catalog.optJSONObject(i);add(content,button(c.optString("name")+"  ·  "+c.optJSONArray("items").length()+" kata",WHITE,()->{try{for(JSONObject d:store.list())if(c.optString("rowId").equals(d.optString("id"))){active=d;openEditor();return;}active=StudioModel.builtinDraft(c);store.save(active);openEditor();}catch(Exception e){toast(message(e));}}),7);}
 }
 void importCloud(){
  async("Membaca draf cloud…",()->{String t=cloud.admin();JSONArray ds=cloud.rows("dl_studio_drafts",t),ps=cloud.rows("dl_published",t);LinkedHashMap<String,JSONObject> out=new LinkedHashMap<>();
   for(int i=0;i<ds.length();i++){JSONObject d=ds.getJSONObject(i);out.put(d.getString("id"),StudioModel.imported(d,StudioModel.find(ps,d.getString("id"))));}
   for(int i=0;i<ps.length();i++){JSONObject p=ps.getJSONObject(i);if(!out.containsKey(p.getString("id")))out.put(p.getString("id"),StudioModel.imported(null,p));}return new ArrayList<>(out.values());
  },list->{if(list.isEmpty()){toast("Belum ada draf atau kelas cloud.");return;}String[] names=new String[list.size()];for(int i=0;i<names.length;i++){JSONObject d=StudioModel.document(list.get(i)),base=StudioModel.find(catalog,d.optString("builtin_id"));names[i]=(base!=null?base.optString("name"):d.optString("name","Bahasa baru"))+" · "+d.optJSONArray("entries").length()+" entri";}
   new AlertDialog.Builder(this).setTitle("Impor ke HP").setItems(names,(dialog,index)->{try{JSONObject next=list.get(index);for(JSONObject existing:store.list())if(existing.optString("id").equals(next.optString("id"))){if(existing.optBoolean("dirty")){toast("Ada perubahan lokal. Tidak ditimpa.");return;}new AlertDialog.Builder(this).setTitle("Ganti salinan lokal?").setMessage("Salinan lokal yang tidak berubah akan diperbarui dari cloud.").setNegativeButton("Batal",null).setPositiveButton("Impor",(a,b)->acceptImport(next)).show();return;}acceptImport(next);}catch(Exception e){toast(message(e));}}).setNegativeButton("Batal",null).show();
  });
 }
 void acceptImport(JSONObject next){try{store.save(next);active=next;openEditor();toast("Salinan draf tersimpan di HP.");}catch(Exception e){toast(message(e));}}
 void openEditor(){query="";category="";page=0;editor();}
 ArrayList<JSONObject> filtered(){
  ArrayList<JSONObject> list=new ArrayList<>();JSONArray arr=course()!=null?course().optJSONArray("items"):StudioModel.entries(active);
  for(int i=0;i<arr.length();i++){JSONObject b=arr.optJSONObject(i);if(b==null)continue;try{JSONObject e=course()!=null?StudioModel.effective(b,StudioModel.find(StudioModel.entries(active),b.optString("id"))):b;if((category.isEmpty()||category.equals(e.optString("category")))&&(e.optString("term")+" "+e.optString("meaning")+" "+e.optString("variety")).toLowerCase(Locale.ROOT).contains(query.toLowerCase(Locale.ROOT)))list.add(e);}catch(Exception ignored){}}
  return list;
 }
 void editor(){
  if(active==null){home();return;}screen="editor";layout(activeName(),"Draf lokal · tidak diunggah sebelum Publish",true);JSONObject d=doc();boolean built=course()!=null;
  LinearLayout meta=panel();add(meta,label("Identitas & penutur",19,INK,true),0);
  if(!built){field(meta,"Nama bahasa",d.optString("name"),80,false,v->{d.put("name",v);persist();});field(meta,"Wilayah",d.optString("region"),120,false,v->{d.put("region",v);persist();});field(meta,"Nama lokal (opsional)",d.optString("native"),80,false,v->{d.put("native",v);persist();});field(meta,"Dialek (opsional)",d.optString("variety"),80,false,v->{d.put("variety",v);persist();});}
  field(meta,"Nama pengisi suara",d.optString("speaker"),80,false,v->{d.put("speaker",v);persist();});add(content,meta,3);
  pair(content,button("Simpan lokal",MINT,()->{try{persist();toast("Draf disimpan di HP.");}catch(Exception e){toast(message(e));}}),button("Publish",GREEN,this::askPublish));
  if(!built){LinearLayout tools=panel();add(tools,label("Template kosakata",18,INK,true),0);pair(tools,button("Tambah kategori",MINT,this::selectCategoryTemplate),button("Pulihkan template",MINT,()->restore(null)));pair(tools,button("Kata baru",MINT,()->{try{if(StudioModel.entries(active).length()>=400)throw new IllegalStateException("Maksimal 400 kata.");JSONObject e=StudioModel.newEntry(category.isEmpty()?"Kosakata tambahan":category,"");StudioModel.entries(active).put(e);persist();entryId=e.optString("id");entry();}catch(Exception e){toast(message(e));}}),button("Mulai ulang",MINT,this::reset));add(content,tools,12);}
  LinearLayout list=panel();add(list,label("Daftar kata",19,INK,true),0);
  EditText search=field(list,"Cari kata atau arti",query,100,false,null);pair(list,button("Cari",MINT,()->{query=search.getText().toString().trim();page=0;editor();}),button(category.isEmpty()?"Semua kategori":category,MINT,this::chooseCategory));
  ArrayList<JSONObject> words=filtered();int pages=Math.max(1,(words.size()+PAGE-1)/PAGE);page=Math.max(0,Math.min(page,pages-1));add(list,label(words.size()+" kata · "+(page+1)+"/"+pages,13,MUTE,false),10);
  for(int i=page*PAGE;i<Math.min(words.size(),(page+1)*PAGE);i++){JSONObject e=words.get(i);LinearLayout item=horizontal();item.setPadding(dp(10),dp(12),dp(10),dp(12));item.setBackground(bg(BG,12));LinearLayout copy=vertical();copy.addView(label(e.optString("meaning","(Arti belum diisi)"),15,INK,true));copy.addView(label(e.optString("term").isEmpty()?"Belum diisi":e.optString("term"),13,MUTE,false));item.addView(copy,new LinearLayout.LayoutParams(0,-2,1));item.addView(label(e.optString("audio_path").isEmpty()?"＋ Rekam":"✓ Audio",12,GREEN,true));item.setOnClickListener(v->{entryId=e.optString("id");entry();});add(list,item,7);}
  if(words.isEmpty())add(list,label("Tidak ada kata pada filter ini.",14,MUTE,false),10);
  Button prev=button("‹ Sebelumnya",MINT,()->{page--;editor();}),next=button("Berikutnya ›",MINT,()->{page++;editor();});prev.setEnabled(page>0);next.setEnabled(page+1<pages);pair(list,prev,next);add(content,list,12);
  add(content,button("Hapus salinan lokal",WHITE,this::deleteLocal),16);
 }
 void chooseCategory(){LinkedHashSet<String> values=new LinkedHashSet<>();values.add("Semua kategori");JSONArray list=course()!=null?course().optJSONArray("items"):StudioModel.entries(active);for(int i=0;i<list.length();i++)values.add(list.optJSONObject(i).optString("category"));String[] names=values.toArray(new String[0]);new AlertDialog.Builder(this).setTitle("Kategori").setItems(names,(d,n)->{category=n==0?"":names[n];page=0;editor();}).show();}
 void selectCategoryTemplate(){ArrayList<String> k=new ArrayList<>();templates.keys().forEachRemaining(k::add);String[] names=k.toArray(new String[0]);new AlertDialog.Builder(this).setTitle("Tambah kategori").setItems(names,(d,i)->restore(names[i])).show();}
 void restore(String only){try{doc().put("entries",StudioModel.restore(StudioModel.entries(active),templates,only));persist();if(only!=null)category=only;page=0;editor();toast("Template dipulihkan tanpa menghapus isian.");}catch(Exception e){toast(message(e));}}
 void reset(){new AlertDialog.Builder(this).setTitle("Mulai ulang?").setMessage("Kosakata dan referensi rekaman di draf lokal diganti dengan 22 kata awal. Identitas dan publikasi tetap utuh.").setNegativeButton("Batal",null).setPositiveButton("Mulai ulang",(d,w)->{try{doc().put("entries",StudioModel.restore(new JSONArray(),templates,"Anggota tubuh"));persist();openEditor();}catch(Exception e){toast(message(e));}}).show();}
 void deleteLocal(){new AlertDialog.Builder(this).setTitle("Hapus salinan lokal?").setMessage("Isian draf di HP dihapus. Draf cloud dan bahasa yang telah terbit tidak berubah.").setNegativeButton("Batal",null).setPositiveButton("Hapus",(d,w)->{try{store.delete(active.optString("id"));home();}catch(Exception e){toast(message(e));}}).show();}
 JSONObject baseEntry(){return course()!=null?StudioModel.find(course().optJSONArray("items"),entryId):StudioModel.find(StudioModel.entries(active),entryId);}
 JSONObject patch(boolean create)throws Exception{JSONObject p=StudioModel.find(StudioModel.entries(active),entryId);if(p==null&&create&&course()!=null){p=Cloud.obj("id",entryId,"term","","meaning","","audio_path","");StudioModel.entries(active).put(p);}return p;}
 JSONObject effective()throws Exception{return course()!=null?StudioModel.effective(baseEntry(),patch(false)):baseEntry();}
 void setWord(String key,String value)throws Exception{JSONObject p=patch(true);if(p==null)throw new IOException("Kata tidak ditemukan.");if(course()!=null&&value.trim().equals(baseEntry().optString(key).trim()))value="";p.put(key,value);persist();}
 void entry(){
  stopPreview();screen="entry";layout("Rekam kosakata",activeName()+" · Draf lokal",true);try{
   JSONObject e=effective();if(e==null){editor();return;}
   LinearLayout card=panel();add(card,label(e.optString("category"),13,GREEN,true),0);add(card,label(e.optString("meaning").isEmpty()?"Kata baru":e.optString("meaning"),27,INK,true),6);
   field(card,"Arti Indonesia",e.optString("meaning"),course()!=null?1000:160,false,v->setWord("meaning",v));
   field(card,"Bahasa daerah",e.optString("term"),course()!=null?1000:160,false,v->setWord("term",v));
   if(course()==null)field(card,"Transliterasi (opsional)",e.optString("roman"),160,false,v->setWord("roman",v));
   add(content,card,4);
   LinearLayout voice=panel();voice.setGravity(Gravity.CENTER_HORIZONTAL);ImageView mic=new ImageView(this);mic.setImageResource(R.drawable.podcast_mic);voice.addView(mic,new LinearLayout.LayoutParams(dp(76),dp(76)));
   add(voice,label(e.optString("audio_path").isEmpty()?"Siap merekam":"Rekaman tersedia",21,INK,true),10);add(voice,label("3–2–1 · bicara saat gelombang muncul. Maksimal 12 detik, hening tepi dipangkas.",14,MUTE,false),8);
   add(voice,button(e.optString("audio_path").isEmpty()?"● Rekam suara":"● Rekam ulang",GREEN,this::requestRecording),14);
   if(!e.optString("audio_path").isEmpty())add(voice,button("▷ Putar rekaman",MINT,this::preview),10);add(content,voice,14);
   pair(content,button("‹ Kata sebelumnya",MINT,()->step(-1)),button("Kata berikutnya ›",GREEN,()->step(1)));
   if(course()==null)add(content,button("Hapus kata",WHITE,()->new AlertDialog.Builder(this).setTitle("Hapus kata ini?").setNegativeButton("Batal",null).setPositiveButton("Hapus",(d,w)->{try{JSONArray arr=new JSONArray();for(int i=0;i<StudioModel.entries(active).length();i++){JSONObject x=StudioModel.entries(active).getJSONObject(i);if(!entryId.equals(x.optString("id")))arr.put(x);}doc().put("entries",arr);persist();editor();}catch(Exception err){toast(message(err));}}).show()),14);
  }catch(Exception e){toast(message(e));}
 }
 void step(int delta){ArrayList<JSONObject> rows=filtered();for(int i=0;i<rows.size();i++)if(entryId.equals(rows.get(i).optString("id"))){int next=i+delta;if(next>=0&&next<rows.size()){entryId=rows.get(next).optString("id");entry();return;}break;}toast("Tidak ada kata berikutnya pada filter ini.");}
 void requestRecording(){
  try{if(doc().optString("speaker").trim().isEmpty()){toast("Isi nama pengisi suara di identitas bahasa dahulu.");editor();return;}if(effective().optString("term").trim().isEmpty()){toast("Isi padanan bahasa sebelum merekam.");return;}}catch(Exception e){toast(message(e));return;}
  hideKeyboard();stopPreview();if(checkSelfPermission(Manifest.permission.RECORD_AUDIO)!=PackageManager.PERMISSION_GRANTED){pendingMic=entryId;requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO},REQ_MIC);return;}beginCountdown();
 }
 @Override public void onRequestPermissionsResult(int code,String[] names,int[] grants){super.onRequestPermissionsResult(code,names,grants);if(code==REQ_MIC){String wanted=pendingMic;pendingMic=null;if(grants.length>0&&grants[0]==PackageManager.PERMISSION_GRANTED&&entryId.equals(wanted)&&screen.equals("entry"))beginCountdown();else toast("Izin mikrofon dibutuhkan untuk merekam.");}}
 void beginCountdown(){
  if(recordDialog!=null||busy)return;
  Dialog dialog=new Dialog(this);recordDialog=dialog;LinearLayout box=panel();box.setPadding(dp(24),dp(25),dp(24),dp(20));box.setGravity(Gravity.CENTER_HORIZONTAL);
  recordTitle=label("Bersiap",23,INK,true);recordTitle.setGravity(Gravity.CENTER);add(box,recordTitle,0);
  recordTime=label("3",64,GREEN,true);recordTime.setGravity(Gravity.CENTER);add(box,recordTime,12);
  wave=new Wave();wave.setVisibility(View.GONE);box.addView(wave,new LinearLayout.LayoutParams(-1,dp(124)));
  recordAction=button("Batalkan",MINT,this::cancelCapture);add(box,recordAction,14);
  dialog.setContentView(box);dialog.setCancelable(true);dialog.setCanceledOnTouchOutside(false);dialog.setOnCancelListener(d->cancelCapture());dialog.setOnDismissListener(d->{if(recordDialog==dialog)cancelCapture();});dialog.show();
  Window window=dialog.getWindow();if(window!=null){window.setBackgroundDrawableResource(android.R.color.transparent);window.setLayout(Math.min(dp(390),getResources().getDisplayMetrics().widthPixels-dp(30)),-2);window.addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);}
  int generation=++countdownGeneration;tickCountdown(generation,3);
 }
 void tickCountdown(int generation,int seconds){
  if(generation!=countdownGeneration||recordDialog==null)return;
  if(seconds==0){recordTitle.setText("Menyiapkan mikrofon…");recordTime.setText("•");startCapture();return;}
  recordTime.setText(String.valueOf(seconds));recordTime.setScaleX(.86f);recordTime.setScaleY(.86f);recordTime.animate().scaleX(1).scaleY(1).setDuration(180).start();
  ui.postDelayed(()->tickCountdown(generation,seconds-1),1000);
 }
 void startCapture(){
  CaptureJob job=new CaptureJob(entryId);capture=job;
  new Thread(()->{
   AudioRecord recorder=null;try{
    int min=AudioRecord.getMinBufferSize(Pcm.RATE,AudioFormat.CHANNEL_IN_MONO,AudioFormat.ENCODING_PCM_16BIT);
    if(min<=0)throw new IOException("Format mikrofon tidak didukung.");
    recorder=new AudioRecord(MediaRecorder.AudioSource.VOICE_RECOGNITION,Pcm.RATE,AudioFormat.CHANNEL_IN_MONO,AudioFormat.ENCODING_PCM_16BIT,Math.max(min,4096));
    if(recorder.getState()!=AudioRecord.STATE_INITIALIZED)throw new IOException("Mikrofon tidak dapat dibuka.");
    if(job.cancel.get())return;
    recorder.startRecording();if(recorder.getRecordingState()!=AudioRecord.RECORDSTATE_RECORDING)throw new IOException("Perekaman tidak dimulai.");
    job.started=SystemClock.elapsedRealtime();ui.post(()->{if(capture!=job||recordDialog==null)return;recordTitle.setText("Merekam suara");recordTitle.setTextColor(RED);recordTime.setTextSize(24);recordTime.setText("00:00 / 00:12");recordTime.setTextColor(RED);wave.setVisibility(View.VISIBLE);recordAction.setText("■ Berhenti");recordAction.setTextColor(WHITE);recordAction.setBackground(bg(RED,15));recordAction.setOnClickListener(v->{job.stop.set(true);recordAction.setEnabled(false);recordAction.setText("Menyimpan…");});pulse(job);});
    short[] samples=new short[Pcm.RATE*Pcm.MAX_SECONDS],buffer=new short[640];int total=0;
    while(!job.stop.get()&&!job.cancel.get()&&total<samples.length&&SystemClock.elapsedRealtime()-job.started<13000){
     int n=recorder.read(buffer,0,Math.min(buffer.length,samples.length-total),AudioRecord.READ_BLOCKING);if(n<0)throw new IOException("Input mikrofon terputus.");if(n==0)continue;
     System.arraycopy(buffer,0,samples,total,n);total+=n;double sum=0;for(int i=0;i<n;i++){double x=buffer[i]/32768.0;sum+=x*x;}job.level=(float)Math.min(1,Math.sqrt(sum/n)*9);
    }
    if(!job.cancel.get()){byte[] wav=Pcm.wav(Pcm.trim(Arrays.copyOf(samples,total)));ui.post(()->finishCapture(job,wav,null));}
   }catch(Exception e){ui.post(()->finishCapture(job,null,e));}finally{if(recorder!=null){try{recorder.stop();}catch(Exception ignored){}recorder.release();}}
  },"studio-microphone").start();
 }
 void pulse(CaptureJob job){
  if(capture!=job||recordDialog==null||job.cancel.get())return;
  long elapsed=Math.max(0,(SystemClock.elapsedRealtime()-job.started)/1000);recordTime.setText(String.format(Locale.US,"00:%02d / 00:12",Math.min(12,elapsed)));wave.sample(job.level);ui.postDelayed(()->pulse(job),55);
 }
 void closeRecordDialog(){++countdownGeneration;Dialog d=recordDialog;recordDialog=null;if(d!=null)d.dismiss();wave=null;}
 void cancelCapture(){CaptureJob j=capture;capture=null;if(j!=null){j.cancel.set(true);j.stop.set(true);}closeRecordDialog();}
 void finishCapture(CaptureJob job,byte[] wav,Exception error){
  if(capture!=job||job.cancel.get()||isDestroyed())return;capture=null;closeRecordDialog();
  if(error!=null){toast(message(error));return;}
  try{if(!job.row.equals(entryId)||active==null)throw new IOException("Kata rekaman berubah.");
   JSONObject old=new JSONObject(doc().toString());JSONObject p=patch(true);String path=active.getString("id")+"/"+(course()!=null?LocalStore.uid():entryId)+"/"+LocalStore.uid()+".wav";
   store.clip(path,wav);p.put("audio_path",path).put("spoken_term",effective().optString("term").trim());if(course()!=null)p.put("accent",baseEntry().optString("variety").isEmpty()?activeName():baseEntry().optString("variety"));
   try{persist();}catch(Exception save){active.put("document",old);throw save;}
   entry();toast("Rekaman tersimpan lokal · belum diunggah.");
  }catch(Exception e){toast("Rekaman belum disimpan: "+message(e));}
 }
 final class Wave extends View{
  final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);final float[] levels=new float[29];
  Wave(){super(StudioActivity.this);setContentDescription("Gelombang suara mikrofon aktif");}
  void sample(float value){System.arraycopy(levels,1,levels,0,levels.length-1);levels[levels.length-1]=value;invalidate();}
  @Override protected void onDraw(Canvas c){super.onDraw(c);float gap=getWidth()/(float)levels.length,center=getHeight()/2f;for(int i=0;i<levels.length;i++){float h=Math.max(dp(2),levels[i]*getHeight()*.43f);paint.setColor(i>levels.length-5?RED:GREEN);c.drawRoundRect(i*gap+gap*.19f,center-h,(i+1)*gap-gap*.19f,center+h,dp(3),dp(3),paint);}}
 }
 void stopPreview(){if(player!=null){try{player.release();}catch(Exception ignored){}player=null;}}
 void play(File file)throws Exception{stopPreview();MediaPlayer p=new MediaPlayer();player=p;p.setDataSource(file.getAbsolutePath());p.setOnPreparedListener(x->{if(player==p)x.start();});p.setOnCompletionListener(x->stopPreview());p.setOnErrorListener((x,w,e)->{stopPreview();toast("Audio tidak dapat diputar.");return true;});p.prepareAsync();}
 void preview(){
  try{String path=effective().optString("audio_path");File f=store.audio(path);if(f.isFile()){play(f);return;}
   async("Mengambil rekaman cloud…",()->{byte[] bytes=cloud.audio(path);store.clip(path,bytes);return store.audio(path);},this::play);
  }catch(Exception e){toast(message(e));}
 }
 void askPublish(){
  try{String error=StudioModel.validate(active,course());if(!error.isEmpty()){toast(error);return;}if(StudioModel.builtin(active)&&StudioModel.payload(active).getJSONArray("entries").length()==0){toast("Belum ada perubahan.");return;}}
  catch(Exception e){toast(message(e));return;}
  CheckBox consent=new CheckBox(this);consent.setText("Saya memiliki izin untuk mempublikasikan materi, nama dan suara penutur.");consent.setPadding(dp(18),dp(10),dp(18),dp(10));
  AlertDialog dialog=new AlertDialog.Builder(this).setTitle("Publish "+activeName()+"?").setMessage("Draf dan rekaman lokal akan dikirim ke Supabase. Pengguna DarfinLingo akan menerima materi setelah sinkronisasi.").setView(consent).setNegativeButton("Batal",null).setPositiveButton("Publish",(d,w)->publish()).create();dialog.show();dialog.getButton(AlertDialog.BUTTON_POSITIVE).setEnabled(false);consent.setOnCheckedChangeListener((b,checked)->dialog.getButton(AlertDialog.BUTTON_POSITIVE).setEnabled(checked));
 }
 void publish(){
  JSONObject target=active;async("Memeriksa cloud…",()->{
   String id=target.getString("id"),token=cloud.admin();JSONObject current=cloud.row("dl_studio_drafts",id,token),publicRow=cloud.row("dl_published",id,token);
   String expected=target.optString("cloud_at"),pubAt=target.optString("public_at");
   if(!expected.equals(current==null?"":current.optString("updated_at"))||!pubAt.equals(publicRow==null?"":publicRow.optString("updated_at")))throw new IOException("Ada versi cloud berbeda. Publikasi dibatalkan agar perubahan lain tidak tertimpa. Gunakan Studio web untuk menyelaraskan.");
   JSONObject payload=StudioModel.payload(target);JSONArray entries=payload.getJSONArray("entries");
   // Cloud interactions begin only on explicit Publish; local drafts remain the recovery copy.
   int count=0;for(int i=0;i<entries.length();i++){String path=entries.getJSONObject(i).optString("audio_path");if(path.isEmpty())continue;int n=++count;ui.post(()->status("Menyiapkan rekaman "+n+"…"));cloud.ship(path,store.audio(path),token);}
   ui.post(()->status("Menerbitkan draf…"));String saved=cloud.saveForPublish(id,payload,expected,token);target.put("cloud_at",saved);store.save(target);
   cloud.publish(id,StudioModel.builtin(target),token);JSONObject p=cloud.row("dl_published",id,token);if(p==null)throw new IOException("Status publish belum dapat dikonfirmasi ulang.");
   target.put("public_at",p.optString("updated_at")).put("dirty",false);store.save(target);return entries.length();
  },n->{editor();toast("Berhasil terbit · "+n+" entri/perubahan.");});
 }
 void back(){if(recordDialog!=null){cancelCapture();return;}if(busy){toast("Tunggu proses selesai.");return;}stopPreview();if(screen.equals("entry"))editor();else if(screen.equals("editor")||screen.equals("builtin"))home();else super.onBackPressed();}
 @Override public void onBackPressed(){back();}
 @Override protected void onResume(){super.onResume();foreground=true;}
 @Override protected void onPause(){foreground=false;cancelCapture();stopPreview();super.onPause();}
 @Override protected void onDestroy(){cancelCapture();stopPreview();ui.removeCallbacksAndMessages(null);worker.shutdown();super.onDestroy();}
}
