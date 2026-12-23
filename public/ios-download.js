const REPO='arfinstar22/darfin-bahasa';
const TAG='ios-latest';
export function parseIOSRelease(payload){
 if(!payload||payload.draft||payload.tag_name!==TAG||!Array.isArray(payload.assets))return null;
 const result={};
 for(const name of ['DarfinLingo-iOS-Xcode.zip','DarfinLingo-iOS-unsigned.ipa','DarfinLingo-iOS-Simulator.zip']){
  const a=payload.assets.find(v=>v.name===name&&v.state==='uploaded'&&v.browser_download_url==='https://github.com/'+REPO+'/releases/download/'+TAG+'/'+name&&Number.isSafeInteger(v.size)&&v.size>0&&/^sha256:[0-9a-f]{64}$/i.test(v.digest||''));
  if(a)result[name]={url:a.browser_download_url,size:a.size};
 }
 return result["DarfinLingo-iOS-Xcode.zip"] ? result : null;
}
async function paint(){
 const status=document.querySelector('#ios-release-status'),files=document.querySelector('#ios-files');
 if(!status||!files)return;
 const controller=new AbortController(),timer=setTimeout(()=>controller.abort(),10000);
 try{
  const r=await fetch('https://api.github.com/repos/'+REPO+'/releases/tags/'+TAG,{signal:controller.signal,cache:'no-store',headers:{Accept:'application/vnd.github+json'}});
  if(!r.ok)throw Error('Belum tersedia');
  const data=await r.json(),assets=parseIOSRelease(data);if(!assets)throw Error('Aset belum lengkap');
  document.querySelectorAll('[data-ios-file]').forEach(a=>{const asset=assets[a.dataset.iosFile];if(!asset){a.hidden=true;return;}a.href=asset.url;const label=a.querySelector('small');label.textContent+=' · '+(asset.size/1048576).toLocaleString('id-ID',{maximumFractionDigits:1})+' MB';});
  status.textContent=assets['DarfinLingo-iOS-unsigned.ipa']?'Build native tersedia · belum ditandatangani Apple.':'Proyek Xcode tersedia; IPA masih menunggu kompilasi macOS.';files.hidden=false;
 }catch{status.textContent='Build iOS belum tersedia atau koneksi GitHub gagal. Cek status build di bawah, lalu muat ulang.';}
 finally{clearTimeout(timer);}
}
if(typeof document!=='undefined')paint();
