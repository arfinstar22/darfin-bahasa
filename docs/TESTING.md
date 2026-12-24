# Test plan dan QA

## Baseline
24 Desember 2026 WITA: 42 unit/integration-style Node tests lulus pada commit keamanan, CI web sukses. GitHub Android b30 lulus build, emulator dan upgrade; b31 gagal di emulator akibat Pixel Launcher ANR dan tidak release. Tidak ada audio Studio publik pada database saat audit. Pengujian mikrofon nyata/perangkat penutur dan login dengan kata sandi admin belum dilakukan agen, sehingga jangan tulis verifikasi fisik berhasil.

## Otomatis
```bash
npm test
npm run build
```
| File tes | Domain yang perlu dijaga |
|---|---|
| advanced.test.js | kartu tambahan, materi dan domain kuis |
| app.test.js | kontrak frontend/native umum |
| logic.test.js | pilihan jawaban, normalisasi dan state review |
| audio.test.js | ketersediaan, source/voice matching dan playback contract |
| android-release.test.js | parser stable GitHub release, validasi/download |
| dialogs.test.js | dialog UI |
| pwa-install.test.js | iOS standalone dan install guidance |
| studio.test.js | template, katalog, UUID, path, audio WAV, speaker, security signup UI |
| scripts/check-build.mjs | aset statis wajib |
| android/tools/smoke.sh | cold start, navigation, benar/salah, kamus/audio, compact UI dan update screen |
| android/tools/upgrade-check.py | prev APK → jawab benar → simpan XP → install -r → pastikan versi dan progress sama |

Selalu baca actual assertions sebelum menyatakan coverage sebuah fitur. Test kontrak string atau mock tidak membuktikan sensor hardware, Supabase request atau browser layout benar. Jangan melakukan data produksi yang tidak diperlukan.

## Fixture publikasi
Gunakan data test lokal atau SQL transaction rollback, role/caller yang realistis. Tes custom min 8 distinct term/meaning, max 400, missing term, invalid UUID/path, missing consent, missing file, public snapshot sanitization. Tes overlay satu patch valid, wrong language reserved UUID, unknown/duplicate card id, path dari bahasa lain, term changed tanpa spoken_term, >2000 patches. Pastikan RLS anon boleh SELECT public saja; reject draft/write/publish. Non-admin authenticated juga tidak boleh publish. Admin existing bisa login/recover; signup endpoint server harus reject. Jangan memakai email orang acak untuk tes signup nyata, jangan mengirim reset email tanpa diminta. Uji data baru hanya dengan consent dan publikasi yang user otorisasi.

## Matriks manual
| Area | Perangkat/skenario | Hasil yang diharapkan |
|---|---|---|
| Home/nav | desktop Chrome, Android Chrome, Android app 320–430dp, iPhone Safari | icon sejajar, label jelas, tidak overflow, safe area |
| Theme/aksesibilitas | terang/gelap web, 125–200% font, keyboard, reduce motion | bisa baca dan bertindak, focus visible, teks feedback |
| Quiz | Mahir/Expert, kanji/Arab/Latin, benar/salah, combo, completion, back | jawaban konsisten, XP bertambah sesuai logic, Wowo bereaksi tanpa blok |
| Audio | tersedia recorded, neural, system voice matching, missing | label sumber tepat, tidak pura-pura aksen asli; putar/pelan yang didukung |
| Dictionary | search/filter/saved, nama/credit panjang | card tidak terpotong dan aksi tepat |
| Admin | verified admin, logged out, expired session, reload | gate server, draf tetap ada, signup tidak muncul; nonadmin ditolak |
| Recording | nama kosong, mic denied, stop terlalu cepat, 12 detik, internet putus | guard form, pesan error, cleanup mic, draf aman |
| Recording nyata | satu penutur per bahasa, 2 kata berbeda, ganti bahasa lalu kembali | nama hanya diisi sekali, nama terpisah; preview benar |
| Publish custom | 8+ entri lengkap dengan consent, audio optional | class baru Nusantara sync, tidak ada duplicate |
| Publish builtin | satu correction+audio, satu arti only, repeat publish | ID asli, progres lama, sumber dan credit sesuai |
| Network | offline/slow, 401, 5xx, corrupted cache, empty cloud catalog | tidak crash, bundled tetap ada, status jelas |
| Android update | APK stable sebelumnya → versi baru | hash dan signer benar, progres dan package tetap, tanpa uninstall |
| iOS | Safari share sheet, Add to Home Screen, buka ikon | standalone dan Wowo icon; tidak download IPA; mic Studio uji dari browser |
| Security | public API without auth, non-admin, recovery link valid | read only; tidak bisa daftar atau publish; recovery aman |

## Rilis dan bukti
Untuk perubahan UI web, catat viewport yang diuji dan halaman live. Untuk APK, catat run id, job conclusion, tag, code dan log upgrade-preserved. Untuk data, catat jumlah aggregate dan hasil query, jangan menyalin private contents. Test hanya dokumen: cek semua relative links, markdown, fakta vs source, secret scan, jalankan npm test/build untuk baseline dan diff hanya .md. Rilis docs-only tidak memerlukan APK baru, namun android/README.md cocok dengan filter android/** sehingga CI bisa otomatis membangun APK. Jangan klaim rilis berhasil sebelum job release selesai.

## Pengumuman bahasa baru
`tests/language-news.test.js` memeriksa ID duplikat, beberapa kelas dalam satu batch, reload/publikasi ulang/revisi, perangkat baru, overlay builtin, draf tidak valid, kegagalan penyimpanan, dan pembuatan pilihan Expert dari publikasi serta audio listening. QA native dan web/PWA: gunakan fixture lokal (jangan publish data dummy produksi); buka Beranda setelah sinkronisasi, tutup, reload/buka ulang, tambah audio dalam ID sama, publish ID baru, masuk kuis sebelum sync selesai, kembali Beranda; hanya ID baru muncul dan sesi tidak terganggu. Uji Android install -r untuk memastikan profil dan acknowledgement tetap utuh. CI sebelumnya memakai emulator untuk smoke dan upgrade; status rilis harus diperiksa secara terpisah.
