# Arsitektur teknis dan kontrak integrasi

## 1. Topologi

```mermaid
flowchart TD
  ADMIN[Admin Studio HTTPS] --> AUTH[Supabase Auth]
  ADMIN --> DRAFT[Postgres: dl_studio_drafts]
  ADMIN --> PRIV[Storage: dl-drafts]
  PRIV -->|Copy atas izin Publish| AUDIO[Storage: dl-audio publik]
  DRAFT -->|RPC dl_publish atau dl_publish_builtin| PUB[Postgres: dl_published]
  WEB[Web/PWA Cloudflare Pages] -->|GET dengan publishable key| PUB
  APK[Native Android] -->|GET dengan publishable key| PUB
  AUDIO -->|HTTPS streaming| WEB
  AUDIO -->|HTTPS streaming| APK
  GH[GitHub main] --> PAGES[Cloudflare Pages]
  PAGES --> WEB
  GH --> CI[Android CI: sign + test]
  CI --> REL[GitHub stable release APK]
  REL --> WEB
  REL --> APK
  MON[Cloudflare Worker monitor] -.-> PUB
```

Static frontend beroperasi langsung terhadap endpoint Supabase dengan publishable key. Admin Auth menghasilkan session token di browser. Jangan pindahkan service-role key ke frontend. Authorization terjadi melalui RLS/RPC, bukan URL tersembunyi. Native Android tidak memuat Studio dan tidak menerima admin session. GitHub menjadi source code dan distribution APK; isi yang terbit tetap di Supabase.

