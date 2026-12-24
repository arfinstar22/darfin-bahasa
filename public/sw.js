// Online first. Cache only the small application shell. Media is never precached.
const CACHE='darfinlingo-shell-4.8-news';
const assets=['./','./index.html','./style.css','./app.js','./android-release.js','./pwa-install.js','./studio-catalog.js','./language-news.js','./studio-builtin-ids.js','./studio-config.js','./icon-192.png','./icon-512.png','./icon-maskable-512.png','./dialogs.js','./logic.js','./audio-engine.js','./recordings.js','./frog.svg','./wowo-happy.svg','./wowo-sad.svg','./wowo-combo.svg','./wowo-listen.svg','./wowo-think.svg','./wowo-finish.svg','./icon.svg','./manifest.webmanifest','./data/lessons.js','./data/world-words.js','./data/advanced.js'];
const paths=new Set(assets.map(a=>new URL(a,location.href).pathname));
self.addEventListener('install',e=>e.waitUntil(caches.open(CACHE).then(c=>c.addAll(assets)).then(()=>self.skipWaiting())));
self.addEventListener('activate',e=>e.waitUntil(caches.keys().then(keys=>Promise.all(keys.filter(k=>k.startsWith('darfinlingo-shell-')&&k!==CACHE).map(k=>caches.delete(k)))).then(()=>self.clients.claim())));
self.addEventListener('fetch',e=>{
 const url=new URL(e.request.url);
 if(e.request.method!=='GET'||url.origin!==location.origin||!paths.has(url.pathname))return;
 e.respondWith((async()=>{const cache=await caches.open(CACHE);try{const response=await fetch(e.request);if(response.ok)await cache.put(url.pathname,response.clone()).catch(()=>{});return response}catch{return await cache.match(url.pathname)||Response.error()}})());
});
