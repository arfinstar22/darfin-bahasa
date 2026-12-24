# DarfinLingo 🐸

Platform belajar bahasa Indonesia-first untuk bahasa dunia dan Nusantara, bersama Wowo, maskot kodok hijau ber-headphone. Dikembangkan oleh Tuan Darfin dengan fokus pelestarian bahasa daerah dan latihan yang menyenangkan. Nama awal proyek Darfin Bahasa; nama produk resmi **DarfinLingo**. Nama repositori dan alamat Pages lama sengaja dipertahankan agar tautan serta pengguna lama tidak putus.

| Layanan | Akses |
|---|---|
| Website / PWA | [darfin-bahasa.pages.dev](https://darfin-bahasa.pages.dev/) |
| Android resmi | [GitHub Releases](https://github.com/arfinstar22/darfin-bahasa/releases/latest) |
| Admin Studio | [Studio](https://darfin-bahasa.pages.dev/studio) |
| Admin materi bawaan | [Studio Library](https://darfin-bahasa.pages.dev/studio-library) |
| Repo kode | [arfinstar22/darfin-bahasa](https://github.com/arfinstar22/darfin-bahasa) |

## Status proyek — 24 Desember 2026 (WITA)

- Versi semantik kode 4.7.0. Publikasi Android terakhir yang berhasil diverifikasi: v4.7.0-b30, kode 100030. Build b31 gagal pada emulator (Pixel Launcher tidak responsif), sehingga b30 tetap rilis terakhir yang berhasil pada baseline audit.
- 31 bahasa bawaan, 10.611 entri (12 bahasa dunia, 19 bahasa Nusantara). Wakatobi 300 entri dengan ragam sumber, termasuk Popalia–Binongko dan Tukang Besi Utara/Selatan.
- Android benar-benar native Java Android Views, bukan WebView. iPhone/iPad menggunakan PWA dengan ikon Wowo di layar utama. Kode SwiftUI diarsipkan, IPA unsigned tidak ditawarkan sebagai installer.
- Studio web-only untuk admin: buat bahasa baru dari 270 prompt dalam 14 kategori, edit seluruh bahasa bawaan, rekam audio penutur, simpan draf, preview dan publish.
- Satu nama penutur per bahasa. Kredit nama ditampilkan pada rekaman Studio bahasa daerah di aplikasi utama. Materi dan audio terbit disinkronkan melalui Supabase; aplikasi tidak perlu dibangun ulang setiap penambahan kosakata.
- Pendaftaran akun admin ditutup pada Auth Supabase dan pada kode antarmuka. Login dan lupa sandi tetap tersedia. Data progres pembelajar lokal per perangkat.
- Cloudflare Pages dan Supabase Free dipakai untuk menekan biaya. Lihat [status dan batasan](docs/STATUS.md) sebelum menyatakan suatu fitur telah selesai.

## Mulai pengembangan

Syarat web: Node.js 22+, Python 3 untuk server lokal. Tidak ada instalasi npm tambahan yang diperlukan.

```bash
npm test
npm run build
npm run dev
```

Buka http://localhost:4173. `npm run build` memvalidasi aset statis. Cloudflare Pages menyajikan direktori `public/`. Jangan membuat ulang frontend dengan framework lain tanpa alasan produk yang jelas.

Android: JDK 17, Android SDK platform 35, build-tools 35.0.0, Node 22.

```bash
bash android/build.sh
```

Preview lokal akan memakai signing sementara bila kunci resmi tidak tersedia. **Jangan instal preview di atas aplikasi produksi atau meminta pengguna menghapus aplikasi.** APK publik dibuat oleh workflow rilis bertanda tangan tetap dan harus lulus uji upgrade di tempat.

## Peta dokumentasi

| Dokumen | Isi |
|---|---|
| [AGENTS.md](AGENTS.md) | Instruksi serah terima untuk AI/developer |
| [PRD.md](PRD.md) | Tujuan, fitur, pengguna, batasan, kriteria penerimaan dan roadmap |
| [STATUS.md](docs/STATUS.md) | Baseline produksi, fakta terverifikasi, riwayat dan pekerjaan tersisa |
| [ARCHITECTURE.md](docs/ARCHITECTURE.md) | Komponen, struktur kode, kontrak data, alur sinkronisasi |
| [Studio & database](docs/studio/README.md) | Admin, draf, rekaman, penerbitan, SQL, keamanan |
| [OPERATIONS.md](docs/OPERATIONS.md) | Cloudflare, Supabase, release, kuota, backup, troubleshooting |
| [TESTING.md](docs/TESTING.md) | Matriks tes, langkah QA, batas verifikasi |
| [ANDROID.md](docs/ANDROID.md) | Native Android, signing, updater dan rilis |
| [Android developer](android/README.md) | Cara membangun Android |
| [iOS/PWA](ios/README.md) | Instalasi iPhone/iPad dan status arsip SwiftUI |
| [AUDIO.md](docs/AUDIO.md) | Sumber audio, izin, pipeline, format, kredit |
| [DATA.md](docs/DATA.md) | Sumber, lisensi, data dan inventaris |
| [DESIGN.md](docs/DESIGN.md) | Identitas visual, UX, Wowo dan responsivitas |
| [CHANGELOG.md](CHANGELOG.md) | Riwayat perubahan yang relevan untuk handoff |

## Prinsip pemeliharaan

Gunakan repositori `main` sebagai sumber kode aktual, Supabase sebagai sumber materi komunitas terbit, dan katalog bawaan sebagai dasar yang tetap tersedia jika sinkronisasi gagal. Pertahankan ID bahasa/kartu, format progres, package Android dan signing key. Jangan mengarang pelafalan, hasil tes, status deploy atau ketersediaan audio. Rahasia dan allowlist admin tidak boleh masuk source control. Semua perubahan fitur harus memperbarui dokumentasi dan dicek di perangkat/target yang relevan.
