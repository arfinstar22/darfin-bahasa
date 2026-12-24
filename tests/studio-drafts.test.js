import test from 'node:test';
import assert from 'node:assert/strict';
import {initialTemplate,restoreTemplate,TEMPLATE_COUNT} from '../public/studio-template.js';
import {readFile} from 'node:fs/promises';
test('restore missing templates preserves filled words, IDs, recordings and custom words',()=>{
 const base=initialTemplate();assert.equal(base.length,22);
 base[0].term='contoh';base[0].audio_path='recording.wav';
 const keep=base[0],custom={id:'custom',category:'Tambahan',meaning:'Kata khusus',term:'contoh'};
 const recovered=restoreTemplate([keep,custom]);
 assert.equal(recovered.length,TEMPLATE_COUNT+1);assert.equal(recovered[0],keep);assert.equal(recovered[1],custom);
 assert.ok(recovered.some(e=>e.meaning==='Rambut'&&!e.term));
 assert.equal(restoreTemplate(recovered).length,recovered.length);
 const reset=initialTemplate();assert.equal(reset.length,22);assert.ok(reset.every(e=>!e.term&&!e.audio_path));assert.notEqual(reset[0].id,keep.id);
});
test('deleteDraft only sends authenticated single-row DELETE and requires server confirmation',async()=>{
 const id='12345678-1234-1234-1234-123456789abc';
 globalThis.localStorage={getItem:()=>JSON.stringify({access_token:'local-test',refresh_token:'local-test',expires_at:Math.floor(Date.now()/1000)+3600})};
 const calls=[];let result=[{id}];
 globalThis.fetch=async(url,opts)=>{calls.push({url,opts});return new Response(JSON.stringify(result),{status:200,headers:{'content-type':'application/json'}})};
 const {deleteDraft}=await import('../public/studio-api.js');
 await assert.rejects(deleteDraft('bad'),/ID draf/);assert.equal(calls.length,0);
 await deleteDraft(id);assert.equal(calls.length,1);
 assert.match(calls[0].url,new RegExp('/dl_studio_drafts\\?id=eq\\.'+id+'&select=id$'));
 assert.equal(calls[0].opts.method,'DELETE');assert.equal(calls[0].opts.headers.Authorization,'Bearer local-test');
 assert.equal(calls[0].opts.headers.Prefer,'return=representation');
 result=[];await assert.rejects(deleteDraft(id),/tidak dikonfirmasi/);
});
test('draft actions are available, confirmation-backed and never delete a published record',async()=>{
 const js=await readFile(new URL('../public/studio.js',import.meta.url),'utf8');
 const html=await readFile(new URL('../public/studio.html',import.meta.url),'utf8');
 for(const id of ['restore-template','reset-template','delete-draft'])assert.match(js,new RegExp('id="'+id+'"'));
 assert.match(html,/id="draft-confirm"/);assert.match(html,/id="draft-approve"/);
 assert.match(js,/if\(action==='delete'&&published.has\(active.id\)\)return/);
 assert.match(js,/if\(saving\)await saving;\s*if\(selection.action==='delete'\)/);
 assert.match(js,/if\(mutatingDraft\|\|/);
 assert.match(js,/await api.saveDraft\(target.id,next\);\s*target.document=next/);
});
