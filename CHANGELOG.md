# Changelog DarfinLingo

Riwayat ringkas berdasarkan repo dan percakapan pengembangan; bukan klaim bahwa semua versi historis masih didistribusikan.

## Studio — countdown rekaman
- Countdown 3 detik setelah mikrofon/worklet siap, sebelum pengambilan klip, pada Studio dan Studio Library; dapat dibatalkan. Pemangkasan hening awal/akhir konservatif, padding, penolakan rekaman tanpa bunyi terdeteksi; WAV/limit 12 detik tetap.

## Studio — pengelolaan draf
- Pulihkan template yang hilang tanpa menimpa kosakata atau audio; mulai ulang ke template awal dengan konfirmasi; hapus draf belum terbit dengan konfirmasi dan acknowledgment server. Tidak ada perubahan schema atau katalog learner.

## 4.8.0 — pengumuman bahasa baru
- Web/PWA dan Android native menampilkan pengumuman Wowo untuk kelas Studio baru yang valid setelah sinkronisasi publik sukses; satu kali per ID bahasa, per profil browser/per instalasi.
- Beberapa bahasa baru digabung dalam satu dialog, dengan Lihat bahasa dan Nanti saja. Tidak mengganggu kuis; koreksi, rekaman tambahan dan overlay bahasa bawaan tidak mengulang dialog.
- Tidak ada perubahan database, akun pengguna, izin push, atau biaya baru. Kuis otomatis dari term/arti; listening hanya dari entri bersuara.
- Status rilis resmi ditentukan oleh CI, bukan perubahan nomor versi source.

## Dokumentasi (24 Desember 2026 WITA)
- Konsolidasi PRD, AGENTS, status produksi, arsitektur, Studio, security, operasi, test, Android, PWA, audio, data dan design.
- Memisahkan kesiapan source, deployment dan release. Tidak mengubah kode aplikasi atau schema.

## 4.7.0 — baseline
- Satu nama penutur per bahasa, form sebelum merekam, autosave nama. Untuk overlay builtin nama dicantumkan per entri audio saat simpan/publish agar kompatibel dengan konsumen lama.
- Kredit publik rekaman Studio pada kelas Nusantara, perbaikan alignment ikon, tombol dengarkan dan tombol 0,75×, native Android compact navigation.
- `v4.7.0-b30` berhasil dirilis setelah smoke dan in-place upgrade.
- Commit keamanan `5a4dae8`: hapus aktivasi UI dan client signup, Auth Supabase signup OFF, no-store pada Studio JS. 42 tes web lulus. Build Android b31 gagal emulator, release skipped; perbaikan keamanan Studio telah tayang web.

## 4.6
- Studio library menerima seluruh 31 bahasa bawaan. Overlay sparse mempertahankan ID, sumber, progres dan materi lama. Koreksi ejaan mewajibkan rekam sesuai istilah.

## 4.5
- Studio admin bahasa baru, template 270 kata/14 kategori, draf privat dan publication snapshot; katalog cloud web/Android.
- PWA iPhone/iPad sebagai distribusi resmi, menghentikan unsigned IPA.

## 4.4
- Latest Android release link, native updater dengan progress, cancel, SHA-256/signature validation, confirmation OS; uji upgrade otomatis.

## 4.3 / 4.2
- Signing release tetap dan jalur CI; redesign native Android, line icons, compact language switch, bottom navigation, Wowo, feedback.

## 4.0 dan sebelumnya
- Nama Darfin Bahasa berubah menjadi DarfinLingo; maskot Piko kemudian Wowo; perluasan bahasa regional, kamus dan listening.
- Data dari ABVD, ASJP, NusaX, materi kurasi dan audio sumber berlisensi. Ganti user recording/simulasi fonetik learner dengan audio publik, suara AI berlabel atau suara perangkat yang cocok.

## DarfinLingo Studio Android 1.0.0 preview (separate package)
- Native admin app with one speaker per language, local-only drafts and PCM WAV capture, templates, bundled course editing and authenticated cloud import.
- 3–2–1 countdown then live amplitude waveform; audio stays local until explicit Publish. Consent, conflict checks and existing RPC; no new backend schema.
- Dedicated signing/build/smoke/release workflow with a separate prerelease tag, never replacing learner latest.
