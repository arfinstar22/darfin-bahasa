import {SUPABASE_URL,PUBLIC_KEY,PUBLIC_AUDIO} from './studio-config.js';
export const UUID=/^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}$/;
const val=(v,max=160)=>typeof v==='string'?v.trim().slice(0,max):'';
export function normalizePublished(rows){
 const result={languages:[],entries:{},recordings:{}},seen=new Set();
 if(!Array.isArray(rows))return result;
 for(const row of rows.slice(0,100)){
  if(!UUID.test(row?.id)||seen.has(row.id))continue;
  const d=row.document,id='studio-'+row.id,name=val(d?.name,80),region=val(d?.region,120);
  if(!name||!region||!Array.isArray(d.entries)||d.entries.length<8||d.entries.length>400)continue;
  const entries=[],entryIds=new Set(),audio={};
  for(const e of d.entries){
   if(!UUID.test(e?.id)||entryIds.has(e.id))continue;
   const term=val(e.term),meaning=val(e.meaning),category=val(e.category,80);if(!term||!meaning||!category)continue;
   const card={id:id+'-'+e.id,term,meaning,category,roman:val(e.roman),variety:val(d.variety,80)||region,source:'studio',ref:'',cluster:category};entries.push(card);entryIds.add(e.id);
   const p=val(e.audio_path,200),parts=p.split('/');
   if(parts.length===3&&parts[0]===row.id&&parts[1]===e.id&&UUID.test(parts[2].replace(/\.wav$/,''))&&parts[2].endsWith('.wav'))audio[card.id]={kind:'recorded',studio:true,url:PUBLIC_AUDIO+p,speaker:val(d.speaker,80)||'Penutur',accent:val(d.variety,80)||region,license:'Izin publikasi penutur'};
  }
  if(entries.length<8||new Set(entries.map(e=>e.meaning.toLowerCase())).size<8||new Set(entries.map(e=>e.term.toLowerCase())).size<8)continue;
  seen.add(row.id);result.languages.push({id,name,native:val(d.native,80)||name,locale:'',glyph:name.slice(0,2).toUpperCase(),color:'#dcefe4',group:'Nusantara',description:region+' · Materi komunitas'});result.entries[id]=entries;Object.assign(result.recordings,audio);
 }
 return result;
}
const CACHE='darfinlingo-published-catalog-v1';
export function readPublishedCache(storage=globalThis.localStorage){try{return JSON.parse(storage?.getItem(CACHE)||'[]')}catch{return []}}
export async function fetchPublished({fetcher=fetch,storage=globalThis.localStorage,signal}={}){
 let rows=[];
 for(let offset=0;offset<100;offset+=20){
  const url=SUPABASE_URL+'/rest/v1/dl_published?select=id,document,updated_at&order=id.asc&limit=20&offset='+offset;
  const r=await fetcher(url,{headers:{apikey:PUBLIC_KEY},cache:'no-store',signal});if(!r.ok)throw Error('Katalog studio belum dapat disinkronkan');
  const page=await r.json();if(!Array.isArray(page))throw Error('Format katalog tidak valid');rows.push(...page);if(page.length<20)break;
 }
 try{const data=JSON.stringify(rows);if(data.length<3_000_000)storage?.setItem(CACHE,data)}catch{}
 return rows;
}
