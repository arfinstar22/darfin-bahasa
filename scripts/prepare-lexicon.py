#!/usr/bin/env python3
"""Build research vocabulary from ABVD raw XML and ASJP CLDF CSV.
Usage: python3 scripts/prepare-lexicon.py /path/to/source-data
Source directory: raw XML named by ABVD list ID, parameters.csv, asjp.csv
(ASJP rows filtered to TUKANG_BESI variants, no header), asjp-parameters.csv.
Indonesian glosses and thematic categories are editorial adaptations.
"""
import csv, json, re, sys, xml.etree.ElementTree as ET
from pathlib import Path
from collections import defaultdict
src=Path(sys.argv[1]); dest=Path('public/data')
# Ordered Indonesian glosses for ABVD's 210 concept IDs. Distinguish singular/plural and senses.
glosses="""Tangan|Kiri|Kanan|Kaki|Berjalan|Jalan atau jalur|Datang|Berbelok|Berenang|Kotor|Debu|Kulit|Punggung|Perut|Tulang|Usus|Hati (organ)|Dada|Bahu|Mengetahui|Berpikir|Takut|Darah|Kepala|Leher|Rambut|Hidung|Bernapas|Mencium bau|Mulut|Gigi|Lidah|Tertawa|Menangis|Muntah|Meludah|Makan|Mengunyah|Memasak|Minum|Menggigit|Mengisap|Telinga|Mendengar|Mata|Melihat|Menguap|Tidur|Berbaring|Bermimpi|Duduk|Berdiri|Manusia|Laki-laki|Perempuan|Anak|Suami|Istri|Ibu|Ayah|Rumah|Atap|Nama|Berkata|Tali|Mengikat|Menjahit|Jarum|Berburu|Memanah|Menusuk|Memukul|Mencuri|Membunuh|Mati|Hidup|Menggaruk|Memotong|Kayu atau tongkat|Membelah|Tajam|Tumpul|Bekerja|Menanam|Memilih|Tumbuh|Bengkak|Memeras|Memegang|Menggali|Membeli|Membuka|Menumbuk|Melempar|Jatuh|Anjing|Burung|Telur|Bulu burung|Sayap|Terbang|Tikus|Daging|Lemak|Ekor|Ular|Cacing tanah|Kutu|Nyamuk|Laba-laba|Ikan|Busuk|Ranting|Daun|Akar|Bunga|Buah|Rumput|Tanah|Batu|Pasir|Air tawar|Mengalir|Laut|Garam|Danau|Hutan|Langit|Bulan|Bintang|Awan|Kabut|Hujan|Guntur|Kilat|Angin|Bertiup|Hangat|Dingin|Kering|Basah|Berat|Api|Membakar|Asap|Abu|Hitam|Putih|Merah|Kuning|Hijau|Kecil|Besar|Pendek|Panjang|Tipis|Tebal|Sempit|Lebar|Sakit|Malu|Tua|Baru|Baik|Buruk|Benar|Malam|Siang|Tahun|Kapan?|Bersembunyi|Memanjat|Di (tempat)|Di dalam|Di atas|Di bawah|Ini|Itu|Dekat|Jauh|Di mana?|Saya|Kamu (tunggal)|Dia|Kita atau kami|Kalian|Mereka|Apa?|Siapa?|Lain|Semua|Dan|Jika|Bagaimana?|Tidak|Menghitung|Satu|Dua|Tiga|Empat|Lima|Enam|Tujuh|Delapan|Sembilan|Sepuluh|Dua puluh|Lima puluh|Seratus|Seribu""".split('|')
assert len(glosses)==210
categories={'body parts':'Tubuh & indra','directions':'Arah & tempat','verbs':'Kegiatan sehari-hari','other nouns':'Benda & lingkungan','adjectives':'Sifat & keadaan','people':'Orang & keluarga','animals':'Hewan','plants':'Tumbuhan','colors':'Warna','other':'Kata dasar & tanya','numbers':'Angka'}
params={int(p['ID'].split('_')[0]):p for p in csv.DictReader((src/'parameters.csv').open())}
assert len(params)==210
mapping={112:('wakatobi','Popalia · Binongko'),27:('muna','Katobu–Tongkuno'),674:('tolaki','Tolaki'),1524:('cia','Wasambua'),1:('ban','Bali (variasi sumber)'),20:('jv','Jawa (daftar riset)'),48:('bug','Soppeng'),75:('mad','Madura'),150:('bjn','Banjar'),166:('mak','Makassar'),172:('min','Minangkabau'),188:('bbc','Batak Toba'),192:('wolio','Wolio'),284:('su','Sunda (daftar riset)'),1710:('ace','Lamno'),154:('nij','Dayak Ngaju'),884:('kulisusu','Kulisusu'),904:('moronene','Moronene'),1522:('lasalimu','Lasalimu')}
groups=defaultdict(list); refs={}
for i,(lid,variety) in mapping.items():
    root=ET.fromstring('<root>'+(src/f'{i}.xml').read_text()+'</root>')
    meta=root[0]; refs[str(i)]={'title':meta.findtext('language'),'author':meta.findtext('author'),'url':f'https://github.com/lexibank/abvd/blob/master/raw/{i}.xml','variety':variety,'license':'CC BY 4.0'}
    seen=set()
    for record in root:
        if not record.findtext('word_id'): continue
        n=int(record.findtext('word_id')); t=(record.findtext('item') or '').strip(); ann=(record.findtext('annotation') or '').strip(); cog=(record.findtext('cognacy') or '').strip()
        # Exclude empty/uncertain forms and database records flagged incorrect (x) or synonymous (s).
        if n not in params or not t or not any(c.isalpha() for c in t) or '?' in t or any(x.strip().lower() in {'x','s'} for x in cog.split(',')) or re.search(r'\b(incorrect|wrong|uncertain|not sure|probably incorrect)\b',ann,re.I):continue
        key=(n,t.casefold())
        if key in seen:continue
        seen.add(key)
        topic=categories[params[n]['Category']]
        if n in (119,120,121,122,124,125,126,127,128,129,130,131,132,133,134,135,136,143,145,146):topic='Alam & laut'
        if n in (167,168,169,170):topic='Waktu'
        groups[lid].append({'id':f'abvd-{i}-{record.findtext("id")}','term':t,'meaning':glosses[n-1],'category':topic,'source':'abvd','ref':str(i),'variety':variety, 'gloss':params[n]['Name'],**({'note':ann} if ann else {})})
