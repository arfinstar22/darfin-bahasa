# DarfinLingo Android

Native Java / Android Views. Android 8.0+ (API 26), target API 35. The shared catalog includes generated speech metadata and licensed recording links. The Android client handles quizzes, typed answers, bookmarks, scheduled review, native audio playback and Wowo animations.

Build using JDK 17, Android SDK platform 35, build tools 35.0.0, and Node 22:

    bash android/build.sh

The APK is written to android/build/DarfinLingo-4.3.0.apk. CI signs with the owner-managed key from the `ANDROID_KEYSTORE_BASE64`, `ANDROID_KEYSTORE_PASSWORD`, `ANDROID_KEY_ALIAS` and `ANDROID_KEY_PASSWORD` repository secrets. Without that key (for example on a fork) the build falls back to a temporary preview key, so different preview builds may require uninstalling the existing app. Uninstalling deletes Android-local learning progress.

CI tests installation, navigation, question feedback and compact screens on Android 15. Test playback on physical devices, display sizes, internet interruptions and large text before release.

## Distribusi dan pembaruan

Gunakan rilis resmi GitHub untuk menginstal serta memperbarui DarfinLingo. Build lokal tanpa key pemilik adalah preview pengujian. Workflow main menggunakan key rilis tetap, versi build monotonic, tes, verifikasi sertifikat, dan GitHub Releases. Lihat docs/ANDROID.md untuk alur dan persyaratan update.
