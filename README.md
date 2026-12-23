# DarfinLingo 4.5 · Wowo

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

## iPhone dan iPad (PWA)
Pasang dari Safari: tombol Install iOS menampilkan petunjuk singkat; pilih Bagikan → Tambahkan ke Layar Utama, aktifkan Buka sebagai App Web jika tersedia, lalu Tambah. Ikon Wowo dan mode standalone digunakan tanpa akun developer atau file IPA. Materi dan audio tetap menggunakan koneksi internet.
Kode SwiftUI di folder ios dipertahankan untuk pengembangan mendatang, tetapi IPA unsigned tidak lagi dipublikasikan sebagai opsi instalasi.

## DarfinLingo Studio (4.5)

Open [Studio](https://darfin-bahasa.pages.dev/studio.html), sign in with the existing verified administrator account. Public signups are disabled in Supabase Authentication > Sign In / Providers (Allow new users to sign up = OFF). The allowlist is managed privately in Supabase. Password recovery remains available to the existing administrator. No administrator password or service-role key is committed to this repository.

Create a language, add categories from the Indonesian vocabulary template, fill translations provided by a local speaker, record and preview pronunciation, then save your draft. Publishing requires at least eight distinct terms and meanings, all selected rows completed, and consent to distribute the recordings. A published snapshot is visible to learners on web, PWA and Android 4.5+ after an online catalog sync; later drafts remain private until published again. Recordings are mono 16 kHz PCM WAV, up to 12 seconds each. Draft and public copies occupy storage separately.

The dedicated Supabase Free project hosts data and audio; the bundled catalog remains usable if the connection fails. See [schema and access policies](docs/studio/schema.sql). Free quotas and inactivity policies apply.

## Materi bawaan di Studio (4.6)

[Kelola bahasa yang sudah terbit](https://darfin-bahasa.pages.dev/studio-library) opens all 31 bundled courses. Find individual entries using language, category, text and human-recording filters. Record or replace a pronunciation, optionally correct a translation, save privately, and publish any number of changed entries (including a single recording). Corrections to the source-language spelling require a matching new recording. The public overlay preserves the original language and card IDs, existing materials, attribution, and device progress. Android 4.6+ and the web/PWA read the published overlays from the existing catalog. Original recordings remain available until a replacement is published. See [database function](docs/studio/builtin-audio.sql).
