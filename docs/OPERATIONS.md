# Runbook deployment, keamanan dan operasional

## 1. Resource inventory
| Resource | Identifier / lokasi | Scope |
|---|---|---|
| GitHub repository | arfinstar22/darfin-bahasa; main | source, Actions, release |
| Cloudflare Pages | darfin-bahasa | production dari main, output public |
| Cloudflare Worker | darfinlingo-db-monitor | cron monitoring proyek; bukan backend pembelajaran |
| Supabase project | gpsomkaytcbqzaffprka | database, auth dan audio storage khusus DarfinLingo |
| Android | id.darfin.lingo | native, stable distribution GitHub |
| PWA | https://darfin-bahasa.pages.dev/ | Safari home-screen; manifest ID ./ |
| Legacy iOS | ios-latest (archived prerelease) | source/simulator jika tersedia, bukan install production |

Jangan menukar Supabase dengan proyek lain seperti KSPM. Project ref/URL bukan secret. Password, personal admin email, GitHub/Cloudflare token, service-role, signing credential tidak dicantumkan.

## 2. Deploy web
1. Fetch main, bandingkan perubahan, pastikan hanya file yang dimaksud. Jangan push salinan stale.
2. `npm test && npm run build` dari root. CI runs node 22, output statis sudah ada di public. Tidak perlu compile npm bundle.
3. Commit/push main. Cek Cloudflare Workers & Pages → darfin-bahasa → Deployments. Commit production harus sama dengan commit target (deployment dokumen dapat tetap terpicu).
4. Buka app production dan /studio. Verifikasi fitur baru, console, asset/path, last stable download. Untuk cache lama reload, periksa _headers dan SW; jangan clear semua data pengguna karena localStorage menyimpan progres.
5. Jika deploy gagal, periksa log; rilis Pages sebelumnya tetap dapat dijadikan rollback menggunakan dashboard/commit revert terarah. Jangan rollback update database tanpa memahami data real. Rollback frontend auth tidak mengaktifkan signup karena pengaturan Auth server OFF tetap terpisah.

