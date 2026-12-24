# Status produksi dan handoff

Snapshot diverifikasi 24 Desember 2026, WITA. Jangan menafsirkan snapshot sebagai status live tanpa pemeriksaan ulang.

## Baseline
| Komponen | Kondisi terakhir terverifikasi |
|---|---|
| Main sebelum refresh dokumentasi | `5a4dae8ac91410bc16f438b0fe66dda3706a6fe3` — Studio: close public registration after admin activation |
| Cloudflare produksi | commit tersebut berhasil tayang pada pengecekan sebelumnya; halaman /studio tidak lagi memiliki tombol aktivasi |
| Android resmi terakhir | `v4.7.0-b30`, code 100030; dari commit `26bf138beb8d2c471441aeeaa0a82634eb2fda7f` |
| CI Android b30 | [run 51379256032](https://github.com/arfinstar22/darfin-bahasa/actions/runs/51379256032) apk dan release sukses; XP 15 dan 1 kata dipelajari dipertahankan setelah install -r |
| CI Android b31 | [run 51382386121](https://github.com/arfinstar22/darfin-bahasa/actions/runs/51382386121) build/sign berhasil; Check native UI on Android 15 gagal, release skipped |
| Bukti b31 | assertion Expected 'Mulai belajar'; emulator menampilkan Pixel Launcher isn't responding / Close app / Wait. Belum terbukti bug aplikasi; jangan bypass uji untuk publish |
| CI web | [run 51382386122](https://github.com/arfinstar22/darfin-bahasa/actions/runs/51382386122) sukses, 42 tes baseline |
| DB | proyek DarfinLingo khusus, Supabase ref gpsomkaytcbqzaffprka, 2 migration terpasang |
| Auth | satu akun terverifikasi dan allowlisted, signup OFF, anon sign-in OFF, email login ON; pemeriksaan sebelumnya membuktikan anon tidak dapat publish |
| Data Studio (query agregat saat audit) | 1 draf privat, 0 kelas baru publik, 0 overlay publik, 0 file dl-drafts, 0 file dl-audio |
| Katalog dasar | 31 bahasa / 10.611 entri; 270 prompt / 14 kategori template; 181 metadata rekaman eksternal, 1.146 item indeks audio neural |
| PWA | tersedia, tombol install Safari membuka petunjuk singkat; IPA unsigned tidak digunakan |
| Worker | darfinlingo-db-monitor pernah dikonfigurasi dengan cron pada Cloudflare; keberadaan konfigurasi sebelumnya teramati, kesehatan/current cadence belum dicek pada audit ini |

Tidak ada isi draf, nama penutur, email akun, secret atau kata sandi yang ditarik ke dokumentasi. Perhitungan katalog berdasarkan loader aktual di checkout, angka konten cloud berdasarkan hitungan database saat audit.

## Terimplementasi
- Fitur pembelajar web/native Android, desain Wowo, review, latihan sulit, download/updater APK, PWA, Studio admin.
- Nama per bahasa sebelum merekam, autosave, publikasi overlay serta bahasa baru, credit pada rekaman daerah, kebijakan akses database.
- Signup telah ditutup. Admin existing dapat masuk kembali dan memakai lupa sandi (login nyata dengan kata sandi pribadi tidak dicoba oleh agen).

## Perlu dilakukan / diverifikasi
1. Rilis b31 gagal di emulator. Investigasi atau rerun workflow pada tugas engineering tersendiri; cek versi latest, jangan menyatakan b31 tersedia. Refresh dokumentasi tidak menyentuh pipeline atau source aplikasi; android/README.md cocok dengan path filter sehingga [run 51480671627](https://github.com/arfinstar22/darfin-bahasa/actions/runs/51480671627) terpicu. Pada waktu pencatatan statusnya masih berjalan; cek latest release dan kesimpulan job sebelum menentukan versi baru.
2. Uji end-to-end menggunakan admin asli dan perangkat HP untuk mikrofon, playback serta Publish setelah penutur memberikan izin. Tes mock dan query rollback sebelumnya sukses; belum ada audio Studio publik pada snapshot.
3. Cek kualitas sumber lokal oleh penutur, dialek khusus Wakatobi, penulisan Cia-Cia, ragam Muna/Wolio/Lasalimu dan lain-lain. Tidak menganggap data korpus sebagai percakapan fasih.
4. Cloudflare Worker cron tidak memberi jaminan Supabase Free selalu aktif; cek Logs dan kebijakan provider. Uji restore/backup berkala.
5. Uji physical Android/iPhone model nyata, font besar, update dan koneksi lemah. Emulator tidak menggantikan hardware.
6. Review keterbatasan validasi, lifecycle storage, dan batas parser katalog di [Studio](studio/README.md) dan [Operations](OPERATIONS.md).

## Aturan penutupan tugas
Catat hasil yang benar-benar teramati, link commit/run/release, tanggal, apa yang belum diuji, dan jangan mengubah ruang lingkup hanya karena backlog tercatat. Dokumen ini harus diperbarui setiap perubahan yang material.

## Perubahan source 4.8.0 (24 Desember 2026 WITA)
Pengumuman satu kali untuk ID bahasa baru Studio di Web/PWA dan Android; teks dan Wowo, aksi katalog / Nanti saja, penyimpanan lokal; tidak untuk overlay atau koreksi. Tidak ada perubahan database. Source telah diperbarui; deployment Cloudflare dan APK resmi harus diperiksa pada commit/rilis terbaru. Jangan menganggap nomor versi source sebagai bukti publikasi APK. 


## Studio: pengelolaan draf (24 Desember 2026 WITA)
Pada source Studio, draf belum terbit dapat direset ke 22 prompt awal (identitas dan penutur tetap) atau dihapus setelah konfirmasi. Operasi menunggu upsert aktif, menggunakan RLS yang sudah ada dan tidak menghapus file audio maupun katalog publik. Tidak memerlukan migrasi DB atau build APK. Verifikasi deployment Pages dan uji dengan akun admin nyata terpisah dari tes fixture.

Validasi lokal perubahan: 13/13 tes Studio lulus; 46/48 tes keseluruhan lulus pada salinan teks. Dua tes audio dan build aset tidak dapat diselesaikan lokal karena file MP3/PNG binary tidak tersedia pada salinan connector. CI checkout lengkap perlu diperiksa.
