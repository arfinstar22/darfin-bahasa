# Audio DarfinLingo 4.0

## Sumber dan batasan

Latihan rekaman memuat rekaman publik dan rekaman pribadi yang diberi label lokal. Rekaman pribadi diutamakan jika ada. Latihan suara perangkat terpisah dan menggunakan bahasa serta wilayah yang sesuai bila tersedia. Simulasi fonetik hanya tersedia lewat pilihan eksplisit di web.

- 181 rekaman publik. Sebanyak 154 dari Lingua Libre untuk Aceh (15), Bali (22), Batak Toba (43), Banjar (14), Bugis (11), Jawa (14), Madura (2), Minangkabau (5), Ngaju (14) dan Sunda (14). Sebanyak 27 rekaman Inggris Amerika oleh Dvortygirl. Kecocokan kata dan bahasa belum menjamin kesamaan ragam lokal.
- [Wikimedia Commons: Lingua Libre pronunciations](https://commons.wikimedia.org/wiki/Category:Lingua_Libre_pronunciations). Metadata setiap file terdapat dalam `public/data/audio-recordings.json`: penutur/perekam, halaman sumber, URL audio, lisensi (CC0 1.0, CC BY 4.0, CC BY-SA 3.0, CC BY-SA 4.0). Audio ditautkan dari Commons, tidak disalin ke repository. Ketersediaan layanan eksternal tidak dapat dijamin.
- 4.214 klip simulasi dalam 19 paket. Wakatobi: 285 klip, sumber bentuk ABVD Popalia–Binongko dan ASJP kelompok utara/selatan; 15 entri dilewati karena tidak dapat diproses secara memadai. **Bukan rekaman atau model TTS Wakatobi.** Flite CMU US SLT menggunakan inventaris fonem bahasa Inggris; pemetaan fonetis eksperimental tidak merepresentasikan aksen, tekanan, panjang vokal, atau fonem daerah dengan sempurna. Untuk belajar pelafalan, utamakan penutur. Jangan gunakan simulasi sebagai standar atau evaluasi aksen.
- Simulasi dibuat dengan `scripts/prepare-audio.py` dari data riset beratribusi (lihat DATA.md), [Flite](https://github.com/festvox/flite) dan FFmpeg. Script opsional membutuhkan shared library Flite serta voice CMU US SLT dan ffmpeg; deployment tidak memerlukan alat tersebut karena hasil MP3 dan indeks telah disediakan.
- Sebagian bahasa daerah tidak mempunyai voice perangkat yang cocok. Aplikasi tidak menggunakan TTS Indonesia untuk mengaku sebagai Wakatobi, atau menukar ragam utara/selatan. Tidak ada jaminan voice perangkat tersedia.

## Pengalaman pengguna

Pilih bahasa → Ruang Audio → filter sumber atau cari kata. Putar normal/pelan (0,75× rekaman dan simulasi). Mode latihan meminta audio diputar terlebih dahulu dan memperbolehkan melewati pertanyaan saat audio gagal.

Paket simulasi web dan rekaman publik dimuat saat dipilih. Sambungan internet diperlukan untuk konten jarak jauh. Pengguna dapat mengatur layanan suara perangkat melalui pengaturan sistem.

## Privasi Studio Suara

Mikrofon hanya digunakan setelah tindakan pengguna dan izin perangkat. Catat persetujuan penutur, rekam maksimal 15 detik atau impor file audio hingga 4 MB. Data ada dalam IndexedDB perangkat, bukan backend. Pengguna dapat mengunduh/menghapus audio dan mengekspor metadata. Tidak ada pengumpulan diam-diam atau penerbitan publik. Materi untuk rilis terbuka harus melalui persetujuan lisensi, pemeriksaan ragam dan verifikasi penutur.

Android menyimpan rekaman dalam penyimpanan privat aplikasi. Untuk koleksi publik baru, pastikan izin distribusi dan atribusi, identifikasi ragam serta tinjau bersama penutur sebelum menerbitkan. Jika memakai domain objek baru, tambahkan domain tersebut ke aturan media web dan daftar domain tepercaya di Android.
