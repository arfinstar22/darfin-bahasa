"""Build selected CC BY-SA NusaX-Lexicon themes from datasets/lexicon/*.csv."""
import json,csv,sys,re,glob
from pathlib import Path
root=Path(sys.argv[1]); dest=Path('public/data')
codes={'acehnese':'ace','banjarese':'bjn','madurese':'mad','ngaju':'nij','sundanese':'su','balinese':'ban','buginese':'bug','javanese':'jv','minangkabau':'min','toba_batak':'bbc'}
themes={
 'Perasaan':'bahagia bangga benci bingung cemas cinta kecewa kesepian marah panik rindu sedih senang takut tenang terkejut',
 'Watak & sikap':'berani cerdas jahat kejam lucu nekat peduli pintar sabar santai sopan tabah tegas yakin waspada',
 'Keadaan':'aman aneh bebas bersih buruk cepat damai gelap hilang kotor kosong kuat muda penuh sepi sulit utuh',
 'Keputusan & pikiran':'alasan berharap ilham ingat ingin jawab kenal lupa mengakui menolak menyadari pertanyaan pikir ragu saran tanya percaya',
 'Tindakan':'ambil bantu berdoa bersembunyi buka cari ikut jatuh kembali keluar lihat melindungi memuji menerima menunggu potong tinggal turun tutup',
 'Kehidupan sosial':'dukungan harapan hukum keadilan kebaikan keberanian keamanan kesempatan kenyamanan kesalahan perasaan perdamaian semangat simpati tantangan',
 'Perbandingan':'bagus benar berat cantik gampang hebat indah jelas keras layak lembut lengkap mahal mudah murah padat panjang penting salah',
 'Perubahan':'batal cegah diam gagal habis hancur kehilangan melakukan membuka mengembalikan meningkatkan menurunkan mundur pecah pulih selesai tunda'}
old={}
for p in glob.glob('public/data/lexicon-*.json'):
 if not p.endswith('sources.json'):old.update(json.load(open(p)))
out={}
for name,code in codes.items():
 rows=list(csv.DictReader(open(root/(name+'.csv'),encoding='utf-8-sig')))
 used={c['term'].casefold() for c in old[code]}; meanings={c['meaning'].casefold() for c in old[code]}
 result=[]
 for cat,words in themes.items():
  for word in words.split():
   if word in meanings:continue
   options=[r for r in rows if r['indonesian'].strip()==word and r[name].strip().casefold() not in used and re.fullmatch(r"[\w\s’'\-]+",r[name].strip()) and len(r[name].strip())<=40]
   if not options:continue
   r=next((r for r in options if r[name].strip().casefold()!=word),options[0])
   term=r[name].strip(); used.add(term.casefold());meanings.add(word)
   result.append([r[''],term,word.capitalize(),cat])
 # Keep every remaining concept once, so the lexicon is used fully rather than
 # only the hand-picked themes. Category stays generic until a review assigns one.
 for r in rows:
  word=r['indonesian'].strip(); term=r[name].strip()
  if not word or not term or word.casefold() in meanings:continue
  if not re.fullmatch(r"[\w\s’'\-]+",term) or len(term)>40:continue
  if term.casefold() in used:continue
  alt=next((x[name].strip() for x in rows if x['indonesian'].strip()==word and x[name].strip().casefold()!=word and x[name].strip().casefold() not in used and re.fullmatch(r"[\w\s’'\-]+",x[name].strip())),None)
  term=alt or term; used.add(term.casefold());meanings.add(word.casefold())
  result.append([r[''],term,word.capitalize(),'Kosakata umum'])
 out[code]=result
print({k:len(v) for k,v in out.items()},sum(map(len,out.values())))
(dest/'regional.json').write_text(json.dumps(out,ensure_ascii=False,separators=(',',':')))
