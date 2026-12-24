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
    static final int PAPER=0xfff5f7f2, WHITE=0xffffffff, INK=0xff17352b, MUTED=0xff5c7167,
        GREEN=0xff135a43, MINT=0xffe3f2e8, LIME=0xffd9ef9d, LINE=0xffdce5dc, RED=0xffa33333,
        AMBER=0xfff9edcf, AMBER_INK=0xff79551b, BLUE=0xffe6eef9, BLUE_INK=0xff3c5f91;
    final Handler handler=new Handler(Looper.getMainLooper());
    SharedPreferences prefs;
    LinearLayout root, page, links, header;
    TextView languageLabel;
    View navDivider;
    boolean entering=true, reactionPending=false;
    AppUpdater updater;
    ScrollView scroll;
    JSONArray courses,bundledCourses,pendingCloud;
    boolean cloudLoading,cloudFresh;long cloudChecked;
    AlertDialog languageNewsDialog;
    JSONObject language;
    ArrayList<JSONObject> round=new ArrayList<>();
    ArrayList<String> answers=new ArrayList<>();
    int step, score, combo, token;
    String screen="home", kind="", selected=null, query="", dialect="", origin="learn";
    boolean heard, ready, expert, foreground, savedFilter;
    Voice cachedVoice; String cachedVoiceLang="";
    TextToSpeech tts;
    MediaPlayer player;
    Button playerButton;
    LinearLayout choices;
    int dp(int n){return Math.round(n*getResources().getDisplayMetrics().density);}
    int px(int n){return n<0?n:dp(n);}
    LinearLayout.LayoutParams size(int w,int h){return new LinearLayout.LayoutParams(px(w),px(h));}
    LinearLayout column(){LinearLayout x=new LinearLayout(this);x.setOrientation(LinearLayout.VERTICAL);return x;}
    LinearLayout row(){LinearLayout x=column();x.setOrientation(LinearLayout.HORIZONTAL);x.setBaselineAligned(false);x.setGravity(Gravity.CENTER_VERTICAL);return x;}
    void add(LinearLayout parent,View child,int top){LinearLayout.LayoutParams l=size(-1,-2);l.topMargin=dp(top);parent.addView(child,l);}
    void flex(LinearLayout parent,View child,int gap){LinearLayout.LayoutParams l=size(0,-2);l.weight=1;l.leftMargin=dp(gap);parent.addView(child,l);}
    GradientDrawable box(int color,int radius){GradientDrawable x=new GradientDrawable();x.setColor(color);x.setCornerRadius(dp(radius));if(color==WHITE)x.setStroke(dp(1),LINE);return x;}
    GradientDrawable heroGradient(){GradientDrawable x=new GradientDrawable(GradientDrawable.Orientation.TL_BR,new int[]{0xff0e4d3c,0xff24775a});x.setCornerRadius(dp(24));return x;}
    LinearLayout panel(int bg){LinearLayout c=column();c.setPadding(dp(16),dp(16),dp(16),dp(16));c.setBackground(box(bg,20));add(page,c,12);return c;}
    TextView text(String value,int sp,int color,boolean bold){TextView t=new TextView(this);t.setText(value);t.setTextSize(sp);t.setTextColor(color);t.setTypeface(Typeface.create(bold?"sans-serif-medium":"sans-serif",Typeface.NORMAL));t.setLineSpacing(dp(2),1);t.setIncludeFontPadding(false);return t;}
    TextView strong(String value,int sp,int color){TextView t=text(value,sp,color,true);t.setTypeface(Typeface.create("sans-serif",Typeface.BOLD));return t;}
    void title(String label){add(page,strong(label,27,INK),10);}
    void hint(String label){add(page,text(label,14,MUTED,false),6);}
    boolean motion(){return ValueAnimator.areAnimatorsEnabled();}
    ImageView icon(String glyph,int color,int dim){ImageView i=new ImageView(this);i.setImageDrawable(new UiIcon(glyph,color,dp(dim)));i.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);i.setScaleType(ImageView.ScaleType.CENTER);return i;}
    LinearLayout iconBadge(String glyph,int bg,int color,int dim){LinearLayout a=row();a.setGravity(Gravity.CENTER);a.setBackground(box(bg,12));a.addView(icon(glyph,color,dim),size(-1,-1));return a;}
    void touch(View view,Runnable action,int color){
        view.setClickable(true);view.setFocusable(true);view.setOnClickListener(v->action.run());
        view.setForeground(new RippleDrawable(android.content.res.ColorStateList.valueOf(color),null,box(WHITE,14)));
        view.setOnTouchListener((v,e)->{if(motion()&&v.isEnabled()){int a=e.getActionMasked();if(a==MotionEvent.ACTION_DOWN)v.animate().scaleX(.975f).scaleY(.975f).setDuration(85).start(); else if(a==MotionEvent.ACTION_UP||a==MotionEvent.ACTION_CANCEL)v.animate().scaleX(1).scaleY(1).setDuration(160).setInterpolator(new android.view.animation.DecelerateInterpolator()).start();}return false;});
    }
    Button button(String label,int bg,Runnable action){return button(label,bg,"",action);}
    Button button(String label,int bg,String glyph,Runnable action){
        int fg=bg==GREEN?WHITE:INK;
        // Keep the icon next to the centered label, including when text wraps.
        Button b=glyph.isEmpty()?new Button(this):new Button(this){
            final UiIcon symbol=new UiIcon(glyph,fg,dp(18));
            @Override protected void onDraw(Canvas canvas){
                super.onDraw(canvas);
                Layout layout=getLayout();if(layout==null||layout.getLineCount()==0)return;
                float left=layout.getLineLeft(0);
                for(int i=1;i<layout.getLineCount();i++)left=Math.min(left,layout.getLineLeft(i));
                canvas.save();
                canvas.translate(getPaddingLeft()+left-dp(26),(getHeight()-dp(18))/2f);
                symbol.draw(canvas);canvas.restore();
            }
        };
        b.setIncludeFontPadding(false);b.setText(label);b.setAllCaps(false);b.setTextSize(14);b.setTextColor(fg);b.setTypeface(Typeface.create("sans-serif-medium",Typeface.NORMAL));b.setMinHeight(dp(48));b.setMinimumHeight(dp(48));b.setMinWidth(0);b.setMinimumWidth(0);b.setPadding(dp(glyph.isEmpty()?12:38),dp(11),dp(12),dp(11));b.setGravity(Gravity.CENTER);b.setStateListAnimator(null);
        b.setBackground(box(bg,14));

        touch(b,action,bg==GREEN?0x30ffffff:0x24238258);return b;
    }
    void action(LinearLayout parent,String label,int color,Runnable click){add(parent,button(label,color,click),10);}
    void action(LinearLayout parent,String label,int color,String glyph,Runnable click){add(parent,button(label,color,glyph,click),10);}
    void reveal(View v,int index){if(!motion())return;v.setAlpha(0);v.setTranslationY(dp(9));v.animate().alpha(1).translationY(0).setStartDelay(Math.min(index,4)*32L).setDuration(230).setInterpolator(new android.view.animation.DecelerateInterpolator()).start();}
    void section(String heading,String sub){add(page,strong(heading,19,INK),22);if(!sub.isEmpty())hint(sub);}
    LinearLayout tile(String glyph,String heading,String detail,int tint,int fg,Runnable click){
        LinearLayout v=column();v.setPadding(dp(14),dp(13),dp(14),dp(14));v.setBackground(box(WHITE,18));
        LinearLayout badge=iconBadge(glyph,tint,fg,21);v.addView(badge,size(40,40));
        add(v,strong(heading,15,INK),12);add(v,text(detail,12,MUTED,false),4);
        touch(v,click,0x20238258);return v;
    }
    void pair(LinearLayout parent,View a,View b){
        if(getResources().getConfiguration().fontScale>1.25f||getResources().getConfiguration().screenWidthDp<335){add(parent,a,10);add(parent,b,10);return;}
        LinearLayout r=row();r.setGravity(Gravity.TOP);LinearLayout.LayoutParams first=new LinearLayout.LayoutParams(0,-1,1),second=new LinearLayout.LayoutParams(0,-1,1);second.leftMargin=dp(10);r.addView(a,first);r.addView(b,second);add(parent,r,10);
    }
    LinearLayout listCard(String glyph,String heading,String detail,int tint,int fg,Runnable click){
        LinearLayout l=row();l.setPadding(dp(13),dp(12),dp(13),dp(12));l.setBackground(box(WHITE,16));l.addView(iconBadge(glyph,tint,fg,21),size(43,43));
        LinearLayout copy=column();add(copy,text(heading,15,INK,true),0);if(!detail.isEmpty())add(copy,text(detail,12,MUTED,false),4);flex(l,copy,12);l.addView(icon("chevron",MUTED,18),size(24,24));touch(l,click,0x22238258);return l;
    }
    void progress(LinearLayout parent,int total,int value,int top,boolean dark){
        ProgressBar b=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);
        GradientDrawable track=box(dark?0xff467e68:0xffdfe9df,8),fill=box(dark?LIME:0xff45a574,8);
        ClipDrawable clip=new ClipDrawable(fill,Gravity.LEFT,ClipDrawable.HORIZONTAL);
        LayerDrawable layers=new LayerDrawable(new Drawable[]{track,clip});layers.setId(0,android.R.id.background);layers.setId(1,android.R.id.progress);
        b.setProgressDrawable(layers);b.setMax(Math.max(total,1));b.setContentDescription("Progres "+(total==0?0:100*value/total)+" persen");
        LinearLayout.LayoutParams lp=size(-1,8);lp.topMargin=dp(top);parent.addView(b,lp);
        if(motion()&&value>0)b.post(()->b.setProgress(value,true));else b.setProgress(value);
    }
    int learned(){int n=0;for(JSONObject c:all())if(prefs.getBoolean("know."+id(c),false))n++;return n;}
    int missed(){int n=0;for(JSONObject c:all())if(prefs.getBoolean("miss."+id(c),false))n++;return n;}
    int dueCount(){int n=0;for(JSONObject c:all())if(due(c))n++;return n;}
    int audioCount(){Voice v=voice();int n=0;for(JSONObject c:all())if(recorded(c)||v!=null)n++;return n;}
    String progressText(int done,int total){return done+" dari "+total+" kata dipelajari";}

    ImageView frog(int width){return frog(width,"idle");}
    ImageView frog(int width,String mood){
        ImageView f=new ImageView(this);int res=R.drawable.wowo;
        switch(mood){case "happy":res=R.drawable.wowo_happy;break;case "sad":res=R.drawable.wowo_sad;break;case "combo":res=R.drawable.wowo_combo;break;case "listen":res=R.drawable.wowo_listen;break;case "think":res=R.drawable.wowo_think;break;case "finish":res=R.drawable.wowo_finish;break;}
        f.setImageResource(res);f.setAdjustViewBounds(true);f.setMaxWidth(dp(width));f.setContentDescription("Wowo");
        if(motion())f.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener(){
          AnimatorSet one; ObjectAnimator idle;
          public void onViewAttachedToWindow(View v){
            f.setPivotY(f.getHeight()>0?f.getHeight()*.86f:dp(width)*.84f);
            boolean sad=mood.equals("sad"),celebrate=mood.equals("happy")||mood.equals("combo")||mood.equals("finish");
            if(sad||celebrate){
                float hop=-dp(mood.equals("combo")||mood.equals("finish")?17:12);
                one=new AnimatorSet();
                if(celebrate)one.playTogether(
                    ObjectAnimator.ofFloat(f,"translationY",0,dp(3),hop,dp(1),-dp(3),0),
                    ObjectAnimator.ofFloat(f,"rotation",0,0,-5,3,-1,0),
                    ObjectAnimator.ofFloat(f,"scaleX",1,1.08f,.98f,1.05f,1,1),
                    ObjectAnimator.ofFloat(f,"scaleY",1,.92f,1.08f,.96f,1.02f,1));
                else one.playTogether(
                    ObjectAnimator.ofFloat(f,"translationY",0,dp(4),dp(2),0),
                    ObjectAnimator.ofFloat(f,"rotation",0,-6,3,0),
                    ObjectAnimator.ofFloat(f,"scaleX",1,.97f,1,1),
                    ObjectAnimator.ofFloat(f,"scaleY",1,.98f,1,1));
                one.setInterpolator(new android.view.animation.AccelerateDecelerateInterpolator());one.setDuration(celebrate?760:670);one.start();
            }
            if(width>=56&&(mood.equals("idle")||mood.equals("think")||mood.equals("listen")||celebrate)){
              idle=ObjectAnimator.ofFloat(f,"translationY",0,-dp(width>=90?5:3),0);idle.setStartDelay(celebrate?850:100);idle.setDuration(mood.equals("listen")?1700:2800);idle.setRepeatCount(width>=90?4:2);idle.setInterpolator(new android.view.animation.AccelerateDecelerateInterpolator());idle.start();
            }
          }
          public void onViewDetachedFromWindow(View v){if(one!=null)one.cancel();if(idle!=null)idle.cancel();f.setTranslationY(0);f.setRotation(0);f.setScaleX(1);f.setScaleY(1);}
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
        case "studio":return "DarfinLingo Studio · "+c.optString("variety");
        default:return "DarfinLingo";}}
    List<JSONObject> all(){JSONArray arr=language.optJSONArray("items");ArrayList<JSONObject> items=new ArrayList<>();for(int i=0;i<arr.length();i++){JSONObject x=arr.optJSONObject(i);if(dialect.isEmpty()||dialect.equals(x.optString("variety")))items.add(x);}return items;}
    @Override public void onCreate(Bundle state){
        super.onCreate(state);prefs=getSharedPreferences("darfinlingo",MODE_PRIVATE);updater=new AppUpdater(this);expert=prefs.getBoolean("expert",true);
        root=column();root.setBackgroundColor(PAPER);root.setFitsSystemWindows(true);setContentView(root);
        getWindow().setStatusBarColor(PAPER);getWindow().setNavigationBarColor(WHITE);
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR|View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
        boolean compact=getResources().getConfiguration().screenWidthDp<370||getResources().getConfiguration().fontScale>1.2f;
        header=row();header.setPadding(dp(compact?10:16),dp(8),dp(8),dp(8));
        if(!compact)header.addView(frog(32),size(36,36));TextView brand=strong("DarfinLingo",compact?17:20,INK);brand.setSingleLine();brand.setEllipsize(TextUtils.TruncateAt.END);flex(header,brand,compact?0:8);
        LinearLayout select=row();select.setMinimumHeight(dp(48));select.setGravity(Gravity.CENTER);select.setPadding(dp(9),dp(9),dp(9),dp(9));select.setBackground(box(MINT,14));select.addView(icon("globe",GREEN,17),size(20,20));languageLabel=text("Bahasa",12,GREEN,true);languageLabel.setSingleLine();languageLabel.setEllipsize(TextUtils.TruncateAt.END);languageLabel.setMaxWidth(dp(compact?65:88));LinearLayout.LayoutParams langParams=size(-2,-2);langParams.leftMargin=dp(4);select.addView(languageLabel,langParams);select.addView(icon("down",GREEN,14),size(17,20));select.setContentDescription("Ganti bahasa");touch(select,()->{if(language!=null)go("catalog");},0x223e7d54);header.addView(select,size(-2,-2));
        LinearLayout info=iconBadge("info",PAPER,MUTED,21);info.setContentDescription("Sumber dan privasi");touch(info,()->{if(language!=null)go("credits");},0x22238258);LinearLayout.LayoutParams ip=size(48,48);ip.leftMargin=dp(3);header.addView(info,ip);root.addView(header,size(-1,-2));
        scroll=new ScrollView(this);scroll.setFillViewport(false);scroll.setVerticalScrollBarEnabled(false);scroll.setClipToPadding(false);root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));page=column();page.setClipChildren(false);scroll.addView(page,new ScrollView.LayoutParams(-1,-2));
        navDivider=new View(this);navDivider.setBackgroundColor(LINE);root.addView(navDivider,new LinearLayout.LayoutParams(-1,dp(1)));
        links=row();links.setBackgroundColor(WHITE);links.setPadding(dp(6),dp(6),dp(6),dp(7));links.setGravity(Gravity.CENTER);root.addView(links,size(-1,-2));
        scroll.addOnLayoutChangeListener((v,l,t,r,b,ol,ot,or,ob)->{int pad=Math.max(dp(16),(r-l-dp(660))/2);if(page.getPaddingLeft()!=pad)page.setPadding(pad,dp(4),pad,dp(24));});
        title("Membuka materi…");
        tts=new TextToSpeech(this,status->{ready=status==TextToSpeech.SUCCESS;});
        new Thread(()->{
            try(InputStream in=getAssets().open("lessons.json");ByteArrayOutputStream output=new ByteArrayOutputStream()){
                byte[] buf=new byte[16384];int n;while((n=in.read(buf))!=-1)output.write(buf,0,n);
                JSONArray data=new JSONArray(new String(output.toByteArray(),StandardCharsets.UTF_8));
                JSONArray merged=CloudCatalog.merge(data,CloudCatalog.cached(this));
                runOnUiThread(()->{if(isDestroyed())return;bundledCourses=data;applyCatalog(merged);render();refreshCloud(true);});
            }catch(Exception ex){runOnUiThread(()->{page.removeAllViews();title("Materi tidak dapat dibuka");hint("Tutup lalu buka kembali aplikasi.");});}
        }).start();
    }
    void applyCatalog(JSONArray merged){
        courses=merged;String wanted=prefs.getString("language","en");JSONObject next=merged.optJSONObject(0);
        for(int i=0;i<merged.length();i++){JSONObject x=merged.optJSONObject(i);if(x!=null&&id(x).equals(wanted)){next=x;break;}}
        if(language!=null&&!id(language).equals(id(next)))dialect="";
        language=next;
    }
    void refreshCloud(boolean force){
        if(bundledCourses==null||cloudLoading||(!force&&System.currentTimeMillis()-cloudChecked<30000))return;
        cloudLoading=true;cloudChecked=System.currentTimeMillis();
        final JSONArray base=bundledCourses;
        new Thread(()->{try{
            JSONArray updated=CloudCatalog.merge(base,CloudCatalog.fetch(this));
            runOnUiThread(()->{cloudLoading=false;if(isDestroyed())return;
                cloudFresh=true;
                if(screen.equals("quiz")){pendingCloud=updated;return;}
                applyCatalog(updated);render();maybeLanguageNews();
            });
        }catch(Exception e){runOnUiThread(()->cloudLoading=false);}}).start();
    }
    void go(String target){
        if(screen.equals("quiz")&&step<round.size()){AlertDialog dialog=new AlertDialog.Builder(this).setTitle("Akhiri latihan?").setMessage("XP yang kamu peroleh tetap tersimpan.").setNegativeButton("Lanjutkan",null).setPositiveButton("Akhiri sesi",(d,w)->navigate(target)).create();dialog.show();dialog.getButton(AlertDialog.BUTTON_NEGATIVE).setAllCaps(false);dialog.getButton(AlertDialog.BUTTON_POSITIVE).setAllCaps(false);return;}
        navigate(target);
    }
    void navigate(String target){stopAudio();entering=!screen.equals(target)||target.equals("quiz");screen=target;query="";savedFilter=false;if(!screen.equals("quiz")&&pendingCloud!=null){applyCatalog(pendingCloud);pendingCloud=null;}hideKeyboard();render();if(target.equals("catalog")||target.equals("home")){refreshCloud(false);maybeLanguageNews();}}
    /** Announce each validated Studio course ID once; never interrupt a lesson. */
    void maybeLanguageNews(){
        if(!foreground||!cloudFresh||courses==null||isFinishing()||isDestroyed()||!hasWindowFocus()
            ||!(screen.equals("home")||screen.equals("catalog"))||languageNewsDialog!=null)return;
        Set<String> seen=new HashSet<>(prefs.getStringSet("news.seen.v1",Collections.emptySet()));
        ArrayList<String> names=new ArrayList<>();
        for(int i=0;i<courses.length();i++){
            JSONObject course=courses.optJSONObject(i);if(course==null)continue;
            String cid=id(course);
            if(cid.startsWith("studio-")&&CloudCatalog.uuid(cid.substring(7))&&seen.add(cid))names.add(course.optString("name"));
        }
        if(names.isEmpty())return;
        LinearLayout body=column();body.setPadding(dp(22),dp(16),dp(22),dp(4));
        body.setGravity(Gravity.CENTER_HORIZONTAL);
        body.addView(frog(112,"happy"),size(112,112));
        TextView title=strong(names.size()==1?"Bahasa baru hadir!":names.size()+" bahasa baru hadir!",24,INK);
        title.setGravity(Gravity.CENTER);add(body,title,8);
        TextView message=text("Wowo punya kelas baru untukmu. Yuk, kenali bahasa berikut!",14,MUTED,false);
        message.setGravity(Gravity.CENTER);add(body,message,8);
        ScrollView listScroll=new ScrollView(this);listScroll.setFillViewport(false);
        LinearLayout list=column();
        for(String name:names){TextView item=strong(name,16,INK);item.setPadding(dp(14),dp(10),dp(14),dp(10));item.setBackground(box(MINT,12));add(list,item,6);}
        listScroll.addView(list,new ScrollView.LayoutParams(-1,-2));
        LinearLayout.LayoutParams lp=size(-1,names.size()>3?156:-2);lp.topMargin=dp(12);body.addView(listScroll,lp);
        // Save before presenting, so rotation, Back, or force-close cannot repeat the news.
        if(!prefs.edit().putStringSet("news.seen.v1",seen).commit())return;
        AlertDialog dialog=new AlertDialog.Builder(this).setView(body)
            .setNegativeButton("Nanti saja",null)
            .setPositiveButton("Lihat bahasa",(d,w)->navigate("catalog")).create();
        languageNewsDialog=dialog;
        dialog.setOnDismissListener(d->languageNewsDialog=null);
        dialog.show();
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setAllCaps(false);
        dialog.getButton(AlertDialog.BUTTON_NEGATIVE).setAllCaps(false);
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setTextColor(GREEN);
        dialog.getButton(AlertDialog.BUTTON_NEGATIVE).setTextColor(MUTED);
    }
    @Override public void onWindowFocusChanged(boolean focused){super.onWindowFocusChanged(focused);if(focused&&prefs!=null)handler.post(this::maybeLanguageNews);}
    void hideKeyboard(){((InputMethodManager)getSystemService(INPUT_METHOD_SERVICE)).hideSoftInputFromWindow(root.getWindowToken(),0);}
    @Override public void onBackPressed(){if(language==null||screen.equals("home"))super.onBackPressed();else go(screen.equals("quiz")?origin:"home");}
    @Override public void onConfigurationChanged(Configuration config){super.onConfigurationChanged(config);if(language!=null&&!screen.equals("quiz")){entering=false;render();}}
    void render(){
        if(language==null)return;page.animate().cancel();page.setAlpha(1);page.setTranslationY(0);page.removeAllViews();links.removeAllViews();scroll.scrollTo(0,0);
        boolean quiz=screen.equals("quiz");links.setVisibility(quiz?View.GONE:View.VISIBLE);navDivider.setVisibility(quiz?View.GONE:View.VISIBLE);header.setVisibility(quiz?View.GONE:View.VISIBLE);
        languageLabel.setText(name());
        String[] labels={"Beranda","Belajar","Kamus","Audio"},dest={"home","learn","dict","audio"},glyphs={"home","book","search","headphones"};
        for(int i=0;i<labels.length;i++){
            final String route=dest[i];boolean active=screen.equals(route);LinearLayout nav=column();nav.setPadding(dp(2),dp(3),dp(2),dp(4));nav.setGravity(Gravity.CENTER);nav.setContentDescription(labels[i]);nav.setSelected(active);
            LinearLayout badge=iconBadge(glyphs[i],active?MINT:WHITE,active?GREEN:MUTED,23);badge.setBackground(active?box(MINT,16):null);nav.addView(badge,size(56,32));if(active&&entering&&motion()){badge.setScaleX(.84f);badge.setScaleY(.84f);badge.animate().scaleX(1).scaleY(1).setDuration(210).setInterpolator(new android.view.animation.DecelerateInterpolator()).start();}
            TextView label=text(labels[i],11,active?GREEN:MUTED,active);label.setGravity(Gravity.CENTER);label.setMaxLines(1);label.setAutoSizeTextTypeUniformWithConfiguration(10,13,1,android.util.TypedValue.COMPLEX_UNIT_SP);add(nav,label,4);touch(nav,()->{if(!screen.equals(route))go(route);},0x22238258);flex(links,nav,0);
        }
        switch(screen){case "catalog":catalog();break;case "learn":learn();break;case "dict":dictionary(false);break;case "audio":dictionary(true);break;case "quiz":question();break;case "credits":credits();break;default:home();}
        if(entering&&motion()){for(int i=0;i<Math.min(6,page.getChildCount());i++)reveal(page.getChildAt(i),i);}
        entering=false;
    }
    LinearLayout stat(String glyph,String value,String label,int tint,int fg){
        LinearLayout box=column();box.setPadding(dp(11),dp(12),dp(10),dp(11));box.setBackground(box(WHITE,16));
        box.addView(iconBadge(glyph,tint,fg,18),size(30,30));add(box,strong(value,20,INK),8);add(box,text(label,11,MUTED,false),4);return box;
    }
    void home(){
        add(page,strong("Halo, pembelajar!",25,INK),8);
        LinearLayout updateSlot=column();add(page,updateSlot,8);updater.attachHome(updateSlot);
        int done=learned(),total=all().size();
        LinearLayout hero=panel(GREEN),line=row(),copy=column();hero.setBackground(heroGradient());hero.setClipChildren(false);hero.setPadding(dp(17),dp(16),dp(17),dp(16));
        TextView eyebrow=text("KELAS AKTIF",10,LIME,true);eyebrow.setLetterSpacing(.09f);add(copy,eyebrow,0);add(copy,strong(name(),28,WHITE),7);add(copy,text(language.optString("native"),14,0xffe0f0e5,false),5);
        flex(line,copy,0);int frogSize=getResources().getConfiguration().screenWidthDp<350?84:98;line.addView(frog(frogSize,"happy"),size(frogSize,frogSize));add(hero,line,0);
        LinearLayout courseProgress=row();flex(courseProgress,text(done+" / "+total+" kata dipelajari",12,0xffe5f2e9,true),0);courseProgress.addView(text((total==0?0:100*done/total)+"%",12,LIME,true));add(hero,courseProgress,5);progress(hero,total,done,6,true);
        action(hero,"Mulai belajar",LIME,"arrow",()->go("learn"));
        LinearLayout stats=row();stats.setGravity(Gravity.TOP);flex(stats,stat("bolt",String.valueOf(xp()),"Total XP",AMBER,AMBER_INK),0);flex(stats,stat("trophy",String.valueOf(prefs.getInt("sessions",0)),"Sesi selesai",MINT,GREEN),8);flex(stats,stat("target",String.valueOf(done),"Dipelajari",BLUE,BLUE_INK),8);add(page,stats,12);
        section("Latihan cepat","");
        pair(page,tile("bolt",expert?"Kuis Expert":"Kuis Mahir","8 soal pilihan ganda",AMBER,AMBER_INK,()->start("quiz","")),tile("headphones","Listening",audioCount()+" kata bersuara",MINT,GREEN,()->go("audio")));
        pair(page,tile("keyboard","Ketik arti","Ingat tanpa bantuan",BLUE,BLUE_INK,()->start("type","")),tile("repeat","Ulangi kata",(missed()+dueCount()>0?"Ada kata untuk diulang":"Perkuat ingatan"),MINT,GREEN,()->{if(missed()>0)start("retry","");else if(dueCount()>0)start("review","");else go("learn");}));
        add(page,listCard("globe","Jelajahi "+courses.length()+" bahasa","Dunia dan Nusantara",MINT,GREEN,()->go("catalog")),18);
    }

    EditText search(String placeholder,Runnable update){
        EditText e=new EditText(this);e.setSingleLine(true);e.setHint(placeholder);e.setTextColor(INK);e.setHintTextColor(MUTED);e.setTextSize(16);e.setBackground(box(WHITE,14));e.setPadding(dp(14),dp(13),dp(14),dp(13));e.setCompoundDrawablesRelativeWithIntrinsicBounds(new UiIcon("search",MUTED,dp(20)),null,null,null);e.setCompoundDrawablePadding(dp(10));e.setText(query);e.setSelection(query.length());
        e.addTextChangedListener(new TextWatcher(){public void beforeTextChanged(CharSequence s,int a,int b,int c){}public void afterTextChanged(Editable e){}public void onTextChanged(CharSequence s,int a,int b,int c){query=s.toString().trim().toLowerCase(Locale.ROOT);update.run();}});add(page,e,14);return e;
    }
    boolean contains(String s){return s.toLowerCase(Locale.ROOT).contains(query);}
    void catalog(){
        title("Pilih bahasa");hint(courses.length()+" bahasa untuk dijelajahi");LinearLayout list=column();Runnable refresh=()->{
            list.removeAllViews();for(int i=0;i<courses.length();i++){JSONObject c=courses.optJSONObject(i);
                if(!contains(c.optString("name")+" "+c.optString("native")))continue;
                boolean active=c==language;LinearLayout line=row();line.setPadding(dp(13),dp(12),dp(13),dp(12));line.setBackground(box(active?MINT:WHITE,17));
                TextView glyph=strong(c.optString("glyph",c.optString("id").toUpperCase(Locale.ROOT)),18,active?GREEN:BLUE_INK);glyph.setGravity(Gravity.CENTER);glyph.setBackground(box(active?WHITE:BLUE,12));line.addView(glyph,size(46,46));
                LinearLayout copy=column();add(copy,strong(c.optString("name"),16,INK),0);add(copy,text(c.optString("native")+"  ·  "+c.optJSONArray("items").length()+" entri",12,MUTED,false),4);flex(line,copy,12);
                line.addView(icon(active?"check":"chevron",active?GREEN:MUTED,20),size(24,24));
                touch(line,()->{language=c;dialect="";prefs.edit().putString("language",id(c)).apply();go("learn");},0x22238258);add(list,line,8);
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
        title("Belajar "+name());hint("Kuasai kosakata satu topik setiap hari.");varieties();
        int done=learned(),total=all().size();
        LinearLayout lesson=panel(GREEN);lesson.setBackground(heroGradient());LinearLayout line=row(),copy=column();
        add(copy,text("PROGRES BELAJAR",10,LIME,true),0);add(copy,strong((total==0?0:100*done/total)+"% selesai",25,WHITE),6);add(copy,text(done+" / "+total+" kata",13,0xffdef0e3,false),5);flex(line,copy,0);line.addView(frog(85,"happy"),size(85,85));add(lesson,line,0);progress(lesson,total,done,8,true);
        LinearLayout options=panel(WHITE);add(options,strong("Tingkat kesulitan",16,INK),0);
        LinearLayout r=row();for(boolean value:new boolean[]{false,true})flex(r,button(value?"Expert":"Mahir",value==expert?GREEN:MINT,value?"bolt":"target",()->{entering=false;expert=value;prefs.edit().putBoolean("expert",expert).apply();render();}),value?8:0);add(options,r,12);
        add(options,text(expert?"Enam pilihan dengan makna berdekatan.":"Empat pilihan dalam tema yang serupa.",12,MUTED,false),8);
        action(options,"Mulai kuis",GREEN,"arrow",()->start("quiz",""));
        section("Mode latihan","Berlatih mendengar dan mengingat.");
        pair(page,tile("headphones","Listening",audioCount()+" entri bersuara",MINT,GREEN,()->go("audio")),tile("keyboard","Ketik terjemahan","Tulis arti dalam bahasa Indonesia",BLUE,BLUE_INK,()->start("type","")));
        if(missed()>0)add(page,listCard("repeat","Tinjau kesalahan",missed()+" kata perlu latihan lagi",AMBER,AMBER_INK,()->start("retry","")),11);
        if(dueCount()>0)add(page,listCard("clock","Ulangi kata terjadwal",dueCount()+" kata siap diulang",MINT,GREEN,()->start("review","")),11);
        section("Jalur belajar","Ikuti pelajaran satu per satu, delapan kata setiap sesi.");
        Map<String,ArrayList<JSONObject>> units=new LinkedHashMap<>();
        for(JSONObject c:all()){String t=topic(c);ArrayList<JSONObject> list=units.get(t);if(list==null){list=new ArrayList<>();units.put(t,list);}list.add(c);}
        for(Map.Entry<String,ArrayList<JSONObject>> e:units.entrySet())pathUnit(e.getKey(),e.getValue());
    }

    void pathLine(){
        View line=new View(this);line.setBackgroundColor(LINE);LinearLayout.LayoutParams lp=size(3,14);lp.leftMargin=dp(26);page.addView(line,lp);
    }

    void pathUnit(String topic,ArrayList<JSONObject> words){
        int size=8,chunks=(words.size()+size-1)/size;
        int[] known=new int[chunks];
        for(int i=0;i<words.size();i++)if(prefs.getBoolean("know."+id(words.get(i)),false))known[i/size]++;
        int current=-1;
        for(int i=0;i<chunks;i++){int len=Math.min(size,words.size()-i*size);if(known[i]<len){current=i;break;}}
        boolean allDone=current==-1;
        LinearLayout head=panel(WHITE);LinearLayout top=row();top.addView(iconBadge("book",MINT,GREEN,20),size(40,40));
        LinearLayout copy=column();add(copy,strong(topic,16,INK),0);int totalKnown=0;for(int n:known)totalKnown+=n;
        add(copy,text(totalKnown+" / "+words.size()+" kata",12,MUTED,false),3);flex(top,copy,10);
        head.addView(top,size(-1,-2));progress(head,words.size(),totalKnown,8,false);
        for(int i=0;i<chunks;i++){
            if(i>0)pathLine();
            int len=Math.min(size,words.size()-i*size);boolean done=known[i]==len,locked=!done&&i!=current;
            pathNode(topic,i,known[i],len,done,locked);
        }
        pathLine();
        LinearLayout check=row();check.setGravity(Gravity.CENTER_VERTICAL);check.setPadding(dp(4),dp(4),dp(4),dp(4));
        LinearLayout trophy=column();trophy.setGravity(Gravity.CENTER);trophy.setBackground(box(allDone?AMBER:PAPER,24));
        trophy.addView(icon("trophy",allDone?AMBER_INK:MUTED,20),size(24,24));check.addView(trophy,size(44,44));
        LinearLayout checkCopy=column();add(checkCopy,strong("Kuis topik",14,allDone?INK:MUTED),0);
        add(checkCopy,text(allDone?"Uji campuran materi topik ini":"Selesaikan semua pelajaran dulu",11,MUTED,false),3);flex(check,checkCopy,12);
        check.setContentDescription("Kuis topik "+topic);if(allDone)touch(check,()->start("quiz",topic),0x22238258);else check.setAlpha(.7f);
        add(page,check,4);reveal(check,chunks);
    }

    void pathNode(String topic,int index,int known,int total,boolean done,boolean locked){
        LinearLayout line=row();line.setGravity(Gravity.CENTER_VERTICAL);line.setPadding(dp(4),dp(4),dp(4),dp(4));
        LinearLayout badge=column();badge.setGravity(Gravity.CENTER);badge.setBackground(box(done?GREEN:locked?PAPER:MINT,24));
        badge.addView(icon(done?"check":locked?"lock":"play",done?WHITE:locked?MUTED:GREEN,19),size(23,23));
        line.addView(badge,size(44,44));
        LinearLayout copy=column();add(copy,strong("Pelajaran "+(index+1),14,done?GREEN:locked?MUTED:INK),0);
        add(copy,text(done?"Selesai · ulangi":locked?"Selesaikan pelajaran sebelumnya":known+" / "+total+" kata",11,MUTED,false),3);flex(line,copy,12);
        line.setContentDescription("Pelajaran "+(index+1)+" "+topic);
        if(locked)line.setAlpha(.7f);else touch(line,()->startLesson(topic,index),0x22238258);
        add(page,line,4);reveal(line,Math.min(index,6));
    }

    void startLesson(String category,int index){
        round.clear();
        for(JSONObject c:all())if(topic(c).equals(category))round.add(c);
        int from=index*8;
        if(from>=round.size()){toast("Pelajaran ini belum tersedia.");return;}
        round=new ArrayList<>(round.subList(from,Math.min(round.size(),from+8)));
        launch("quiz");
    }

    String topic(JSONObject c){
        String label=c.optString("category");if(!label.isEmpty())return label;
        int slot=c.optInt("topic",-1);
        if(slot>=0){if(!language.optString("group").equals("Dunia"))return slot==0?"Ungkapan dasar":"Angka & waktu";String[] names={"Sapaan & sopan santun","Perkenalan","Kebutuhan sehari-hari","Angka & waktu"};if(slot<names.length)return names[slot];}
        return c.optString("source").equals("nusax")?"Kalimat dalam konteks":"Ungkapan dasar";
    }
    boolean recorded(JSONObject c){return c.has("audio");}
    boolean playable(JSONObject c){return recorded(c)||voice()!=null;}
    boolean due(JSONObject c){return prefs.contains("due."+id(c))&&prefs.getLong("due."+id(c),Long.MAX_VALUE)<=System.currentTimeMillis();}
    String studioCredit(JSONObject c){
        JSONObject a=c.optJSONObject("audio");
        if(a==null||!a.optBoolean("studio")||!"Nusantara".equals(language.optString("group")))return "";
        String who=a.optString("speaker","").trim();
        return who.isEmpty()||who.equals("Penutur")?"":"Suara oleh "+who;
    }
    void addCredit(LinearLayout parent,JSONObject c){
        String credit=studioCredit(c);
        if(!credit.isEmpty())add(parent,text(credit,12,GREEN,false),6);
    }
    String audioSource(JSONObject c){JSONObject a=c.optJSONObject("audio");
        if(a!=null&&a.optBoolean("studio")){
            String credit=studioCredit(c),accent=a.optString("accent","");
            return (credit.isEmpty()?"Rekaman penutur":credit)+(accent.isEmpty()?"":" · "+accent);
        }
        if(a!=null)return a.optString("kind").equals("generated")?"Suara AI · "+a.optString("model")+" · "+a.optString("license"):a.optString("speaker")+" · "+a.optString("accent","Wikimedia Commons")+" · "+a.optString("license");return "Suara sintetis perangkat";}
    Voice voice(){
        if(!ready||!language.optString("group").equals("Dunia"))return null;
        if(cachedVoiceLang.equals(id(language)))return cachedVoice;
        Locale want=Locale.forLanguageTag(language.optString("locale"));Set<Voice> voices=tts.getVoices();if(voices==null)return null;
        Voice best=null;for(Voice v:voices){Locale l=v.getLocale();if(l.getLanguage().equals(want.getLanguage())&&(want.getCountry().isEmpty()||want.getCountry().equals(l.getCountry()))&&(best==null||v.getQuality()>best.getQuality()))best=v;}cachedVoice=best;cachedVoiceLang=id(language);return best;
    }
    void dictionary(boolean audio){
        title((audio?"Audio · ":"Kamus · ")+name());varieties();
        int count=audioCount();
        if(audio){
            LinearLayout card=panel(GREEN);card.setBackground(heroGradient());LinearLayout line=row();LinearLayout copy=column();add(copy,strong("Latihan listening",21,WHITE),0);add(copy,text(count+" dari "+all().size()+" entri dengan audio",13,0xffd9eee2,false),8);flex(line,copy,0);line.addView(frog(83,"listen"),size(83,83));add(card,line,0);
            if(count>0){action(card,"Mulai listening",LIME,"headphones",()->start("listen",""));hint("Audio daring memerlukan internet.");}
            else{add(card,text("Belum ada suara yang sesuai untuk bahasa ini.",13,WHITE,false),10);action(card,"Belajar kosakata",LIME,"book",()->go("learn"));return;}
        }else{
            hint("Cari arti, dengarkan, atau simpan kata favorit.");
        }

        LinearLayout list=column();
        Runnable refresh=()->{list.removeAllViews();ArrayList<JSONObject> items=new ArrayList<>();for(JSONObject c:all())if((!audio||playable(c))&&(!savedFilter||prefs.getBoolean("saved."+id(c),false))&&contains(term(c)+" "+meaning(c)+" "+c.optString("roman")))items.add(c);
            if(audio)Collections.sort(items,(a,b)->Boolean.compare(recorded(b),recorded(a)));
            if(items.isEmpty())add(list,text("Tidak ada hasil.",15,MUTED,false),12);else append(list,items,0);};
        if(!audio)action(page,savedFilter?"Tersimpan · tampilkan semua":"Kata tersimpan",MINT,"bookmark",()->{savedFilter=!savedFilter;render();});search("Cari kata atau arti",refresh);add(page,list,0);refresh.run();
    }
    void append(LinearLayout list,ArrayList<JSONObject> items,int start){
        int end=Math.min(start+24,items.size());
        for(int i=start;i<end;i++){
            JSONObject c=items.get(i);LinearLayout card=row();card.setPadding(dp(14),dp(12),dp(10),dp(12));card.setBackground(box(WHITE,16));
            LinearLayout copy=column();add(copy,strong(term(c),18,INK),0);add(copy,text(meaning(c),13,MUTED,false),5);
            if(prefs.getBoolean("saved."+id(c),false))add(copy,text("Tersimpan",11,GREEN,true),4);
            addCredit(copy,c);flex(card,copy,0);touch(copy,()->detail(c),0x22238258);
            if(playable(c)){
                LinearLayout play=iconBadge("sound",MINT,GREEN,22);play.setContentDescription("Dengarkan "+term(c));touch(play,()->play(c,!recorded(c),false,null),0x333e7d54);
                LinearLayout.LayoutParams lp=size(48,48);lp.leftMargin=dp(8);card.addView(play,lp);
            }
            LinearLayout details=iconBadge("chevron",WHITE,MUTED,20);details.setContentDescription("Detail "+term(c));touch(details,()->detail(c),0x22238258);card.addView(details,size(48,48));add(list,card,8);
        }

        if(end<items.size()){Button more=button("Tampilkan lagi",MINT,()->{list.removeViewAt(list.getChildCount()-1);append(list,items,end);});add(list,more,12);}
    }
    void detail(JSONObject c){
        ScrollView holder=new ScrollView(this);LinearLayout body=column();body.setPadding(dp(22),dp(20),dp(22),dp(12));holder.addView(body);
        add(body,text(term(c),24,INK,true),0);if(!c.optString("roman").isEmpty())add(body,text(c.optString("roman"),14,MUTED,false),6);
        add(body,text(meaning(c),18,INK,true),10);add(body,text(source(c),13,MUTED,false),7);
        AlertDialog d=new AlertDialog.Builder(this).setView(holder).setNegativeButton("Tutup",null).create();
        d.setOnDismissListener(x->stopAudio());
        boolean audio=recorded(c);
        if(playable(c)){add(body,text(audioSource(c),13,MUTED,false),16);action(body,"Dengarkan",GREEN,"sound",()->play(c,!audio,false,null));action(body,"Putar pelan",MINT,"clock",()->play(c,!audio,true,null));}
        JSONObject a=c.optJSONObject("audio");if(a!=null&&!a.optBoolean("studio")){action(body,"Sumber · "+a.optString("speaker",a.optString("model")),WHITE,()->open(a.optString("sourcePage")));action(body,a.optString("license"),WHITE,()->open(a.optString("licenseUrl")));}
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
            }else if(!url.startsWith("https://upload.wikimedia.org/")&&!CloudCatalog.safeAudio(url))throw new IOException();
            player.setDataSource(url);
            player.prepareAsync();
        }catch(Exception e){stopAudio();toast("Audio tidak dapat diputar.");}
    }
    void start(String mode,String category){
        round.clear();for(JSONObject c:all()){
            if(!category.isEmpty()&&!topic(c).equals(category))continue;
            if((mode.equals("quiz")||mode.equals("listen")||mode.equals("retry")||mode.equals("review")||mode.equals("daily"))&&c.optJSONArray("picks")!=null&&c.optJSONArray("picks").length()<3)continue;
            if(mode.equals("listen")&&!playable(c))continue;
            if(mode.equals("type")&&!c.optBoolean("typedEligible"))continue;
            if(mode.equals("review")&&!due(c))continue;
            if(mode.equals("retry")&&!prefs.getBoolean("miss."+id(c),false))continue;
            round.add(c);
        }
        launch(mode);
    }
    void launch(String mode){
        if(round.isEmpty()){toast("Belum ada entri untuk latihan ini.");return;}
        Collections.shuffle(round);while(round.size()>8)round.remove(round.size()-1);origin=screen;step=score=combo=0;kind=mode;prepare();navigate("quiz");
    }
    void prepare(){
        selected=null;heard=false;answers.clear();JSONObject c=round.get(step);answers.add(meaning(c));JSONArray picks=c.optJSONArray("picks");
        for(int i=0;i<Math.min(expert?5:3,picks.length());i++)answers.add(picks.optString(i));Collections.shuffle(answers);
    }
    void question(){
        if(step>=round.size()){
            LinearLayout card=panel(GREEN);card.setBackground(heroGradient());card.setGravity(Gravity.CENTER_HORIZONTAL);ImageView image=frog(120,score==round.size()?"finish":"happy");card.addView(image,size(120,120));TextView finish=strong("Latihan selesai!",26,WHITE);finish.setGravity(Gravity.CENTER);add(card,finish,10);
            TextView summary=text(score+" dari "+round.size()+" benar  ·  +"+score*(expert?15:10)+" XP",16,LIME,true);summary.setGravity(Gravity.CENTER);add(card,summary,10);
            action(card,"Kembali ke kelas",LIME,"arrow",()->go("learn"));
            if(score<round.size())action(page,"Tinjau kesalahan",WHITE,()->{origin="learn";start("retry","");origin="learn";});return;
        }
        JSONObject c=round.get(step);boolean listening=kind.equals("listen");boolean typing=kind.equals("type");
        LinearLayout head=row();LinearLayout close=iconBadge("close",WHITE,MUTED,21);close.setContentDescription("Keluar");touch(close,()->go(origin),0x22238258);head.addView(close,size(48,48));LinearLayout track=column();LinearLayout meta=row();flex(meta,text(kind.equals("listen")?"Listening":kind.equals("type")?"Ketik terjemahan":(expert?"Kuis Expert":"Kuis Mahir"),13,INK,true),0);meta.addView(text((step+1)+" / "+round.size(),12,MUTED,true));add(track,meta,0);progress(track,round.size(),step+(selected==null?0:1),6,false);flex(head,track,12);add(page,head,6);
        LinearLayout status=row();status.addView(icon("bolt",AMBER_INK,18),size(22,22));flex(status,text(score*(expert?15:10)+" XP",13,AMBER_INK,true),4);status.addView(icon("trophy",GREEN,17),size(22,22));status.addView(text(combo+" beruntun",12,GREEN,true));add(page,status,10);
        LinearLayout task=panel(WHITE);
        if(listening){LinearLayout listenRow=row();listenRow.addView(frog(64,"listen"),size(64,64));flex(listenRow,text("Dengarkan audio",18,INK,true),9);add(task,listenRow,0);add(task,text(audioSource(c),11,MUTED,false),9);
            Runnable unlock=()->{heard=true;for(int j=0;j<choices.getChildCount();j++){choices.getChildAt(j).setEnabled(selected==null);choices.getChildAt(j).setAlpha(1f);}};
            playerButton=button("Putar suara",GREEN,"sound",()->play(c,!recorded(c),false,unlock));add(task,playerButton,10);
            action(task,"Putar pelan",MINT,"clock",()->play(c,!recorded(c),true,unlock));
        }else{add(task,text(typing?"Ketik terjemahan":"Pilih arti yang tepat",13,GREEN,true),0);add(task,text(topic(c),11,MUTED,false),5);LinearLayout q=row();q.addView(frog(56,selected==null?"think":correct(c,selected)?"happy":"sad"),size(56,56));flex(q,text(term(c),term(c).length()>38?20:27,INK,true),10);add(task,q,8);
            if(!c.optString("variety").isEmpty())add(task,text(c.optString("variety"),13,MUTED,false),6);
            if(playable(c)){action(task,"Dengarkan",MINT,"sound",()->play(c,!recorded(c),false,null));addCredit(task,c);}
        }
        choices=column();add(page,choices,5);int n=0;
        if(typing){
          EditText typed=new EditText(this);typed.setHint("Ketik arti bahasa Indonesia");typed.setTextColor(INK);typed.setHintTextColor(MUTED);typed.setTextSize(16);typed.setPadding(dp(14),dp(14),dp(14),dp(14));typed.setBackground(box(WHITE,14));typed.setSingleLine(true);typed.setText(selected==null?"":selected);typed.setEnabled(selected==null);add(choices,typed,8);
          if(selected==null)action(choices,"Periksa jawaban",GREEN,()->{String value=typed.getText().toString().trim();if(!value.isEmpty()){hideKeyboard();answer(value);}});
        }else for(String item:answers){
            boolean chosen=item.equals(selected),correct=selected!=null&&item.equals(meaning(c));
            String letter=String.valueOf((char)('A'+n++));LinearLayout b=row();int tint=correct?MINT:chosen?0xfffbe4e0:WHITE;int fg=correct?GREEN:chosen?RED:INK;b.setBackground(box(tint,15));b.setPadding(dp(11),dp(10),dp(12),dp(10));b.setMinimumHeight(dp(52));
            TextView tag=strong(letter,14,fg);tag.setGravity(Gravity.CENTER);tag.setBackground(box(correct||chosen?WHITE:PAPER,9));b.addView(tag,size(32,32));TextView answerText=text(item,15,fg,true);flex(b,answerText,10);if(correct||chosen)b.addView(icon(correct?"check":"close",fg,20),size(24,24));
            b.setContentDescription(letter+" "+item);touch(b,()->answer(item),0x22238258);if(selected!=null)b.setEnabled(false);else if(listening&&!heard){b.setEnabled(false);b.setAlpha(.55f);}add(choices,b,7);
            if(reactionPending&&motion()&&(correct||chosen)){
                if(correct){ObjectAnimator pulse=ObjectAnimator.ofFloat(b,"scaleX",1f,1.018f,1f);pulse.setDuration(400);pulse.start();}
                else{ObjectAnimator shake=ObjectAnimator.ofFloat(b,"translationX",0,-dp(5),dp(4),-dp(2),0);shake.setDuration(380);shake.start();}
            }
        }
        if(selected!=null){boolean good=correct(c,selected);LinearLayout result=panel(good?MINT:0xfff9e5e1),feedbackRow=row();FrameLayout art=new FrameLayout(this);art.setClipChildren(false);art.addView(new ReactionBurst(this,good,reactionPending),new FrameLayout.LayoutParams(-1,-1));FrameLayout.LayoutParams mascot=new FrameLayout.LayoutParams(dp(72),dp(72),Gravity.CENTER);art.addView(frog(72,good?(combo>=3?"combo":"happy"):"sad"),mascot);feedbackRow.addView(art,size(94,94));LinearLayout feedbackCopy=column();add(feedbackCopy,text(good?(combo>=3?"Kombo "+combo+"!":"Tepat sekali!"):"Belum tepat. Coba lagi!",17,good?GREEN:RED,true),0);add(feedbackCopy,text(good?"+"+(expert?15:10)+" XP":"Masuk daftar pengulangan",12,good?GREEN:RED,true),6);flex(feedbackRow,feedbackCopy,9);add(result,feedbackRow,0);
            add(result,text(term(c)+"  ·  "+meaning(c),16,INK,true),6);add(result,text(source(c),12,MUTED,false),5);
            if(kind.equals("listen"))add(result,text(audioSource(c),13,MUTED,false),7);
            action(result,"Lanjut",GREEN,"arrow",()->{stopAudio();step++;if(step<round.size())prepare();else prefs.edit().putInt("sessions",prefs.getInt("sessions",0)+1).apply();entering=true;render();});if(motion())reveal(result,0);
            scroll.post(()->{if(motion())scroll.smoothScrollTo(0,page.getHeight());else scroll.fullScroll(View.FOCUS_DOWN);});
        }else if(listening)action(page,"Lewati soal",WHITE,()->answer(""));
    }
    String normalize(String s){return java.text.Normalizer.normalize(s,java.text.Normalizer.Form.NFKC).toLowerCase(Locale.ROOT).replaceAll("[\\p{P}\\s]+"," ").trim();}
    boolean correct(JSONObject c,String value){if(!kind.equals("type"))return meaning(c).equals(value);String typed=normalize(value);if(typed.isEmpty())return false;for(String part:meaning(c).split("\\s+atau\\s+|\\s*/\\s*"))if(normalize(part).equals(typed))return true;return false;}
    void answer(String value){
        if(selected!=null)return;stopAudio();selected=value;root.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);JSONObject c=round.get(step);boolean ok=correct(c,value);
        SharedPreferences.Editor change=prefs.edit().putBoolean("miss."+id(c),!ok).putLong("due."+id(c),System.currentTimeMillis()+(ok?86400000L:0L));
        if(ok){score++;combo++;change.putBoolean("know."+id(c),true).putInt("xp",xp()+(expert?15:10));}else combo=0;
        change.apply();reactionPending=true;render();reactionPending=false;
    }
    void credits(){
        title("Aplikasi & privasi");hint(updater.versionLabel());action(page,"Periksa update",MINT,"download",()->updater.showDialog(true));hint("Materi bawaan disimpan bersama aplikasi; bahasa Studio disinkronkan saat online. Progres dan kata tersimpan tetap di perangkat. Suara sintetis dapat diproses oleh penyedia suara Android.");
        hint("NusaX dan NusaX-Lexicon, Winata dkk. (2023), CC BY-SA. ABVD, Greenhill, Blust & Gray (2008), dan ASJP, CC BY 4.0. Adaptasi arti bahasa Indonesia dan tema oleh DarfinLingo.");
        hint("Rekaman penutur berasal dari Wikimedia Commons atau DarfinLingo Studio. Audio AI berasal dari model bahasa berlisensi. Lihat penutur, berkas dan lisensi di detail kata. Label kelompok Wakatobi mengikuti daftar sumber.");
        action(page,"Daftar sumber lengkap",WHITE,()->open("https://darfin-bahasa.pages.dev/#sources"));
        action(page,"NusaX",WHITE,()->open("https://github.com/IndoNLP/nusax"));
        action(page,"Lisensi CC BY 4.0",WHITE,()->open("https://creativecommons.org/licenses/by/4.0/"));
    }
    @Override protected void onResume(){super.onResume();foreground=true;if(updater!=null)updater.onResume();refreshCloud(false);maybeLanguageNews();}
    @Override protected void onPause(){if(updater!=null)updater.onPause();foreground=false;stopAudio();super.onPause();}
    @Override protected void onDestroy(){if(updater!=null)updater.destroy();if(languageNewsDialog!=null)languageNewsDialog.dismiss();stopAudio();if(tts!=null)tts.shutdown();handler.removeCallbacksAndMessages(null);super.onDestroy();}
}
