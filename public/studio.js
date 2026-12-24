import {speakerPanel,requireSpeaker,speakerName} from './studio-speaker.js';
import {TEMPLATE,TEMPLATE_COUNT,addTemplate,newEntry,validateDraft,restoreTemplate,initialTemplate} from './studio-template.js';
import * as api from './studio-api.js';
import {capture,MAX_SECONDS} from './studio-record.js';
const $=s=>document.querySelector(s), app=$('#studio'), esc=v=>String(v??'').replace(/[&<>"']/g,c=>({'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;'}[c]));
const svg=(d)=>'<svg aria-hidden="true" width="17" height="17" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><path d="'+d+'"/></svg>';
const mic=svg('M9 4a3 3 0 0 1 6 0v8a3 3 0 0 1-6 0zm-4 8v1a7 7 0 0 0 14 0v-1M12 20v3M8 23h8'),play=svg('m8 5 12 7-12 7z'),x=svg('m6 6 12 12M18 6 6 18'),stop=svg('M6 6h12v12H6z');
let drafts=[],published=new Map(),active=null,category='',dirty=false,busy=false,recording=null,preparing=null,recordTimer=null,autosaveTimer=null,saving=null,revision=0,toastTimer=null,preview=null,mutatingDraft=false,draftAction=null;
const doc=()=>active?.document;
const cats=()=>[...new Set(doc()?.entries?.map(w=>w.category)||[])];
function toast(message){const t=$('#studio-toast');t.textContent=message;t.classList.add('show');clearTimeout(toastTimer);toastTimer=setTimeout(()=>t.classList.remove('show'),4500)}
function status(s,err=false){const el=$('#auth-status');if(el){el.textContent=s;el.classList.toggle('error',err)}else toast(s)}
function stopPreview(){if(preview){preview.pause();preview.src='';preview=null}}
function statusText(s){const el=$('#save-status');if(el)el.textContent=s}
function updateStats(){
 if(!active)return;
 const entries=doc().entries,filled=entries.filter(e=>e.term.trim()&&e.meaning.trim()).length,voices=entries.filter(e=>e.audio_path).length;
 const values={filled,total:entries.length,voices};
 for(const [key,value] of Object.entries(values)){const el=$('[data-stat="'+key+'"]');if(el)el.textContent=value}
 const bar=$('#completion');if(bar)bar.style.width=(entries.length?Math.round(filled/entries.length*100):0)+'%';
 const pct=$('#complete-label');if(pct)pct.textContent=entries.length?Math.round(filled/entries.length*100)+'% terisi':'0% terisi';
 const publishButton=$('#publish');if(publishButton)publishButton.disabled=busy;
 const saveButton=$('#save');if(saveButton)saveButton.disabled=busy;
}
function touch(){dirty=true;revision++;statusText('Perubahan belum tersimpan');updateStats();clearTimeout(autosaveTimer);autosaveTimer=setTimeout(()=>save().catch(e=>statusText('Gagal menyimpan: '+e.message)),1600)}
async function save(force=false){
 clearTimeout(autosaveTimer);if(!active||mutatingDraft)return;
 if(saving){await saving;if(mutatingDraft||(!dirty&&!force))return;}
 if(!dirty&&!force)return;
 const target=active,id=target.id,version=revision,data=JSON.parse(JSON.stringify(target.document));
 statusText('Menyimpan draf…');saving=api.saveDraft(id,data);
 try{await saving;target.updated_at=new Date().toISOString();if(active===target&&version===revision){dirty=false;statusText('Tersimpan di cloud');}else if(active===target){statusText('Perubahan baru menunggu disimpan');}}
 catch(e){if(active===target)statusText('Belum tersimpan · '+e.message);throw e}
 finally{saving=null}
}
function renderLogin(recovery=false){
 $('#signout').hidden=true;
 app.innerHTML='<div class="login-wrap"><section class="welcome"><img src="./wowo-happy.svg" alt="Wowo"><h1>Rawat bahasa.<br>Wariskan suara.</h1><p>Buat kelas bahasa daerah, lengkapi kosakata, dan rekam pelafalan bersama penutur.</p></section><section class="login-card"><h1>'+(recovery?'Kata sandi baru':'Masuk ke Studio')+'</h1><p class="muted">'+(recovery?'Atur kembali akses admin.':'Ruang kerja admin DarfinLingo.')+'</p><form id="login-form" data-recovery="'+recovery+'">'+(recovery?'':'<div><label for="email">Email admin</label><input id="email" type="email" autocomplete="email" placeholder="nama@email.com" required></div>')+'<div><label for="password">Kata sandi</label><input id="password" type="password" minlength="8" autocomplete="'+(recovery?'new-password':'current-password')+'" placeholder="Minimal 8 karakter" required></div><button class="primary" type="submit">'+(recovery?'Simpan kata sandi':'Masuk')+'</button></form>'+(!recovery?'<div class="login-tools"><button id="forgot-password" class="text-button">Lupa sandi</button></div><p class="note">Studio khusus admin. Pendaftaran akun baru telah ditutup.</p>':'')+'<p id="auth-status" class="status" role="status"></p></section></div>';
}
async function load(){
 if(!await api.verifyAdmin())throw Error('Akses admin tidak diizinkan.');
 [drafts,published]=await Promise.all([api.loadDrafts(),api.listPublished().then(list=>new Map(list.map(r=>[r.id,r.updated_at])))]);
 drafts=drafts.filter(d=>!d.document?.builtin_id);$('#signout').hidden=false;active=drafts[0]||null;category=active?cats()[0]||'':'';dirty=false;render();
}
function render(){
 const list=drafts.map(d=>'<button type="button" data-draft="'+esc(d.id)+'" class="draft '+(active?.id===d.id?'active':'')+'"><span class="draft-glyph">'+esc((d.document.name||'BA').slice(0,2).toUpperCase())+'</span><span class="draft-copy"><b>'+esc(d.document.name||'Bahasa baru')+'</b><small>'+ (published.has(d.id)?'Terbit · dapat diperbarui':'Draf')+' · '+(d.document.entries?.length||0)+' kata</small></span></button>').join('');
 app.innerHTML='<div class="shell"><aside class="sidebar"><button id="new-language" class="primary">＋ Bahasa baru</button><a class="library-nav" href="./studio-library.html">Kelola 31 bahasa bawaan <small>Edit kosakata dan rekam suara penutur ↗</small></a><h2>Bahasa saya</h2><div class="drafts">'+list+'</div></aside><section class="workspace" id="workspace">'+(active?editor():'<section class="panel empty"><img src="./wowo-think.svg" alt=""><h1>Mulai kelas bahasa baru</h1><p>Pilih kategori dari '+TEMPLATE_COUNT+' kosakata harian yang sudah disiapkan. Masukkan padanan serta suara penutur.</p><button class="primary" id="empty-new">＋ Buat bahasa baru</button></section>')+'</section></div>';
 updateStats();statusText(dirty?'Perubahan belum tersimpan':'Tersimpan di cloud');
}
function editor(){
 const d=doc(),categories=cats(),current=category||categories[0]||'',pub=published.has(active.id);
 if(!categories.includes(current))category=categories[0]||'';
 const fields=[['name','Nama bahasa','Contoh: Bahasa Lasalimu',80],['native','Nama dalam bahasa asli (opsional)','Nama lokal',80],['region','Wilayah / asal penutur','Contoh: Buton, Sulawesi Tenggara',120],['variety','Ragam / dialek (opsional)','Contoh: ragam setempat',80]].map(([key,label,ph,max])=>'<div class="field"><label for="field-'+key+'">'+label+'</label><input id="field-'+key+'" data-field="'+key+'" maxlength="'+max+'" placeholder="'+ph+'" value="'+esc(d[key])+'"></div>').join('');
 const categoryButtons=categories.map(c=>'<button type="button" class="category '+(category===c?'active':'')+'" data-category="'+esc(c)+'">'+esc(c)+' · '+d.entries.filter(e=>e.category===c&&e.term.trim()).length+'/'+d.entries.filter(e=>e.category===c).length+'</button>').join('');
 const opts=Object.keys(TEMPLATE).map(c=>'<option value="'+esc(c)+'">'+esc(c)+' ('+TEMPLATE[c].split('|').length+' kata)</option>').join('');
 const words=d.entries.filter(e=>e.category===category).map((e,i)=>'<div class="word-row" data-row="'+esc(e.id)+'"><span class="word-number">'+(i+1)+'</span><input class="word-input meaning" aria-label="Arti Indonesia '+(i+1)+'" data-entry="'+esc(e.id)+'" data-key="meaning" value="'+esc(e.meaning)+'" maxlength="160" placeholder="Arti Indonesia"><input class="word-input translation" aria-label="Padanan bahasa daerah '+esc(e.meaning)+'" data-entry="'+esc(e.id)+'" data-key="term" value="'+esc(e.term)+'" maxlength="160" placeholder="Kata dalam bahasa daerah"><div class="record-actions"><button type="button" class="record-btn '+(e.audio_path?'has-audio':'')+'" data-record="'+esc(e.id)+'" aria-label="'+(e.audio_path?'Rekam ulang':'Rekam')+' '+esc(e.meaning)+'">'+mic+'<span>'+(e.audio_path?'Ulang':'Rekam')+'</span></button>'+(e.audio_path?'<button type="button" class="play-btn" data-play="'+esc(e.id)+'" aria-label="Putar rekaman '+esc(e.meaning)+'">'+play+'</button>':'')+'</div><button type="button" class="remove-btn" data-remove="'+esc(e.id)+'" aria-label="Hapus baris '+esc(e.meaning)+'">'+x+'</button></div>').join('');
 return '<div class="page-head"><div><h1>'+esc(d.name||'Bahasa baru')+'</h1><p>'+ (pub?'Sudah terbit. Perubahan draf tidak tampil sampai dipublikasikan ulang.':'Draf bahasa · hanya admin yang dapat melihat.')+'</p></div><div class="head-buttons"><button id="save" class="secondary">Simpan draf</button><button id="publish" class="primary" disabled>↗ '+(pub?'Publish pembaruan':'Publish bahasa')+'</button>'+(!pub?'<button id="delete-draft" class="danger-outline">Hapus draf</button>':'')+'</div></div><div class="stats"><div class="stat"><b data-stat="filled">0</b><small>Kata terisi</small></div><div class="stat"><b data-stat="total">0</b><small>Total template</small></div><div class="stat"><b data-stat="voices">0</b><small>Rekaman suara</small></div></div><section class="panel"><div class="panel-head"><div><h2>Identitas bahasa</h2><p>Nama dan wilayah akan tampil di katalog pengguna.</p></div><span class="count-tag">'+(pub?'Terbit':'Draf')+'</span></div><div class="form-grid">'+fields+'</div></section>'+speakerPanel(esc,d.speaker)+'<section class="panel"><div class="panel-head"><div><h2>Template kosakata</h2><p>'+TEMPLATE_COUNT+' kata siap diisi dalam '+Object.keys(TEMPLATE).length+' kategori.</p></div></div><div class="categories">'+categoryButtons+'</div><div class="template-add"><select id="template-select" aria-label="Pilih kategori template">'+opts+'</select><button id="add-template" class="secondary">＋ Tambah kategori</button></div><div class="template-tools"><button id="restore-template" class="secondary">↺ Kembalikan template</button><button id="reset-template" class="danger-outline">Mulai ulang dari awal</button></div><p class="template-hint">Pulihkan kategori yang hilang tanpa menghapus isian. Mulai ulang mengosongkan kosakata dan rekaman draf.</p><div class="progress" aria-hidden="true"><span id="completion"></span></div><div class="footer-controls"><span id="complete-label" class="muted"></span><span id="save-status" class="save-info" role="status"></span></div></section><section class="panel"><div class="panel-head"><div><h2>'+esc(category||'Kosakata')+'</h2><p>Masukkan kata daerah dan rekam suara yang benar dari penutur.</p></div>'+(category?'<button id="add-word" class="secondary">＋ Kata baru</button>':'')+'</div><div class="words"><div class="word-header"><span>No.</span><span>Bahasa Indonesia</span><span>Bahasa daerah</span><span>Audio</span><span></span></div>'+words+'</div><div class="notice">Hitung mundur 3 detik, lalu bicara saat tombol berubah merah. Rekam hingga '+MAX_SECONDS+' detik per kata. Mikrofon hanya digunakan setelah tombol Rekam ditekan. Rekaman draf privat; audio yang dipublikasikan dapat didengar semua pengguna.</div></section>';
}
function askDraftAction(action){
 if(!active||busy)return;
 if(action==='delete'&&published.has(active.id))return;
 draftAction={action,id:active.id};
 const title=action==='delete'?'Hapus draf bahasa?':'Mulai ulang template?';
 const info=action==='delete'?'Draf “'+(doc().name||'Bahasa baru')+'” dan semua isian akan dihapus dari daftar Studio. Tindakan ini tidak menghapus bahasa publik atau rekaman publik.':'Semua kosakata, terjemahan dan referensi rekaman di draf akan diganti dengan 22 kata Anggota tubuh yang kosong. Identitas bahasa dan nama penutur tetap ada. Versi terbit tidak berubah.';
 $('#draft-confirm-title').textContent=title;$('#draft-confirm-summary').textContent=info;
 $('#draft-approve').textContent=action==='delete'?'Hapus draf':'Mulai ulang';$('#draft-confirm').showModal();
}
async function applyDraftAction(){
 const selection=draftAction;draftAction=null;$('#draft-confirm').close();
 if(!selection||busy||active?.id!==selection.id||(selection.action==='delete'&&published.has(selection.id)))return;
 const target=active;clearTimeout(autosaveTimer);mutatingDraft=true;setBusy(true);stopPreview();
 try{
  // Wait for existing writes; prevent a queued autosave from recreating a deleted row.
  if(saving)await saving;
  if(selection.action==='delete'){
   await api.deleteDraft(target.id);
   drafts=drafts.filter(d=>d.id!==target.id);active=drafts[0]||null;category=cats()[0]||'';dirty=false;revision++;
   toast('Draf berhasil dihapus.');
  }else{
   const next={...target.document,entries:initialTemplate()};
   await api.saveDraft(target.id,next);
   target.document=next;target.updated_at=new Date().toISOString();category='Anggota tubuh';dirty=false;revision++;
   toast('Template awal berhasil dikembalikan.');
  }
 }catch(error){
  toast('Operasi gagal · '+error.message+' — draf tetap tersedia di layar.');
 }finally{mutatingDraft=false;busy=false;render();$('#signout').disabled=false;}
}
async function restoreMissing(){
 if(!active||busy)return;
 const entries=restoreTemplate(doc().entries);
 if(entries.length>400){toast('Maksimal 400 kata. Kurangi kata tambahan atau gunakan Mulai ulang.');return;}
 if(entries.length===doc().entries.length){toast('Semua template sudah tersedia.');return;}
 const added=entries.length-doc().entries.length;
 doc().entries=entries;category=category||'Anggota tubuh';touch();render();setBusy(true);
 try{await save(true);toast(added+' kata template dipulihkan. Isian lama tetap ada.');}catch(error){toast('Template dipulihkan di layar, belum tersimpan: '+error.message);}finally{busy=false;render();$('#signout').disabled=false;}
}
async function create(){
 if(busy)return;
 try{await save();const id=crypto.randomUUID();active={id,document:{name:'',native:'',region:'',variety:'',speaker:'',entries:initialTemplate()},updated_at:new Date().toISOString()};drafts.unshift(active);category='Anggota tubuh';dirty=true;revision++;render();await save(true);$('#field-name').focus();toast('Draf bahasa baru siap diisi.');}catch(e){toast(e.message)}
}
function setBusy(value){busy=value;document.querySelectorAll('#studio button,#studio input,#studio select,#signout').forEach(el=>{el.disabled=value});if(!value)updateStats();}
function findEntry(id){return doc()?.entries.find(e=>e.id===id)}
async function record(id,button){
 if(recording?.id===id){await finishRecording();return}
 if(preparing?.id===id){preparing.controller.abort();button.disabled=true;return}
 if(busy||recording||!findEntry(id))return;
 if(!requireSpeaker(toast))return;
 if(!findEntry(id).term.trim()){toast('Masukkan padanan bahasa daerah sebelum merekam.');button.closest('.word-row').querySelector('.translation').focus();return}
 stopPreview();setBusy(true);button.disabled=false;button.innerHTML=mic+'<span>Menyiapkan…</span>';
 try{
  const controller=new AbortController();preparing={id:id,controller};
  const cap=await capture({signal:controller.signal,onCountdown:n=>{
   preparing.counting=true;if(document.hidden){preparing.controller.abort();return}button.classList.add('countdown');button.setAttribute('aria-live','polite');button.innerHTML='<strong>'+n+'</strong><span>Siap · batal</span>';
  }});
  preparing=null;button.classList.remove('countdown');button.removeAttribute('aria-live');recording={id:id,cap,button,start:Date.now()};button.classList.add('recording');button.innerHTML=stop+'<span>Bicara sekarang</span>';
  recordTimer=setInterval(()=>{if(!recording)return;const elapsed=Math.floor((Date.now()-recording.start)/1000);button.querySelector('span').textContent=elapsed<2?'Bicara sekarang':elapsed+' dtk';if(elapsed>=MAX_SECONDS)finishRecording()},250);
 }catch(e){preparing=null;setBusy(false);render();toast(e.name==='AbortError'?'Perekaman dibatalkan.':'Tidak dapat merekam: '+(e.message||'Izinkan mikrofon di browser.'))}
}
async function finishRecording(){
 const r=recording;if(!r)return;recording=null;clearInterval(recordTimer);r.button.disabled=true;r.button.innerHTML='<span>Unggah…</span>';
 try{const blob=await r.cap.stop();const entry=findEntry(r.id);if(!entry)throw Error('Baris draf tidak ditemukan.');const path=active.id+'/'+entry.id+'/'+crypto.randomUUID()+'.wav';await api.uploadRecording(path,blob);entry.audio_path=path;entry.spoken_term=entry.term.trim();touch();await save(true);toast('Rekaman tersimpan di cloud.');}
 catch(e){toast('Rekaman belum tersimpan: '+e.message)}
 finally{busy=false;render();$('#signout').disabled=false}
}
async function previewRecording(id){
 const entry=findEntry(id);if(!entry?.audio_path||busy)return;
 stopPreview();try{const blob=await api.draftRecording(entry.audio_path),url=URL.createObjectURL(blob);preview=new Audio(url);const a=preview;a.onended=a.onerror=()=>URL.revokeObjectURL(url);await a.play();toast('Memutar rekaman penutur.');}catch(e){toast(e.message)}
}
function askPublish(){
 if(!active||busy)return;
 const issues=validateDraft(doc());if(issues.length){toast(issues[0]);return}
 const n=doc().entries.length,voices=doc().entries.filter(e=>e.audio_path).length;
 $('#publish-summary').textContent=doc().name+' · '+n+' kata, '+voices+' rekaman'+(voices?' oleh '+doc().speaker:'')+'. '+(voices<n?'Kata tanpa rekaman tetap tersedia di kamus, tetapi tidak dipakai dalam listening. ':'')+'Bahasa akan muncul di katalog publik setelah sinkronisasi.';
 $('#consent').checked=false;$('#publish-approve').disabled=true;$('#publish-confirm').showModal();
}
async function publish(){
 if(!$('#consent').checked||busy)return;
 $('#publish-confirm').close();setBusy(true);
 try{await save(true);const entries=doc().entries.filter(e=>e.audio_path);let done=0;
 for(const item of entries){statusText('Menyiapkan audio '+(++done)+'/'+entries.length+'…');await api.copyRecording(item.audio_path);}
 statusText('Menerbitkan bahasa…');const result=await api.publishDraft(active.id);if(!result?.id)throw Error('Server tidak mengonfirmasi publikasi.');
 published.set(active.id,new Date().toISOString());toast('Berhasil terbit! '+result.entries+' kata kini tersedia.');}
 catch(e){toast('Publish gagal: '+e.message+' — draf tetap tersimpan.')}
 finally{busy=false;render();$('#signout').disabled=false}
}
app.addEventListener('input',e=>{
 if(!active||busy)return;const f=e.target.dataset.field,entry=e.target.dataset.entry,key=e.target.dataset.key;
 if(e.target.id==='voice-name'){doc().speaker=speakerName(e.target.value);touch();return}
 if(f&&['name','native','region','variety'].includes(f)){doc()[f]=e.target.value;touch()}
 else if(entry&&['term','meaning'].includes(key)){const row=findEntry(entry);if(row){row[key]=e.target.value;touch()}}
});
app.addEventListener('submit',async e=>{
 if(e.target.id!=='login-form')return;e.preventDefault();const pw=$('#password').value,btn=e.target.querySelector('button[type=submit]');btn.disabled=true;status('Memproses…');
 try{if(e.target.dataset.recovery==='true'){await api.changePassword(pw);await api.logout();renderLogin();status('Sandi diperbarui. Silakan masuk.');return}await api.login($('#email').value.trim(),pw);await load()}
 catch(err){status(err.message,true);btn.disabled=false}
});
app.addEventListener('click',async e=>{
 const b=e.target.closest('button');if(!b||b.disabled)return;
 try{
  if(b.id==='forgot-password'){const email=$('#email').value.trim();if(!email){status('Masukkan email dahulu.',true);return}b.disabled=true;await api.resetPassword(email);status('Jika akun tersedia, tautan reset dikirim ke email.');b.disabled=false;return}
  if(b.dataset.record){await record(b.dataset.record,b);return}
  if(busy)return;
  if(b.id==='new-language'||b.id==='empty-new'){await create();return}
  if(b.dataset.draft){await save();stopPreview();active=drafts.find(d=>d.id===b.dataset.draft);category=cats()[0]||'';dirty=false;render();return}
  if(b.id==='save'){await save(true);toast('Draf disimpan.');return}
  if(b.id==='publish'){askPublish();return}
  if(b.id==='restore-template'){await restoreMissing();return}
  if(b.id==='reset-template'){askDraftAction('reset');return}
  if(b.id==='delete-draft'){askDraftAction('delete');return}
  if(b.id==='add-template'){const c=$('#template-select').value;const updated=addTemplate(doc().entries,c);if(updated.length>400){toast('Maksimal 400 kata per bahasa.');return}doc().entries=updated;category=c;touch();render();return}
  if(b.dataset.category){stopPreview();category=b.dataset.category;render();return}
  if(b.id==='add-word'){if(doc().entries.length>=400){toast('Maksimal 400 kata.');return}doc().entries.push(newEntry(category));touch();render();document.querySelector('.word-row:last-child .meaning')?.focus();return}
  if(b.dataset.play){await previewRecording(b.dataset.play);return}
  if(b.dataset.remove){const item=findEntry(b.dataset.remove);if(item?.term?.trim()||item?.audio_path){if(!window.confirm('Hapus baris ini dari draf? Versi terbit tidak berubah sampai dipublikasikan ulang.'))return}doc().entries=doc().entries.filter(w=>w.id!==b.dataset.remove);category=cats().includes(category)?category:cats()[0]||'';touch();render();return}
 }catch(err){toast(err.message);b.disabled=false}
});
$('#draft-cancel').addEventListener('click',()=>{draftAction=null;$('#draft-confirm').close()});
$('#draft-confirm').addEventListener('cancel',()=>{draftAction=null});
$('#draft-approve').addEventListener('click',applyDraftAction);
$('#consent').addEventListener('change',()=>$('#publish-approve').disabled=!$('#consent').checked);
$('#publish-approve').addEventListener('click',publish);$('#publish-cancel').addEventListener('click',()=>$('#publish-confirm').close());
$('#signout').addEventListener('click',async()=>{if(busy)return;try{await save();stopPreview();await api.logout();active=null;drafts=[];renderLogin()}catch(e){toast('Simpan draf dahulu: '+e.message)}});
window.addEventListener('beforeunload',e=>{if(dirty||busy){e.preventDefault();e.returnValue='';}});window.addEventListener('pagehide',()=>{preparing?.controller.abort();recording?.cap.cancel();clearInterval(recordTimer);stopPreview()});
document.addEventListener('visibilitychange',()=>{if(document.hidden&&preparing?.counting)preparing.controller.abort()});
(async()=>{
 const hash=location.hash;
 if(hash.includes('access_token=')){history.replaceState(null,'',location.pathname+location.search);try{if(await api.acceptRecovery(hash)){renderLogin(true);return}}catch{}}
 if(api.signedIn()){try{await load();return}catch(e){renderLogin();status('Sesi perlu masuk ulang: '+e.message,true);return}}
 renderLogin();
})();