# ASJP includes coarse transcription, not orthographic spellings or distinct island dialects.
asgloss="""Saya|Kamu (tunggal)|Kita atau kami|Ini|Itu|Siapa?|Apa?|Tidak|Semua|Banyak|Satu|Dua|Besar|Panjang|Kecil|Perempuan|Laki-laki|Manusia|Ikan|Burung|Anjing|Kutu|Pohon|Biji|Daun|Akar|Kulit pohon|Kulit|Daging|Darah|Tulang|Lemak|Telur|Tanduk|Ekor|Bulu burung|Rambut|Kepala|Telinga|Mata|Hidung|Mulut|Gigi|Lidah|Cakar|Kaki|Lutut|Tangan|Perut|Leher|Dada|Jantung|Hati (organ)|Minum|Makan|Menggigit|Melihat|Mendengar|Mengetahui|Tidur|Mati|Membunuh|Berenang|Terbang|Berjalan|Datang|Berbaring|Duduk|Berdiri|Memberi|Berkata|Matahari|Bulan|Bintang|Air|Hujan|Batu|Pasir|Tanah|Awan|Asap|Api|Abu|Membakar|Jalan atau jalur|Gunung|Merah|Hijau|Kuning|Putih|Hitam|Malam|Panas|Dingin|Penuh|Baru|Baik|Bulat|Kering|Nama""".split('|')
assert len(asgloss)==100
asgroups={'TUKANG_BESI_NORTHERN':('north','Utara · kelompok Wangi-Wangi/Kaledupa','https://asjp.clld.org/languages/TUKANG_BESI_NORTHERN'),'TUKANG_BESI_SOUTHERN':('south','Selatan · kelompok Tomia/Binongko','https://asjp.clld.org/languages/TUKANG_BESI_SOUTHERN')}
for row in csv.reader((src/'asjp.csv').open()):
    if not row or row[2] not in asgroups:continue
    id,_,lid,pid,value,form,seg,comment,*_=row
    ref,variety,url=asgroups[lid]; n=int(pid)
    refs[ref]={'title':lid,'author':'Mark Donohue; Viveka Velupillai (kompilasi ASJP)','url':url,'variety':variety,'license':'CC BY 4.0'}
    topic= 'Kata dasar & tanya' if n<=10 else 'Angka' if n<=12 else 'Sifat & keadaan' if n<=15 else 'Orang & keluarga' if n<=18 else 'Hewan' if n<=22 else 'Tumbuhan' if n<=27 else 'Tubuh & indra' if n<=53 else 'Kegiatan sehari-hari' if n<=71 else 'Alam & laut' if n<=86 else 'Warna' if n<=91 else 'Sifat & keadaan' if n!=100 else 'Orang & keluarga'
    if n==92:topic='Waktu'
    if value.strip():groups['wakatobi'].append({'id':'asjp-'+id,'term':value,'meaning':asgloss[n-1],'category':topic,'source':'asjp','ref':ref,'variety':variety,'roman':seg,'gloss':row[-1]})
# Keep each group reasonably small for static cache and reproducible uploads.
for name, lds in {'wakatobi':['wakatobi'],'sultra-1':['muna','tolaki','cia'],'sultra-2':['mak','wolio','kulisusu'],'sultra-3':['moronene','lasalimu'],'nusantara-1':['jv','su','bug'],'nusantara-2':['ban','ace','min'],'nusantara-3':['bbc','bjn','mad'],'nusantara-4':['nij']}.items():
    # Split large files per course. Load all files in one request per group using JSON.
    data={l:groups[l] for l in lds}; (dest/f'lexicon-{name}.json').write_text(json.dumps(data,ensure_ascii=False,separators=(',',':'))+'\n')
(dest/'lexicon-sources.json').write_text(json.dumps(refs,ensure_ascii=False,indent=2)+'\n')
print('Research entries:',{l:len(v) for l,v in groups.items()},'total',sum(map(len,groups.values())))
