# Data dan atribusi

## Materi yang dibundel

- `public/data/lessons.js`: materi awal original yang disusun untuk Darfin Bahasa; perlu tinjauan penutur/pengajar, belum merupakan kurikulum lengkap.
- `public/data/nusax.json`: subset terpilih dari [NusaX-MT test.csv](https://github.com/IndoNLP/nusax/blob/main/datasets/mt/test.csv), 30 baris dan 11 bahasa non-Indonesia (330 pasangan). ID mencatat split dan indeks baris asli (0-based). Hanya whitespace luar dinormalisasi. Data sumber menggunakan CC BY-SA sebagaimana [README NusaX](https://github.com/IndoNLP/nusax#license); pemilihan subset tetap CC BY-SA. Data disajikan sebagai kalimat konteks, bukan pengajaran kosakata frekuensi. Materi asli tidak berasal dari korpus ini.
- Sitasi: Winata, Genta Indra, et al. (2023). *NusaX: Multilingual Parallel Sentiment Dataset for 10 Indonesian Local Languages*. Proceedings of EACL 2023, 815–834. https://aclanthology.org/2023.eacl-main.57/
- Sumber commit/blob dari GitHub: NusaX dataset test.csv di branch main. Rekonstruksi: unduh CSV dari tautan di atas lalu `python3 scripts/prepare-data.py path/to/test.csv`.

## Pipeline perluasan, tidak dibundel di versi awal

- [Tatoeba](https://tatoeba.org/en/downloads): unduh dan ekstrak sentences_detailed.csv dan links.csv (TSV). Atribusi individual berdasarkan ID dan nama pengguna, lisensi teks CC BY 2.0 FR atau CC0 sesuai metadata; audio memiliki lisensi berbeda, jangan bundel tanpa pengecekan.
- [Kaikki / Wiktionary](https://kaikki.org/idwiktionary/rawdata.html): unduh JSONL hasil ekstraksi Wiktionary bahasa Indonesia. Periksa atribusi dan lisensi sumber pada setiap materi.
- Wakatobi: pilih dialek, sumber berizin, persetujuan penutur dan validasi terjemahan. Jangan gunakan terjemahan buatan tanpa verifikasi.

Contoh: `python3 scripts/import-resources.py --sentences sentences_detailed.csv --links links.csv --kaikki idwiktionary.jsonl.gz --out review-candidates.json`. Hasil berstatus review dan tidak dibaca aplikasi; perlu review manual sebelum publikasi.
