import {access,readFile,readdir} from 'node:fs/promises';
for(const f of ['index.html','style.css','app.js','android-release.js','ios.html','pwa-install.js','studio.html','studio-library.html','studio-library.js','studio-builtin-data.js','studio-builtin-ids.js','studio.css','studio.js','studio-api.js','studio-catalog.js','language-news.js','studio-config.js','studio-template.js','studio-speaker.js','studio-record.js','studio-worklet.js','dialogs.js','logic.js','data/lessons.js','data/world-words.js','data/advanced.js','data/regional.json','data/nusax.json','sw.js','manifest.webmanifest','icon.svg','icon-maskable.svg','icon-192.png','icon-512.png','icon-maskable-512.png','frog.svg','audio-engine.js','data/audio-recordings.json','data/audio-neural.json','wowo-happy.svg','wowo-sad.svg','wowo-combo.svg','wowo-listen.svg','wowo-think.svg','wowo-finish.svg'])await access('public/'+f);
const app=await readFile('public/app.js','utf8');
for(const f of (await readdir('public/data')).filter(f=>f.endsWith('.json'))){
 JSON.parse(await readFile('public/data/'+f,'utf8'));
 if(f!=='audio-sim.json'&&!app.includes(f))throw Error('Not loaded: '+f);
}
const clips=JSON.parse(await readFile('public/data/audio-neural.json','utf8'));
for(const clip of Object.values(clips)){if(!/^audio\/neural\/[A-Za-z0-9_-]+\.mp3$/.test(clip.file))throw Error('Bad clip path');await access('public/'+clip.file);}
console.log('DarfinLingo · Cloudflare Pages assets verified');
