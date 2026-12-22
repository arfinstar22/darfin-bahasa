package id.darfin.lingo;

import android.app.*;
import android.content.*;
import android.content.pm.*;
import android.net.Uri;
import android.os.*;
import android.provider.Settings;
import android.view.*;
import android.widget.*;
import android.graphics.drawable.*;
import org.json.JSONObject;
import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.*;
import java.util.concurrent.*;
import javax.net.ssl.HttpsURLConnection;

/** In-app update: explicit user action, validated official release, private storage, installer confirmation. */
final class AppUpdater {
    private final MainActivity app;
    private final ExecutorService worker=Executors.newSingleThreadExecutor();
    private ReleaseInfo release;
    private boolean checking,downloading,verified,closed;
    private volatile boolean cancelled;
    private volatile HttpsURLConnection connection;
    private long lastCheck,readBytes;
    private String status="";
    private AlertDialog dialog;
    private LinearLayout slot;
    private FrameLayout mascotHolder;
    private String mascotMood="";
    private final Handler timer=new Handler(Looper.getMainLooper());
    private final Runnable periodic=new Runnable(){public void run(){if(!closed){check(false);timer.postDelayed(this,300000);}}};
    private TextView message,percent;
    private ProgressBar progress;
    private Button primary;
    private final long installedCode;
    private final String installedName;
    AppUpdater(MainActivity app){
        this.app=app;
        PackageInfo info;
        try{info=app.getPackageManager().getPackageInfo(app.getPackageName(),0);}catch(Exception e){throw new IllegalStateException(e);}
        installedCode=versionCode(info);installedName=info.versionName;
        // A new installation has no use for an older, already installed package.
        if(app.prefs.getLong("update.file.version",0)<=installedCode)UpdateApkProvider.file(app).delete();
        new File(UpdateApkProvider.file(app).getParentFile(),".download.part.apk").delete();
    }
    static long versionCode(PackageInfo i){return Build.VERSION.SDK_INT>=28?i.getLongVersionCode():i.versionCode;}
    void attachHome(LinearLayout container){slot=container;paintHome();}
    private void paintHome(){
        if(closed||slot==null||!slot.isAttachedToWindow()&&!app.screen.equals("home"))return;
        slot.removeAllViews();
        boolean show=release!=null;
        slot.setVisibility(show?View.VISIBLE:View.GONE);
        if(!show)return;
        LinearLayout card=app.row();card.setPadding(app.dp(13),app.dp(13),app.dp(12),app.dp(13));card.setBackground(app.box(MainActivity.MINT,18));
        card.addView(app.iconBadge("download",MainActivity.WHITE,MainActivity.GREEN,22),app.size(44,44));
        LinearLayout copy=app.column();app.add(copy,app.strong("Update tersedia",15,MainActivity.INK),0);
        app.add(copy,app.text("v"+release.version+" · "+formatSize(release.size),12,MainActivity.MUTED,false),4);app.flex(card,copy,10);
        Button open=app.button(downloading?"Unduhan":"Update",MainActivity.GREEN,()->showDialog(false));card.addView(open,app.size(-2,-2));
        app.add(slot,card,0);
    }
    String versionLabel(){return "Versi "+installedName;}
    void onResume(){check(false);timer.removeCallbacks(periodic);timer.postDelayed(periodic,300000);if(dialog!=null&&dialog.isShowing())updateDialog();}
    void onPause(){timer.removeCallbacks(periodic);}
    void check(boolean manual){
        if(closed||downloading||checking||(!manual&&SystemClock.elapsedRealtime()-lastCheck<300000&&lastCheck!=0))return;
        checking=true;lastCheck=SystemClock.elapsedRealtime();if(manual)status="Memeriksa versi terbaru…";updateDialog();
        worker.execute(()->{
            ReleaseInfo latest=null;String failure=null;
            try{
                HttpsURLConnection c=open(ReleaseInfo.API,false);
                try(InputStream input=c.getInputStream();ByteArrayOutputStream data=new ByteArrayOutputStream()){
                    byte[] buffer=new byte[8192];int n;while((n=input.read(buffer))!=-1){if(data.size()+n>2*1024*1024)throw new IOException("Metadata terlalu besar");data.write(buffer,0,n);}
                    latest=ReleaseInfo.parse(new JSONObject(new String(data.toByteArray(),StandardCharsets.UTF_8)));
                }finally{close(c);}
            }catch(Exception e){failure="Tidak bisa memeriksa update. Periksa koneksi internet, lalu coba lagi.";}
            final ReleaseInfo result=latest;final String error=failure;
            post(()->{checking=false;if(error==null){
                ReleaseInfo candidate=result.code>installedCode?result:null;
                if(release==null||candidate==null||release.code!=candidate.code){verified=false;readBytes=0;}
                release=candidate;status=release==null?"Aplikasi sudah versi terbaru.":"Versi baru siap diunduh.";
            }else status=error;paintHome();updateDialog();});
        });
    }
    private void post(Runnable r){app.runOnUiThread(()->{if(!closed&&!app.isDestroyed())r.run();});}
    private HttpsURLConnection open(String url,boolean apk)throws IOException{
        URL current=new URL(url);
        for(int hops=0;hops<=5;hops++){
            String host=current.getHost().toLowerCase(Locale.ROOT);
            boolean hostOK=apk?(host.equals("github.com")||host.equals("release-assets.githubusercontent.com")||host.equals("objects.githubusercontent.com")||host.equals("github-releases.githubusercontent.com")):host.equals("api.github.com");
            if(!"https".equals(current.getProtocol())||!hostOK||current.getUserInfo()!=null||(current.getPort()!=-1&&current.getPort()!=443))throw new IOException("Alamat unduhan tidak sah");
            HttpsURLConnection c=(HttpsURLConnection)current.openConnection();connection=c;c.setInstanceFollowRedirects(false);c.setConnectTimeout(15000);c.setReadTimeout(25000);c.setRequestProperty("User-Agent","DarfinLingo-Android");c.setRequestProperty("Accept",apk?"application/octet-stream":"application/vnd.github+json");c.setRequestProperty("Accept-Encoding","identity");c.setUseCaches(false);
            try{int response=c.getResponseCode();if(response>=300&&response<400&&apk){String to=c.getHeaderField("Location");close(c);if(to==null)throw new IOException("Redirect tidak lengkap");current=new URL(current,to);continue;}if(response!=200)throw new IOException("HTTP "+response);return c;}catch(IOException e){close(c);throw e;}
        }
        throw new IOException("Terlalu banyak redirect");
    }
    private void close(HttpsURLConnection c){c.disconnect();if(connection==c)connection=null;}
    private static String formatSize(long bytes){return String.format(new Locale("id","ID"),"%.1f MB",bytes/1048576.0);}
    private String bytesLabel(){return release==null?"":formatSize(readBytes)+" / "+formatSize(release.size);}
    void showDialog(boolean checkNow){
        if(closed)return;
        if(dialog!=null&&dialog.isShowing()){if(checkNow)check(true);return;}
        LinearLayout box=app.column();box.setPadding(app.dp(22),app.dp(18),app.dp(22),app.dp(14));
        LinearLayout title=app.row();mascotHolder=new FrameLayout(app);mascotMood="";title.addView(mascotHolder,app.size(80,80));
        LinearLayout copy=app.column();app.add(copy,app.strong("Pembaruan aplikasi",21,MainActivity.INK),0);app.add(copy,app.text(versionLabel(),12,MainActivity.MUTED,true),5);app.flex(title,copy,12);app.add(box,title,0);
        message=app.text("",14,MainActivity.INK,false);app.add(box,message,16);
        LinearLayout meta=app.row();percent=app.strong("",14,MainActivity.GREEN);meta.addView(percent,app.size(-2,-2));
        app.add(box,meta,13);
        progress=new ProgressBar(app,null,android.R.attr.progressBarStyleHorizontal);
        progress.setMax(1000);progress.setProgressTintList(android.content.res.ColorStateList.valueOf(0xff42a574));progress.setProgressBackgroundTintList(android.content.res.ColorStateList.valueOf(MainActivity.LINE));
        progress.setContentDescription("Progres unduhan");LinearLayout.LayoutParams lp=app.size(-1,10);lp.topMargin=app.dp(9);box.addView(progress,lp);
        primary=app.button("Periksa update",MainActivity.GREEN,"download",this::primaryAction);app.add(box,primary,18);
        TextView note=app.text("Progres belajar tetap tersimpan. Android akan meminta konfirmasi saat memasang APK.",12,MainActivity.MUTED,false);app.add(box,note,10);
        dialog=new AlertDialog.Builder(app).setView(box).setNegativeButton("Tutup",null).create();
        dialog.setOnDismissListener(d->{dialog=null;message=null;progress=null;percent=null;primary=null;mascotHolder=null;mascotMood="";});
        dialog.show();dialog.getButton(AlertDialog.BUTTON_NEGATIVE).setAllCaps(false);dialog.getButton(AlertDialog.BUTTON_NEGATIVE).setOnClickListener(v->{if(downloading){cancelDownload();}else dialog.dismiss();});
        updateDialog();if(checkNow||release==null)check(true);
    }
    private void updateDialog(){
        if(dialog==null||!dialog.isShowing()||message==null)return;
        String mood=downloading?"listen":verified?"finish":checking?"think":"happy";if(mascotHolder!=null&&!mood.equals(mascotMood)){mascotHolder.removeAllViews();mascotHolder.addView(app.frog(80,mood),new FrameLayout.LayoutParams(-1,-1));mascotMood=mood;}
        String prefix=release!=null?"Versi "+release.version+" · "+formatSize(release.size)+"\n":"";
        message.setText(prefix+(status.isEmpty()?"Periksa pembaruan dari rilis resmi.":status));
        boolean display=downloading||verified;
        progress.setVisibility(display?View.VISIBLE:View.GONE);percent.setVisibility(display?View.VISIBLE:View.GONE);
        if(display&&release!=null){int p=(int)Math.min(1000L,1000L*readBytes/release.size);if(verified)p=1000;progress.setIndeterminate(false);progress.setProgress(p,app.motion());percent.setText((p/10)+"%  ·  "+bytesLabel());progress.setContentDescription("Unduhan "+(p/10)+" persen");}
        primary.setText(downloading?"Mengunduh…":checking?"Memeriksa…":verified?"Pasang sekarang":release!=null?"Unduh update":"Periksa update");
        primary.setEnabled(!checking&&!downloading);primary.setAlpha(primary.isEnabled()?1f:.55f);
        dialog.getButton(AlertDialog.BUTTON_NEGATIVE).setText(downloading?"Batalkan":"Tutup");
        dialog.setCancelable(!downloading);dialog.setCanceledOnTouchOutside(!downloading);
    }
    private void primaryAction(){if(downloading||checking)return;if(verified)install();else if(release!=null)download();else check(true);}
    private void download(){
        if(release==null||downloading||checking)return;
        final ReleaseInfo expected=release;cancelled=false;downloading=true;verified=false;readBytes=0;status="Mengunduh pembaruan…";paintHome();updateDialog();
        worker.execute(()->{
            File dest=UpdateApkProvider.file(app),dir=dest.getParentFile(),part=new File(dir,".download.part.apk");String error=null;
            try{
                if(!dir.isDirectory()&&!dir.mkdirs())throw new IOException("Penyimpanan tidak tersedia");
                if(dest.isFile()&&dest.length()==expected.size&&hash(dest).equals(expected.sha256)){validateApk(dest,expected);}
                else{
                    part.delete();dest.delete();MessageDigest digest=MessageDigest.getInstance("SHA-256");
                    HttpsURLConnection c=open(expected.url,true);long read=0,last=0;
                    try(InputStream in=c.getInputStream();FileOutputStream out=new FileOutputStream(part)){
                        long length=c.getContentLengthLong();if(length>0&&length!=expected.size)throw new IOException("Ukuran unduhan berbeda");
                        byte[] buf=new byte[32768];int n;
                        while((n=in.read(buf))!=-1){if(cancelled)throw new InterruptedIOException();read+=n;if(read>expected.size)throw new IOException("Ukuran APK berlebih");out.write(buf,0,n);digest.update(buf,0,n);long now=SystemClock.elapsedRealtime();if(now-last>100||read==expected.size){long done=read;post(()->{readBytes=done;updateDialog();});last=now;}}
                        out.getFD().sync();
                    }finally{close(c);}
                    if(cancelled)throw new InterruptedIOException();
                    if(read!=expected.size||!hex(digest.digest()).equals(expected.sha256))throw new IOException("Integritas APK tidak cocok");
                    post(()->{status="Memverifikasi keamanan APK…";updateDialog();});validateApk(part,expected);
                    if(cancelled)throw new InterruptedIOException();
                    if(!part.renameTo(dest))throw new IOException("Gagal menyimpan APK");
                }
                app.prefs.edit().putLong("update.file.version",expected.code).apply();
            }catch(Exception e){error=cancelled?"Unduhan dibatalkan. Kamu dapat mengunduh kembali.":"Unduhan atau verifikasi gagal. Periksa koneksi dan coba lagi.";part.delete();}
            final String fail=error;post(()->{downloading=false;verified=fail==null&&!cancelled;readBytes=verified?expected.size:0;status=verified?"APK terverifikasi dan siap dipasang.":(fail==null?"Unduhan dibatalkan.":fail);paintHome();updateDialog();});
        });
    }
    private static String hex(byte[] input){StringBuilder b=new StringBuilder();for(byte x:input)b.append(String.format(Locale.ROOT,"%02x",x&255));return b.toString();}
    private static String hash(File f)throws Exception{
        MessageDigest digest=MessageDigest.getInstance("SHA-256");try(InputStream in=new FileInputStream(f)){byte[] bytes=new byte[32768];int n;while((n=in.read(bytes))!=-1)digest.update(bytes,0,n);}return hex(digest.digest());
    }
    private Set<String> certs(PackageInfo info)throws Exception{
        Signature[] signers=Build.VERSION.SDK_INT>=28?info.signingInfo==null?null:info.signingInfo.getApkContentsSigners():info.signatures;
        if(signers==null||signers.length==0)throw new IOException("Tanda tangan tidak tersedia");
        Set<String> result=new HashSet<>();for(Signature sig:signers)result.add(hex(MessageDigest.getInstance("SHA-256").digest(sig.toByteArray())));return result;
    }
    private void validateApk(File f,ReleaseInfo expected)throws Exception{
        PackageManager pm=app.getPackageManager();int flags=Build.VERSION.SDK_INT>=28?PackageManager.GET_SIGNING_CERTIFICATES:PackageManager.GET_SIGNATURES;
        PackageInfo apk=pm.getPackageArchiveInfo(f.getAbsolutePath(),flags),installed=pm.getPackageInfo(app.getPackageName(),flags);
        if(apk==null||!app.getPackageName().equals(apk.packageName)||versionCode(apk)!=expected.code||versionCode(apk)<=installedCode||!expected.version.equals(apk.versionName)||!certs(apk).equals(certs(installed)))throw new IOException("Paket atau tanda tangan APK tidak cocok");
    }
    private void cancelDownload(){cancelled=true;status="Membatalkan unduhan…";updateDialog();HttpsURLConnection c=connection;if(c!=null)new Thread(c::disconnect).start();}
    private void install(){
        if(!verified||release==null||!UpdateApkProvider.file(app).isFile())return;
        if(!app.getPackageManager().canRequestPackageInstalls()){
            status="Izinkan pemasangan aplikasi dari DarfinLingo di pengaturan Android. Setelah kembali, ketuk Pasang sekarang.";updateDialog();
            try{app.startActivity(new Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,Uri.parse("package:"+app.getPackageName())));}catch(Exception e){app.toast("Buka pengaturan pemasangan aplikasi Android.");}
            return;
        }
        try{
            Intent intent=new Intent(Intent.ACTION_VIEW);intent.setDataAndType(UpdateApkProvider.uri(app),"application/vnd.android.package-archive");intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);intent.setClipData(ClipData.newRawUri("DarfinLingo",UpdateApkProvider.uri(app)));app.startActivity(intent);
            status="Konfirmasi pemasangan melalui Android. Jika dibatalkan, APK tetap siap dipasang.";updateDialog();
        }catch(Exception e){status="Pemasang Android tidak dapat dibuka. Coba kembali.";updateDialog();}
    }
    void destroy(){closed=true;timer.removeCallbacksAndMessages(null);cancelled=true;HttpsURLConnection c=connection;if(c!=null)new Thread(c::disconnect).start();worker.shutdownNow();if(dialog!=null)dialog.dismiss();slot=null;}
}