## 2. Peta file
| Path | Tanggung jawab |
|---|---|
| public/index.html, style.css, app.js | shell, navigasi hash, theme, state, render beranda, kelas, kamus, soal, audio |
| public/logic.js | normalisasi jawaban, shuffle, distractor, opsi, review schedule, streak, search |
| public/audio-engine.js | pemilihan jenis suara, playback/status, kecepatan, voice locale matching |
| public/recordings.js | utilitas audio lama; cek actual call site sebelum mengaktifkan fungsi historis |
| public/dialogs.js | dialog dan pengelolaan focus |
| public/android-release.js | membaca metadata latest release GitHub, filter stable tag, validasi asset, cache |
| public/pwa-install.js, ios.html, manifest.webmanifest, sw.js | instalasi Safari, standalone detection, service worker shell cache |
| public/_headers | CSP no inline script, frame-ancestors none, HTTPS connect/media whitelist, mic self, no-store Studio |
| public/data/* | starter, world, advanced, regional, lexicon, sumber, rekaman dan neural metadata |
| public/audio/neural/* | MP3 yang telah dibundel di Pages |
| public/studio.html, studio.js | login, reset password, editor bahasa baru, draf, preview, publish |
| public/studio-library.html, studio-library.js | editor overlay bahasa bawaan dan filter |
| public/studio.css | UI admin responsif |
| public/studio-template.js | daftar prompt Indonesia, addTemplate, UUID row, validateDraft |
| public/studio-speaker.js | satu nama penutur/language, normalisasi, panel form, pre-record guard, kompatibilitas data |
| public/studio-api.js, studio-config.js | session/auth, HTTP CRUD, storage upload/copy, RPC; public URL/key |
| public/studio-record.js, studio-worklet.js | browser AudioContext/worklet, rekam PCM, cleanup, encode WAV |
| public/studio-builtin-data.js, studio-builtin-ids.js | load 31 bahasa, sparse merge, reserved UUID map |
| public/studio-catalog.js | normalisasi published rows untuk learner web, validasi path, cache fallback |
| android/tools/catalog.mjs | generate JSON asset Android dari dataset web |
| android/src/main/java/id/darfin/lingo/MainActivity.java | native UI, drill, progress, audio, navigation, cloud integration |
| .../CloudCatalog.java | public REST fetch/cache/merge, validate IDs/audio path, immutable base |
| .../UiIcon.java, ReactionBurst.java | line icon native, feedback visual animated |
| .../AppUpdater.java, ReleaseInfo.java, UpdateApkProvider.java | latest release, download, verification, file provider dan install intent |
| android/build.sh, android/tools/smoke.sh, upgrade-check.py | build AAPT/Javac/D8/sign, emulator QA, uji kontinuitas data |
| ios/Sources/, ios/DarfinLingo.xcodeproj/, ios/tools/ | arsip native SwiftUI, tidak menjadi jalur produksi |
| docs/studio/schema.sql, builtin-audio.sql | DDL, RLS, RPC, role grant untuk bootstrap dan review |
| scripts/check-build.mjs | cek aset produksi |
| scripts/prepare-data.py, prepare-lexicon.py, expand-lexicon.py, import-resources.py | pipeline data terkurasi dengan atribusi |
| scripts/prepare-audio.py, prepare-neural.py, prepare-neural.mjs | pipeline metadata dan sumber audio |
| tests/*.test.js | regresi Node test runner |
| .github/workflows/ci.yml, android.yml, neural-audio.yml, ios.yml | validasi, build/release Android, pipeline audio, pensiun IPA |

## 3. Data dan state web/Android
- Bundled language identity berupa slug seperti `wakatobi`. Jangan ubah ID saat perbaikan ejaan, arti, ragam atau audio.
- Data pelajar web: localStorage `darfin-bahasa-v1`, termasuk progres, pengaturan, kata tersimpan. PWA dapat memakai storage origin yang sama atau terpisah tergantung platform; jangan menjanjikan sinkronisasi. Android SharedPreferences `darfinlingo` pada package resmi. Tidak ada auth learner.
- Kode web menggunakan HTML template string dan delegated click/input handlers. Escape input dari DB dan pengguna, hindari innerHTML raw atau event handler inline, jangan melemahkan CSP.
- Quiz normalisasi NFKC, pilihan diacak dengan distractor matching, review berbasis jadwal yang dihitung di kode. Pool listening hanya card dengan audio valid. Ketika materi remote tiba saat web view session aktif, refresh dihindari; Android menunda apply saat quiz agar pool stabil.
- Web fetch catalog `dl_published?select=id,document,updated_at&order=id.asc&limit=20&offset=...` untuk offset 0..180, maksimum 200 dokumen. Cache public snapshot yang kurang dari 4.000.000 karakter, kegagalan fetch tidak mengganti snapshot. Android cache file `studio-public-catalog-v1.json`, max 8 MiB, write melalui temp file + rename. Kedua sisi harus diperbarui bersama jika kontrak pagination/limit berubah.
- Web refresh startup, online/visibility, home/catalog hashchange dengan throttling. Android refresh startup, onResume, home/catalog; interval minimum sekitar 30 detik antar fetch non-force. Jadi Publish muncul setelah sinkronisasi online, bukan push realtime instan ke semua perangkat.
- Kelas baru mempunyai UUID draf dan public row yang sama, ID bahasa `studio-<uuid>`, ID kartu menggunakan ID bahasa plus UUID entri. Builtin memiliki UUID reserved `md5('dl-builtin:' || lang)::uuid`, daftar ID dipetakan dalam JS/SQL dan Android. Overlay hanya memodifikasi kartu asal yang dikenal.
- Snapshot publik disanitasi; published audio hanya path bucket yang valid, HTTPS dan UUID. Client tidak mengambil arbitrary URL dari draft. Public catalog dapat dibaca tanpa login; jangan menaruh data personal privat di dalamnya.

## 4. Audio dan fallback
Publikasi Studio mengisi metadata rekaman penutur dalam catalog merge, diprioritaskan sebelum sumber bundled. Selanjutnya publik licensed recordings, neural, system voice yang benar-benar cocok bila didukung. Jika tidak ada, UI menampilkan ketersediaan kosong/latihan alternatif. Web/Android tidak menggunakan mic. Audio hanya disimpan lokal bila cache aplikasi khusus mengaturnya, bukan mandatory offline. Service worker cache online-first hanya file shell eksplisit, bukan Supabase auth atau audio. Jangan cache Studio/admin session lewat SW.

## 5. Kontrak packaging
- Web tidak ada runtime Node server; Cloudflare Pages melayani output public. `npm run build` hanya validasi.
- Native Android asset JSON dibangun saat build, tambahan bahasa Studio dinamis. Code package/name jangan dikaitkan dengan brand URL.
- CI memilih versionName dari package.json + run number, code 100000 + GitHub run; release stable bukan preview. Rilis GitHub API harus memenuhi pola tag, asset, ukuran/hash. Uji upgrade dari rilis stable sebelum publish.
- iOS PWA manifest scope/start URL dan id stabil; ikon maskable dan apple-touch-icon. Kode SwiftUI belum menyesuaikan seluruh perubahan terkini, sehingga jangan mencantumkan paritas data/audio.

## 6. Evolution boundaries
Saat menambah field data, gunakan optional/default dan pertahankan pembaca lama. Ubah loader JS dan Java + tes fixture, migrasi RPC bila perlu. Untuk revisi schema gunakan migration terkontrol dan verifikasi grant. Untuk perubahan audio format, evaluasi kapasitas Storage, MIME validation, pemutaran Android/web/iOS, kompatibilitas URL dan source attribution. Untuk perubahan auth jangan mengaktifkan signup; tambah role yang dibutuhkan melalui rancangan dan izin pemilik.

## Pengumuman kelas baru (4.8.0)
Web/PWA: `public/language-news.js` mencatat ID kelas komunitas valid yang sudah diumumkan pada localStorage `darfinlingo-language-news-v1`. `app.js` mengklaim ID hanya setelah fetch publik sukses dan layar home/katalog siap, tidak ketika dialog lain terbuka. Android: MainActivity menyaring ID studio dari CloudCatalog.merge, menunggu foreground + window focus di Beranda/katalog, lalu menyimpan set `news.seen.v1` pada SharedPreferences sebelum menampilkan AlertDialog. Kedua platform menggabungkan kelas baru dalam satu pengumuman dan tidak menggunakan updated_at sebagai identitas. Tidak memerlukan schema baru, notifikasi OS, akun learner atau server terpisah. Jika penyimpanan lokal dihapus, pengumuman akan terlihat ulang; instalasi baru dapat melihat kelas Studio yang sudah terbit. Data yang dipublikasikan menjadi bahan soal otomatis; hanya audio valid masuk pool listening.
