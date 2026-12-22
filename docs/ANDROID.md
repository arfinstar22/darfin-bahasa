# Android native

The Android app uses Java Android Views. The main destinations are Beranda, Belajar, Kamus and Audio. It includes Expert/Mahir questions, typed translation, saved dictionary entries, review of errors, and scheduled practice. Wowo uses local expression drawables with event-triggered motion. Android honors the system animation setting.

The course data is built from the web catalog. Licensed public recordings and generated clips are streamed over HTTPS. Installed system voices are used only if the locale matches. Microphone permission is no longer requested. Progress and saved words remain local to the device. CI signs with the owner-managed release key from GitHub Secrets. The key file and password are backed up outside the repository; without them the app cannot be updated. Forks without the secrets fall back to a temporary preview key.

Version 4.2 redesign: native line icons, selected bottom navigation, compact language switcher, progress dashboard, lesson tiles, accessible answer rows, direct dictionary playback, and reduced-motion-aware transitions. Compact-screen and emulator navigation checks are included.

## Pembaruan aplikasi (4.4+)

DarfinLingo memeriksa rilis publik resmi di GitHub ketika aplikasi dibuka dan secara berkala saat aktif. Jika tersedia, Beranda menampilkan kartu Update. Menu informasi menyediakan pemeriksaan manual. Unduhan HTTPS berjalan di thread latar, APK disimpan di penyimpanan privat, progres menampilkan byte yang benar-benar diterima, dan pengguna dapat membatalkan atau mencoba kembali. Sebelum pemasangan, paket, versi, ukuran, SHA-256, dan sertifikat penandatanganan harus cocok. Android tetap memerlukan izin pemasangan dari sumber ini dan konfirmasi pengguna; aplikasi tidak melakukan pemasangan diam-diam. APK 4.3.0 resmi atau yang lebih baru menggunakan kunci rilis tetap sehingga progres lokal tetap tersimpan. Preview lama dengan kunci berbeda tidak kompatibel untuk pembaruan di tempat.

Rilis otomatis dari main: workflow Android menjalankan tes, membangun APK dengan key rilis dari Actions Secrets, mencocokkan sertifikat dengan rilis resmi 4.3.0, menguji UI di emulator, lalu menerbitkan GitHub Release berisi DarfinLingo.apk. Versi nama memakai versi package.json dan nomor run (misalnya 4.4.0-b21), kode versi 100000 + nomor run workflow. Jangan mengganti workflow dengan workflow baru yang mereset nomor run atau mengganti kunci penandatanganan. Website mengambil metadata latest release secara langsung dengan cache pendek. Rilis gagal tidak menggeser rilis publik yang terakhir berhasil.

## Uji update tanpa uninstall

Sebelum setiap rilis publik, CI mengambil APK resmi terbaru yang masih tersedia, memeriksa hash dan ukurannya, memasangnya pada emulator Android 15, mengerjakan satu soal untuk mendapat XP, lalu memasang APK kandidat menggunakan `adb install -r` tanpa uninstall. Sesudah upgrade, tes memastikan nama paket, kode versi baru, Total XP dan kata yang telah dipelajari masih sama. Jika tes gagal, APK kandidat tidak diterbitkan. Penghapusan data setelah tes hanya terjadi di emulator sekali pakai untuk menguji instalasi bersih, bukan di perangkat pengguna.
