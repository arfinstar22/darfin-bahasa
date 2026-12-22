// Separate authentic recordings, exact-tag system voices, and offline synthetic approximations.
const LANG_TAGS={jv:['jv','jav'],su:['su','sun'],ban:['ban'],bug:['bug'],ace:['ace'],min:['min'],bbc:['bbc'],bjn:['bjn'],mad:['mad'],nij:['nij'],wakatobi:['bhq','khc'],wolio:['wlo'],cia:['cia'],muna:['mnb'],mak:['mak'],tolaki:['lbw'],kulisusu:['vkl'],moronene:['mqn'],lasalimu:['llm']};
const base=s=>String(s||'').toLowerCase().split(/[-_]/)[0];
export function matchVoice(language, voices, card={}){
 if(!language)return null;
 const tags=language.group==='Dunia'?[base(language.locale)]:(LANG_TAGS[language.id]||[]);
 // The northern and southern Tukang Besi voices must not be silently interchanged.
 const allowed=language.id==='wakatobi'?(card.ref==='north'?['khc']:card.ref==='112'||card.ref==='south'?['bhq']:[]):tags;
 // Never substitute a different named region for a course's declared locale.
 const locale=(language.locale||'').toLowerCase().replaceAll('_','-');
 const matching=(voices||[]).filter(v=>allowed.includes(base(v.lang))&&(!locale.includes('-')||v.lang.toLowerCase().replaceAll('_','-')===locale));
 const score=v=>(v.localService===false?3:0)+(/natural|neural|premium|enhanced/i.test(v.name||'')?4:0)+(v.default?1:0);
 return matching.sort((a,b)=>score(b)-score(a))[0]||null;
}
export const sourceKind=(card,language,recordings,synth,local,voices=[])=>{
 if(local?.has(card.id))return 'local';
 if(recordings?.[card.id])return 'recorded';
 if(matchVoice(language,voices,card))return 'voice';
 if(synth?.[language?.id]?.clips?.[card.id])return 'sim';
 return null;
};
export const kindLabel=kind=>({local:'Rekaman lokal · belum diverifikasi',recorded:'Rekaman penutur',voice:'Suara sintetis perangkat',sim:'Simulasi fonetik (eksperimental)'})[kind]||'Belum ada audio';
export const practicePool=(entries,kindOf,mode)=>entries.filter(c=>mode==='sim'?kindOf(c)==='sim':['local','recorded','voice'].includes(kindOf(c)));
export class AudioEngine{
 constructor({onStatus=()=>{}}={}){this.onStatus=onStatus;this.recordings={};this.synth={};this.local=new Map();this.simEnabled=false;this.cache=new Map();this.token=0;this.current=null;this.ctx=null;this.objectURL=null;this.activeSource=null;this.media=null;}
 setData(recordings,synth,local){this.recordings=recordings||{};this.synth=synth||{};if(local)this.local=local;}
 voices(){return globalThis.speechSynthesis?.getVoices?.()||[]}
 kind(card,language){return sourceKind(card,language,this.recordings,this.simEnabled?this.synth:{},this.local,this.voices())}
 stop({silent=false}={}){
  this.token++;if(this.activeSource){try{this.activeSource.stop()}catch{}this.activeSource=null}
  if(this.media){this.media.pause();this.media.removeAttribute('src');this.media.load();this.media=null}
  if(this.objectURL){URL.revokeObjectURL(this.objectURL);this.objectURL=null}
  globalThis.speechSynthesis?.cancel?.();this.current=null;if(!silent)this.onStatus({state:'idle'});
 }
 async play(card,language,{slow=false,forceSim=false}={}){
  this.stop({silent:true});const token=this.token;let kind=forceSim&&this.synth?.[language?.id]?.clips?.[card.id]?'sim':this.kind(card,language);
  if(!kind){this.onStatus({state:'error',message:'Belum ada audio. Rekam atau impor suara penutur di Studio Suara.'});return false;}
  this.current=card.id;this.onStatus({state:'loading',kind,id:card.id,message:'Menyiapkan audio…'});
  const started=()=>{if(token===this.token)this.onStatus({state:'playing',kind,id:card.id,message:kindLabel(kind)})};
  const done=()=>{if(token===this.token){this.current=null;this.onStatus({state:'idle',kind,id:card.id,message:'Selesai · '+kindLabel(kind)})}};
  const fail=error=>{if(token===this.token){this.current=null;this.onStatus({state:'error',kind,id:card.id,message:error||'Audio tidak dapat diputar. Coba kembali.'})}};
  try{
   if(kind==='sim'){
    const C=globalThis.AudioContext||globalThis.webkitAudioContext;if(!C)throw Error('Peramban tidak mendukung audio offline.');
    this.ctx||=new C();await this.ctx.resume();if(token!==this.token)return false;
    let pack=this.synth[language.id],clip=pack.clips[card.id],buf=this.cache.get(language.id);
    if(!buf){const r=await fetch('./audio/'+pack.file);if(!r.ok)throw Error('Paket suara belum tersedia. Coba saat online.');buf=await this.ctx.decodeAudioData(await r.arrayBuffer());this.cache.set(language.id,buf);while(this.cache.size>2)this.cache.delete(this.cache.keys().next().value)}
    if(token!==this.token)return false;
    const source=this.ctx.createBufferSource();source.buffer=buf;source.playbackRate.value=slow?.75:1;source.connect(this.ctx.destination);this.activeSource=source;source.onended=()=>{if(token===this.token)this.activeSource=null;done()};source.start(0,clip[0],Math.min(clip[1],buf.duration-clip[0]));started();return true;
   }
   if(kind==='voice'){
    const voice=matchVoice(language,this.voices(),card),speech=new SpeechSynthesisUtterance(card.term);speech.voice=voice;speech.lang=voice.lang;speech.rate=slow?.72:.93;speech.onstart=started;speech.onend=done;speech.onerror=()=>fail('Suara perangkat tidak dapat dimainkan.');speechSynthesis.speak(speech);return true;
   }
   let url;if(kind==='local'){this.objectURL=URL.createObjectURL(this.local.get(card.id).blob);url=this.objectURL}else url=this.recordings[card.id].url;
   const media=new Audio(url);this.media=media;media.preload='auto';media.playbackRate=slow?.75:1;media.onended=done;media.onerror=()=>fail(kind==='recorded'?'Rekaman daring belum dapat dimuat. Periksa koneksi atau buka tautan sumber.':'Rekaman lokal tidak dapat diputar.');
   await media.play();if(token!==this.token){media.pause();return false}started();return true;
  }catch(e){fail(e.message);return false;}
 }
}
