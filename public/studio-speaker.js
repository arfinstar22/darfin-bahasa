// One name per language. A draft can keep the name even before the first recording.
export function speakerName(value){
 return String(value??'').normalize('NFC').replace(/[\s\u0000-\u001f\u007f]+/gu,' ').trim().slice(0,80);
}
export function readSpeaker(doc){
 return speakerName(doc?.speaker ?? doc?.entries?.find(e=>e.audio_path&&e.speaker)?.speaker);
}
export function builtinDraft(lang,name,entries){
 const speaker=speakerName(name);
 // Earlier Android releases read the speaker on each recorded item.
 return {builtin_id:lang,speaker,entries:Array.from(entries,e=>({...e,speaker:e.audio_path?speaker:''}))};
}
export function speakerPanel(esc,name,regional=true){
 return '<section class="panel voice-panel"><div class="voice-heading"><svg aria-hidden="true" width="22" height="22" viewBox="0 0 24 24" stroke="currentColor" stroke-width="2" fill="none" stroke-linecap="round"><path d="M3 10v4m4-9v14m5-17v20m5-16v12m4-9v6"/></svg><h2>Pengisi suara</h2></div>'+
 '<div class="voice-fields"><div class="field"><label for="voice-name">Nama atau alias penutur</label><input type="text" id="voice-name" autocomplete="off" maxlength="80" placeholder="Masukkan nama sebelum merekam" aria-describedby="voice-info" value="'+esc(name)+'"></div>'+
 '<p id="voice-info">Isi sekali untuk bahasa ini. '+(regional?'Setelah terbit, nama ini tampil di semua rekaman Studio untuk bahasa ini.':'Nama disimpan bersama rekaman. Kredit di aplikasi khusus bahasa daerah.')+' Gunakan nama dan suara dengan izin penutur.</p></div></section>';
}
export function requireSpeaker(toast){
 const input=document.getElementById('voice-name');
 if(speakerName(input.value))return true;
 input.focus({preventScroll:true});input.scrollIntoView({block:'center'});
 toast('Isi nama atau alias pengisi suara sebelum merekam.');return false;
}
