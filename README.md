# DarfinLingo

[Belajar bersama Piko](https://darfin-bahasa.pages.dev/) di web atau pasang APK pratinjau dari GitHub Actions. Nama repositori dan alamat Pages dipertahankan agar tautan lama dan data browser tetap berfungsi.

## Versi 4.0

- 31 bahasa, 7.378 entri termasuk 300 entri Wakatobi. Entri mencakup kosakata, variasi bentuk, frasa dan kalimat.
- Empat menu utama untuk Beranda, Belajar, Kamus dan Audio. Pilih bahasa dari bilah atas.
- Expert memberi enam pilihan dan Mahir empat. Pilihan diurutkan menurut tema, ragam, kemiripan susunan kata dan panjang. Sesi berisi hingga delapan pertanyaan. Jawaban salah dapat diulang.
- 181 rekaman dari Wikimedia Commons di 11 bahasa. Rekaman, suara perangkat dan simulasi diberi label terpisah. Belum ada rekaman penutur Wakatobi terverifikasi di katalog.
- Progres dan rekaman pribadi terpisah per perangkat. Web mengutamakan jaringan dan memuat audio saat diminta. Layanan pengenalan atau sintesis ucapan dapat menggunakan jaringan sesuai penyedia perangkat.

## Pengembangan

Gunakan Node 22 dan Python 3. Jalankan `npm test`, `npm run build`, lalu `npm run dev`. Cloudflare Pages menyajikan direktori `public` tanpa backend. Nama kunci penyimpanan lama tetap dipakai.

Android memakai Android Views dan Java. Baca [cara build dan menguji APK](android/README.md). APK pratinjau menggunakan kunci sementara. Gunakan kunci rilis yang dijaga pemilik untuk pembaruan jangka panjang.

## Referensi

- [Materi, atribusi dan lisensi](docs/DATA.md)
- [Audio dan persetujuan penutur](docs/AUDIO.md)
- [Desain dan aksesibilitas](docs/DESIGN.md)
