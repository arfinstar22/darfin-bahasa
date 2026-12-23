# DarfinLingo 4.4 · Wowo

[Live app](https://darfin-bahasa.pages.dev/) · Indonesian-first language learning with 31 languages, 10,611 entries and curated regional references, including 300 Wakatobi entries.

- Four simple navigation destinations. Follow a unit path with 8-entry lessons and module checkpoints, take Expert or Mahir quizzes, type translations and practice listening.
- Review mistakes, automatically schedule remembered words for later practice and save dictionary entries.
- Wowo has distinct expressions for thinking, listening, correct or incorrect answers, combos and completion.
- Audio comes from licensed public recordings, generated language-model clips where available, or matched system voices. No learner recording workflow is included. See [audio notes](docs/AUDIO.md).
- Web and Java Android native share a versioned catalog and choice generation. Progress is stored separately on each device.

## Development

Run `npm test`, `npm run build`, and `npm run dev`. Cloudflare Pages serves the `public` directory. Existing browser storage keys are preserved.

Android builds use `bash android/build.sh` with JDK 17 and Android SDK 35. CI signs with the owner-managed key from GitHub Secrets and verifies the APK. Forks without those secrets use a temporary preview key.

[Data attribution](docs/DATA.md) · [Android](docs/ANDROID.md) · [Interface](docs/DESIGN.md)

## Unduh dan update Android

Tombol Download APK di Beranda mengikuti rilis stabil terbaru di GitHub. Mulai dari 4.4, APK juga memeriksa rilis terbaru dan menyediakan unduhan di dalam aplikasi dengan progres, pembatalan, verifikasi SHA-256 serta tanda tangan, dan konfirmasi pemasangan Android. Workflow main membangun dan merilis setiap perubahan aplikasi yang lolos validasi. Gunakan APK resmi bertanda tangan tetap dari GitHub Releases.

## iOS native (gratis)

SwiftUI iOS 17+; lihat [petunjuk iOS](ios/README.md). Build IPA ARM64 unsigned, ZIP proyek Xcode, dan simulator diterbitkan melalui GitHub Actions sebagai pre-release terpisah. Pemasangan pribadi menggunakan Personal Team Apple gratis membutuhkan Xcode dan signing ulang 7 hari.
