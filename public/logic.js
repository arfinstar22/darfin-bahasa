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
export function optionsFor(card,pool,random=Math.random){
 const candidates=[...new Set(pool.filter(p=>normal(p.term)!==normal(card.term)).map(p=>p.meaning))].filter(v=>normal(v)!==normal(card.meaning));
 return shuffle([card.meaning,...shuffle(candidates,random).slice(0,3)],random)
}
export const matches=(entry,query)=>[entry.term,entry.meaning,entry.roman||'',entry.variety||'',entry.category||''].some(v=>v.toLocaleLowerCase().includes(query.toLocaleLowerCase().trim()));
