# Darfin Bahasa

Platform pembelajaran bahasa dunia dan Nusantara berbahasa Indonesia, offline-first dan tanpa API key. Aplikasi web statis responsif dengan PWA dan progres lokal.

## Mulai

- Node.js 20+ dan Python 3 (dev server dan alat data).
- `npm test` — unit test data, SM-2, streak, kuis dan pencarian.
- `npm run build` — validasi aset statis.
- `npm run dev` — buka http://localhost:4173.
- Tidak memerlukan npm install, backend atau database berbayar.

## Materi

18 bahasa aktif dan 1 bahasa dalam persiapan (Wakatobi); delapan bahasa dunia memiliki 32 frasa pemula masing-masing. Jawa dan Sunda memiliki tambahan masing-masing 16 frasa pemula. 330 pasangan kalimat NusaX terkurasi tersebar pada Inggris dan sepuluh bahasa daerah. Total 618 frasa/kalimat. Corpus NusaX bersifat kalimat konteks, bukan materi tingkat dasar. Draf pengajaran asli belum diverifikasi sistematis oleh penutur/pengajar.

Mode: jalur belajar, kuis, menyusun kalimat, flashcard SM-2, kamus frasa, target harian, tantangan, placement diagnostik frasa (bukan CEFR), mendengarkan dan speaking dengan dukungan browser, catatan grammar, tema gelap, ekspor progres, kontribusi daerah lokal. PWA bekerja offline setelah cache berhasil; ketersediaan suara dan pengenalan mikrofon tergantung perangkat dan dapat memerlukan internet. Progres menggunakan localStorage; tanpa sinkronisasi lintas perangkat. Kontribusi merupakan draf lokal, bukan jaringan komunitas aktif.

## Cloudflare Pages

1. Dashboard Cloudflare → Workers & Pages → Create application → Pages → Import an existing Git repository.
2. Pilih `arfinstar22/darfin-bahasa`.
3. Production branch: `main`; framework preset: None; build command: `npm test && npm run build`; build output directory: `public`; root directory: repository root.
4. Deploy, verifikasi URL yang diberikan Cloudflare. Push berikutnya akan memicu build otomatis setelah integrasi Git aktif.

Tidak perlu variabel lingkungan. Jangan mengunggah token Cloudflare ke repo. Dokumentasi: https://developers.cloudflare.com/pages/configuration/build-configuration/

## Data

Lihat [sumber, atribusi, dan lisensi](docs/DATA.md). `scripts/prepare-data.py` membuat subset NusaX dari CSV asli. `scripts/import-resources.py` mengekstrak kandidat Tatoeba / Kaikki dari unduhan resmi ke JSON peninjauan; tidak otomatis dipublikasikan. Draf impor memerlukan seleksi, verifikasi lisensi, peninjauan penutur, lalu transliterasi bila perlu. Wakatobi menunggu sumber yang sah dan verifikasi dialek.

## Privasi

Tidak meminta login, tanpa pelacakan atau iklan. Pengaturan, XP, kartu ingatan, dan draf kontribusi lokal disimpan dalam browser. Speech recognition dapat diproses oleh penyedia browser setelah izin mikrofon pengguna. PWA memakai cache untuk aset aplikasi.
