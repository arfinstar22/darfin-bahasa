// Capture a bounded PCM clip rather than rely on browser-specific WebM/AAC.
export const MAX_SECONDS=12;
export const COUNTDOWN_SECONDS=3;
// Conservative edge-only trim. This is an amplitude gate, not speech recognition.
// Keep padding on both sides so quiet syllables, breaths and pauses are preserved.
export function trimSilence(samples,rate){
 const window=Math.max(1,Math.round(rate*.02)),rms=[];
 for(let a=0;a<samples.length;a+=window){
  const end=Math.min(samples.length,a+window);let energy=0;
  for(let i=a;i<end;i++)energy+=samples[i]*samples[i];
  rms.push(Math.sqrt(energy/(end-a)));
 }
 const peak=rms.reduce((m,v)=>Math.max(m,v),0);
 const threshold=Math.max(.0012,Math.min(.008,peak*.07));
 let first=rms.findIndex(v=>v>=threshold),last=rms.length-1;
 if(first<0)throw Error('Suara belum terdeteksi. Dekatkan mikrofon dan coba rekam lagi.');
 while(last>first&&rms[last]<threshold)last--;
 const padding=Math.round(rate*.18);
 return samples.subarray(Math.max(0,first*window-padding),Math.min(samples.length,(last+1)*window+padding));
}
const abortError=()=>new DOMException('Perekaman dibatalkan.','AbortError');
function checkAbort(signal){if(signal?.aborted)throw abortError()}
function pause(ms,signal){
 return new Promise((resolve,reject)=>{
  if(signal?.aborted){reject(abortError());return}
  const cancel=()=>{clearTimeout(timer);signal?.removeEventListener('abort',cancel);reject(abortError())};
  const timer=setTimeout(()=>{signal?.removeEventListener('abort',cancel);resolve()},ms);
  signal?.addEventListener('abort',cancel,{once:true});
 });
}
export async function countdown(onTick,signal,wait=pause){
 for(let n=COUNTDOWN_SECONDS;n>0;n--){checkAbort(signal);onTick?.(n);await wait(1000,signal)}
 checkAbort(signal);
}
export function encodeWav(samples,inputRate,target=16000){
 const n=Math.floor(samples.length*target/inputRate), out=new ArrayBuffer(44+n*2),v=new DataView(out);
 const str=(offset,s)=>[...s].forEach((c,i)=>v.setUint8(offset+i,c.charCodeAt(0)));
 str(0,'RIFF');v.setUint32(4,36+n*2,true);str(8,'WAVE');str(12,'fmt ');v.setUint32(16,16,true);v.setUint16(20,1,true);v.setUint16(22,1,true);v.setUint32(24,target,true);v.setUint32(28,target*2,true);v.setUint16(32,2,true);v.setUint16(34,16,true);str(36,'data');v.setUint32(40,n*2,true);
 for(let i=0;i<n;i++){const a=Math.floor(i*inputRate/target),b=Math.min(samples.length,Math.max(a+1,Math.floor((i+1)*inputRate/target)));let value=0;for(let j=a;j<b;j++)value+=samples[j]||0;value=Math.max(-1,Math.min(1,value/Math.max(1,b-a)));v.setInt16(44+i*2,Math.round(value*(value<0?32768:32767)),true);}
 return new Blob([out],{type:'audio/wav'});
}
export async function capture({onCountdown,signal}={}){
 checkAbort(signal);
 if(!navigator.mediaDevices?.getUserMedia)throw Error('Mikrofon hanya tersedia melalui HTTPS dan browser yang mendukung.');
 const Audio=window.AudioContext||window.webkitAudioContext;if(!Audio)throw Error('Browser belum mendukung perekaman.');
 const ctx=new Audio();let stream,source,node,output,stopped=false,frames=0,parts=[];let finish;
 const complete=new Promise(resolve=>finish=resolve);
 function cleanup(){if(stream)stream.getTracks().forEach(t=>t.stop());try{source?.disconnect();node?.disconnect();output?.disconnect()}catch{}ctx.close().catch(()=>{});}
 try{
  await ctx.resume();checkAbort(signal);
  stream=await navigator.mediaDevices.getUserMedia({audio:{channelCount:1,echoCancellation:true,noiseSuppression:true},video:false});
  checkAbort(signal);await ctx.audioWorklet.addModule('./studio-worklet.js');
  checkAbort(signal);await countdown(onCountdown,signal);
  source=ctx.createMediaStreamSource(stream);node=new AudioWorkletNode(ctx,'dl-recorder');
  output=ctx.createGain();output.gain.value=0;source.connect(node).connect(output).connect(ctx.destination);
  node.port.onmessage=e=>{if(e.data==='done')finish();else if(e.data instanceof Float32Array&&frames<ctx.sampleRate*MAX_SECONDS){const part=e.data.subarray(0,ctx.sampleRate*MAX_SECONDS-frames);parts.push(part);frames+=part.length;}};
  return {stop:async()=>{if(stopped)throw Error('Rekaman telah dihentikan.');stopped=true;node.port.postMessage('stop');await Promise.race([complete,new Promise(r=>setTimeout(r,450))]);cleanup();if(frames<ctx.sampleRate*.22)throw Error('Rekaman terlalu singkat. Coba lagi.');const data=new Float32Array(frames);let pos=0;for(const p of parts){data.set(p,pos);pos+=p.length}return encodeWav(trimSilence(data,ctx.sampleRate),ctx.sampleRate);},cancel:()=>{stopped=true;cleanup();}};
 }catch(e){cleanup();throw e}
}
