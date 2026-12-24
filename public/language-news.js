// Durable, device-local acknowledgement. Only normalized community courses qualify.
const KEY='darfinlingo-language-news-v1';
const ID=/^studio-[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}$/;
export function unseenLanguages(languages,seen){
 const ids=new Set(seen);
 return languages.filter(l=>{if(!ID.test(l?.id)||!l.name||ids.has(l.id))return false;ids.add(l.id);return true});
}
export function readSeen(storage){
 const value=JSON.parse(storage.getItem(KEY)||'[]');
 return Array.isArray(value)?value.filter(id=>typeof id==='string'&&ID.test(id)):[];
}
// Do not announce if persistent acknowledgement is unavailable.
export function claimLanguages(languages,storage){
 try{
  const seen=readSeen(storage),pending=unseenLanguages(languages,seen);
  if(pending.length)storage.setItem(KEY,JSON.stringify([...new Set([...seen,...pending.map(l=>l.id)])]));
  return pending;
 }catch{return []}
}
