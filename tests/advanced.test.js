import test from 'node:test';
import assert from 'node:assert/strict';
import fs from 'node:fs';
import {advanced,regionalCards} from '../public/data/advanced.js';
import {optionsFor,distractorsFor,normal} from '../public/logic.js';
import {matchVoice} from '../public/audio-engine.js';

test('new material has stable, unique IDs and source labels',()=>{
 const regional=regionalCards(JSON.parse(fs.readFileSync('public/data/regional.json','utf8')));
 const extra=Object.values(advanced).flat(),local=Object.values(regional).flat(),all=[...local,...extra];
 assert.equal(Object.keys(regional).length,10);
 assert.equal(local.length,1210);
 assert.equal(extra.length,360);
 assert.equal(new Set(all.map(x=>x.id)).size,all.length);
 assert.ok(all.every(x=>x.term&&x.meaning&&x.source&&x.category));
});
test('Expert and Mahir preserve the correct answer and prioritize close contrasts',()=>{
 for(const entries of Object.values(advanced))for(const c of entries){
  const picks=optionsFor(c,entries,()=>.3,'expert');
  assert.equal(new Set(picks.map(normal)).size,6);
  assert.ok(picks.includes(c.meaning));
  assert.equal(optionsFor(c,entries,()=>.3,'advanced').length,4);
  assert.equal(distractorsFor(c,entries,()=>.3)[0].cluster,c.cluster);
 }
});
test('same-term alternate meanings and known synonyms are not wrong choices',()=>{
 const card={term:'bright',meaning:'cerdas'};
 const other=[['smart','pintar'],['Bright','terang'],['light','terang'],['dark','gelap']].map(([term,meaning])=>({term,meaning}));
 assert.deepEqual(distractorsFor(card,other).map(c=>c.meaning),['gelap']);
});
test('a US course will not use an arbitrary English voice',()=>{
 const l={locale:'en-US',group:'Dunia'};
 const gb={lang:'en-GB'},us={lang:'en_US'};
 assert.equal(matchVoice(l,[gb]),null);
 assert.equal(matchVoice(l,[gb,us]),us);
});
test('all 330 corpus exercises have five distinct edits within the same sentence',()=>{
 const corpus=JSON.parse(fs.readFileSync('public/data/nusax.json','utf8'));
 for(const c of Object.values(corpus).flat()){
  const alternatives=distractorsFor(c,[c]);
  assert.equal(alternatives.length,5,c.id);
  assert.equal(new Set([c.meaning,...alternatives.map(x=>x.meaning)].map(normal)).size,6,c.id);
 }
});

import {typedCorrect,typedEligible} from '../public/logic.js';
test('typed translation ignores punctuation and case, but detects a wrong word',()=>{
 const c={meaning:'Selamat pagi',source:'original'};
 assert.equal(typedEligible(c),true);
 assert.equal(typedCorrect(c,'  SELAMAT pagi! '),true);
 assert.equal(typedCorrect(c,'Selamat malam'),false);
 assert.equal(typedEligible({meaning:'Pagi (mungkin)',source:'asjp'}),false);
});
