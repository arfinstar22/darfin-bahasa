# DarfinLingo Studio — admin, data, rekaman dan keamanan

## 1. Akses dan tujuan
[Studio](https://darfin-bahasa.pages.dev/studio) mengelola bahasa baru/draf. [Studio Library](https://darfin-bahasa.pages.dev/studio-library) mengelola bahasa bawaan. Studio hanya web melalui HTTPS, bisa dibuka di HP atau desktop, tidak ada APK admin. Pembelajar tidak login dan tidak mengisi rekaman. Kontribusi audio dilakukan oleh penutur bersama admin, dengan izin penggunaan nama dan rekaman.

Akun admin sudah aktif. Pada 24 Desember 2026, login email enabled, confirm email ON, Allow new users to sign up OFF, anonymous sign-ins OFF; UI aktivasi dan signup API client telah dihapus. Lupa sandi menggunakan Supabase email recovery kembali ke studio.html. Tidak ada password default. Jangan membuat akun tambahan tanpa permintaan pemilik. Email allowlist tidak didokumentasikan dalam repo. Jangan meminta pemilik berbagi password kepada pengisi suara.

## 2. Workflow admin bahasa bawaan
1. Masuk ke Studio lalu klik Kelola 31 bahasa bawaan.
2. Pilih bahasa (Wakatobi menjadi default). Pencarian teks, kategori, dan filter audio membantu mencari entri; pagination 25 item.
3. Isi **Nama atau alias penutur** satu kali untuk bahasa tersebut. Nama disimpan di draf cloud, terpisah untuk tiap bahasa. Nama bukan nama akun admin. Nama harus diberikan dengan izin dan akan menjadi publik pada rekaman yang terbit.
4. Pilih kata, cek arti dan ragam. Bila perlu koreksi arti/ejaan sesuai penutur; pertahankan ID dan sumber. Jika term diubah, rekam ulang pelafalan term baru.
5. Tekan Rekam, izinkan mic bila diminta browser, ucapkan kata, tekan stop (atau tunggu batas 12 detik). File WAV dikirim ke bucket draf. Putar kembali sebelum Publish, koreksi atau rekam ulang jika tidak sesuai.
6. Simpan draf atau biarkan autosave selesai. Saat berganti bahasa sistem menyimpan draf; nama sebelumnya tidak tercampur.
7. Klik Publish perubahan, baca ringkasan dan centang consent jika benar-benar ada izin. Copy audio baru ke bucket publik, jalankan RPC. Setelah berhasil, klien pembelajar mengambil overlay ketika online. Overlay bisa hanya satu rekaman atau perubahan; tidak perlu mengisi seluruh bahasa.
8. Cek Kamus/Audio/Latihan pada web dan Android. Nama rekaman Studio tampil sebagai kredit kecil pada kelas Nusantara; sumber asli dan ID kartu tetap dipertahankan. Ganti nama dalam draf lalu Publish memperbarui kredit seluruh rekaman Studio bahasa yang sama. Jika penutur berganti sungguhan, kebijakan satu penutur perlu ditinjau agar tidak salah kredit.

## 3. Workflow bahasa baru
1. Studio → Bahasa baru. Identitas nama (2–80 karakter), native name opsional, region (2–120), ragam/dialek, nama pengisi suara.
2. Default kategori Anggota tubuh. Template 14 kategori, 270 prompt Indonesia; isi term bahasa daerah dari penutur. Bisa tambah kategori, kata manual atau hapus baris tak diperlukan. Jangan mengarang terjemahan.
3. Isi semua baris yang dipilih, minimal 8 dan maksimal 400 entri, minimal 8 term dan arti berbeda. Teks valid dan kategori tidak kosong. Audio opsional, tapi sebelum rekam wajib isi nama. Kata tanpa suara tetap berguna untuk kamus/terjemahan.
4. Rekam, putar, rekam ulang sesuai kebutuhan, simpan. Draf privat. Jangan mengubah ejaan setelah merekam tanpa rekam ulang. UI mengecek spoken_term untuk rekaman baru.
5. Publish dengan consent; bahasa baru tampil dalam kelompok Nusantara setelah sync. Edit draf yang sama dan publish ulang untuk update tanpa ID baru. Jangan buat kelas duplikat sebagai cara memperbaiki kelas bawaan.

## 4. Model data
SQL sumber: [schema.sql](schema.sql), [builtin-audio.sql](builtin-audio.sql). Migration terpasang pada baseline: 20261223123131 darfinlingo_studio dan 20261223130022 studio_builtin_audio_overrides. Skrip bootstrap bukan migration untuk dijalankan ulang secara buta di production.

| Objek | Fungsi |
|---|---|
| private.dl_admins | allowlist email lowercase, private, RLS dan revoke akses publik |
| private.dl_is_admin() | auth.uid() → auth.users → allowlist email + email_confirmed_at |
| public.dl_studio_drafts | PK UUID id, document JSONB, updated_at; max 1 MiB per document |
| public.dl_published | PK UUID id, sanitized public snapshot JSONB, updated_at; max 1 MiB/doc |
| public.dl_admin_status() | RPC invoker boolean untuk cek akses setelah login |
| public.dl_publish(p_id,p_consent) | invoker wrapper memanggil private implementation, validasi & upsert kelas baru |
| public.dl_publish_builtin(p_id,p_consent) | invoker wrapper memanggil private implementation overlay |
| Storage dl-drafts | bucket privat WAV, file size limit 524288 byte, admin-only read/insert/delete |
| Storage dl-audio | bucket publik WAV, file size limit sama, admin insert/copy; public read |

Contoh struktur draf bahasa baru (placeholder dokumentasi):
```json
{
  "name": "Bahasa Contoh",
  "native": "",
  "region": "Wilayah contoh",
  "variety": "Ragam contoh",
  "speaker": "Alias penutur dengan izin",
  "entries": [
    {"id":"<entry-uuid>","category":"Anggota tubuh","term":"<kata hasil elisitasi>","meaning":"Kepala","roman":"","audio_path":"","spoken_term":""}
  ]
}
```
Contoh draf hanya satu entri sehingga tidak valid untuk publish. Public snapshot menyalin field identitas dan daftar entri yang disanitasi. Field spoken_term dipakai pada draf, tidak diterbitkan oleh RPC custom. Client mewarisi credit dari document.speaker.

Contoh overlay sparse:
```json
{
  "builtin_id":"wakatobi",
  "speaker":"Alias penutur dengan izin",
  "entries":[
    {"id":"<ID kartu bawaan>","term":"","meaning":"","audio_path":"<reserved-uuid>/<record-row-uuid>/<recording-uuid>.wav","spoken_term":"<kata yang diucapkan>","speaker":"Alias penutur dengan izin","accent":"<ragam>"}
  ]
}
```
Nama disimpan tingkat bahasa di draf; serializer builtinDraft menyematkan speaker pada setiap item dengan audio untuk kompatibilitas Android lama. RPC builtin menyimpan builtin_id dan entries, bukan speaker tingkat bahasa. Saat load, prefer document speaker lalu fallback ke entry pertama yang memiliki recording speaker. Patch kosong tidak menghapus kartu asli. Payload bertipe sparse overlay dengan ID dokumen deterministic; hanya patch yang ada diterbitkan, base tetap.

## 5. Penyimpanan rekaman dan publish
Recorder memakai Web Audio API dan AudioWorklet, input mono, maksimal 12 detik; resample ke 16.000 Hz, PCM signed 16-bit little endian, WAV header 44 byte. File maksimal sekitar 384.044 B pada 12 detik. Rekam pendek kurang dari 0,22 detik ditolak. Format ini sederhana dan kompatibel, bukan kompresi terbaik.

Upload pada path `<draft-language-uuid>/<entry-or-record-uuid>/<new-clip-uuid>.wav`; custom path memuat entry UUID asli, builtin path menggunakan UUID recording row. UUID baru setiap rekam ulang, jangan overwrite file terbit. Preview mengambil blob privat via bearer session + object URL; cleanup setelah selesai. Copy: cek HEAD di bucket publik, bila belum ada copy dari dl-drafts ke dl-audio. Hanya dilakukan setelah klik publish + consent. RPC server memeriksa admin, consent, shape, limits, ID, path dan keberadaan file public. Upsert satu row public dalam transaksi. Jika copy telah sukses tetapi RPC gagal, objek public tersebut dapat tetap ada tanpa tercantum di katalog; Storage dan Postgres tidak satu transaksi. Jangan klaim rollback otomatis file.

Saat mengubah ejaan builtin term, server memastikan spoken_term yang cocok dan file tersedia. Perlu ditinjau lebih lanjut: custom RPC memvalidasi field dan path, namun kewajiban nama penutur dan term mismatch terutama ditegakkan di UI; tambahkan validasi DB bila mengerjakan hardening berikutnya. Jangan memasang migration itu tanpa menguji kompatibilitas draf lama.

## 6. Security model dan audit
- Publishable key boleh dibaca klien, bukan izin tulis. RLS membatasi SELECT/INSERT/UPDATE/DELETE draf dengan private.dl_is_admin. Public table SELECT boleh anon/authenticated; tidak ada direct write. Eksekusi RPC hanya authenticated, internal guard memeriksa admin sekalipun session memiliki role authenticated.
- Private functions security definer dengan search_path kosong dan fully qualified relations. Public wrappers security invoker. Jangan ubah grant agar error hilang.
- Auth signup server OFF; public UI tidak memiliki endpoint signup. Logout hanya menghapus session, tidak menghapus draf. Session browser disimpan melalui localStorage key `darfinlingo-admin-session-v1`; auth refresh token sensitif. Jangan log token/export storage. HTTPS/CSP/frame deny/no-store pada Studio. Risiko XSS tetap perlu ditangani, escape dynamic HTML.
- Storage object selection dan writes admin-only kecuali pembacaan object public. Public audio memang dapat diakses langsung; label consent wajib. Menghapus row saja tidak mencabut file public. Permintaan revoke konten perlu review URL/reference/cache, lifecycle dan backup secara eksplisit.
- Pemeriksaan tanpa data personal saat audit: satu akun verified, 1 draf, 0 published, 0 file kedua bucket. Tidak menghapus atau mengubah draf pengguna.

Read-only sanity query untuk owner/agent:
```sql
select
  (select count(*) from auth.users) as accounts,
  (select count(*) from auth.users u join private.dl_admins a
    on a.email=lower(u.email) where u.email_confirmed_at is not null) as admins,
  (select count(*) from public.dl_studio_drafts) as drafts,
  (select count(*) from public.dl_published) as published,
  has_function_privilege('anon','public.dl_publish(uuid,boolean)','EXECUTE') as anon_publish,
  has_function_privilege('anon','public.dl_publish_builtin(uuid,boolean)','EXECUTE') as anon_builtin;
```
Harapan anon_* false. Jangan menggunakan service role untuk mensimulasikan anon karena melewati RLS. Uji reject caller/non-admin di lingkungan test dengan session/role benar. Jangan mempublikasikan data dummy ke app live.

## 7. Penanganan kegagalan
Masuk gagal: verifikasi email/password akun sendiri, status proyek, Auth provider dan allowlist. Jangan buka signup. Reset password melalui link recovery yang sah. Mic tidak muncul: gunakan HTTPS Safari/Chrome, periksa site permission, pastikan nama penutur dan term terisi, pastikan tidak ada recording lain. Preview gagal: cek session expiry, object path/bucket, koneksi, MIME. Publish gagal: save draft, cek validasi entri, consent, public copy, RLS dan RPC. Data belum tampak: tunggu refresh catalog/online/resume, cek dl_published, path, id map dan public WAV, Android versi overlay minimum 4.6. Jangan reset progres atau reinstall untuk sinkronisasi.

## 8. Kapasitas dan pekerjaan lanjutan
Supabase Free tidak unlimited. Satu clip maksimal ~375 KiB, dua copy setelah publikasi ~750 KiB; 10.611 clip full duration bisa melampaui beberapa GB. Ukur durasi nyata, sisa quota, egress, data JSON. Batas 400 entri/custom, 2.000 overlay patch, doc 1 MiB, publik fetch 200 docs. Rekam bertahap per kelas; jangan jadikan 12 detik target untuk semua kata. Tambahkan mekanisme pengelolaan orphan dan quota monitoring setelah review, jangan hapus data otomatis sekarang. Multi-contributor, review queue, offline upload, pencabutan konten automated dan multi-speaker credit belum tersedia.

## Setelah publish bahasa baru
Katalog publik otomatis disinkronkan oleh web/PWA dan Android. Kuis pilihan ganda serta latihan ketik yang memenuhi syarat menggunakan term/arti dari entri; listening hanya tersedia jika ada audio valid yang dapat dimainkan. Kelas valid minimal 8 entri, 8 term dan 8 arti berbeda. Mulai source 4.8.0, perangkat learner menampilkan pengumuman Wowo satu kali per ID kelas baru di Beranda/katalog setelah sinkronisasi sukses. Pembaruan kelas yang sama atau overlay bahasa bawaan tidak memicu pengumuman lagi. Tidak perlu membuat soal secara manual maupun build ulang APK setiap kali menerbitkan bahasa (pengguna APK lama perlu sekali update untuk fitur pengumuman).

## Pemulihan template dan penghapusan draf
- **Kembalikan template** menambahkan prompt dari 14 kategori yang hilang kembali (total 270 prompt standar), tanpa mengubah entri yang masih ada, ID, terjemahan, atau rekaman. Maksimum 400 entri tetap berlaku.
- **Mulai ulang dari awal** mengembalikan daftar ke 22 prompt Anggota tubuh seperti draf baru, setelah konfirmasi. Identitas bahasa dan nama penutur tetap dipertahankan; kosakata, terjemahan dan referensi rekaman draf diganti. Versi publik tidak diubah.
- **Hapus draf** hanya tersedia untuk bahasa belum terbit. Konfirmasi, hentikan autosave, tunggu write aktif, lalu DELETE tepat satu ID draf dengan token admin. UI baru menghilangkan draf setelah server mengonfirmasi. Draf yang sudah terbit dipertahankan untuk pengeditan berikutnya. Tidak menghapus katalog publik atau file audio; pembersihan audio tak terpakai memerlukan kebijakan terpisah.

## Perekaman dengan countdown
Tekan Rekam → tunggu mikrofon siap/izin → hitungan mundur 3–2–1 → tombol merah Bicara sekarang. Ketuk tombol saat countdown untuk membatalkan, saat merekam untuk berhenti; otomatis stop setelah 12 detik aktif. Hening awal/akhir dipangkas secara konservatif, jeda internal tetap ada. Simpan hanya setelah validasi suara dan encoding; rekaman lama tetap ada jika proses gagal. Preview sebelum publish.

## Android native Studio (local-first)
See [Android Studio implementation](../../android-studio/README.md). Unlike web autosave, the native app stores drafts and audio privately on the device; Supabase receives writes only on explicit Publish after consent. Existing cloud drafts can be imported; authenticated admin is reverified before publication. Initial login and import require connectivity, device-local editing/recording work offline. Distinct package and release workflow. Unpublished local work is lost if the app's data is deleted.
