import test from 'node:test';
import assert from 'node:assert/strict';
import {TEMPLATE,TEMPLATE_COUNT,addTemplate,validateDraft} from '../public/studio-template.js';
import {normalizePublished,fetchPublished,readPublishedCache} from '../public/studio-catalog.js';
import {encodeWav,MAX_SECONDS} from '../public/studio-record.js';
import {PUBLIC_AUDIO,PUBLIC_KEY,SUPABASE_URL} from '../public/studio-config.js';
const id='12345678-1234-1234-1234-123456789abc';
const entries=Array.from({length:8},(_,i)=>({id:'12345678-1234-1234-1234-'+String(i).padStart(12,'0'),term:'Term '+i,meaning:'Arti '+i,category:'Test',roman:''}));
const doc={name:'Bahasa pengujian',region:'Wilayah uji',entries};
test('templates provide many empty Indonesian prompts, prevent repeat category additions',()=>{
 assert.equal(Object.keys(TEMPLATE).length,14);assert.ok(TEMPLATE_COUNT>=250);
 const first=addTemplate([],'Anggota tubuh');assert.equal(first.length,22);assert.ok(first.every(e=>e.meaning&&e.term===''&&e.audio_path===''));assert.equal(addTemplate(first,'Anggota tubuh').length,22);
 assert.ok(validateDraft({...doc,entries:first}).length);assert.deepEqual(validateDraft(doc),[]);
 assert.ok(validateDraft({...doc,entries:entries.map(e=>({...e,term:'sama'}))}).length);
});
test('published catalog keeps UUIDs stable and rejects foreign audio paths',()=>{
 const cloned=structuredClone(doc);cloned.entries[0].audio_path=id+'/'+entries[0].id+'/'+id+'.wav';cloned.entries[1].audio_path='https://other.test/file.wav';
 const out=normalizePublished([{id,document:cloned},{id,document:cloned},{id:'bad',document:cloned}]);
 const course='studio-'+id;assert.equal(out.languages.length,1);assert.equal(out.entries[course].length,8);
 assert.equal(out.recordings[course+'-'+entries[0].id].url,PUBLIC_AUDIO+cloned.entries[0].audio_path);
 assert.equal(Object.keys(out.recordings).length,1);assert.equal(normalizePublished([{id,document:{...doc,entries:entries.slice(0,7)}}]).languages.length,0);
});
test('16k mono WAV bounded by storage quota',async()=>{
 const samples=new Float32Array(48000*MAX_SECONDS).fill(.25);const wave=encodeWav(samples,48000);
 const d=new DataView(await wave.arrayBuffer());assert.equal(wave.type,'audio/wav');assert.equal(wave.size,44+16000*MAX_SECONDS*2);assert.equal(d.getUint32(24,true),16000);assert.equal(d.getUint16(22,true),1);assert.equal(d.getUint16(34,true),16);assert.equal(d.getUint32(40,true),wave.size-44);assert.ok(wave.size<524288);
});
test('public network catalog reads without admin bearer token and preserves cache on failure',async()=>{
 const map=new Map(),storage={getItem:k=>map.get(k),setItem:(k,v)=>map.set(k,v)};
 const item={id,document:doc};
 const rows=await fetchPublished({storage,fetcher:async(url,options)=>{assert.ok(url.startsWith(SUPABASE_URL+'/rest/v1/dl_published'));assert.equal(options.headers.apikey,PUBLIC_KEY);assert.equal(options.headers.Authorization,undefined);return {ok:true,json:async()=>[item]}}});
 assert.deepEqual(rows,[item]);await assert.rejects(fetchPublished({storage,fetcher:async()=>({ok:false})}));assert.deepEqual(readPublishedCache(storage),rows);
});

test('Studio opens all bundled courses with stable, globally distinct IDs',async()=>{
 const {loadBuiltinCatalog}=await import('../public/studio-builtin-data.js');
 const {readFile}=await import('node:fs/promises');
 const data=await loadBuiltinCatalog(async url=>({ok:true,json:async()=>JSON.parse(await readFile(new URL('../public/'+url.slice(2),import.meta.url),'utf8'))}));
 assert.equal(data.length,31);const all=data.flatMap(l=>l.items);
 assert.equal(all.length,10611);assert.equal(new Set(all.map(c=>c.id)).size,all.length);
 for(const id of ['wakatobi','wolio','cia','muna','lasalimu'])assert.ok(data.find(l=>l.id===id).items.length>100);
});
test('single built-in recording publishes in place, preserves original ID, blocks foreign paths',async()=>{
 const {BUILTIN_IDS}=await import('../public/studio-builtin-ids.js');
 const {applyBuiltinPatch}=await import('../public/studio-builtin-data.js');
 const rid=BUILTIN_IDS.wakatobi,base={id:'abvd-112-112',term:'lima',meaning:'Tangan',source:'abvd',category:'Tubuh'};
 const patch={id:base.id,meaning:'Tangan (koreksi)',audio_path:rid+'/'+id+'/'+id+'.wav',spoken_term:'lima',speaker:'Penutur',accent:'Binongko'};
 const out=normalizePublished([{id:rid,document:{builtin_id:'wakatobi',entries:[patch]}}]);
 assert.equal(out.languages.length,0);assert.equal(out.overrides[base.id].language,'wakatobi');assert.equal(out.recordings[base.id].url,PUBLIC_AUDIO+patch.audio_path);
 const card=applyBuiltinPatch(base,out.overrides[base.id]);assert.equal(card.id,base.id);assert.equal(card.source,'abvd');assert.equal(card.meaning,'Tangan (koreksi)');
 const bad=normalizePublished([{id:rid,document:{builtin_id:'wakatobi',entries:[{...patch,term:'unrecorded',audio_path:id+'/'+id+'/'+id+'.wav'}]}}]);assert.equal(bad.recordings[base.id],undefined);assert.equal(bad.overrides[base.id].term,undefined);
});
