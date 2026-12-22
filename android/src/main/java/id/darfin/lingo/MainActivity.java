package id.darfin.lingo;

import android.app.*;
import android.content.*;
import android.animation.*;
import android.content.res.Configuration;
import android.graphics.*;
import android.graphics.drawable.*;
import android.media.*;
import android.net.Uri;
import android.os.*;
import android.speech.tts.*;
import android.text.*;
import android.view.*;
import android.view.inputmethod.InputMethodManager;
import android.widget.*;
import org.json.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

public final class MainActivity extends Activity {
    static final int PAPER=0xfff6f8f4, WHITE=0xffffffff, INK=0xff18372d, MUTED=0xff546c61,
        GREEN=0xff14533e, MINT=0xffe2f3e7, LIME=0xffd9ee91, LINE=0xffdbe6dc, RED=0xffa33333;
    final Handler handler=new Handler(Looper.getMainLooper());
    SharedPreferences prefs;
    LinearLayout root, page, links;
    ScrollView scroll;
    JSONArray courses;
    JSONObject language;
    ArrayList<JSONObject> round=new ArrayList<>();
    ArrayList<String> answers=new ArrayList<>();
    int step, score, combo, token;
    String screen="home", kind="", selected=null, query="", dialect="", origin="learn";
    boolean heard, ready, expert, foreground, savedFilter;
    TextToSpeech tts;
    MediaPlayer player;
    Button playerButton;
    LinearLayout choices;
    int dp(int n){return Math.round(n*getResources().getDisplayMetrics().density);}
    int px(int n){return n<0?n:dp(n);}
    LinearLayout.LayoutParams size(int w,int h){return new LinearLayout.LayoutParams(px(w),px(h));}
    LinearLayout column(){LinearLayout x=new LinearLayout(this);x.setOrientation(LinearLayout.VERTICAL);return x;}
    LinearLayout row(){LinearLayout x=column();x.setOrientation(LinearLayout.HORIZONTAL);x.setGravity(Gravity.CENTER_VERTICAL);return x;}
    void add(LinearLayout parent,View child,int top){LinearLayout.LayoutParams l=size(-1,-2);l.topMargin=dp(top);parent.addView(child,l);}
    void flex(LinearLayout parent,View child,int gap){LinearLayout.LayoutParams l=size(0,-2);l.weight=1;l.leftMargin=dp(gap);parent.addView(child,l);}
    GradientDrawable box(int color,int radius){GradientDrawable x=new GradientDrawable();x.setColor(color);x.setCornerRadius(dp(radius));if(color==WHITE)x.setStroke(dp(1),LINE);return x;}
    LinearLayout panel(int bg){LinearLayout c=column();c.setPadding(dp(18),dp(17),dp(18),dp(17));c.setBackground(box(bg,20));add(page,c,14);return c;}
    TextView text(String value,int sp,int color,boolean bold){TextView t=new TextView(this);t.setText(value);t.setTextSize(sp);t.setTextColor(color);t.setTypeface(Typeface.create(bold?"sans-serif-medium":"sans-serif",Typeface.NORMAL));t.setLineSpacing(dp(2),1);t.setIncludeFontPadding(false);return t;}
    void title(String label){add(page,text(label,27,INK,true),10);}
    void hint(String label){add(page,text(label,14,MUTED,false),6);}
    Button button(String label,int bg,Runnable action){
        Button b=new Button(this);b.setText(label);b.setAllCaps(false);b.setTextSize(15);b.setTextColor(bg==GREEN?WHITE:INK);b.setMinHeight(dp(50));b.setMinimumHeight(dp(50));b.setMinWidth(0);b.setMinimumWidth(0);b.setPadding(dp(13),dp(11),dp(13),dp(11));b.setGravity(Gravity.CENTER);b.setStateListAnimator(null);
        b.setBackground(new RippleDrawable(android.content.res.ColorStateList.valueOf(0x33238258),box(bg,14),null));
        b.setOnClickListener(v->action.run());return b;
    }
    void action(LinearLayout parent,String label,int color,Runnable click){add(parent,button(label,color,click),10);}
    ImageView frog(int width){return frog(width,"idle");}
    ImageView frog(int width,String mood){
        ImageView f=new ImageView(this);int res=R.drawable.wowo;
        switch(mood){case "happy":res=R.drawable.wowo_happy;break;case "sad":res=R.drawable.wowo_sad;break;case "combo":res=R.drawable.wowo_combo;break;case "listen":res=R.drawable.wowo_listen;break;case "think":res=R.drawable.wowo_think;break;case "finish":res=R.drawable.wowo_finish;break;}
        f.setImageResource(res);f.setAdjustViewBounds(true);f.setMaxWidth(dp(width));f.setContentDescription("Wowo");
        if(!mood.equals("idle")&&ValueAnimator.areAnimatorsEnabled())f.post(()->{
            if(!f.isAttachedToWindow())return;
            AnimatorSet anim=new AnimatorSet();float hop=mood.equals("sad")?dp(3):-dp(12);
            anim.playTogether(ObjectAnimator.ofFloat(f,"translationY",0,hop,0),ObjectAnimator.ofFloat(f,"scaleX",1,mood.equals("sad")?.95f:1.06f,1),ObjectAnimator.ofFloat(f,"scaleY",1,mood.equals("sad")?.95f:1.06f,1),ObjectAnimator.ofFloat(f,"rotation",0,mood.equals("sad")?-8:5,0));anim.setDuration(630);anim.start();
        });
        return f;
    }
    void toast(String s){Toast.makeText(this,s,Toast.LENGTH_SHORT).show();}
    String name(){return language.optString("name");}
    int xp(){return prefs.getInt("xp",0);}
    String id(JSONObject c){return c.optString("id");}
    String term(JSONObject c){return c.optString("term");}
    String meaning(JSONObject c){return c.optString("meaning");}
    String source(JSONObject c){switch(c.optString("source")){
        case "abvd":return "ABVD · "+c.optString("variety");
        case "asjp":return "ASJP · "+c.optString("variety")+" · notasi fonetik";
        case "nusax":return "NusaX · kalimat";
        case "nusax-lex":return "NusaX · leksikon";
        default:return "DarfinLingo";}}
    List<JSONObject> all(){JSONArray arr=language.optJSONArray("items");ArrayList<JSONObject> items=new ArrayList<>();for(int i=0;i<arr.length();i++){JSONObject x=arr.optJSONObject(i);if(dialect.isEmpty()||dialect.equals(x.optString("variety")))items.add(x);}return items;}
    @Override public void onCreate(Bundle state){
        super.onCreate(state);prefs=getSharedPreferences("darfinlingo",MODE_PRIVATE);expert=prefs.getBoolean("expert",true);
        root=column();root.setBackgroundColor(PAPER);root.setFitsSystemWindows(true);setContentView(root);
        LinearLayout top=row();top.setPadding(dp(18),dp(10),dp(18),dp(8));top.addView(frog(40),size(40,40));flex(top,text("DarfinLingo",21,INK,true),8);
        Button select=button("Bahasa",MINT,()->{if(language!=null)go("catalog");});top.addView(select);root.addView(top,size(-1,-2));
        scroll=new ScrollView(this);scroll.setFillViewport(false);root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));page=column();scroll.addView(page,new ScrollView.LayoutParams(-1,-2));
        links=row();links.setBackgroundColor(WHITE);links.setPadding(dp(6),dp(6),dp(6),dp(6));root.addView(links,size(-1,-2));
        scroll.addOnLayoutChangeListener((v,l,t,r,b,ol,ot,or,ob)->{int pad=Math.max(dp(17),(r-l-dp(660))/2);if(page.getPaddingLeft()!=pad)page.setPadding(pad,dp(6),pad,dp(30));});
        title("Membuka materi…");
        tts=new TextToSpeech(this,status->{ready=status==TextToSpeech.SUCCESS;});
        new Thread(()->{
            try(InputStream in=getAssets().open("lessons.json");ByteArrayOutputStream output=new ByteArrayOutputStream()){
                byte[] buf=new byte[16384];int n;while((n=in.read(buf))!=-1)output.write(buf,0,n);
                JSONArray data=new JSONArray(new String(output.toByteArray(),StandardCharsets.UTF_8));
                runOnUiThread(()->{if(isDestroyed())return;courses=data;language=data.optJSONObject(0);for(int i=0;i<data.length();i++)if(id(data.optJSONObject(i)).equals(prefs.getString("language","en")))language=data.optJSONObject(i);render();});
            }catch(Exception ex){runOnUiThread(()->{page.removeAllViews();title("Materi tidak dapat dibuka");hint("Tutup lalu buka kembali aplikasi.");});}
        }).start();
    }
    void go(String target){
        if(screen.equals("quiz")&&step<round.size()){new AlertDialog.Builder(this).setTitle("Akhiri latihan?").setMessage("XP yang kamu peroleh tetap tersimpan.").setNegativeButton("Lanjutkan",null).setPositiveButton("Akhiri sesi",(d,w)->navigate(target)).show();return;}
        navigate(target);
    }
    void navigate(String target){stopAudio();screen=target;query="";savedFilter=false;hideKeyboard();render();}
    void hideKeyboard(){((InputMethodManager)getSystemService(INPUT_METHOD_SERVICE)).hideSoftInputFromWindow(root.getWindowToken(),0);}
    @Override public void onBackPressed(){if(language==null||screen.equals("home"))super.onBackPressed();else go(screen.equals("quiz")?origin:"home");}
    @Override public void onConfigurationChanged(Configuration config){super.onConfigurationChanged(config);}
    void render(){
        if(language==null)return;page.removeAllViews();links.removeAllViews();scroll.scrollTo(0,0);
        links.setVisibility(screen.equals("quiz")?View.GONE:View.VISIBLE);
        String[] labels={"Beranda","Belajar","Kamus","Audio"},dest={"home","learn","dict","audio"};
        for(int i=0;i<labels.length;i++){final String route=dest[i];Button b=button(labels[i],screen.equals(route)?MINT:WHITE,()->go(route));b.setTextSize(12);b.setPadding(dp(2),dp(10),dp(2),dp(10));flex(links,b,i>0?3:0);}
        switch(screen){case "catalog":catalog();break;case "learn":learn();break;case "dict":dictionary(false);break;case "audio":dictionary(true);break;case "quiz":question();break;case "credits":credits();break;default:home();}
        if(!screen.equals("quiz")){page.setAlpha(.4f);page.animate().alpha(1).setDuration(170).start();}
    }
    void home(){
        LinearLayout hero=panel(GREEN),line=row(),copy=column();
        add(copy,text("BELAJAR BERSAMA WOWO",11,LIME,true),0);add(copy,text(name(),28,WHITE,true),7);add(copy,text(language.optString("native"),15,0xffdcece5,false),6);
        flex(line,copy,0);line.addView(frog(100,"happy"),size(100,100));add(hero,line,0);
        action(hero,"Mulai belajar",LIME,()->go("learn"));
        LinearLayout stats=panel(WHITE);add(stats,text(xp()+" XP   ·   "+prefs.getInt("sessions",0)+" sesi selesai",18,INK,true),0);
        int learned=0,failed=0;for(JSONObject c:all()){if(prefs.getBoolean("know."+id(c),false))learned++;if(prefs.getBoolean("miss."+id(c),false))failed++;}
        add(stats,text(learned+" dari "+all().size()+" entri dipelajari",14,MUTED,false),7);
        if(failed>0)action(stats,"Ulangi "+failed+" yang salah",MINT,()->start("retry",""));
        int due=0;for(JSONObject c:all())if(due(c))due++;
        if(due>0)action(stats,"Ulangi "+due+" kata terjadwal",MINT,()->start("review",""));
        action(page,"Pilih dari "+courses.length()+" bahasa",WHITE,()->go("catalog"));
        action(page,"Sumber & privasi",WHITE,()->go("credits"));
    }
    EditText search(String placeholder,Runnable update){
        EditText e=new EditText(this);e.setSingleLine(true);e.setHint(placeholder);e.setTextColor(INK);e.setHintTextColor(MUTED);e.setTextSize(16);e.setBackground(box(WHITE,14));e.setPadding(dp(15),dp(15),dp(15),dp(15));e.setText(query);e.setSelection(query.length());
        e.addTextChangedListener(new TextWatcher(){public void beforeTextChanged(CharSequence s,int a,int b,int c){}public void afterTextChanged(Editable e){}public void onTextChanged(CharSequence s,int a,int b,int c){query=s.toString().trim().toLowerCase(Locale.ROOT);update.run();}});add(page,e,14);return e;
    }
    boolean contains(String s){return s.toLowerCase(Locale.ROOT).contains(query);}
    void catalog(){
        title("Pilih bahasa");LinearLayout list=column();Runnable refresh=()->{
            list.removeAllViews();for(int i=0;i<courses.length();i++){JSONObject c=courses.optJSONObject(i);
                if(!contains(c.optString("name")+" "+c.optString("native")))continue;
                Button b=button(c.optString("name")+"   ·   "+c.optJSONArray("items").length()+" entri",c==language?MINT:WHITE,()->{language=c;dialect="";prefs.edit().putString("language",id(c)).apply();go("learn");});b.setGravity(Gravity.START|Gravity.CENTER_VERTICAL);add(list,b,8);
            }if(list.getChildCount()==0)add(list,text("Bahasa tidak ditemukan.",15,MUTED,false),16);
        };search("Cari bahasa",refresh);add(page,list,4);refresh.run();
    }
    void varieties(){
        Set<String> values=new LinkedHashSet<>();JSONArray arr=language.optJSONArray("items");for(int i=0;i<arr.length();i++){String v=arr.optJSONObject(i).optString("variety");if(!v.isEmpty())values.add(v);}
        if(values.size()<2)return;
        ArrayList<String> list=new ArrayList<>();list.add("Semua ragam");list.addAll(values);
        action(page,dialect.isEmpty()?"Semua ragam  ▾":dialect+"  ▾",MINT,()->new AlertDialog.Builder(this).setTitle("Ragam sumber").setItems(list.toArray(new String[0]),(d,i)->{dialect=i==0?"":list.get(i);render();}).show());
    }
    void learn(){
        title("Belajar "+name());varieties();
        LinearLayout options=panel(WHITE);add(options,text("Kesulitan kuis",17,INK,true),0);
        LinearLayout r=row();for(boolean value:new boolean[]{false,true})flex(r,button(value?"Expert":"Mahir",value==expert?GREEN:MINT,()->{expert=value;prefs.edit().putBoolean("expert",expert).apply();render();}),value?8:0);add(options,r,12);
        add(options,text(expert?"Enam pilihan dengan makna berdekatan.":"Empat pilihan dalam tema yang serupa.",14,MUTED,false),10);
        action(options,"Mulai kuis",GREEN,()->start("quiz",""));action(options,"Latihan mendengar",MINT,()->go("audio"));action(options,"Ketik terjemahan",MINT,()->start("type",""));
        add(page,text("Pilih topik",20,INK,true),22);Map<String,Integer> map=new LinkedHashMap<>();
        for(JSONObject c:all()){String t=topic(c);map.put(t,map.containsKey(t)?map.get(t)+1:1);}
        for(String key:map.keySet()){Button b=button(key+"   ·   "+map.get(key),WHITE,()->start("quiz",key));b.setGravity(Gravity.START|Gravity.CENTER_VERTICAL);add(page,b,8);}
    }
    String topic(JSONObject c){return c.optString("category",c.optString("source").equals("nusax")?"Kalimat dalam konteks":"Ungkapan dasar");}
    boolean recorded(JSONObject c){return c.has("audio");}
    boolean playable(JSONObject c){return recorded(c)||voice()!=null;}
    boolean due(JSONObject c){return prefs.contains("due."+id(c))&&prefs.getLong("due."+id(c),Long.MAX_VALUE)<=System.currentTimeMillis();}
    String audioSource(JSONObject c){JSONObject a=c.optJSONObject("audio");if(a!=null)return a.optString("kind").equals("generated")?"Suara AI · "+a.optString("model")+" · "+a.optString("license"):a.optString("speaker")+" · "+a.optString("accent","Wikimedia Commons")+" · "+a.optString("license");return "Suara sintetis perangkat";}
    Voice voice(){
        if(!ready||!language.optString("group").equals("Dunia"))return null;
        Locale want=Locale.forLanguageTag(language.optString("locale"));Set<Voice> voices=tts.getVoices();if(voices==null)return null;
        Voice best=null;for(Voice v:voices){Locale l=v.getLocale();if(l.getLanguage().equals(want.getLanguage())&&(want.getCountry().isEmpty()||want.getCountry().equals(l.getCountry()))&&(best==null||v.getQuality()>best.getQuality()))best=v;}return best;
    }
    void dictionary(boolean audio){
        title((audio?"Audio · ":"Kamus · ")+name());varieties();
        int count=0;for(JSONObject c:all())if(playable(c))count++;
        if(audio){
            hint(count+" entri dengan audio. Audio daring memerlukan internet.");
            if(count>0)action(page,"Mulai listening",GREEN,()->start("listen",""));
            else{hint("Belum tersedia suara yang sesuai. Lanjutkan belajar kosakata.");action(page,"Belajar kosakata",MINT,()->go("learn"));return;}
        }
        LinearLayout list=column();
        Runnable refresh=()->{list.removeAllViews();ArrayList<JSONObject> items=new ArrayList<>();for(JSONObject c:all())if((!audio||playable(c))&&(!savedFilter||prefs.getBoolean("saved."+id(c),false))&&contains(term(c)+" "+meaning(c)+" "+c.optString("roman")))items.add(c);
            if(audio)Collections.sort(items,(a,b)->Boolean.compare(recorded(b),recorded(a)));
            if(items.isEmpty())add(list,text("Tidak ada hasil.",15,MUTED,false),12);else append(list,items,0);};
        if(!audio)action(page,savedFilter?"Tersimpan · tampilkan semua":"Lihat kata tersimpan",MINT,()->{savedFilter=!savedFilter;render();});search("Cari kata atau arti",refresh);add(page,list,0);refresh.run();
    }
    void append(LinearLayout list,ArrayList<JSONObject> items,int start){
        int end=Math.min(start+24,items.size());
        for(int i=start;i<end;i++){JSONObject c=items.get(i);Button b=button(term(c)+"\n"+meaning(c)+(playable(c)?"   ·   Audio":"")+(prefs.getBoolean("saved."+id(c),false)?"  ★":""),WHITE,()->detail(c));b.setGravity(Gravity.START|Gravity.CENTER_VERTICAL);add(list,b,8);}
        if(end<items.size()){Button more=button("Tampilkan lagi",MINT,()->{list.removeViewAt(list.getChildCount()-1);append(list,items,end);});add(list,more,12);}
    }
    void detail(JSONObject c){
        ScrollView holder=new ScrollView(this);LinearLayout body=column();body.setPadding(dp(22),dp(20),dp(22),dp(12));holder.addView(body);
        add(body,text(term(c),24,INK,true),0);if(!c.optString("roman").isEmpty())add(body,text(c.optString("roman"),14,MUTED,false),6);
        add(body,text(meaning(c),18,INK,true),10);add(body,text(source(c),13,MUTED,false),7);
        AlertDialog d=new AlertDialog.Builder(this).setView(holder).setNegativeButton("Tutup",null).create();
        d.setOnDismissListener(x->stopAudio());
        boolean audio=recorded(c);
        if(playable(c)){add(body,text(audioSource(c),13,MUTED,false),16);action(body,"Dengarkan",GREEN,()->play(c,!audio,false,null));action(body,"Putar pelan",MINT,()->play(c,!audio,true,null));}
        JSONObject a=c.optJSONObject("audio");if(a!=null){action(body,"Sumber · "+a.optString("speaker",a.optString("model")),WHITE,()->open(a.optString("sourcePage")));action(body,a.optString("license"),WHITE,()->open(a.optString("licenseUrl")));}
        action(body,prefs.getBoolean("saved."+id(c),false)?"Hapus dari tersimpan":"Simpan kata",MINT,()->{prefs.edit().putBoolean("saved."+id(c),!prefs.getBoolean("saved."+id(c),false)).apply();d.dismiss();render();});
        d.show();
    }
    void open(String url){try{if(url.startsWith("https://"))startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse(url)));}catch(Exception e){toast("Tautan tidak dapat dibuka.");}}
    void stopAudio(){token++;if(player!=null){player.release();player=null;}if(ready)tts.stop();}
    void play(JSONObject c,boolean synth,boolean slow,Runnable started){
        stopAudio();final int ticket=token;
        try{
            if(synth){
                Voice v=voice();if(v==null||tts.setVoice(v)==TextToSpeech.ERROR){toast("Suara yang sesuai belum terpasang.");return;}
                tts.setSpeechRate(slow?.72f:.95f);
                tts.setOnUtteranceProgressListener(new UtteranceProgressListener(){
                    public void onStart(String u){runOnUiThread(()->{if(ticket==token&&started!=null)started.run();});}
                    public void onDone(String u){}
                    public void onError(String u){runOnUiThread(()->{if(ticket==token)toast("Suara perangkat tidak tersedia.");});}
                });
                if(tts.speak(term(c),TextToSpeech.QUEUE_FLUSH,null,"word-"+ticket)==TextToSpeech.ERROR)toast("Suara tidak dapat diputar.");return;
            }
            player=new MediaPlayer();player.setAudioAttributes(new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_MEDIA).setContentType(AudioAttributes.CONTENT_TYPE_SPEECH).build());
            player.setOnErrorListener((mp,a,b)->{if(ticket==token){toast("Audio gagal dimuat. Periksa internet atau lewati soal.");stopAudio();}return true;});
            player.setOnPreparedListener(mp->{if(ticket==token){try{if(slow)mp.setPlaybackParams(new PlaybackParams().setSpeed(.75f));mp.start();if(started!=null)started.run();}catch(Exception err){toast("Gagal memutar audio.");}}});
            JSONObject a=c.getJSONObject("audio");
            String url=a.optString("url");if(a.optString("kind").equals("generated")){
              String file=a.optString("file");if(!file.matches("audio/neural/[a-zA-Z0-9_-]+\\.mp3"))throw new IOException();
              url="https://darfin-bahasa.pages.dev/"+file;
            }else if(!url.startsWith("https://upload.wikimedia.org/"))throw new IOException();
            player.setDataSource(url);
            player.prepareAsync();
        }catch(Exception e){stopAudio();toast("Audio tidak dapat diputar.");}
    }
    void start(String mode,String category){
        round.clear();for(JSONObject c:all()){
            if(!category.isEmpty()&&!topic(c).equals(category))continue;
            if(mode.equals("listen")&&!playable(c))continue;
            if(mode.equals("type")&&!c.optBoolean("typedEligible"))continue;
            if(mode.equals("review")&&!due(c))continue;
            if(mode.equals("retry")&&!prefs.getBoolean("miss."+id(c),false))continue;
            round.add(c);
        }
        if(round.isEmpty()){toast("Belum ada entri untuk latihan ini.");return;}
        Collections.shuffle(round);while(round.size()>8)round.remove(round.size()-1);origin=screen;step=score=combo=0;kind=mode;prepare();navigate("quiz");
    }
    void prepare(){
        selected=null;heard=false;answers.clear();JSONObject c=round.get(step);answers.add(meaning(c));JSONArray picks=c.optJSONArray("picks");
        for(int i=0;i<Math.min(expert?5:3,picks.length());i++)answers.add(picks.optString(i));Collections.shuffle(answers);
    }
    void question(){
        if(step>=round.size()){
            LinearLayout card=panel(GREEN);ImageView image=frog(120,score==round.size()?"finish":"happy");card.addView(image,size(112,112));add(card,text("Latihan selesai",26,WHITE,true),10);
            add(card,text(score+" dari "+round.size()+" benar  ·  +"+score*(expert?15:10)+" XP",16,LIME,true),10);
            action(card,"Kembali ke kelas",LIME,()->go("learn"));
            if(score<round.size())action(page,"Tinjau kesalahan",WHITE,()->{origin="learn";start("retry","");origin="learn";});return;
        }
        JSONObject c=round.get(step);boolean listening=kind.equals("listen");boolean typing=kind.equals("type");
        LinearLayout head=row();flex(head,text((step+1)+" / "+round.size()+"   ·   "+(expert?"Expert":"Mahir")+"   ·   "+combo+" beruntun",14,MUTED,true),0);
        head.addView(button("Keluar",WHITE,()->go(origin)));add(page,head,0);
        ProgressBar bar=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);bar.setMax(round.size());bar.setProgress(step+(selected==null?0:1));add(page,bar,10);
        LinearLayout task=panel(WHITE);
        if(listening){LinearLayout listenRow=row();listenRow.addView(frog(64,"listen"),size(64,64));flex(listenRow,text("Dengarkan audio",18,INK,true),9);add(task,listenRow,0);add(task,text(audioSource(c),12,MUTED,false),6);
            Runnable unlock=()->{heard=true;for(int j=0;j<choices.getChildCount();j++){choices.getChildAt(j).setEnabled(selected==null);choices.getChildAt(j).setAlpha(1f);}};
            playerButton=button("Putar suara",GREEN,()->play(c,!recorded(c),false,unlock));add(task,playerButton,10);
            action(task,"Putar pelan",MINT,()->play(c,!recorded(c),true,unlock));
        }else{add(task,text(topic(c),13,MUTED,true),0);LinearLayout q=row();q.addView(frog(56,selected==null?"think":correct(c,selected)?"happy":"sad"),size(56,56));flex(q,text(term(c),term(c).length()>38?20:27,INK,true),10);add(task,q,8);
            if(!c.optString("variety").isEmpty())add(task,text(c.optString("variety"),13,MUTED,false),6);
            if(playable(c))action(task,"Dengarkan",MINT,()->play(c,!recorded(c),false,null));
        }
        choices=column();add(page,choices,5);int n=0;
        if(typing){
          EditText typed=new EditText(this);typed.setHint("Ketik arti bahasa Indonesia");typed.setTextColor(INK);typed.setHintTextColor(MUTED);typed.setTextSize(16);typed.setPadding(dp(14),dp(14),dp(14),dp(14));typed.setBackground(box(WHITE,14));typed.setSingleLine(true);typed.setText(selected==null?"":selected);typed.setEnabled(selected==null);add(choices,typed,8);
          if(selected==null)action(choices,"Periksa jawaban",GREEN,()->{String value=typed.getText().toString().trim();if(!value.isEmpty()){hideKeyboard();answer(value);}});
        }else for(String item:answers){
            boolean chosen=item.equals(selected),correct=selected!=null&&item.equals(meaning(c));
            Button b=button((char)('A'+n++)+"    "+item,correct?MINT:chosen?0xfffbe4e0:WHITE,()->answer(item));b.setGravity(Gravity.START|Gravity.CENTER_VERTICAL);
            if(selected!=null)b.setEnabled(false);else if(listening&&!heard){b.setEnabled(false);b.setAlpha(.58f);}add(choices,b,8);
        }
        if(selected!=null){boolean good=correct(c,selected);LinearLayout result=panel(good?MINT:WHITE),feedbackRow=row();feedbackRow.addView(frog(76,good?(combo>=3?"combo":"happy"):"sad"),size(76,76));flex(feedbackRow,text(good?(combo>=3?"Kombo "+combo+"!":"Tepat sekali!"):"Belum tepat. Coba lagi!",17,good?GREEN:RED,true),12);add(result,feedbackRow,0);
            add(result,text(term(c)+"  ·  "+meaning(c),16,INK,true),6);add(result,text(source(c),12,MUTED,false),5);
            if(kind.equals("listen"))add(result,text(audioSource(c),13,MUTED,false),7);
            action(result,"Lanjut",GREEN,()->{stopAudio();step++;if(step<round.size())prepare();else prefs.edit().putInt("sessions",prefs.getInt("sessions",0)+1).apply();render();});
            scroll.post(()->scroll.fullScroll(View.FOCUS_DOWN));
        }else if(listening)action(page,"Lewati soal",WHITE,()->answer(""));
    }
    String normalize(String s){return java.text.Normalizer.normalize(s,java.text.Normalizer.Form.NFKC).toLowerCase(Locale.ROOT).replaceAll("[\\p{P}\\s]+"," ").trim();}
    boolean correct(JSONObject c,String value){if(!kind.equals("type"))return meaning(c).equals(value);String typed=normalize(value);if(typed.isEmpty())return false;for(String part:meaning(c).split("\\s+atau\\s+|\\s*/\\s*"))if(normalize(part).equals(typed))return true;return false;}
    void answer(String value){
        if(selected!=null)return;stopAudio();selected=value;JSONObject c=round.get(step);boolean ok=correct(c,value);
        SharedPreferences.Editor change=prefs.edit().putBoolean("miss."+id(c),!ok).putLong("due."+id(c),System.currentTimeMillis()+(ok?86400000L:0L));
        if(ok){score++;combo++;change.putBoolean("know."+id(c),true).putInt("xp",xp()+(expert?15:10));}else combo=0;
        change.apply();render();
    }
    void credits(){
        title("Sumber & privasi");hint("Materi DarfinLingo disimpan bersama aplikasi. Progres dan kata tersimpan tetap di perangkat. Suara sintetis dapat diproses oleh penyedia suara Android.");
        hint("NusaX dan NusaX-Lexicon, Winata dkk. (2023), CC BY-SA. ABVD, Greenhill, Blust & Gray (2008), dan ASJP, CC BY 4.0. Adaptasi arti bahasa Indonesia dan tema oleh DarfinLingo.");
        hint("Rekaman penutur diputar dari Wikimedia Commons. Audio AI berasal dari model bahasa berlisensi. Lihat penutur, berkas dan lisensi di detail kata. Label kelompok Wakatobi mengikuti daftar sumber.");
        action(page,"Daftar sumber lengkap",WHITE,()->open("https://darfin-bahasa.pages.dev/#sources"));
        action(page,"NusaX",WHITE,()->open("https://github.com/IndoNLP/nusax"));
        action(page,"Lisensi CC BY 4.0",WHITE,()->open("https://creativecommons.org/licenses/by/4.0/"));
    }
    @Override protected void onResume(){super.onResume();foreground=true;}
    @Override protected void onPause(){foreground=false;stopAudio();super.onPause();}
    @Override protected void onDestroy(){stopAudio();if(tts!=null)tts.shutdown();handler.removeCallbacksAndMessages(null);super.onDestroy();}
}
