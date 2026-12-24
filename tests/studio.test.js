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

import {speakerName,builtinDraft,readSpeaker,speakerPanel,requireSpeaker} from '../public/studio-speaker.js';
import {BUILTIN_IDS} from '../public/studio-builtin-ids.js';
test('one saved voice name per language, old APKs receive it on every Studio recording',()=>{
 const drafts=['wakatobi','wolio'].map((lang,i)=>{
  const rowId=BUILTIN_IDS[lang];
  const list=[1,2].map(k=>({id:lang+'-'+k,speaker:'Nama lama',audio_path:rowId+'/'+id+'/'+entries[k].id+'.wav'}));
  list.push({id:lang+'-3',meaning:'Teks'});
  const d=builtinDraft(lang,i?'Rani':'  La  Ode  ',list);
  assert.equal(list[0].speaker,'Nama lama');
  assert.equal(d.entries[2].speaker,'');
  assert.equal(readSpeaker(JSON.parse(JSON.stringify(d))),i?'Rani':'La Ode');
  assert.equal(readSpeaker({entries:d.entries}),d.speaker);
  assert.ok(d.entries.slice(0,2).every(e=>e.speaker===d.speaker));
  return {id:rowId,document:d};
 });
 const {recordings}=normalizePublished(drafts);
 assert.equal(Object.keys(recordings).length,4);
 for(const k of [1,2]){
  assert.equal(recordings['wakatobi-'+k].speaker,'La Ode');
  assert.equal(recordings['wolio-'+k].speaker,'Rani');
 }
 assert.equal(readSpeaker(builtinDraft('muna','Lina',[])),'Lina');
 assert.equal(readSpeaker(undefined),'');
});
test('new courses share a credit and validate voice identity and pronunciation only for audio',()=>{
 const d=structuredClone(doc);
 for(const e of d.entries.slice(0,2)){e.audio_path=id+'/'+e.id+'/'+id+'.wav';e.spoken_term=e.term}
 assert.match(validateDraft(d)[0],/pengisi suara/);
 d.speaker='Santi';assert.deepEqual(validateDraft(d),[]);
 const r=normalizePublished([{id,document:d}]).recordings;
 assert.deepEqual(Object.values(r).map(a=>a.speaker),['Santi','Santi']);
 d.entries[0].term='Ganti';assert.match(validateDraft(d)[0],/Rekam ulang/);
 assert.deepEqual(validateDraft(doc),[]);
});
test('missing voice redirects to name before microphone, and name is escaped',()=>{
 assert.equal(speakerName('Jose\u0301'),'José');
 assert.equal(speakerName('  \t  '),'');
 assert.equal((speakerPanel(s=>s.replaceAll('"','&quot;'),'"test"').match(/id="voice-name"/g)||[]).length,1);
 const input={value:' ',focus(){this.focused=true},scrollIntoView(){}};
 const prev=globalThis.document;
 try{
  globalThis.document={getElementById:()=>input};
  assert.equal(requireSpeaker(()=>{}),false);assert.equal(input.focused,true);
  input.value='Ayu';assert.equal(requireSpeaker(()=>{}),true);
 }finally{if(prev===undefined)delete globalThis.document;else globalThis.document=prev}
});

test('Studio only supports existing admin login and password recovery',async()=>{
 const {readFile}=await import('node:fs/promises');
 const ui=await readFile(new URL('../public/studio.js',import.meta.url),'utf8');
 const api=await readFile(new URL('../public/studio-api.js',import.meta.url),'utf8');
 assert.doesNotMatch(ui,/first-signup|api\.signup|Aktivasi akun admin/);
 assert.doesNotMatch(api,/function signup\(|auth\('signup/);
 assert.match(ui,/forgot-password/);
 assert.match(api,/token\?grant_type=password/);
 assert.match(api,/verifyAdmin/);
 assert.match(api,/function resetPassword/);
});


test('reset vocabulary restores exactly the new-draft template and preserves identity',async()=>{
 const {resetTemplate,DEFAULT_CATEGORY}=await import('../public/studio-template.js');
 const original={name:'Bahasa uji',native:'Nama lokal',region:'Buton',variety:'Ragam',speaker:'Penutur',entries:[{...entries[0],audio_path:'old.wav'}]};
 const reset=resetTemplate(original);
 assert.deepEqual({...reset,entries:original.entries},original);
 assert.equal(reset.entries.length,TEMPLATE[DEFAULT_CATEGORY].split('|').length);
 assert.ok(reset.entries.every(e=>e.category===DEFAULT_CATEGORY&&e.meaning&&e.term===''&&e.audio_path===''));
 assert.equal(original.entries[0].audio_path,'old.wav');
 assert.equal(resetTemplate({...original,entries:[]}).entries.length,reset.entries.length);
 assert.equal(new Set(reset.entries.map(e=>e.id)).size,reset.entries.length);
});
test('delete draft only targets one custom UUID and requires a server acknowledgement',async()=>{
 const prevFetch=globalThis.fetch,prevStorage=globalThis.localStorage;
 let calls=[];
 try{
  globalThis.localStorage={getItem:()=>JSON.stringify({access_token:'fixture-token',refresh_token:'fixture-refresh',expires_at:Math.floor(Date.now()/1000)+3600})};
  let rows=[{id}];
  globalThis.fetch=async(url,opts)=>{calls.push({url,opts});return new Response(JSON.stringify(rows),{headers:{'Content-Type':'application/json'}})};
  const {deleteDraft}=await import('../public/studio-api.js?delete-fixture');
  await deleteDraft(id);
  assert.equal(calls.length,1);
  assert.equal(calls[0].url,SUPABASE_URL+'/rest/v1/dl_studio_drafts?id=eq.'+id+'&document->>builtin_id=is.null&select=id');
  assert.equal(calls[0].opts.method,'DELETE');
  assert.equal(calls[0].opts.headers.Authorization,'Bearer fixture-token');
  assert.equal(calls[0].opts.headers.Prefer,'return=representation');
  await assert.rejects(deleteDraft('bad&all=true'),/ID draf/);
  assert.equal(calls.length,1);
  rows=[];await assert.rejects(deleteDraft(id),/tidak mengonfirmasi/);
  globalThis.fetch=async()=>new Response(JSON.stringify({message:'Tidak diizinkan'}),{status:403,headers:{'Content-Type':'application/json'}});
  await assert.rejects(deleteDraft(id),/Tidak diizinkan/);
 }finally{globalThis.fetch=prevFetch;if(prevStorage===undefined)delete globalThis.localStorage;else globalThis.localStorage=prevStorage}
});
test('draft actions expose explicit cancellation, exclude published drafts and drain writes',async()=>{
 const {readFile}=await import('node:fs/promises');
 const ui=await readFile(new URL('../public/studio.js',import.meta.url),'utf8');
 const html=await readFile(new URL('../public/studio.html',import.meta.url),'utf8');
 assert.match(ui,/draftTools=pub\?'':/);
 assert.match(ui,/published\.has\(active\.id\)/);
 assert.match(ui,/if\(saving\)await saving\.catch/);
 assert.match(ui,/await api\.deleteDraft\(target\.id\);\s*drafts=drafts\.filter/);
 assert.match(html,/id="draft-action-cancel"[^>]*autofocus/);
});
