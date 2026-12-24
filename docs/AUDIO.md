# Audio, listening dan sumber suara

## Prinsip
Pelafalan adalah materi pedagogis. Audio Studio adalah rekaman manusia yang dipublikasikan dengan izin, suara dari model neural harus tetap diberi label sintetik, audio eksternal memiliki atribusi dan lisensi. Jangan menampilkan suara sintetis sebagai penutur asli. Jangan menebak pronunciation bahasa daerah yang tidak didukung atau menyebut data daerah sudah lengkap. Wakatobi Utara/Selatan dan Popalia–Binongko memiliki sumber berbeda; jangan menukar atau mengklaim setiap ragam sebagai dialek pulau spesifik tanpa validasi.

## Jenis sumber dan prioritas
1. Overlay rekaman Studio yang valid dari dl_published/dl-audio; nama diberi kredit untuk bahasa Nusantara. Kelas custom menggunakan document.speaker, builtin nama draf disalin ke item recording. Accent metadata dari wilayah/variety/base atau input.
2. Rekaman publik berlisensi, indeks public/data/audio-recordings.json (181 metadata pada baseline; entri map tidak selalu memiliki field kind). Metadata speaker, recorder, URL, license, licenseUrl, sourcePage. Pertahankan license attribution.
3. MP3 neural yang dibundel, public/data/audio-neural.json (1.146 item baseline), public/audio/neural. Label Suara AI dan model/license. Generated clips bukan native speaker recordings.
4. System TTS hanya bila locale cocok dan perangkat mendukung (cek audio-engine.js/native code). Jangan mengarahkan Wakatobi ke suara bahasa Indonesia secara paksa. Jika tidak ada sumber yang cocok, beri status “Audio belum tersedia”, latihan alternatif.

Web audio-engine.js memilih source, memainkan audio normal atau 0,75× dan update UI. Android MainActivity memakai MediaPlayer atau matching voice. Native speech support berbeda per perangkat. Listening pool dibatasi audio yang dapat digunakan; materi tanpa audio tetap di kamus dan terjemahan. Tidak ada learner recording atau izin mic. Legacy simulasi phonetic pack/metadata pernah dibuat dan tidak dipakai sebagai edukasi pronunciation; jangan kembali ke fallback simulasi tanpa kajian.

## Rekam audio penutur via Studio
Lihat [Studio](studio/README.md). Nama/alias satu kali per bahasa dan wajib sebelum merekam. Izin mic HTTPS, stop/manual/12s auto, preview. PCM WAV mono 16 kHz 16-bit, max 384.044 B pada 12s; bucket limit 512 KiB. Unggah draf privat, publish menyalin ke public lalu RPC mengaktifkan dalam katalog. Term diubah wajib rekam ulang; validasi builtin dilakukan server dan UI. Kredit hanya setelah public saat sync, bukan saat draf. Jangan menyimpan informasi sensitif dalam audio/metadata. Pengguna harus punya izin penutur untuk penggunaan publik dan atribusi.

Saran pengambilan: lingkungan tenang, jarak mic konsisten, penutur mengucapkan kata dengan wajar, cek pelafalan dan term, preview sebelum publish. Satu penutur per bahasa merupakan preferensi saat ini; bila penutur atau ragam berubah, periksa kredit supaya benar. Rekam singkat sesuai kata, tidak mengisi silence sampai batas 12s. Data cloud saat audit masih 0 file publik; daerah belum memperoleh rekaman Studio baru. Tidak menguji mic fisik tanpa izin.

## Pipeline audio eksternal/neural
scripts/prepare-audio.py dan metadata audio-recordings mengelola sumber licensed public; per-record license harus dicek, termasuk CC BY/SA atau public domain sesuai sumber dan atribusinya. Jangan mengunduh suara berhak cipta tanpa hak penggunaan. scripts/prepare-neural.py dan prepare-neural.mjs memproses materi publik dengan model Piper yang izin/lisensinya sudah diperiksa; tidak bundel model weights atau private inputs. Workflow neural-audio.yml berada di repo untuk pipeline review pada branch audio. Hasil review sebelum promote main. Periksa kembali license model dan output bila mengganti model; tidak ada API AI berbayar yang diperlukan pada runtime.

## Kapasitas dan kompatibilitas
Dua copy WAV setelah publish menambah storage. Supabase Free punya kuota; cek dashboard sebelum batch besar. Audio streamed online; service worker tidak cache semua rekaman. Jangan membuang clip lama tanpa tracking references dan backup. Optimasi potensial: codec compressed yang didukung Safari/Android, resample yang teruji, object lifecycle, metering dan cache yang tidak mengekspos draf. Belum diimplementasi. Kriteria QA: suara yang sama dengan term, source/credit tepat, playback dan slow, no audio fallback, resume, mic denial, jaringan lemah, file corrupt, permission RLS.
