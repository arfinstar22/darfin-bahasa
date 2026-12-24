# iPhone dan iPad — DarfinLingo PWA

## Status distribusi resmi
DarfinLingo untuk iOS menggunakan **Progressive Web App (PWA)**. Halaman utama https://darfin-bahasa.pages.dev/ menyediakan tombol Install iOS dengan ikon Apple. Pengguna memasang dari Safari melalui menu berbagi, Tambahkan ke Layar Utama, aktifkan Buka sebagai App Web jika tersedia, lalu Tambah. Setelah itu ikon Wowo ada di home screen; saat dibuka dapat menggunakan mode standalone tanpa address bar Safari yang biasa. Tidak ada IPA yang dapat diinstal langsung dari WhatsApp atau Safari tanpa signing sah. Tidak membutuhkan Apple Developer membership untuk PWA.

Safari tidak menyediakan API programmatic Add to Home Screen, sehingga tombol site hanya dapat membuka dialog/panduan singkat. Jangan mengiklankan install otomatis yang tidak didukung sistem. Perilaku share menu berbeda menurut versi iOS/iPadOS. Gunakan Safari, bila browser in-app tidak mendukung share A2HS buka URL di Safari.

## Implementasi aktif (folder public)
- manifest.webmanifest: name/short_name DarfinLingo, start_url/scope/id ./, display standalone, icon PNG/SVG/maskable, warna tema.
- index.html: meta mobile dan apple-touch-icon, install dialog.
- pwa-install.js: deteksi navigator.standalone dan display-mode, sembunyikan prompt ketika sudah terpasang, fokus dialog, install=ios routing.
- ios.html: jalur penjelasan/redirect PWA.
- sw.js: online-first shell cache; tidak precache seluruh audio/katalog/Studio.
- style.css: safe-area paddings, bottom nav, installed-state glass/blur sesuai dukungan browser.
- Storage pembelajar browser-local. Tidak menjanjikan shared progress Safari/PWA/Android. Materi komunitas sync melalui read-only cloud catalog; internet diperlukan untuk audio.

## Arsip native SwiftUI
Folder ios/Sources, ios/DarfinLingo.xcodeproj, ios/Generated, ios/tools dipertahankan untuk pengembangan mendatang. Native preview menggunakan SwiftUI (iOS 17+), SF Symbols, glass/motion dan asset katalog lokal. **Jangan menyatakan paritas** dengan web/Android 4.7 atau Studio cloud tanpa tes ulang. Workflow ios.yml sekarang menonaktifkan distribusi unsigned IPA (retire IPA asset dan jadikan ios-latest archived prerelease); bukan workflow build native otomatis saat perubahan fitur.
Jika owner kelak menghendaki build native, tinjau kode dan katalog, build di macOS dengan Xcode yang sesuai, signing Apple sah. Personal Team gratis untuk testing pribadi punya limit dan masa signing yang dapat kedaluwarsa; bukan distribusi publik. App Store/TestFlight/MDM memerlukan ketentuan Apple yang sesuai. Jangan membuat tautan unsigned IPA sebagai tombol Download iOS.
Jangan menghapus arsip source tanpa instruksi. Tidak ada native iOS production release aktif pada baseline.

## QA
Uji Safari iPhone/iPad fisik: icon benar, Add to Home Screen, standalone, app resume, reload, safe area/notch, zoom, dark, keyboard, network dan audio playback. Admin Studio dapat dipakai lewat Safari/Chrome yang mendukung mic HTTPS, dengan izin. Physical iOS end-to-end tidak diverifikasi dalam audit terbaru; tes pwa-install.test.js hanya kontrak web. Untuk operasi lihat [Testing](../docs/TESTING.md).
