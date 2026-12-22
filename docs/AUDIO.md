# Ruang Audio Darfin Bahasa 3.0

## Sumber dan batasan

Sumber yang digunakan pada entri dipilih secara berurutan: rekaman lokal pengguna (belum diverifikasi), rekaman Lingua Libre, voice yang kode bahasa perangkatnya cocok, lalu simulasi. Mode Listening hanya mengikutsertakan tiga sumber pertama; mode Simulasi Listening terpisah dan dapat menggunakan klip sintetis meskipun ada rekaman untuk entri yang sama.

- 87 rekaman Lingua Libre di 10 bahasa: Aceh 9, Bali 10, Batak Toba 10, Banjar 9, Bugis 11, Jawa 10, Madura 2, Minangkabau 3, Ngaju 14, Sunda 9.
- [Wikimedia Commons: Lingua Libre pronunciations](https://commons.wikimedia.org/wiki/Category:Lingua_Libre_pronunciations). Metadata setiap file terdapat dalam `public/data/audio-recordings.json`: penutur/perekam, halaman sumber, URL audio, lisensi (CC0 1.0, CC BY 4.0, CC BY-SA 4.0). Audio ditautkan dari Commons, tidak disalin ke repository. Ketersediaan layanan eksternal tidak dapat dijamin.
- 4.214 klip simulasi dalam 19 paket. Wakatobi: 285 klip, sumber bentuk ABVD Popalia–Binongko dan ASJP kelompok utara/selatan; 15 entri dilewati karena tidak dapat diproses secara memadai. **Bukan rekaman atau model TTS Wakatobi.** Flite CMU US SLT menggunakan inventaris fonem bahasa Inggris; pemetaan fonetis eksperimental tidak merepresentasikan aksen, tekanan, panjang vokal, atau fonem daerah dengan sempurna. Untuk belajar pelafalan, utamakan penutur. Jangan gunakan simulasi sebagai standar atau evaluasi aksen.
- Simulasi dibuat dengan `scripts/prepare-audio.py` dari data riset beratribusi (lihat DATA.md), [Flite](https://github.com/festvox/flite) dan FFmpeg. Script opsional membutuhkan shared library Flite serta voice CMU US SLT dan ffmpeg; deployment tidak memerlukan alat tersebut karena hasil MP3 dan indeks telah disediakan.
- Sebagian bahasa daerah tidak mempunyai voice perangkat yang cocok. Aplikasi tidak menggunakan TTS Indonesia untuk mengaku sebagai Wakatobi, atau menukar ragam utara/selatan. Tidak ada jaminan voice perangkat tersedia.

## Pengalaman pengguna

Pilih bahasa → Ruang Audio → filter sumber atau cari kata. Putar normal/pelan (0,75× rekaman dan simulasi). Mode latihan meminta audio diputar terlebih dahulu dan memperbolehkan melewati pertanyaan saat audio gagal.

Paket MP3 dipisah per bahasa (~0,4–0,7 MB), diambil saat dibutuhkan; tersedia melalui tombol Simpan paket atau setelah cache berhasil. Rekaman publik eksternal tidak di-cache. Browser dapat menghapus cache saat ruang penyimpanan menipis.

## Privasi Studio Suara

Mikrofon hanya digunakan setelah tindakan pengguna dan izin perangkat. Catat persetujuan penutur, rekam maksimal 15 detik atau impor file audio hingga 4 MB. Data ada dalam IndexedDB perangkat, bukan backend. Pengguna dapat mengunduh/menghapus audio dan mengekspor metadata. Tidak ada pengumpulan diam-diam atau penerbitan publik. Materi untuk rilis terbuka harus melalui persetujuan lisensi, pemeriksaan ragam dan verifikasi penutur.
