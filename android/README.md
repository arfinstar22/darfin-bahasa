# Pengembangan Android DarfinLingo

Android native Java Views, SDK minimum 26, target 35. Package id.darfin.lingo. Dokumen utama: [Android](../docs/ANDROID.md), [Testing](../docs/TESTING.md), [Runbook](../docs/OPERATIONS.md).

## Persiapan dan build
JDK 17, Node.js 22, Android SDK (ANDROID_HOME), platform android-35, build-tools 35.0.0. Dari root repo:
```bash
npm test
npm run build
bash android/build.sh
```
Hasil di android/build/DarfinLingo-<versionName>.apk. Nama versi mengikuti env build, versi manifest/package; CI memberi suffix -b dan version code monotonic. Build script menjalankan katalog JSON dari JS/web, compile resources, Java, DEX, zipalign dan sign. Tidak membutuhkan Gradle dependency untuk UI ini.

## Signing
Gunakan CI rilis resmi, bukan key preview. Variabel/secret names di docs/ANDROID.md. Jangan mengekstrak values ke log atau file repo. Build lokal tanpa key resmi hanya untuk emulator/disposable device. Upgrade APK existing memakai package + certificate sama (jangan mengganti key). Jika signer berbeda, jangan menyuruh user uninstall tanpa memahami risiko kehilangan progres.

## Source navigation
- src/main/AndroidManifest.xml: nama package, permission, target SDK, activity, provider.
- src/main/java/id/darfin/lingo/MainActivity.java: UI dan learning flow.
- CloudCatalog.java, UiIcon.java, ReactionBurst.java: sync, icon, animation.
- AppUpdater.java, ReleaseInfo.java, UpdateApkProvider.java: distribusi dan native in-app updater.
- src/main/res/: tema, PNG native Wowo, icon (aset piko historis tidak menentukan brand).
- tools/catalog.mjs, smoke.sh, upgrade-check.py: data generation & test.

## Rilis dan tes
Run Android workflow menggunakan emulator API 35, stable key, uji install-r tanpa hilang progress. Baseline b30 stable berhasil; b31 gagal karena launcher emulator tidak responsif (release skipped). Cek [status live](../docs/STATUS.md) sebelum menyatakan APK baru tersedia. Jika ingin rilis perbaikan, diagnosis emulator dulu, jangan skip tes. APK official: https://github.com/arfinstar22/darfin-bahasa/releases/latest. Studio admin tetap di web.
