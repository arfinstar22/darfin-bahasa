import {access,readFile,readdir} from 'node:fs/promises';
for(const f of ['index.html','style.css','app.js','dialogs.js','logic.js','data/lessons.js','data/world-words.js','data/nusax.json','sw.js','manifest.webmanifest','icon.svg','icon-maskable.svg','icon-192.png','icon-512.png','icon-maskable-512.png','frog.svg','audio-engine.js','recordings.js','data/audio-recordings.json','data/audio-sim.json'])await access('public/'+f);
for(const f of (await readdir('public/data')).filter(f=>f.endsWith('.json')))JSON.parse(await readFile('public/data/'+f,'utf8'));
const sw=await readFile('public/sw.js','utf8');
for(const f of (await readdir('public/data')).filter(f=>f.endsWith('.json')||f.endsWith('.js')))if(!sw.includes('./data/'+f))throw Error('Not cached: '+f);
console.log('Static Pages output public/ verified');

const packs=JSON.parse(await readFile('public/data/audio-sim.json','utf8'));
for(const pack of Object.values(packs))await access('public/audio/'+pack.file);
