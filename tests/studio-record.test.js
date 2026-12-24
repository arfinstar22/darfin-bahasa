import test from 'node:test';
import assert from 'node:assert/strict';
import {trimSilence,countdown,encodeWav,COUNTDOWN_SECONDS} from '../public/studio-record.js';
import {readFile} from 'node:fs/promises';
test('countdown ticks 3, 2, 1 with three 1 second waits',async()=>{
 const ticks=[],delays=[];
 await countdown(n=>ticks.push(n),null,async ms=>delays.push(ms));
 assert.equal(COUNTDOWN_SECONDS,3);assert.deepEqual(ticks,[3,2,1]);assert.deepEqual(delays,[1000,1000,1000]);
});
test('cancelling countdown prevents subsequent ticks and rejects',async()=>{
 const controller=new AbortController(),ticks=[];
 await assert.rejects(countdown(n=>ticks.push(n),controller.signal,async()=>controller.abort()),{name:'AbortError'});
 assert.deepEqual(ticks,[3]);
});
test('edge trim keeps padding, quiet syllables and internal pause; WAV remains valid',async()=>{
 const rate=16000,pcm=new Float32Array(rate*5);
 pcm.fill(.15,rate*2,rate*2.4);pcm.fill(.05,rate*2.6,rate*3);pcm.fill(.004,rate*1.94,rate*2);
 const output=trimSilence(pcm,rate);
 assert.ok(output.length/rate>1.3&&output.length/rate<1.5);
 assert.equal(output.buffer,pcm.buffer);
 assert.equal(output[Math.round(rate*.18)],pcm[rate*2]);
 assert.ok(output.some(x=>x===0));assert.ok(output.some(x=>x>.1));
 const wav=await encodeWav(output,rate).arrayBuffer();assert.equal(wav.byteLength,44+output.length*2);
});
test('very quiet background is rejected; clear short and quiet words are retained',()=>{
 assert.throws(()=>trimSilence(new Float32Array(16000),16000),/Suara belum terdeteksi/);
 const quiet=new Float32Array(16000);quiet.fill(.005,4000,8000);
 assert.ok(trimSilence(quiet,16000).length>=4000);
});
test('both Studio screens wire the same countdown and cancel before capture',async()=>{
 const recorder=await readFile(new URL('../public/studio-record.js',import.meta.url),'utf8');
 assert.ok(recorder.indexOf('await countdown(onCountdown,signal)')<recorder.indexOf('source.connect(node)'));
 assert.match(recorder,/encodeWav\(trimSilence\(data,ctx.sampleRate\)/);
 for(const name of ['studio.js','studio-library.js']){
  const js=await readFile(new URL('../public/'+name,import.meta.url),'utf8');
  assert.match(js,/capture\(\{signal:controller.signal,onCountdown/);assert.match(js,/preparing.controller.abort\(\)/);assert.match(js,/Bicara sekarang/);
 }
});
