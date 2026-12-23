# DarfinLingo iOS — native SwiftUI (iOS 17+)

Aplikasi native iPhone/iPad; bukan WebView. SwiftUI material glass/blur, SF Symbols, animasi Wowo, haptic, katalog lokal yang sama dengan Android, Expert/Mahir, kuis kosakata, ketik, listening, pengulangan, kamus, simpan kata, progres lokal. Rekaman dan audio AI yang memiliki lisensi diputar melalui HTTPS; tidak ada audio imitasi untuk bahasa tanpa sumber suara.

## Pemasangan pribadi gratis (macOS + Xcode)

1. Unduh **DarfinLingo-iOS-Xcode.zip** dari halaman iOS GitHub atau jalankan `bash ios/tools/prepare.sh` pada checkout menggunakan Node.js dan macOS.
2. Ekstrak ZIP, buka `DarfinLingo.xcodeproj` pada Xcode 16 atau lebih baru. Masuk ke Xcode → Settings → Accounts dengan Apple Account sendiri (Personal Team, gratis).
3. Pilih target DarfinLingo → Signing & Capabilities → Automatically manage signing → pilih Personal Team. Bila ID `id.darfin.lingo.ios` tidak tersedia untuk akun tersebut, gunakan ID unik milik akun sendiri dan **pertahankan ID itu** pada setiap pembaruan.
4. Sambungkan iPhone, aktifkan Developer Mode jika diminta iOS, pilih iPhone sebagai destination, tekan Run. Ikuti konfirmasi resmi perangkat.
5. Profil gratis berlaku tujuh hari; pasang ulang / sign kembali dengan akun dan bundle ID yang sama sebelum kedaluwarsa. Jangan hapus aplikasi jika ingin mempertahankan progres.

**DarfinLingo-iOS-unsigned.ipa** adalah build perangkat ARM64 yang belum ditandatangani Apple. Bukan file yang bisa langsung dipasang melalui Safari. Opsi gratis resmi melalui Xcode memerlukan Mac; tidak ada instalasi publik satu klik tanpa signing yang sah. Jangan mengirim password Apple Account kepada pihak lain. Progres Android/web/iOS belum tersinkronisasi lintas perangkat. Tidak ada update otomatis IPA seperti Android; pembaruan iOS gratis dilakukan melalui Xcode dengan signing yang sama.

Simulator ZIP hanya untuk iOS Simulator pada Mac sesuai arsitektur runner (Intel pada build cadangan). GitHub Actions menjalankan validasi Swift terhadap katalog, build perangkat unsigned dan build simulator, memasang dan membuka simulator, lalu menerbitkan rilis iOS terpisah dari rilis Android. Rilis hanya berisi artefak yang berhasil dibangun.
