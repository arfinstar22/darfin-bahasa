export const dayKey=(date=new Date())=>[date.getFullYear(),String(date.getMonth()+1).padStart(2,'0'),String(date.getDate()).padStart(2,'0')].join('-');
export const shuffle=(items,random=Math.random)=>{const a=[...items];for(let i=a.length-1;i>0;i--){const j=Math.floor(random()*(i+1));[a[i],a[j]]=[a[j],a[i]]}return a};
export function review(old={},quality=4,now=Date.now()){
 let ease=old.ease??2.5,reps=old.reps??0,interval=old.interval??0;
 if(quality<3){reps=0;interval=1}else{reps++;interval=reps===1?1:reps===2?6:Math.max(1,Math.round(interval*ease))}
 ease=Math.max(1.3,ease+0.1-(5-quality)*(0.08+(5-quality)*0.02));
 return {ease,reps,interval,due:now+interval*86400000};
}
export function streak(days,now=new Date()){
 const set=new Set(days);const d=new Date(now);if(!set.has(dayKey(d)))d.setDate(d.getDate()-1);
 let total=0;while(set.has(dayKey(d))){total++;d.setDate(d.getDate()-1)}return total;
}
export const normal=s=>String(s).normalize('NFKC').toLowerCase().trim().replace(/[\p{P}\s]+/gu,' ').trim();
// Rank choices by source, semantic group, grammatical shape and surface similarity.
const words=t=>normal(t).split(' ');
const nearSynonyms=['pintar|cerdas','sulit|susah','gampang|mudah','bahagia|senang|gembira','cemas|khawatir','buruk|jelek','marah|murka','bagus|baik','air|air minum','cepat|lekas','minta maaf|maaf','ibu|mama','ayah|bapak','cinta|sayang','pintu keluar|keluar','kembali|pulang'].map(g=>g.split('|'));
const key=t=>normal(t).split(' atau ')[0].replace(/^(?:saya |aku )/,'');
const similar=(a,b)=>a===b||nearSynonyms.some(group=>group.includes(a)&&group.includes(b));
const grams=t=>new Set([...t].map((_,i)=>t.slice(i,i+2)));
export function distractorsFor(card,pool,random=Math.random){
 const term=normal(card.term),meaning=normal(card.meaning),w=words(meaning),g=grams(meaning);
 const answers=pool.filter(c=>normal(c.term)===term).map(c=>key(c.meaning));answers.push(key(meaning));
 const ranked=[];
 for(const c of pool){
  const other=normal(c.term),m=normal(c.meaning);
  if(!m||!other||term===other||answers.some(a=>similar(a,key(m))))continue;
  const v=words(m),sameCategory=card.category&&card.category===c.category;
  let score=random()*3;
  if(card.cluster&&card.cluster===c.cluster)score+=65;
  if(sameCategory)score+=26;
  if(card.topic!=null&&card.topic===c.topic)score+=22;
  if(card.source===c.source)score+=8;
  if(card.ref&&card.ref===c.ref)score+=5;
  if((w.length>3)!==(v.length>3))score-=25;
  if((w.length===1)!==(v.length===1))score-=8;
  score+=8*Math.min(w.length,v.length)/Math.max(w.length,v.length);
  score+=7*Math.min(m.length,meaning.length)/Math.max(m.length,meaning.length);
  score+=12*v.filter(x=>w.includes(x)).length/Math.max(v.length,w.length);
  score+=6*[...grams(m)].filter(x=>g.has(x)).length/Math.max(g.size,m.length);
  if(other.slice(0,2)===term.slice(0,2))score+=3;
  ranked.push({score,c});
 }
 const chosen=[];
 for(const {c} of ranked.sort((a,b)=>b.score-a.score)){
  if(chosen.some(x=>normal(x.term)===normal(c.term)||similar(key(x.meaning),key(c.meaning))))continue;
  chosen.push(c);if(chosen.length>=8)break;
 }
 return chosen;
}
export function optionsFor(card,pool,random=Math.random,level='advanced'){
 const ranked=distractorsFor(card,pool,random);
 const limit=level==='expert'?5:3;
 const picks=level==='basic'?shuffle(ranked,random):ranked;
 return shuffle([card.meaning,...picks.slice(0,limit).map(c=>c.meaning)],random);
}
export const matches=(entry,query)=>[entry.term,entry.meaning,entry.roman||'',entry.variety||'',entry.category||''].some(v=>v.toLocaleLowerCase().includes(query.toLocaleLowerCase().trim()));
