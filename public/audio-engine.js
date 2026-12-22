// Preference: a licensed human recording, a generated model clip, or a matching system voice.
const LANG_TAGS={jv:['jv','jav'],su:['su','sun'],ban:['ban'],bug:['bug'],ace:['ace'],min:['min'],bbc:['bbc'],bjn:['bjn'],mad:['mad'],nij:['nij'],wakatobi:['bhq','khc'],wolio:['wlo'],cia:['cia'],muna:['mnb'],mak:['mak'],tolaki:['lbw'],kulisusu:['vkl'],moronene:['mqn'],lasalimu:['llm']};
const base=s=>String(s||'').toLowerCase().split(/[-_]/)[0];
export function matchVoice(language,voices,card={}){
 if(!language)return null;
 const tags=language.group==='Dunia'?[base(language.locale)]:(LANG_TAGS[language.id]||[]);
 const allowed=language.id==='wakatobi'?(card.ref==='north'?['khc']:card.ref==='112'||card.ref==='south'?['bhq']:[]):tags;
 const locale=(language.group==='Dunia'?language.locale:'')?.toLowerCase().replaceAll('_','-')||'';
 const score=v=>(v.localService===false?3:0)+(/natural|neural|premium|enhanced/i.test(v.name||'')?4:0)+(v.default?1:0);
 return (voices||[]).filter(v=>allowed.includes(base(v.lang))&&(!locale.includes('-')||v.lang.toLowerCase().replaceAll('_','-')===locale)).sort((a,b)=>score(b)-score(a))[0]||null;
}
export const sourceKind=(card,language,recordings,generated,voices=[])=>{
 if(recordings?.[card.id])return 'recorded';
 if(generated?.[card.id]?.lang===language.id)return 'generated';
 if(matchVoice(language,voices,card))return 'voice';
 return null;
};
export const kindLabel=kind=>({recorded:'Rekaman penutur',generated:'Suara AI · dihasilkan dari model bahasa',voice:'Suara sintetis perangkat'})[kind]||'Audio belum tersedia';
export const practicePool=(entries,kindOf)=>entries.filter(c=>['recorded','generated','voice'].includes(kindOf(c)));
export class AudioEngine{
 constructor({onStatus=()=>{}}={}){this.onStatus=onStatus;this.recordings={};this.generated={};this.token=0;this.current=null;this.media=null;}
 setData(recordings,generated){this.recordings=recordings||{};this.generated=generated||{};}
 voices(){return globalThis.speechSynthesis?.getVoices?.()||[]}
 kind(card,language){return sourceKind(card,language,this.recordings,this.generated,this.voices())}
 stop({silent=false}={}){
  this.token++;
  if(this.media){this.media.pause();this.media.removeAttribute('src');this.media.load();this.media=null}
  globalThis.speechSynthesis?.cancel?.();this.current=null;if(!silent)this.onStatus({state:'idle'});
 }
 async play(card,language,{slow=false}={}){
  this.stop({silent:true});const token=this.token;let kind=this.kind(card,language);
  if(!kind){this.onStatus({state:'error',message:'Audio untuk kata ini belum tersedia.'});return false}
  this.current=card.id;this.onStatus({state:'loading',kind,id:card.id,message:'Menyiapkan audio…'});
  const started=()=>{if(token===this.token)this.onStatus({state:'playing',kind,id:card.id,message:kindLabel(kind)})};
  const done=()=>{if(token===this.token){this.current=null;this.onStatus({state:'idle',kind,id:card.id,message:'Selesai · '+kindLabel(kind)})}};
  const fail=()=>{if(token===this.token){this.current=null;this.onStatus({state:'error',kind,id:card.id,message:'Audio tidak dapat diputar. Periksa koneksi lalu coba lagi.'})}};
  try{
   if(kind==='voice'){
    const voice=matchVoice(language,this.voices(),card),speech=new SpeechSynthesisUtterance(card.term);
    speech.voice=voice;speech.lang=voice.lang;speech.rate=slow?.72:.93;speech.onstart=started;speech.onend=done;speech.onerror=fail;speechSynthesis.speak(speech);return true;
   }
   const url=kind==='generated'?'./'+this.generated[card.id].file:this.recordings[card.id].url;
   const media=new Audio(url);this.media=media;media.preload='auto';media.playbackRate=slow?.75:1;media.onended=done;media.onerror=fail;
   await media.play();if(token!==this.token){media.pause();return false}started();return true;
  }catch(e){fail();return false}
 }
}
