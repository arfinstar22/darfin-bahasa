# Persiapan aplikasi Android

Versi 3 menyediakan PWA mobile-first: manifest standalone, ikon 192/512 PNG dan maskable, safe-area, navigasi bawah, elemen sentuh, mode gelap, reduced-motion, Web Audio, Service Worker, dan IndexedDB.

## Cara paling ringan sekarang
Buka https://darfin-bahasa.pages.dev/ di Chrome Android, lalu pilih opsi Pasang aplikasi / Tambah ke layar utama jika tersedia. Pakai paket simulasi offline per bahasa agar data tidak diunduh sekaligus.

## Rencana APK
Distribusi Android dapat menggunakan Trusted Web Activity atau wrapper Capacitor, menggunakan halaman dan data yang sama. TWA perlu Digital Asset Links yang sesuai dengan package name dan SHA-256 sertifikat signing agar tampilan fullscreen tepercaya. Build/sign rilis memerlukan Java/Android SDK, signing key, package identifier, dan uji perangkat. Jangan simpan signing key di repo.

Untuk wrapper native, pastikan pemuatan aset lokal, permission mikrofon Android dan peramban, audio autoplay setelah gestur, serta kebijakan WebView dan penyimpanan persisten. Jangan berasumsi service worker berjalan sama di semua WebView. APK/AAB belum dihasilkan dalam rilis ini.

## Checklist perangkat fisik
- Layar 320–430 px serta tablet, orientasi, keyboard, safe-area.
- Navigasi, teks panjang, tombol latihan, animasi dan pengaturan reduced-motion.
- Rekaman MP3, audio lambat, kehilangan koneksi, offline yang telah di-cache.
- Izin mikrofon diterima/ditolak, putar kembali audio lokal, penghapusan, impor file.
- Exit/relaunch, progres lokal, mode gelap, update versi, penggunaan baterai.
