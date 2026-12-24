# Panduan agen dan developer DarfinLingo

Baca README.md, PRD.md, docs/STATUS.md, docs/ARCHITECTURE.md dan dokumen domain terkait sebelum mengubah kode. Dokumen bertanggal adalah snapshot; verifikasi kondisi runtime saat mulai tugas.

## Tujuan dan preferensi pemilik
- Panggil pemilik Tuan Darfin jika berkomunikasi dalam bahasa Indonesia. Produk bernama DarfinLingo, maskot Wowo (kodok hijau), bukan Piko. Fokus akses gratis, pelestarian bahasa lokal, terutama Sulawesi Tenggara dan Wakatobi.
- Desain minimalis, profesional, responsif, interaktif. Tombol berikon harus sejajar dan mudah disentuh. Wowo memberi ekspresi sesuai peristiwa belajar. Hindari menyalin UI/mascot proprietary secara identik.
- Android harus native dan update langsung menimpa APK resmi lama. Tidak boleh menghapus progres. iPhone melalui PWA, tanpa unsigned IPA. Studio admin tetap web, rekam dari HP/laptop.
- Pengisi suara satu orang per bahasa; isi nama satu kali dan simpan di draf. Kredit publik kecil hanya pada rekaman Studio bahasa daerah. Admin menggunakan izin penutur; pembelajar tidak diminta merekam.
- Gunakan koneksi internet untuk katalog dan audio; jangan precache semua audio atau menjanjikan offline total. Tidak memperkenalkan biaya, layanan AI berbayar atau langganan tanpa persetujuan.

## Sebelum bekerja
1. Pastikan checkout sesuai HEAD main di https://github.com/arfinstar22/darfin-bahasa. Folder salinan lokal bisa tertinggal dan memiliki perubahan dari sesi sebelumnya; jangan force-push, jangan commit seluruh working tree tanpa review.
2. Catat baseline commit, versi APK resmi terakhir, status workflow, dan URL produksi bila tugas berhubungan dengan rilis. GitHub Pages bukan hosting produk; Cloudflare Pages yang digunakan.
3. Gunakan perubahan kecil dan terbatas pada ruang lingkup. Baca kode/tes/sql terkait; jangan berasumsi dokumen selalu menggantikan kode.
4. Untuk perubahan database, pastikan proyek DarfinLingo yang tepat (`gpsomkaytcbqzaffprka`), bukan proyek KSPM. Inspeksi schema, RLS, migrations. Jangan reset database produksi. Gunakan SQL migrasi yang reviewable; pengujian fixture harus lokal/rollback.
5. Jangan menyimpan password, secret/service-role key, JWT, signing key, token GitHub/Cloudflare, alamat email admin, data personal atau rekaman privat dalam repo, log atau dokumentasi. Public publishable key sudah menjadi bagian konfigurasi klien; jangan menganggapnya sebagai admin key.

## Kontrak yang tidak boleh rusak
- `id.darfin.lingo`, key rilis resmi, versionCode monotonik (CI 100000 + run number), aset rilis dan parser GitHub Latest.
- `darfin-bahasa-v1` (Web/PWA), Android SharedPreferences `darfinlingo`, identitas kartu sumber, prefix `studio-<UUID>`, UUID reserved overlay builtin. Jangan mengubah key/ID tanpa migrasi yang diuji.
- Public catalog read-only; private draft dan Storage write hanya admin terverifikasi melalui RLS. Pendaftaran dan anonymous sign-in harus OFF. Jangan buka registrasi sebagai jalan pintas login.
- RPC Publish menjaga consent, validasi dokumen, path audio, dan atomic update katalog. Jangan beri anon/ordinary authenticated user hak publish. Jangan hapus rekaman lama otomatis tanpa lifecycle yang aman.
- Kode native dan web harus menghasilkan materi yang konsisten; cloud sync harus mempertahankan katalog lama ketika jaringan gagal.

## Validasi dan delivery
- Web: `npm test && npm run build`. Android: build SDK 35 dan uji smoke + `adb install -r` di emulator. Uji nyata mikrofon hanya dengan izin dan audio penutur yang disetujui.
- Uji UI desktop/HP kecil, tombol, credit, dark theme, keyboard, reduced motion, failed network; uji perangkat iPhone Safari untuk Add to Home Screen bila relevan.
- Push commit hanya file yang benar-benar diubah. Verifikasi Cloudflare production commit dan halaman hidup. Cek workflow job dan tag release, jangan melaporkan APK baru sebelum release sukses.
- Perubahan .md saja tidak memerlukan APK baru. CI web dapat tetap berjalan; jangan memodifikasi pipeline APK hanya demi dokumen.
- Perbarui PRD jika ruang lingkup berubah, STATUS/CHANGELOG jika fakta rilis berubah dan dokumen domain jika kontrak berubah. Catat hasil tes dan batasannya, pisahkan fitur eksisting dari roadmap.
