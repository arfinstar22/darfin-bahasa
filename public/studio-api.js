import {SUPABASE_URL,PUBLIC_KEY,PUBLIC_AUDIO} from './studio-config.js';
const KEY='darfinlingo-admin-session-v1';
let session=null, refreshTask=null;
try{session=JSON.parse(localStorage.getItem(KEY)||'null')}catch{}
function store(next){session=next;try{if(next)localStorage.setItem(KEY,JSON.stringify(next));else localStorage.removeItem(KEY)}catch{}}
function remember(data){store({access_token:data.access_token,refresh_token:data.refresh_token,expires_at:data.expires_at||Math.floor(Date.now()/1000)+(data.expires_in||3600)});}
export const signedIn=()=>!!session?.access_token;
async function response(r){
 const type=r.headers.get('content-type')||'';
 const raw=await r.text();let data=raw;try{if(raw&&type.includes('json'))data=JSON.parse(raw)}catch{};
 if(!r.ok){const e=new Error(data?.message||data?.msg||data?.error_description||data?.error||'Koneksi gagal ('+r.status+')');e.status=r.status;throw e;}
 return data;
}
async function auth(path,data,token){
 return response(await fetch(SUPABASE_URL+'/auth/v1/'+path,{method:'POST',headers:{apikey:PUBLIC_KEY,'Content-Type':'application/json',...(token?{Authorization:'Bearer '+token}:{})},body:JSON.stringify(data)}));
}
async function access(){
 if(!session?.refresh_token)throw Error('Masuk terlebih dahulu.');
 if(session.expires_at>Date.now()/1000+60)return session.access_token;
 if(!refreshTask)refreshTask=auth('token?grant_type=refresh_token',{refresh_token:session.refresh_token}).then(d=>{remember(d);return d.access_token}).catch(e=>{if(e.status===400||e.status===401)store(null);throw e}).finally(()=>refreshTask=null);
 return refreshTask;
}
export async function api(path,{auth:required=true,headers={},...options}={}){
 const token=required?await access():null;
 return response(await fetch(SUPABASE_URL+path,{...options,headers:{apikey:PUBLIC_KEY,...(token?{Authorization:'Bearer '+token}:{}),...headers}}));
}
const json=(body,method='POST',headers={})=>({method,headers:{'Content-Type':'application/json',...headers},body:JSON.stringify(body)});
export async function verifyAdmin(){return await api('/rest/v1/rpc/dl_admin_status',json({}))===true}
export async function login(email,password){const d=await auth('token?grant_type=password',{email,password});remember(d);if(!await verifyAdmin()){await logout();throw Error('Akun ini tidak memiliki akses admin DarfinLingo.');}}
export async function logout(){try{if(session)await auth('logout',{},await access())}catch{}finally{store(null)}}
export async function resetPassword(email){await auth('recover?redirect_to='+encodeURIComponent(location.origin+'/studio.html'),{email});}
export async function acceptRecovery(hash){
 const p=new URLSearchParams(hash.replace(/^#/,''));if(p.get('type')!=='recovery'||!p.get('access_token')||!p.get('refresh_token'))return false;
 remember({access_token:p.get('access_token'),refresh_token:p.get('refresh_token'),expires_in:Number(p.get('expires_in'))||3600});return await verifyAdmin();
}
export async function changePassword(password){const t=await access();await response(await fetch(SUPABASE_URL+'/auth/v1/user',{method:'PUT',headers:{apikey:PUBLIC_KEY,Authorization:'Bearer '+t,'Content-Type':'application/json'},body:JSON.stringify({password})}));}
export const loadDrafts=()=>api('/rest/v1/dl_studio_drafts?select=id,document,updated_at&order=updated_at.desc');
export const listPublished=()=>api('/rest/v1/dl_published?select=id,updated_at&order=updated_at.desc',{auth:false});
export const saveDraft=(id,document)=>api('/rest/v1/dl_studio_drafts?on_conflict=id',json({id,document,updated_at:new Date().toISOString()},'POST',{Prefer:'resolution=merge-duplicates,return=minimal'}));
export async function deleteDraft(id){
 if(!/^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}$/i.test(id))throw Error('ID draf tidak valid.');
 const rows=await api('/rest/v1/dl_studio_drafts?id=eq.'+id+'&document->>builtin_id=is.null&select=id',{method:'DELETE',headers:{Prefer:'return=representation'}});
 if(!Array.isArray(rows)||rows.length!==1||rows[0].id!==id)throw Error('Server tidak mengonfirmasi penghapusan draf. Muat ulang Studio untuk memeriksa.');
}
export const uploadRecording=(path,blob)=>api('/storage/v1/object/dl-drafts/'+path,{method:'POST',headers:{'Content-Type':'audio/wav','cache-control':'3600','x-upsert':'false'},body:blob});
export async function draftRecording(path){const token=await access();const r=await fetch(SUPABASE_URL+'/storage/v1/object/authenticated/dl-drafts/'+path,{headers:{apikey:PUBLIC_KEY,Authorization:'Bearer '+token}});if(!r.ok)throw Error('Rekaman belum bisa dibuka.');return r.blob();}
async function publicExists(path){try{const r=await fetch(PUBLIC_AUDIO+path,{method:'HEAD',cache:'no-store'});return r.ok}catch{return false}}
export async function copyRecording(path){
 if(await publicExists(path))return;
 try{await api('/storage/v1/object/copy',json({bucketId:'dl-drafts',sourceKey:path,destinationBucket:'dl-audio',destinationKey:path}));}
 catch(e){if(!await publicExists(path))throw e;}
}
export const publishDraft=(id)=>api('/rest/v1/rpc/dl_publish',json({p_id:id,p_consent:true}));
export const publishBuiltin=id=>api('/rest/v1/rpc/dl_publish_builtin',json({p_id:id,p_consent:true}));
export const loadBuiltinPublished=()=>api('/rest/v1/dl_published?select=id,document&document->>builtin_id=not.is.null',{auth:false});

