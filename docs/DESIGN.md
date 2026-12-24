# Identitas visual dan UX DarfinLingo

## Identitas
Nama resmi DarfinLingo, mascot Wowo, kodok hijau ber-headphone. Nama Piko adalah historis. URL dan repo memakai darfin-bahasa demi kompatibilitas. Identitas dibuat sendiri, tidak menyalin mascot maupun desain aplikasi kompetitor secara identik. Warna utama hijau gelap/emerald, mint, lime lembut dan putih/off-white, foreground hijau gelap untuk kontras. Gunakan amber/biru seperlunya untuk stat/action dan merah untuk feedback salah/error; jangan mengandalkan warna saja. Aset SVG Wowo serta icon PNG/SVG maskable/192/512 dan native drawable harus konsisten.

## Navigasi dan layout
- Learner hanya 4 menu utama: Beranda, Belajar, Kamus, Audio. Ganti bahasa di header; settings/sumber, update dan progres sebagai akses sekunder. Jangan menambah menu admin atau tombol rekaman di learner.
- Desktop sidebar dan topbar, mobile bottom nav, header sticky, safe area. Android native bottom navigation icon+label selected, bukan 4 tombol teks besar. Pakai line icons konsisten, baseline vertikal dan label terbaca.
- Beranda tampilkan kelas aktif, CTA mulai belajar, stat dan latihan cepat. Kelas dan hasil kamus tidak overload decoration. Mahir 4/Expert 6, typed answer untuk recall, listening sesuai materi.
- Kontrol playback icon-only sekitar 44–48, with-text tombol fleksibel; 0,75× terpisah. Versi 4.7 membedakan lebar supaya teks tidak bertumpuk. Kredit “Suara oleh …” tampil kecil dengan warna legible pada audio Studio daerah; label source eksternal terpisah.
- Studio visual senada: form identitas dan penutur satu kali, kategori, search/filter, draf status, record/play/stop, publish confirmation. Di mobile stack form dan grid tombol (target >=44 px), hindari teks kecil pada input karena keyboard zoom Safari. Nama penutur sebelum mic, jelas apa yang menjadi publik. Tidak ada tombol signup setelah akun diaktifkan.
- PWA iOS glass/blur di installed state sesuai CSS dan dukungan browser, bukan meniru UI iOS proprietary. Native SwiftUI archive bukan bukti interface iPhone production.

## Motion Wowo
Aset lokal frog.svg/wowo-think/listen/happy/sad/combo/finish.svg dan padanan PNG native. Saat soal tampil berpikir, putar audio mendengarkan, benar melompat/celebrate, salah ekspresi sedih yang menyemangati, combo tiga jawaban dan selesai sesi. Feedback teks tetap tampil sehingga penutur low vision/motion sensitive dapat memahami. Prioritaskan smooth transform/opacity, hindari animasi berat berulang yang mengganggu latihan. Android honors ValueAnimator.areAnimatorsEnabled, web prefers-reduced-motion. CTA tidak tertahan oleh animasi; cancel/stop dapat bekerja ketika upload/download berlangsung.

## Standard review
Grid konsisten, text wrap untuk bahasa variatif, cukup ruang Arabic/kanji, RTL pada term bila perlu, hit target 44–48 px/dp, jangan mengandalkan emoji/icon font eksternal. Focus visible, accessible labels, keyboard, dialog modal menahan focus, disabled state saat loading, status dan error informatif, konfirmasi keluar sesi tidak menghapus XP yang sudah diterima. Dark web, font scaling Android, compact screen, safe area iOS, rotation. Gunakan glass/blur secukupnya agar tetap terbaca. Desain hanya diklaim diverifikasi pada ukuran/perangkat yang sebenarnya diuji.

## Checklist perubahan UI
- [ ] Halaman kecil/desktop tidak overflow, icon+label tidak bertumpuk.
- [ ] Menjawab, playback, nav, back dan stop bisa dilakukan tanpa delay animasi.
- [ ] Tidak ada fitur recording learner, signup admin atau link IPA.
- [ ] Kredit speaker, dialek dan lisensi benar.
- [ ] Failure jaringan, empty state dan long text tertangani.
- [ ] Perubahan visual native dan web diuji masing-masing.
