import {speakerPanel,requireSpeaker,readSpeaker,builtinDraft,speakerName} from './studio-speaker.js';
import * as api from './studio-api.js';
import {loadBuiltinCatalog,applyBuiltinPatch} from './studio-builtin-data.js';
import {BUILTIN_IDS} from './studio-builtin-ids.js';
import {capture,MAX_SECONDS} from './studio-record.js';
const $=s=>document.querySelector(s), root=$('#library'), esc=v=>String(v??'').replace(/[&<>"']/g,c=>({'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;'}[c]));
const svg=(path)=>'<svg aria-hidden="true" width="17" height="17" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><path d="'+path+'"/></svg>';
const mic=svg('M9 4a3 3 0 0 1 6 0v8a3 3 0 0 1-6 0zm-4 8v1a7 7 0 0 0 14 0v-1M12 20v3M8 23h8'),play=svg('m8 5 12 7-12 7z');
let speaker='',catalog=[],drafts=new Map(),live=new Map(),language=null,changes=new Map(),query='',category='',filter='all',page=0,dirty=false,busy=false,timer=null,saving=null,revision=0,recording=null,preparing=null,recTimer=null,preview=null,previewUrl='',toastTimer;
const PAGE=25;
const id=()=>BUILTIN_IDS[language.id];
const rows=()=>language.items.map(card=>({base:card,patch:changes.get(card.id)||{},card:applyBuiltinPatch(card,changes.get(card.id))}));
const voice=(base,p)=>!!(p.audio_path||base.audio?.kind==='recorded');
const hasVoice=(base,p)=>p.audio_path?'Rekaman Studio':base.audio?.kind==='recorded'?'Penutur tersedia':base.audio?'Suara AI':'Belum ada rekaman';
function toast(s){const t=$('#studio-toast');t.textContent=s;t.classList.add('show');clearTimeout(toastTimer);toastTimer=setTimeout(()=>t.classList.remove('show'),5000)}
function status(s){const p=$('#library-status');if(p)p.textContent=s}
function stopPreview(){if(preview){preview.pause();preview=null}if(previewUrl){URL.revokeObjectURL(previewUrl);previewUrl=''}}
function setBusy(v){busy=v;root.querySelectorAll('button,input,select').forEach(x=>x.disabled=v);if(!v)renderList()}
function patchFor(cid){return {...(changes.get(cid)||{id:cid})}}
function updatePatch(cid,patch){if(!patch.term&&!patch.meaning&&!patch.audio_path)changes.delete(cid);else changes.set(cid,patch);touch()}
function touch(){dirty=true;revision++;status('Perubahan belum tersimpan');clearTimeout(timer);timer=setTimeout(()=>save().catch(e=>status('Gagal simpan: '+e.message)),1400)}
async function save(force=false){
 clearTimeout(timer);if(saving)await saving;if(!dirty&&!force)return;
 const lang=language.id,document=builtinDraft(lang,speaker,changes.values()),v=revision;
 status('Menyimpan draf…');saving=api.saveDraft(id(),document);
 try{await saving;drafts.set(lang,document);if(v===revision){dirty=false;status('Draf tersimpan di cloud')}}
 catch(e){status('Belum tersimpan: '+e.message);throw e}finally{saving=null}
}
function setLanguage(lang){language=catalog.find(l=>l.id===lang);if(!language)return;const d=drafts.get(lang)||live.get(lang);speaker=readSpeaker(d);changes=new Map((d?.entries||[]).map(e=>[e.id,{...e}]));query='';category='';filter='all';page=0;dirty=false;render()}
function render(){
 const opts=g=>catalog.filter(l=>l.group===g).map(l=>'<option value="'+esc(l.id)+'" '+(l.id===language.id?'selected':'')+'>'+esc(l.name)+' · '+l.items.length+' kata</option>').join('');
 root.innerHTML='<div class="library-wrap"><div class="page-head"><div><h1>Materi yang sudah terbit</h1><p>Perbarui kosakata dan tambahkan rekaman penutur tanpa membuat kelas duplikat.</p></div><a class="secondary library-link" href="./studio.html">＋ Bahasa baru</a></div><section class="panel library-toolbar"><div class="field"><label for="lib-language">Bahasa</label><select id="lib-language"><optgroup label="Bahasa daerah">'+opts('Nusantara')+'</optgroup><optgroup label="Bahasa dunia">'+opts('Dunia')+'</optgroup></select></div><div class="head-buttons"><button id="lib-save" class="secondary">Simpan draf</button><button id="lib-publish" class="primary">↗ Publish perubahan</button></div></section><div class="stats" id="lib-stats"></div>'+speakerPanel(esc,speaker,language.group==='Nusantara')+'<section class="panel"><div class="panel-head"><div><h2>'+esc(language.name)+'</h2><p>Rekam kata bersama penutur asli. Materi lama tetap tersedia sampai perubahan diterbitkan.</p></div><span id="library-status" role="status" class="save-info">'+(dirty?'Belum tersimpan':'Draf tersimpan')+'</span></div><div class="library-filters"><input id="lib-search" class="word-input" type="search" placeholder="Cari kata, arti, atau dialek…" value="'+esc(query)+'"><select id="lib-category"><option value="">Semua kategori</option>'+[...new Set(language.items.map(c=>c.category))].map(c=>'<option '+(c===category?'selected':'')+' value="'+esc(c)+'">'+esc(c)+'</option>').join('')+'</select><select id="lib-filter"><option value="all">Semua audio</option><option value="missing">Belum ada rekaman penutur</option><option value="recorded">Sudah ada rekaman penutur</option></select></div><div id="lib-rows"></div><div class="notice">Hitung mundur 3 detik, lalu bicara saat tombol berubah merah. Rekam hingga '+MAX_SECONDS+' detik. Audio tersimpan privat di draf; klik Publish untuk menjadikannya publik. Koreksi ejaan harus diikuti rekaman baru agar suara tetap sesuai.</div></section></div>';
 $('#lib-filter').value=filter;renderList();
}
function renderList(){
 if(!language||!$('#lib-rows'))return;
 const all=rows(),matches=all.filter(({base,patch,card})=>(!category||base.category===category)&&(filter==='all'||(filter==='recorded')===voice(base,patch))&&[card.term,card.meaning,base.variety||'',base.category].some(s=>s.toLowerCase().includes(query.toLowerCase())));
 const totalPages=Math.max(1,Math.ceil(matches.length/PAGE));page=Math.min(page,totalPages-1);
 $('#lib-stats').innerHTML='<div class="stat"><b>'+all.length+'</b><small>Materi tersedia</small></div><div class="stat"><b>'+all.filter(r=>voice(r.base,r.patch)).length+'</b><small>Rekaman penutur</small></div><div class="stat"><b>'+changes.size+'</b><small>Materi disunting</small></div>';
 $('#lib-rows').innerHTML=matches.slice(page*PAGE,(page+1)*PAGE).map(({base,patch,card},i)=>'<div class="lib-row" data-row="'+esc(base.id)+'"><div class="lib-word-meta"><span>'+esc(base.variety||base.category)+'</span><span class="audio-label '+(voice(base,patch)?'has-voice':'')+'">'+esc(hasVoice(base,patch))+'</span></div><div class="lib-word-inputs"><label>Indonesia<input class="word-input" data-id="'+esc(base.id)+'" data-field="meaning" value="'+esc(card.meaning)+'" maxlength="1000"></label><label>Bahasa '+esc(language.name)+'<input class="word-input" data-id="'+esc(base.id)+'" data-field="term" value="'+esc(card.term)+'" maxlength="1000"></label></div><div class="lib-record-row"><button class="record-btn '+(patch.audio_path?'has-audio':'')+'" data-record="'+esc(base.id)+'">'+mic+'<span>'+(patch.audio_path?'Rekam ulang':'Rekam suara')+'</span></button>'+(patch.audio_path||base.audio?'<button class="secondary" data-play="'+esc(base.id)+'">'+play+' Putar</button>':'')+(patch.audio_path?'<input class="word-input lib-speaker" data-id="'+esc(base.id)+'" data-field="accent" aria-label="Dialek rekaman" placeholder="Dialek/aksen" maxlength="80" value="'+esc(patch.accent)+'">':'')+'</div></div>').join('')||'<div class="empty"><p>Tidak ada materi sesuai filter.</p></div>';
 $('#lib-rows').insertAdjacentHTML('beforeend','<div class="lib-pages"><button id="lib-prev" class="secondary" '+(page===0?'disabled':'')+'>← Sebelumnya</button><span>'+matches.length+' hasil · '+(page+1)+' / '+totalPages+'</span><button id="lib-next" class="secondary" '+(page>=totalPages-1?'disabled':'')+'>Berikutnya →</button></div>');
}
function find(cid){return language.items.find(c=>c.id===cid)}
root.addEventListener('input',e=>{if(busy)return;const t=e.target;if(t.id==='voice-name'){speaker=speakerName(t.value);touch();return}if(t.id==='lib-search'){query=t.value;page=0;renderList();return}
 if(t.dataset.id){const b=find(t.dataset.id);if(!b)return;const p=patchFor(b.id),key=t.dataset.field,val=t.value; p[key]=['term','meaning'].includes(key)&&val.trim()===b[key].trim()?'':val;updatePatch(b.id,p)}
});
root.addEventListener('change',async e=>{if(busy)return;const t=e.target;
 try{if(t.id==='lib-language'){const target=t.value;await save();stopPreview();setLanguage(target);return}
 if(t.id==='lib-category'){category=t.value;page=0;renderList()}if(t.id==='lib-filter'){filter=t.value;page=0;renderList()}}
 catch(err){toast(err.message);render()}
});
async function record(cid,button){
 if(recording?.id===cid){await finishRecording();return}
 if(preparing?.id===cid){preparing.controller.abort();button.disabled=true;return}
 if(busy)return;
 if(!requireSpeaker(toast))return;
 stopPreview();setBusy(true);button.disabled=false;button.textContent='Menyiapkan…';
 try{const controller=new AbortController();preparing={id:cid,controller};
  const cap=await capture({signal:controller.signal,onCountdown:n=>{
   preparing.counting=true;if(document.hidden){preparing.controller.abort();return}button.classList.add('countdown');button.setAttribute('aria-live','polite');button.innerHTML='<strong>'+n+'</strong><span>Siap · batal</span>';
  }});
  preparing=null;button.classList.remove('countdown');button.removeAttribute('aria-live');recording={id:cid,cap,button,start:Date.now()};button.classList.add('recording');button.textContent='● Bicara sekarang';recTimer=setInterval(()=>{if(!recording)return;const sec=Math.floor((Date.now()-recording.start)/1000);button.textContent=sec<2?'● Bicara sekarang':'■ '+sec+' dtk';if(sec>=MAX_SECONDS)finishRecording()},250)}
 catch(e){preparing=null;setBusy(false);toast(e.name==='AbortError'?'Perekaman dibatalkan.':'Mikrofon: '+e.message)}
}
async function finishRecording(){
 const r=recording;if(!r)return;recording=null;clearInterval(recTimer);r.button.disabled=true;r.button.textContent='Mengunggah…';
 try{const blob=await r.cap.stop(),base=find(r.id),p=patchFor(r.id),path=id()+'/'+crypto.randomUUID()+'/'+crypto.randomUUID()+'.wav';
 await api.uploadRecording(path,blob);p.audio_path=path;p.spoken_term=(p.term||base.term).trim();p.accent=p.accent||base.variety||language.name;updatePatch(r.id,p);await save(true);toast(filter==='missing'?'Tersimpan. Pilih “Sudah ada rekaman penutur” untuk memutar.':'Rekaman tersimpan. Publish saat siap.')}
 catch(e){toast('Rekaman gagal: '+e.message)}
 finally{setBusy(false)}
}
function validate(){if(!speaker&&[...changes.values()].some(p=>p.audio_path))return 'Lengkapi nama pengisi suara.';for(const [cid,p] of changes){const base=find(cid);if(!base)continue;if((p.term!==undefined&&p.term!==''&&!p.term.trim())||(p.meaning!==undefined&&p.meaning!==''&&!p.meaning.trim()))return 'Teks tidak boleh kosong.';if(p.term&&(!p.audio_path||p.spoken_term!==p.term.trim()))return 'Rekam ulang pelafalan kata '+p.term+' sebelum publish.';if(p.audio_path&&p.spoken_term!==(p.term||base.term).trim())return 'Rekam ulang '+(p.term||base.term)+' agar suara sesuai.';}return ''}
root.addEventListener('click',async e=>{const b=e.target.closest('button');if(!b)return;
 try{if(b.dataset.record){await record(b.dataset.record,b);return}if(busy)return;
 if(b.id==='lib-prev'){page--;renderList()}if(b.id==='lib-next'){page++;renderList()}if(b.id==='lib-save'){await save(true);toast('Draf tersimpan.')}
 if(b.id==='lib-publish'){const issue=validate();if(issue){toast(issue);return}if(!changes.size){toast('Belum ada perubahan.');return}$('#publish-summary').textContent=language.name+' · '+changes.size+' materi disunting, '+[...changes.values()].filter(p=>p.audio_path).length+' rekaman Studio'+(speaker&&[...changes.values()].some(p=>p.audio_path)?' oleh '+speaker:'')+'. Materi lama tidak dihapus.';$('#consent').checked=false;$('#publish-approve').disabled=true;$('#publish-confirm').showModal()}
 if(b.dataset.play){stopPreview();const base=find(b.dataset.play),p=patchFor(base.id);if(p.audio_path){previewUrl=URL.createObjectURL(await api.draftRecording(p.audio_path));preview=new Audio(previewUrl)}else if(base.audio?.file)preview=new Audio('./'+base.audio.file);else if(base.audio?.url)preview=new Audio(base.audio.url);else return;await preview.play()}
 }catch(err){toast(err.message)}
});
$('#consent').addEventListener('change',()=>$('#publish-approve').disabled=!$('#consent').checked);
$('#publish-cancel').addEventListener('click',()=>$('#publish-confirm').close());
$('#publish-approve').addEventListener('click',async()=>{if(!$('#consent').checked||busy)return;$('#publish-confirm').close();setBusy(true);
 try{await save(true);let n=0;const priorPaths=new Set((live.get(language.id)?.entries||[]).map(p=>p.audio_path).filter(Boolean));const audio=[...changes.values()].filter(p=>p.audio_path&&!priorPaths.has(p.audio_path));for(const p of audio){status('Menyiapkan audio '+(++n)+'/'+audio.length+'…');await api.copyRecording(p.audio_path)}
 const r=await api.publishBuiltin(id());if(!r?.id)throw Error('Publikasi tidak dikonfirmasi server');live.set(language.id,builtinDraft(language.id,speaker,changes.values()));toast('Berhasil publish '+r.entries+' perubahan.');status('Perubahan sudah terbit')}
 catch(e){toast('Publish gagal: '+e.message)}finally{setBusy(false)}
});
window.addEventListener('beforeunload',e=>{if(dirty||busy){e.preventDefault();e.returnValue=''}});
window.addEventListener('pagehide',()=>{preparing?.controller.abort();recording?.cap.cancel();clearInterval(recTimer);stopPreview()});
document.addEventListener('visibilitychange',()=>{if(document.hidden&&preparing?.counting)preparing.controller.abort()});
(async()=>{try{if(!api.signedIn()||!await api.verifyAdmin()){root.innerHTML='<section class="panel empty"><h1>Masuk sebagai admin</h1><a class="primary library-link" href="./studio.html">Masuk ke Studio</a></section>';return}
 const [data,d,p]=await Promise.all([loadBuiltinCatalog(),api.loadDrafts(),api.loadBuiltinPublished()]);catalog=data;for(const x of d){if(x.document?.builtin_id)drafts.set(x.document.builtin_id,x.document)}for(const x of p){if(x.document?.builtin_id)live.set(x.document.builtin_id,x.document)}
 setLanguage('wakatobi');
 }catch(e){root.innerHTML='<section class="panel empty"><h1>Materi belum dapat dimuat</h1><p>'+esc(e.message)+'</p><a href="./studio.html">Kembali ke Studio</a></section>'}})();