## 3. Rilis Android
Lihat [Android](ANDROID.md). Workflow android.yml berjalan pada main untuk android/**, public/**, scripts/**, tests/**, package.json dan workflow sendiri; dokumen di root/docs tidak cocok dengan filter, tetapi android/README.md masuk android/**. Karena itu refresh dokumentasi yang mencakup folder Android dapat memicu build otomatis. Build official menggunakan secret names ANDROID_KEYSTORE_BASE64, ANDROID_KEYSTORE_PASSWORD, ANDROID_KEY_ALIAS, ANDROID_KEY_PASSWORD; private values hanya di GitHub Secrets atau backup owner. CI build with release-required, verify, fetch previous official, smoke & in-place-upgrade emulator, upload artifact, publish stable. Jangan mengganti latest dengan unsigned preview. Rilis gagal tidak menggeser release; jangan hardcode link kandidat.

Jika failure Pixel Launcher ANR (b31), lihat job logs, emulator readiness, adb logcat dan test screenshot artifact bila tersedia, lalu rerun workflow yang sama jika owner meminta engineering fix. Pastikan test app sendiri lulus; jangan menurunkan acceptance atau publish artifact dari job gagal. Run number sama ketika rerun, versionCode sama. Jika run baru lebih tinggi sudah publish, job lama tidak boleh mengambil alih latest.

## 4. Supabase Auth, database, storage
Dashboard project → Authentication → Sign In / Providers. Allow new users to sign up OFF, anonymous OFF, confirm email ON dan email provider ENABLED. Pemilik sudah terverifikasi. Jangan mengaktifkan pendaftaran lagi guna recovery. Password reset dilakukan email resmi, jangan meminta credential lewat chat.
- Untuk schema change: inspeksi migrations/tables/policies/grants, catat baseline, buat migration yang kecil, peer/test review, apply ke proyek yang tepat, verifikasi query. SQL bootstrap di docs/studio bukan untuk reset/inisialisasi ulang production. RLS public table dan bucket perlu tetap terkunci.
- Untuk perubahan record biasa, gunakan Studio. Jangan edit JSON produksi langsung sebagai default karena bisa melewati consent, validation dan file lifecycle.
- Backup owner secara berkala: export database data/schema termasuk draf yang sah, public snapshots, sumber dan metadata; bucket objects disalin dengan izin. Simpan backup privat terenkripsi, dokumentasikan restore test lokal/nonproduction, jangan menyimpan raw credentials/audio private ke GitHub. Backup historis/otomatis provider belum diverifikasi dalam audit ini.
- Perbarui dokumentasi migrations dan kontrak data setelah schema berubah.

## 5. Monitoring dan free tier
Cloudflare Worker darfinlingo-db-monitor pernah dikonfigurasi untuk cron yang mengakses database/backend publik secara ringan. Tidak perlu menaruh admin secret di worker untuk health/read check. Cek deployment, Triggers > Cron dan invocation Logs, kode HTTP/response apakah API benar-benar berhasil. Cek Supabase dashboard status, logs, quotas, egress dan Storage. Konfigurasi sebelumnya bukan bukti cron berjalan setiap kali, cadence aktual belum dibaca pada audit ini. Free project dapat berhenti/pause karena inactivity, perubahan provider atau batas pemakaian. Jangan menjanjikan selalu hidup hanya karena keep-alive. Jika pause, restore dari dashboard untuk project benar, cek data setelah resume dan biarkan worker melakukan request wajar. Jangan setup ping agresif atau upgrade berbayar tanpa persetujuan.

Kuota storage dipakai file privat dan public secara terpisah. Perkirakan bytes kira-kira (detik audio × 32.000 + 44) × jumlah copy. Max setiap file 524.288 B. Pantau total biaya data, request, output build dan egress audio; hitung berdasarkan file nyata, bukan estimasi dari jumlah kata saja. Pastikan layanan Free masih berlaku di dashboard sebelum perubahan berbiaya. Archive/reclaim orphan hanya setelah memastikan objek tidak direferensikan draf/publish, backup ada, dan user mengizinkan cleanup.

## 6. Incident playbook
| Gejala | Cek pertama | Pemulihan aman |
|---|---|---|
| Website lama | production commit, cache, SW | reload; deploy ulang commit yang benar; jangan reset progress |
| Tombol aktivasi muncul | versi Studio JS, network source, Auth config | pastikan signup server tetap OFF, refresh cache |
| Admin tidak masuk | status Supabase, email confirmed, allowlist, reset flow | gunakan Lupa sandi, cek email; jangan signup |
| Publish gagal | status save, consent, audio path, RLS, RPC logs | perbaiki draf & copy idempotent; tidak drop policy |
| Katalog kosong | public REST, HTTP result, client cache, merge/limit | pulihkan koneksi/proyek; katalog bundled tetap tersedia |
| Audio tidak terdengar | metadata, MIME, URL/HTTPS, source, volume, playback restrictions | rekam ulang hanya jika perlu; jangan simulasikan aksen |
| APK link versi lama | GitHub Latest, metadata digest, release jobs | pertahankan stable terakhir; rerun/diagnosa |
| Update tidak timpa | package, signer, versionCode, SHA-256 | gunakan APK resmi; jangan uninstall tanpa backup dan keputusan user |
| iPhone IPA tidak didukung | iOS tombol lama, cached page | gunakan PWA Safari Add to Home Screen |
| Storage/quota habis | bytes per bucket, old unreferenced clips, egress | hentikan upload berisiko, rencanakan cleanup/kompresi/backup; jangan delete sembarang |

## 7. Pemeriksaan berkala
- Sebelum rilis: test, build, deployment/live route, release metadata, upgrade continuity, UI smoke, audio credit.
- Sebelum sesi perekaman: mic/permission, nama, jaringan dan quota; pakai satu penutur dengan consent.
- Sesudah publish: query read-only jumlah dokumen, rekaman dan status, buka satu entri di web/APK; tidak perlu deploy code untuk content.
- Saat handoff: update STATUS dengan tanggal, URL, commit, release, hasil tes dan keterbatasan. Jangan sebar sesi admin di log/screenshot.
