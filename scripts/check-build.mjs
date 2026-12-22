import {access,readFile} from 'node:fs/promises';
for(const f of ['index.html','style.css','app.js','logic.js','data/lessons.js','data/nusax.json','sw.js','manifest.webmanifest','icon.svg'])await access('public/'+f);
JSON.parse(await readFile('public/data/nusax.json','utf8'));console.log('Static Pages output public/ verified');
