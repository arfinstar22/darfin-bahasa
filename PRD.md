# Product Requirements Document — DarfinLingo

**Baseline** 24 Desember 2026 WITA | **Versi kode** 4.7.0 | **Pemilik produk** Tuan Darfin | **Status** produk web dan Android berjalan, iOS PWA, Studio tahap pengisian konten daerah.

## 1. Visi, masalah, dan sasaran

Pembelajar Indonesia membutuhkan media belajar bahasa dunia maupun bahasa lokal yang mudah dipahami. Bahasa daerah Sulawesi Tenggara memiliki ragam dialek dan materi digital/audio yang terbatas. DarfinLingo menggabungkan katalog, latihan interaktif, kamus, dan rekaman penutur asli yang dapat dikurasi oleh admin. Prioritas produk adalah kemudahan, kualitas materi, pelestarian bahasa, kenyamanan di HP, dan operasi dengan layanan gratis sejauh kuota memungkinkan.

Sasaran: (1) pengguna dapat memilih bahasa, belajar dan mengulang secara mandiri; (2) admin dapat memperbaiki serta menerbitkan materi dan pelafalan tanpa edit source code/rebuild APK; (3) kontribusi penutur diberi kredit dengan izin; (4) pengalaman Android/iPhone nyaman; (5) aplikasi tetap tersedia bila cloud sementara bermasalah. Tidak menjanjikan fasih tanpa praktik, kurikulum lengkap atau pelafalan asli pada semua bahasa.

## 2. Persona dan alur utama

| Persona | Kebutuhan | Alur |
|---|---|---|
| Pembelajar pemula | memilih dan memulai tanpa login | Beranda → bahasa → Belajar → jawab → feedback Wowo → progres |
| Pembelajar mahir | pengecoh relevan, recall aktif | pilih Mahir/Expert, ketik terjemahan, review kesalahan, listening |
| Penutur lokal | membantu mendokumentasikan bahasa sendiri | bersama admin, pilih bahasa, input nama satu kali, rekam per entri, cek preview, setujui publikasi |
| Admin pemilik | mengelola isi tanpa deployment aplikasi | Studio → login → buat bahasa atau edit bawaan → simpan draf → Publish |
| Developer/AI penerus | pengembangan aman dan berulang | baca handoff → verifikasi repo/runtime → perubahan → tes → deploy → dokumentasi |

Tidak ada pendaftaran pengguna pelajar, akun kontributor publik, forum, role editor terpisah atau sync progres lintas perangkat pada baseline. Penutur tidak perlu menerima password admin; perekaman dapat dilakukan di perangkat yang admin kendalikan.

## 3. Media distribusi dan scope
- Website production Cloudflare Pages, aplikasi statis ESM/HTML/CSS, responsif desktop dan mobile.
- Android native Java API 26+, target API 35; release resmi GitHub, updater di aplikasi. Tidak membungkus website.
- iOS/iPadOS menggunakan Safari Add to Home Screen, PWA standalone dengan ikon Wowo. Sistem Apple mengharuskan aksi pengguna; tidak ada cara sah untuk install PWA otomatis sekali tekan dari halaman. Native SwiftUI adalah arsip pengembangan, bukan opsi download iPhone produksi.
- Studio web-only melalui HTTPS. Tidak ada APK admin terpisah.
- Backend Supabase Postgres/Auth/Storage Free. Cloudflare Worker monitor terpisah. Tanpa ketergantungan API AI berbayar untuk penggunaan harian.

## 4. Persyaratan fungsional dan acceptance criteria

