// Audio remains private in IndexedDB. Nothing is transmitted.
const DB='darfin-bahasa-recordings-v1',STORE='recordings';
export const MAX_BYTES=4*1024*1024,MAX_SECONDS=15;
export const supportedAudio=blob=>blob instanceof Blob&&blob.size>0&&blob.size<=MAX_BYTES&&/^audio\//i.test(blob.type);
let dbPromise;
function db(){if(!globalThis.indexedDB)return Promise.reject(Error('Penyimpanan rekaman tidak didukung.'));return dbPromise||=(new Promise((resolve,reject)=>{const r=indexedDB.open(DB,1);r.onupgradeneeded=()=>{if(!r.result.objectStoreNames.contains(STORE))r.result.createObjectStore(STORE,{keyPath:'id'})};r.onsuccess=()=>resolve(r.result);r.onerror=()=>{dbPromise=null;reject(r.error)}}));}
async function tx(mode,fn){const d=await db();return new Promise((resolve,reject)=>{const t=d.transaction(STORE,mode),r=fn(t.objectStore(STORE));t.oncomplete=()=>resolve(r.result);t.onerror=()=>reject(t.error);t.onabort=()=>reject(t.error);});}
export const loadRecordings=async()=>new Map((await tx('readonly',s=>s.getAll())).map(x=>[x.id,x]));
export const saveRecording=async(record)=>{if(!record?.id||!supportedAudio(record.blob))throw Error('Pilih audio yang valid (maks. 4 MB).');await tx('readwrite',s=>s.put(record));return record};
export const deleteRecording=id=>tx('readwrite',s=>s.delete(id));
export function extension(type){return type.includes('webm')?'webm':type.includes('ogg')?'ogg':type.includes('wav')?'wav':type.includes('mp4')||type.includes('m4a')?'m4a':'mp3'}
export function createRecorder(stream,{onStart,onStop,onError}){
 const mime=['audio/webm;codecs=opus','audio/mp4','audio/ogg;codecs=opus','audio/webm'].find(t=>MediaRecorder.isTypeSupported(t));
 const r=new MediaRecorder(stream,mime?{mimeType:mime}:undefined);let chunks=[],timer,finished=false;
 const cleanup=()=>{clearTimeout(timer);stream.getTracks().forEach(t=>t.stop())};
 r.ondataavailable=e=>{if(e.data.size)chunks.push(e.data)};
 r.onerror=()=>{cleanup();finished=true;onError?.(Error('Perekaman gagal.'))};
 r.onstop=()=>{cleanup();if(finished)return;finished=true;const blob=new Blob(chunks,{type:r.mimeType||chunks[0]?.type||'audio/webm'});onStop?.(blob)};
 r.start();onStart?.();timer=setTimeout(()=>{if(r.state==='recording')r.stop()},MAX_SECONDS*1000);
 return {stop(){if(r.state==='recording')r.stop()},cancel(){finished=true;cleanup();if(r.state==='recording')r.stop()}};
}
