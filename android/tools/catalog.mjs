import fs from 'node:fs';
import {languages,starter} from '../../public/data/lessons.js';
import {worldWords} from '../../public/data/world-words.js';
import {advanced,regionalCards} from '../../public/data/advanced.js';
import {distractorsFor,typedEligible} from '../../public/logic.js';
const folder='public/data/',read=f=>JSON.parse(fs.readFileSync(folder+f,'utf8'));
const regional=regionalCards(read('regional.json')),corpus=read('nusax.json'),recordings=read('audio-recordings.json'),generated=read('audio-neural.json');
const lexicon=Object.assign({},...fs.readdirSync(folder).filter(f=>f.startsWith('lexicon-')&&f!=='lexicon-sources.json').map(read));
const catalog=languages.map(l=>{
 const words=[starter,worldWords,advanced,lexicon,regional,corpus].flatMap(a=>a[l.id]||[]);
 const items=words.map(c=>({...c,audio:recordings[c.id]||generated[c.id],typedEligible:typedEligible(c),picks:distractorsFor(c,words,()=>0.5).map(x=>x.meaning)}));
 if(items.some(x=>x.picks.length<3))throw Error('Incomplete choices in '+l.id);
 return {...l,items};
});
const file=process.argv[2]||'android/build/assets/lessons.json';
fs.mkdirSync(file.substring(0,file.lastIndexOf('/')),{recursive:true});
fs.writeFileSync(file,JSON.stringify(catalog));
console.log(catalog.length+' languages, '+catalog.reduce((n,l)=>n+l.items.length,0)+' entries');
