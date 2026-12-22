# Darfin Bahasa

Platform pembelajaran bahasa dunia dan Nusantara berbahasa Indonesia, offline-first dan tanpa API key. Aplikasi web statis responsif dengan PWA dan progres lokal.

## Mulai

- Node.js 20+ dan Python 3 (dev server dan alat data).
- `npm test` — unit test data, SM-2, streak, kuis dan pencarian.
- `npm run build` — validasi aset statis.
- `npm run dev` — buka http://localhost:4173.
- Tidak memerlukan npm install, backend atau database berbayar.

## Materi

31 bahasa aktif (12 dunia dan 19 Nusantara) dengan 5.808 entri: 416 frasa dasar, 744 kosakata tematik, 4.318 entri ABVD/ASJP dan 330 kalimat NusaX. Wakatobi mencakup 300 entri dari Popalia–Binongko dan daftar ASJP kelompok utara/selatan, bukan klaim pemisahan sempurna ke empat dialek pulau. Semua entri riset memiliki atribusi. Draf materi dan padanan Indonesia masih membutuhkan peninjauan penutur/pengajar.

Mode: jalur belajar, kuis, menyusun kalimat, flashcard SM-2, kamus frasa, target harian, tantangan, placement diagnostik frasa (bukan CEFR), mendengarkan dan speaking dengan dukungan browser, catatan grammar, tema gelap, ekspor progres, kontribusi daerah lokal. PWA bekerja offline setelah cache berhasil; ketersediaan suara dan pengenalan mikrofon tergantung perangkat dan dapat memerlukan internet. Progres menggunakan localStorage; tanpa sinkronisasi lintas perangkat. Kontribusi merupakan draf lokal, bukan jaringan komunitas aktif.

## Audio dan desain 3.0

- 87 rekaman Lingua Libre berlisensi terbuka dari 10 bahasa regional, dengan atribusi per entri; rekaman eksternal memerlukan koneksi.
- 19 paket simulasi MP3: 4.214 klip, termasuk 285 dari 300 entri Wakatobi. Suara sintetis eksperimental berbasis transkripsi dan inventaris fonem model Inggris Flite, bukan pelafalan asli. Dipisahkan dari listening berbasis rekaman atau suara perangkat.
- Studio Suara untuk merekam, mengimpor, menghapus, dan mengekspor contoh suara lokal dengan izin penutur; tidak ada unggahan otomatis.
- Piko, maskot kodok hijau original, animasi, combo XP, feedback, audio kecepatan pelan, navigasi mobile dan lesson controls yang mudah disentuh.
- PWA dapat dipasang dari browser; paket simulasi diunduh per bahasa. Persiapan Android: [ANDROID.md](docs/ANDROID.md). APK belum dibangun.

Lihat [panduan audio, batasan dan atribusi](docs/AUDIO.md).

## Cloudflare Pages

1. Dashboard Cloudflare → Workers & Pages → Create application → Pages → Import an existing Git repository.
2. Pilih `arfinstar22/darfin-bahasa`.
3. Production branch: `main`; framework preset: None; build command: `npm test && npm run build`; build output directory: `public`; root directory: repository root.
4. Deploy, verifikasi URL yang diberikan Cloudflare. Push berikutnya akan memicu build otomatis setelah integrasi Git aktif.

Tidak perlu variabel lingkungan. Jangan mengunggah token Cloudflare ke repo. Dokumentasi: https://developers.cloudflare.com/pages/configuration/build-configuration/

## Data

Lihat [sumber, atribusi, dan lisensi](docs/DATA.md). `scripts/prepare-data.py` membuat subset NusaX dari CSV asli. `scripts/import-resources.py` mengekstrak kandidat Tatoeba / Kaikki dari unduhan resmi ke JSON peninjauan; tidak otomatis dipublikasikan. Draf impor memerlukan seleksi, verifikasi lisensi, peninjauan penutur, lalu transliterasi bila perlu. Wakatobi kini tersedia dalam bentuk kosakata riset; sebutan dialek mengikuti cakupan sumber, belum menjadi kamus resmi atau pelajaran percakapan lengkap.

## Privasi

Tidak meminta login, tanpa pelacakan atau iklan. Pengaturan, XP, kartu ingatan, dan draf kontribusi lokal disimpan dalam browser. Speech recognition dapat diproses oleh penyedia browser setelah izin mikrofon pengguna. PWA memakai cache untuk aset aplikasi.
