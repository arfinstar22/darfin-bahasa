# Android native

The Android app uses Java Android Views. The main destinations are Beranda, Belajar, Kamus and Audio. It includes Expert/Mahir questions, typed translation, saved dictionary entries, review of errors, and scheduled practice. Wowo uses local expression drawables with event-triggered motion. Android honors the system animation setting.

The course data is built from the web catalog. Licensed public recordings and generated clips are streamed over HTTPS. Installed system voices are used only if the locale matches. Microphone permission is no longer requested. Progress and saved words remain local to the device. CI signs with the owner-managed release key from GitHub Secrets. The key file and password are backed up outside the repository; without them the app cannot be updated. Forks without the secrets fall back to a temporary preview key.

Version 4.2 redesign: native line icons, selected bottom navigation, compact language switcher, progress dashboard, lesson tiles, accessible answer rows, direct dictionary playback, and reduced-motion-aware transitions. Compact-screen and emulator navigation checks are included.
