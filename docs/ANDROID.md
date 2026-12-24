# Android native — DarfinLingo

**Baseline 24 Desember 2026:** source 4.7.0; stable v4.7.0-b30, versionCode 100030. Paket id.darfin.lingo. Native Java + Android Views, min SDK 26 (Android 8), target/compile SDK 35. Tidak menggunakan WebView. APK pembelajar tidak memiliki route admin, akun learner, izin mikrofon atau fungsi merekam suara.

## UI/UX dan kode
MainActivity.java menangani render native, navigasi Beranda/Belajar/Kamus/Audio, pemilih bahasa, XP/progres, latihan Mahir/Expert, typed translation, review, audio detail, bookmark, Wowo dan feedback. UiIcon.java drawable line icon, ReactionBurst.java animasi feedback. Android menghormati system animator availability. Versi 4.7 merapikan header di layar sempit, hit target 44–48 dp dan posisi glyph dekat teks di tombol termasuk wrap. Nama penutur Studio Nusantara tampil kecil pada entri dan latihan dengan audio yang sesuai. Jangan membuat nama keliru untuk suara neural atau rekaman eksternal.

CloudCatalog.java membaca published cloud, menyatukan snapshot dengan base JSON yang dibuat android/tools/catalog.mjs. Draf tidak diakses. Identitas dan sumber base dipertahankan. Cache file studio-public-catalog-v1.json, maksimal 8 MiB, fetch paginasi 20 row hingga 200. Saat quiz sedang berjalan apply ditunda. Refresh di startup, onResume, navigasi home/catalog, throttled. SharedPreferences darfinlingo menyimpan progres lokal; tidak ada sync antar akun/perangkat. Reset/uninstall menghapus data.

Audio: MediaPlayer untuk HTTPS clip yang valid; voice perangkat hanya locale yang cocok. Jika audio tidak tersedia, jangan memaksa listening. Rekaman Studio tersedia setelah admin publish dan refresh catalog. Android 4.5+ membaca kelas baru; 4.6+ overlay; 4.7 credit dan UI terbaru. Tidak perlu menerbitkan APK baru setiap admin Publish.

## Build/sign
Baca [android/README.md](../android/README.md). JDK 17, Node 22, SDK platform 35, build tools 35.0.0. Bash script generate asset + compile/sign/verify. GitHub Actions menggunakan key resmi dari repo Secrets:
- ANDROID_KEYSTORE_BASE64
- ANDROID_KEYSTORE_PASSWORD
- ANDROID_KEY_ALIAS
- ANDROID_KEY_PASSWORD

Jangan menampilkan nilai. Repo fork/lokal tanpa key membuat preview dengan key sementara. Preview tidak compatible untuk menimpa APK release resmi. Jaga backup signer pemilik dan package id. Jika user sudah memasang APK resmi, upgrade wajib pake key sama.

## Pembaruan aplikasi (4.4+)
AppUpdater.java dan ReleaseInfo.java membaca GitHub stable latest. Periksa tag, ukuran, SHA-256, URL download repository yang benar; kode versi lebih tinggi. Beranda menampilkan update card jika tersedia, menu info menawarkan cek manual. Download HTTPS di background ke file/cache privat, tampilkan progress bytes, cancel/retry; periksa APK package, versionCode, signer dan digest. UpdateApkProvider membagikan URI read-only ke installer OS. Android tetap meminta izin install unknown apps dan konfirmasi pemasangan; pemasangan diam-diam tidak dijanjikan. Jangan mengubah mekanisme sistem atau meminta uninstall.

### Kontrak release
- Workflow android.yml mengambil versi package.json, menambahkan -bRUN_NUMBER (contoh 4.7.0-b30), code = 100000 + nomor workflow run. Nama APK official DarfinLingo.apk. Local AndroidManifest.xml base code dapat berbeda dari CI override.
- Website memakai public GitHub Latest; parser menolak draft/prerelease, tag tak dikenal, arbitrary host, ukuran invalid, atau digest hilang. Jangan hardcode URL release kandidat, gunakan fallback releases/latest.
- CI test/build sign, upload kandidat, fetch latest official dan verifikasi hash/ukuran, Android 15 emulator, release artifact hanya bila sukses, publish draft kemudian mark latest. Release b31 gagal di uji emulator sehingga rilis b30 tetap baseline. Rerun lama tidak boleh mengambil alih release yang lebih baru.
- Perubahan dokumentasi root/docs saja tidak cocok dengan filter android.yml. Perubahan android/README.md tetap cocok dengan android/** dan memicu workflow secara otomatis. Tidak perlu bump package untuk perubahan dokumentasi. Pada refresh dokumentasi, run 51480671627 terpicu; kandidat hanya menjadi rilis bila seluruh tes CI berhasil.

## Uji upgrade tanpa uninstall
Workflow memakai rilis official sebelumnya, cek hash dan ukuran, install di disposable emulator. Jawab soal untuk memperoleh XP dan learned count. Reopen dan cek persisted progress. `adb install -r` kandidat, cek versionCode baru dan ulang cek progres. Assert angka sama. Hanya emulator sekali pakai dibersihkan setelah uji. b30 sukses mempertahankan {Total XP 15, Sesi selesai 0, Dipelajari 1}. b31 log menunjukkan Pixel Launcher isn't responding, assertion gagal menemukan Mulai belajar; tidak ada bukti release b31 sukses.

## Uji dan keterbatasan
QA perangkat fisik Android (font besar, compact landscape, kondisi network, audio yang benar, permission installer, restart saat download) masih diperlukan. Uji emulator tidak memberi jaminan semua device. Untuk regresi native lihat [TESTING](TESTING.md), [STATUS](STATUS.md) dan [OPERATIONS](OPERATIONS.md). Jangan membersihkan data nyata untuk debugging.
