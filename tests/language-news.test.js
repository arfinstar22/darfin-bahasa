import test from 'node:test';
import assert from 'node:assert/strict';
import {claimLanguages,unseenLanguages} from '../public/language-news.js';
import {normalizePublished} from '../public/studio-catalog.js';
import {optionsFor} from '../public/logic.js';
import {BUILTIN_IDS} from '../public/studio-builtin-ids.js';
const uuid=n=>'12345678-1234-1234-1234-'+String(n).padStart(12,'0');
const entries=Array.from({length:8},(_,i)=>({id:uuid(i+100),term:'Kata '+i,meaning:'Arti '+i,category:'Harian'}));
const row=(n,name)=>({id:uuid(n),document:{name,region:'Wilayah uji',entries:structuredClone(entries)}});
const storage=()=>{const map=new Map();return {getItem:k=>map.get(k),setItem:(k,v)=>map.set(k,v)}};
test('one popup batch per device, across reloads, edits and repeated publish',()=>{
 const disk=storage(),a=row(1,'Bahasa A'),b=row(2,'Bahasa B');
 const courses=normalizePublished([a,b]).languages;
 assert.deepEqual(claimLanguages(courses,disk).map(l=>l.name),['Bahasa A','Bahasa B']);
 assert.deepEqual(claimLanguages(courses,disk),[]);
 a.document.name='Bahasa A (koreksi)';
 assert.deepEqual(claimLanguages(normalizePublished([a,b,row(3,'Bahasa C')]).languages,disk).map(l=>l.name),['Bahasa C']);
 assert.equal(claimLanguages(courses,storage()).length,2);
 assert.deepEqual(claimLanguages([],disk),[]);
 assert.deepEqual(claimLanguages(courses,disk),[]);
});
test('ignore duplicates, builtin overlays, invalid drafts, and unavailable persistence',()=>{
 const a=row(1,'Bahasa A');
 const courses=normalizePublished([a,a,{id:BUILTIN_IDS.wakatobi,document:{builtin_id:'wakatobi',entries:[]}},{...row(2,'Invalid'),document:{name:'Invalid'}}]).languages;
 assert.equal(courses.length,1);
 assert.equal(unseenLanguages([...courses,...courses,{id:'en',name:'English'}],[]).length,1);
 assert.deepEqual(claimLanguages(courses,{getItem:()=>null,setItem:()=>{throw Error('quota')}}),[]);
});
test('published custom course generates expert choices and only recorded words qualify for listening',()=>{
 const a=row(1,'Bahasa A');
 a.document.entries[0].audio_path=[a.id,entries[0].id,uuid(999)+'.wav'].join('/');
 const result=normalizePublished([a]),cards=result.entries[result.languages[0].id];
 assert.equal(cards.length,8);
 const picks=optionsFor(cards[0],cards,Math.random,'expert');
 assert.equal(picks.length,6);assert.equal(new Set(picks).size,6);assert.ok(picks.includes(cards[0].meaning));
 assert.deepEqual(cards.filter(c=>result.recordings[c.id]).map(c=>c.id),[cards[0].id]);
});