| ID | Persyaratan | Kriteria penerimaan | Status |
|---|---|---|---|
| FR-01 | Navigasi empat tujuan | Beranda, Belajar, Kamus, Audio; bahasa aktif dapat diganti, layar kecil tidak overflow | Ada; regresi UI terus dicek |
| FR-02 | Katalog | 31 bahasa bawaan dan kelas terbit dari Studio; filter Dunia/Nusantara dan ragam bila ada | Ada |
| FR-03 | Latihan | sesi 8 item bila data cukup, pilihan Mahir 4 dan Expert 6, typed translation, listening, review | Ada |
| FR-04 | Distraktor berkualitas | pilihan berbeda, mendekati tema/makna, jawaban benar unik; jangan klaim semua materi setara level CEFR | Ada heuristik |
| FR-05 | Progres | XP, sesi, kata dipelajari, bookmark, review tersimpan setelah reload/upgrade | Lokal; lintas perangkat belum ada |
| FR-06 | Audio | mainkan sumber yang valid, normal/pelan bila tersedia; listening tidak mengambil kata tanpa audio | Ada; coverage daerah belum lengkap |
| FR-07 | Feedback Wowo | benar/salah, combo, listening, selesai; animasi tidak menghambat tindakan; teks selalu ada | Ada |
| FR-08 | Download Android | link resmi latest release tervalidasi; fallback link Release; ikon dan label jelas | Ada |
| FR-09 | Update Android | unduh dalam app, progres nyata, cancel, cek hash/signature/package/version, konfirmasi OS, data aman saat -r | Ada; b30 uji upgrade sukses |
| FR-10 | Install iOS | tombol Install iOS menuntun ke aksi Safari; ikon beranda dan standalone; tidak menawarkan IPA | Ada; uji fisik ulang |
| FR-11 | Admin auth | hanya akun terverifikasi di allowlist; tidak ada aktivasi/daftar publik; pemulihan kata sandi | Ada; signup OFF |
| FR-12 | Bahasa baru | form identitas, kategori 270 prompt/14 kategori, input term/arti, simpan draf otomatis, add custom word | Ada |
| FR-13 | Materi bawaan | pilih 31 bahasa, filter kata/kategori/status rekaman; edit sparse tanpa menduplikasi bahasa atau ID | Ada |
| FR-14 | Kredit dan nama | nama satu kali per bahasa, wajib bila mau merekam; tersimpan lintas sesi; kredit rekaman Studio Nusantara | Ada |
| FR-15 | Perekaman | izin mikrofon HTTPS, countdown 3 detik dapat dibatalkan, batas 12 detik aktif, trim hening tepi konservatif, WAV mono, stop, preview, rekam ulang, simpan privat | Ada; mic fisik perlu QA |
| FR-16 | Publish bahasa baru | min 8 maks 400 entri, semua baris terisi, min 8 term/arti berbeda, consent dan file valid | Ada |
| FR-17 | Publish overlay | sampai 2.000 patch, satu audio/arti dapat diterbitkan; koreksi term harus diikuti rekaman yang cocok | Ada |
| FR-18 | Sinkronisasi | web dan Android membaca public published; kesalahan jaringan tidak menghapus katalog; ID stabil | Ada |
| FR-19 | Keamanan | RLS, role dan storage policy mencegah pengguna biasa menulis draf/publikasi; private credentials tidak tersebar | Ada, perlu audit berkala |
| FR-20 | Pengumuman bahasa baru | Dialog Wowo setelah sinkronisasi berhasil, ID Studio valid belum dilihat, gabungkan beberapa bahasa, aksi katalog/tutup, tidak saat latihan; simpan acknowledgement lokal; edit atau overlay tidak memicu ulang | Source 4.8.0; verifikasi rilis via CI |
| FR-21 | Pengelolaan draf | Pulihkan 270 prompt tanpa menimpa isian; reset ke 22 prompt awal dan hapus draf belum terbit dengan konfirmasi, hanya admin; katalog publik tidak berubah | Ada |

## 5. UX dan nonfungsional

- Indonesian-first, teks jelas untuk awam, dukung aksara Unicode/RTL yang relevan. Touch target sekitar 44–48 px/dp, font scaling, kontras, keyboard focus, reduced motion. Layout desktop/mobile, native Android, iOS PWA harus nyaman tanpa scroll horizontal.
- Audio sumber dan label jujur. Pelafalan manusia yang diizinkan diprioritaskan; suara AI diberi label, tidak dianggap aksen asli terverifikasi. Tidak memaksa user mendengar suara sintetis yang salah bahasa.
- Katalog publik read-only, draf privat, consent sebelum copy ke bucket publik. Public credit hanya nama/alias dengan izin; tidak perlu alamat, NIK atau foto identitas.
- Tidak mengandalkan autentikasi frontend saja. Signup disabled di server dan UI. Jangan memaparkan secret. Tidak meminta izin mikrofon pada aplikasi pembelajar.
- Internet-first. Cache app shell dan snapshot data, audio streamed; tidak menjamin materi lengkap tersedia offline tanpa pernah terhubung.
- Layanan gratis tunduk pada kebijakan, storage, bandwidth dan inactivity. Monitor sebagai mitigasi, bukan SLA permanen.
- Update tidak boleh merusak materi, ID, progres, bookmarks, atau signature. Rollback Pages dan release gagal tetap menjaga versi publik terakhir.

## 6. Prioritas lanjutan

P0: stabilkan rilis Android (b31 emulator gagal; rerun/diagnosis terpisah); uji Studio mic perangkat asli, preview/publication dengan consent nyata; periksa signup dan RLS secara berkala.
P1: isi rekaman penutur Wakatobi/Wolio/Cia-Cia/Muna/Lasalimu dan daerah lain, review dialek/ejaan/arti. Ukur coverage yang diterbitkan, bukan jumlah draf; perbaiki pencarian/UX perekaman, transparansi batas kuota dan pesan error.
P1: tinjau server-side validasi nama penutur dan mismatch ejaan untuk bahasa baru, penggunaan storage ganda, reuse/copy idempotency, orphan cleanup aman, pemisahan data auth dari cache publik.
P2: variasi latihan dan kurikulum bertahap setelah penutur/pengajar memvalidasi materi; export/backup progres opsional; pertimbangkan audio kompresi dan metadata versioning bila storage menipis (uji perangkat).
P3: akun pembelajar/sync lintas perangkat, kolaborator dokumentasi ber-role minim, distribusi iOS native jika pemilik menghendaki biaya/signing yang wajar. Semua belum menjadi fitur yang dirilis.

## 7. Definition of done

Kriteria FR diuji, tidak ada klaim melebihi bukti, tidak membuat data palsu publik, semua tes yang relevan lulus, akses auth dan sumber data aman, deploy tepat, release benar-benar tersedia bila diperlukan, perubahan kontrak dan keterbatasan dicatat. Persetujuan pemilik dibutuhkan untuk biaya, akses baru, perubahan desain besar, penghapusan data atau publikasi konten yang tidak memiliki izin.

## Studio Android (1.0.0 preview)
A separate native Android admin app with local-first drafts and recordings, initial verified admin login, optional import, 31 bundled languages and template editor, live amplitude waveform after 3–2–1, 12-second capture, edge trim, local playback, explicit Publish with consent and conflict detection. No changes to learner APK or Supabase schema. Release requires CI signature and emulator login; physical microphone and production publish require owner QA. Web Studio remains available.
