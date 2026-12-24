// Indonesian prompts only; local-language translations must be supplied by a speaker.
export const TEMPLATE={
 'Anggota tubuh':'Kepala|Rambut|Mata|Telinga|Hidung|Mulut|Gigi|Lidah|Bibir|Leher|Bahu|Tangan|Jari|Dada|Perut|Punggung|Lutut|Kaki|Kulit|Darah|Tulang|Jantung',
 'Keluarga & orang':'Ibu|Ayah|Anak|Kakak|Adik|Kakek|Nenek|Suami|Istri|Saudara|Paman|Bibi|Sepupu|Teman|Tetangga|Laki-laki|Perempuan|Orang',
 'Angka':'Nol|Satu|Dua|Tiga|Empat|Lima|Enam|Tujuh|Delapan|Sembilan|Sepuluh|Sebelas|Dua belas|Dua puluh|Lima puluh|Seratus|Seribu',
 'Sapaan & percakapan':'Halo|Selamat pagi|Selamat siang|Selamat sore|Selamat malam|Apa kabar?|Baik-baik saja|Terima kasih|Sama-sama|Permisi|Maaf|Tolong|Ya|Tidak|Siapa namamu?|Dari mana?|Mau ke mana?|Sampai jumpa|Saya tidak mengerti|Bisa ulangi?',
 'Makanan & minuman':'Nasi|Beras|Air minum|Ikan|Daging|Telur|Sayur|Buah|Pisang|Kelapa|Jagung|Ubi|Garam|Gula|Cabai|Kopi|Teh|Susu|Minyak|Makan siang',
 'Kata kerja sehari-hari':'Makan|Minum|Tidur|Bangun|Duduk|Berdiri|Berjalan|Berlari|Datang|Pergi|Pulang|Masuk|Keluar|Berbicara|Mendengar|Melihat|Membaca|Menulis|Mandi|Memasak|Membeli|Menjual|Membuka|Menutup|Membawa|Memberi|Mengambil|Bekerja|Belajar|Bermain',
 'Hewan':'Ayam|Bebek|Sapi|Kambing|Kucing|Anjing|Kuda|Burung|Ikan|Kupu-kupu|Semut|Nyamuk|Ular|Katak|Kepiting|Udang|Penyu',
 'Alam & lingkungan':'Matahari|Bulan|Bintang|Langit|Awan|Hujan|Angin|Api|Air|Tanah|Batu|Pohon|Daun|Bunga|Gunung|Laut|Pantai|Sungai|Hutan|Pasir',
 'Rumah & benda':'Rumah|Pintu|Jendela|Atap|Dinding|Lantai|Meja|Kursi|Tempat tidur|Bantal|Piring|Gelas|Sendok|Pisau|Baju|Celana|Sepatu|Tas|Buku|Lampu',
 'Waktu':'Hari|Malam|Pagi|Siang|Sore|Hari ini|Kemarin|Besok|Sekarang|Nanti|Dahulu|Minggu|Bulan (waktu)|Tahun|Jam',
 'Arah & tempat':'Kanan|Kiri|Depan|Belakang|Atas|Bawah|Dalam|Luar|Jauh|Dekat|Utara|Selatan|Timur|Barat|Pasar|Sekolah|Jalan|Desa|Kota|Kebun',
 'Warna & sifat':'Merah|Biru|Hijau|Kuning|Putih|Hitam|Cokelat|Ungu|Besar|Kecil|Panjang|Pendek|Tinggi|Rendah|Panas|Dingin|Baru|Lama|Berat|Ringan',
 'Perasaan & kebutuhan':'Senang|Sedih|Marah|Takut|Malu|Sakit|Sehat|Lapar|Haus|Lelah|Rindu|Bosan|Tenang|Suka|Sayang',
 'Kata tanya & ganti':'Apa|Siapa|Kapan|Di mana|Ke mana|Mengapa|Bagaimana|Berapa|Saya|Kamu|Dia|Kami|Kita|Mereka|Ini|Itu',
};
export const TEMPLATE_COUNT=Object.values(TEMPLATE).reduce((n,words)=>n+words.split('|').length,0);
export const newEntry=(category,meaning='')=>({id:crypto.randomUUID(),category,meaning,term:'',roman:'',audio_path:''});
export function addTemplate(entries,category){
 const existing=new Set(entries.filter(e=>e.category===category).map(e=>e.meaning));
 return [...entries,...(TEMPLATE[category]||'').split('|').filter(x=>x&&!existing.has(x)).map(x=>newEntry(category,x))];
}
// Restore missing prompts without touching existing IDs, translations or audio.
export function restoreTemplate(entries){
 return Object.keys(TEMPLATE).reduce((all,category)=>addTemplate(all,category),entries);
}
export const initialTemplate=()=>addTemplate([],'Anggota tubuh');
const clean=s=>String(s||'').trim().toLowerCase().normalize('NFKC');
export function validateDraft(doc){
 const entries=doc.entries||[];
 const problems=[];
 if(entries.some(e=>e.audio_path)&&!clean(doc.speaker))problems.push('Isi nama pengisi suara untuk rekaman bahasa ini.');
 const changed=entries.find(e=>e.audio_path&&e.spoken_term!==undefined&&e.spoken_term!==e.term.trim());
 if(changed)problems.push('Rekam ulang kata untuk “'+changed.meaning+'” setelah mengubah ejaan.');
 if(clean(doc.name).length<2||clean(doc.region).length<2)problems.push('Isi nama bahasa dan wilayah.');
 if(entries.length<8||entries.length>400)problems.push('Pilih minimal 8, maksimal 400 kosakata.');
 if(entries.some(e=>!clean(e.term)||!clean(e.meaning)||!clean(e.category)))problems.push('Lengkapi semua padanan bahasa daerah pada kategori yang dipilih.');
 if(new Set(entries.map(e=>clean(e.term)).filter(Boolean)).size<8||new Set(entries.map(e=>clean(e.meaning)).filter(Boolean)).size<8)problems.push('Diperlukan minimal 8 kata dan arti berbeda untuk latihan.');
 return problems;
}
