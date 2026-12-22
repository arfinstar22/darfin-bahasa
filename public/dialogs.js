// Shared confirmation copy and behavior. All destructive actions remain opt-in.
export function leaveDialogDetails(session,totalXP){
 const total=session.items.length,done=Math.min(total,Math.max(0,session.index+(session.answered?1:0)));
 return {kind:'leave',title:'Akhiri latihan?',description:'XP yang sudah diperoleh tetap tersimpan, tetapi sesi ini akan dimulai dari awal jika kamu kembali.',cancelLabel:'Lanjutkan latihan',confirmLabel:'Akhiri sesi',details:{done,total,xp:Math.max(0,totalXP-session.xpStart)}};
}
export const resetDialogDetails=()=>({kind:'danger',title:'Reset progres belajar?',description:'XP, riwayat belajar, pengaturan, flashcard, dan draf kontribusi akan dihapus dari perangkat ini. Rekaman suara tetap tersimpan.',cancelLabel:'Batal',confirmLabel:'Reset progres',note:'Tindakan ini tidak dapat dibatalkan.'});
export const deleteRecordingDetails=term=>({kind:'danger',title:'Hapus rekaman suara?',description:term?'Rekaman lokal untuk “'+term+'” akan dihapus dari perangkat ini. Materi dan audio publik tidak ikut terhapus.':'Rekaman lokal akan dihapus dari perangkat ini.',cancelLabel:'Simpan rekaman',confirmLabel:'Hapus rekaman',note:'Pastikan kamu sudah mengunduh cadangan jika diperlukan.'});

const icons={
 leave:'<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><path d="M10 17l5-5-5-5m5 5H3m12-9h4a2 2 0 0 1 2 2v14a2 2 0 0 1-2 2h-4"/></svg>',
 danger:'<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><path d="M12 9v4m0 4h.01M10.3 3.9 2.8 17a2 2 0 0 0 1.7 3h15a2 2 0 0 0 1.7-3L13.7 3.9a2 2 0 0 0-3.4 0Z"/></svg>'
};
let pending=null;
export function showConfirmation(config,onConfirm){
 const dialog=document.getElementById('confirmation-dialog');
 if(!dialog||dialog.open||pending)return false;
 const q=id=>dialog.querySelector('#'+id);
 const prior=document.activeElement;
 dialog.dataset.kind=config.kind;
 q('confirmation-symbol').innerHTML=icons[config.kind]||icons.danger;
 q('confirmation-title').textContent=config.title;
 q('confirmation-description').textContent=config.description;
 q('confirmation-cancel').textContent=config.cancelLabel;
 q('confirmation-accept').textContent=config.confirmLabel;
 q('confirmation-progress').hidden=!config.details;
 if(config.details){
  const {done,total,xp}=config.details;
  q('confirmation-count').textContent=done+' dari '+total+' langkah';
  q('confirmation-xp').textContent='+'+xp+' XP';
  q('confirmation-bar').max=Math.max(1,total);q('confirmation-bar').value=done;
 }
 q('confirmation-note').hidden=!config.note;
 q('confirmation-note').textContent=config.note||'';
 const fallback=typeof dialog.showModal!=='function';
 const background=document.getElementById('confirmation-backdrop'),app=document.getElementById('app');
 const finish=accept=>{
  if(!pending)return;
  pending=null;dialog.removeEventListener('cancel',onCancel);dialog.removeEventListener('click',onClick);dialog.removeEventListener('keydown',onKey);
  document.documentElement.classList.remove('confirmation-open');
  if(fallback){dialog.removeAttribute('open');background.hidden=true;app.inert=false;dialog.classList.remove('fallback')}else if(dialog.open)dialog.close();
  if(accept)onConfirm?.();
  else if(prior?.isConnected)prior.focus({preventScroll:true});
  else document.getElementById('main')?.focus({preventScroll:true});
 };
 const onCancel=e=>{e.preventDefault();finish(false)};
 const onClick=e=>{
  const button=e.target.closest('[data-confirmation]');
  if(button){finish(button.dataset.confirmation==='accept');return;}
  if(e.target===dialog){const r=dialog.getBoundingClientRect();if(e.clientX<r.left||e.clientX>r.right||e.clientY<r.top||e.clientY>r.bottom)finish(false)}
 };
 const onKey=e=>{
  if(fallback&&e.key==='Escape'){e.preventDefault();finish(false)}
  if(fallback&&e.key==='Tab'){const buttons=[...dialog.querySelectorAll('button')];const current=buttons.indexOf(document.activeElement);if((e.shiftKey&&current===0)||(!e.shiftKey&&current===buttons.length-1)){e.preventDefault();buttons[e.shiftKey?buttons.length-1:0].focus()}}
 };
 pending=finish;
 dialog.addEventListener('cancel',onCancel);dialog.addEventListener('click',onClick);dialog.addEventListener('keydown',onKey);
 document.documentElement.classList.add('confirmation-open');
 if(fallback){dialog.classList.add('fallback');dialog.setAttribute('open','');background.hidden=false;app.inert=true}else dialog.showModal();
 q('confirmation-cancel').focus({preventScroll:true});return true;
}
