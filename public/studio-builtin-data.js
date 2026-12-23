import {languages,starter,topics} from './data/lessons.js';
import {worldWords} from './data/world-words.js';
import {advanced,regionalCards} from './data/advanced.js';
export const builtinLanguages=languages;
export async function loadBuiltinCatalog(fetcher=fetch){
 const names=['regional.json','nusax.json','audio-recordings.json','audio-neural.json','lexicon-wakatobi.json','lexicon-sultra-1.json','lexicon-sultra-2.json','lexicon-sultra-3.json','lexicon-nusantara-1.json','lexicon-nusantara-2.json','lexicon-nusantara-3.json','lexicon-nusantara-4.json'];
 const [reg,corpus,recorded,generated,...lex]=await Promise.all(names.map(async n=>{const r=await fetcher('./data/'+n);if(!r.ok)throw Error('Gagal membuka materi: '+n);return r.json()}));
 const regional=regionalCards(reg),lexicon=Object.assign({},...lex);
 return languages.map(l=>({...l,items:[starter,worldWords,advanced,regional,lexicon,corpus].flatMap(a=>a[l.id]||[]).map(c=>({...c,category:c.category||(c.topic!=null?topics[c.topic]?.name:'Kalimat dalam konteks')||'Kosakata',audio:recorded[c.id]||generated[c.id]||null}))}));
}
export const applyBuiltinPatch=(card,patch)=>patch?{...card,...(patch.term?{term:patch.term}:{}),...(patch.meaning?{meaning:patch.meaning}:{}),studioEdited:!!(patch.term||patch.meaning)}:card;
