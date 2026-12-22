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
// Adapted distractors for the NusaX-MT test subset (Winata et al., CC BY-SA).
// Keyed by source row. Every substitution changes a specific fact in context.
const contrasts={
 1:'sedang jaga|baru saja menutup|belum membuka|sedang membeli|pernah menjaga|akan menyewa',
 10:'bisa dijadikan|tidak bisa dijadikan|tidak boleh dijadikan|wajib dijadikan|belum pernah dijadikan|tidak akan dijadikan',
 13:'Banyak hal|Hanya dua hal|Satu hal|Sedikit sekali hal|Hanya tiga hal|Tidak ada hal',
 24:'baru saja bertemu|belum bertemu|akan menelepon|sering mengantar|sedang menunggu|baru saja menjemput',
 31:'biasanya membeli|jarang membeli|tidak pernah membeli|baru saja menjual|sering menjual|tidak mau membeli',
 44:'kemeja|celana|rok|sabuk|sepatu|topi',
 51:'cukup bervariasi|sangat terbatas|selalu sama|hanya satu jenis|belum tersedia|belum lengkap',
 54:'malam hari|pagi hari|siang hari|sore hari|akhir pekan saja|waktu subuh',
 65:'Kemarin|Hari ini|Dua hari lalu|Minggu lalu|Tadi pagi|Baru saja',
 73:'sedang menonton|belum menonton|akan menonton|menolak menonton|tidak pernah menonton|dilarang menonton',
 109:'terenak|termahal|terpedas|termurah|terasin|terlaris',
 115:'lapar|haus|bosan|penasaran|terburu-buru|mengantuk',
 142:'buat kamu|buat saya|buat mereka|buat adiknya|buat dia|buat ibuku',
 146:'jus buah|kopi hitam|air kelapa|susu cokelat|es krim|air putih',
 168:'liburan|hujan deras|jam kerja|jam pulang sekolah|jam makan siang|ada perbaikan jalan',
 201:'makan malam|makan siang|sarapan|minum kopi|makan sore|makan sahur',
 203:'tempat foto pre-wedding|tempat resepsi|lokasi rapat|tempat syuting film|lokasi piknik keluarga|tempat latihan tari',
 205:'membeli|menjual|menukar|menjahit|meminjam|mengembalikan',
 234:'di asrama|di hotel|di rumah kontrakan|di apartemen|di rumah dinas|di penginapan',
 241:'jauh lebih nyaman|jauh lebih cepat|jauh lebih murah|jauh lebih mahal|jauh lebih lambat|jauh lebih sempit',
 255:'via pesan langsung|lewat pos|lewat surel|lewat grup keluarga|lewat kurir|via faks',
 264:'daftar harga|daftar ukuran|daftar warna|negara asal|jenis kain|merek',
 280:'tidak pernah takut|selalu takut|sangat takut|kadang takut|pernah takut|masih takut',
 301:'pemandangan kota|pemandangan laut|pemandangan sawah|pemandangan sungai|pemandangan hutan|pemandangan danau',
 310:'segera dicek|segera dihapus|segera diteruskan|segera dicetak|segera diterjemahkan|segera dibalas',
 332:'sangat suka|tidak suka|belum mencoba|sering menjual|baru membuat|ingin membeli',
 333:'dijual|disewakan|dibagikan gratis|dijahit|dikembalikan|dipinjamkan',
 360:'sedikit penyok|sudah terbuka|basah kuyup|sobek parah|sangat kotor|sudah hancur',
 363:'Baru saja tadi|Kemarin pagi|Dua hari lalu|Seminggu lalu|Sebulan lalu|Kemarin sore',
 372:'lembut|alot|keras|terlalu kering|masih mentah|agak gosong'
};
function contextDistractors(card,random){
 const [part,...alternatives]=(contrasts[card.row]||'').split('|');
 if(!part||!card.meaning.includes(part))return [];
 return shuffle(alternatives,random).map((v,i)=>({id:card.id+'-contrast-'+i,meaning:card.meaning.replace(part,v)}));
}
export function distractorsFor(card,pool,random=Math.random){
 if(card.source==='nusax'){
  const options=contextDistractors(card,random);
  if(options.length===5)return options;
 }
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

// Typed questions use compact headwords or phrases, excluding uncertain research
// alternatives and long sentence translations with multiple valid formulations.
export function typedEligible(card){
 const meaning=String(card.meaning||'');
 return card.source!=='asjp'&&meaning.length<=30&&meaning.trim().split(/\s+/).length<=4&&!/[;|/()[\]]/.test(meaning);
}
export function typedCorrect(card,value){
 const typed=normal(value);
 if(!typed)return false;
 return String(card.meaning||'').split(/\s+atau\s+|\s*\/\s*/i).some(v=>normal(v)===typed);
}
