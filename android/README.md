# DarfinLingo Android

Native Java / Android Views. Android 8.0+ (API 26), target API 35. The shared catalog includes generated speech metadata and licensed recording links. The Android client handles quizzes, typed answers, bookmarks, scheduled review, native audio playback and Wowo animations.

Build using JDK 17, Android SDK platform 35, build tools 35.0.0, and Node 22:

    bash android/build.sh

The APK is written to android/build/DarfinLingo-4.2.0.apk. The preview signing key is temporary and therefore different builds may require uninstalling the existing preview. Uninstalling deletes Android-local learning progress. Production distribution needs an owner-controlled permanent key.

CI tests installation, navigation, question feedback and compact screens on Android 15. Test playback on physical devices, display sizes, internet interruptions and large text before release.
