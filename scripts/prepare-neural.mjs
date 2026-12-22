// The model process receives only public course text, never user data.
import fs from 'node:fs';
import {languages,starter} from '../public/data/lessons.js';
import {worldWords} from '../public/data/world-words.js';
import {advanced} from '../public/data/advanced.js';
const corpus=JSON.parse(fs.readFileSync('public/data/nusax.json','utf8'));
console.log(JSON.stringify(Object.fromEntries(languages.filter(l=>l.group==='Dunia').map(l=>[l.id,[starter,worldWords,advanced,corpus].flatMap(d=>d[l.id]||[]).map(({id,term,roman})=>({id,term,roman}))]))));
