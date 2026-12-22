# Data dan atribusi

## Materi yang dibundel

- `public/data/lessons.js`: materi awal original yang disusun untuk DarfinLingo; perlu tinjauan penutur/pengajar, belum merupakan kurikulum lengkap.
- `public/data/nusax.json`: subset terpilih dari [NusaX-MT test.csv](https://github.com/IndoNLP/nusax/blob/main/datasets/mt/test.csv), 30 baris dan 11 bahasa non-Indonesia (330 pasangan). ID mencatat split dan indeks baris asli (0-based). Hanya whitespace luar dinormalisasi. Data sumber menggunakan CC BY-SA sebagaimana [README NusaX](https://github.com/IndoNLP/nusax#license); pemilihan subset tetap CC BY-SA. Data disajikan sebagai kalimat konteks, bukan pengajaran kosakata frekuensi. Materi asli tidak berasal dari korpus ini.
- Sitasi: Winata, Genta Indra, et al. (2023). *NusaX: Multilingual Parallel Sentiment Dataset for 10 Indonesian Local Languages*. Proceedings of EACL 2023, 815–834. https://aclanthology.org/2023.eacl-main.57/
- Sumber commit/blob dari GitHub: NusaX dataset test.csv di branch main. Rekonstruksi: unduh CSV dari tautan di atas lalu `python3 scripts/prepare-data.py path/to/test.csv`.

## Pipeline tambahan, belum dibundel

- [Tatoeba](https://tatoeba.org/en/downloads): unduh dan ekstrak sentences_detailed.csv dan links.csv (TSV). Atribusi individual berdasarkan ID dan nama pengguna, lisensi teks CC BY 2.0 FR atau CC0 sesuai metadata; audio memiliki lisensi berbeda, jangan bundel tanpa pengecekan.
- [Kaikki / Wiktionary](https://kaikki.org/idwiktionary/rawdata.html): unduh JSONL hasil ekstraksi Wiktionary bahasa Indonesia. Periksa atribusi dan lisensi sumber pada setiap materi.
- Wakatobi: terus perluas data berdasarkan izin dan tinjauan penutur empat dialek; jangan menyalin kamus resmi tanpa lisensi eksplisit.

Contoh: `python3 scripts/import-resources.py --sentences sentences_detailed.csv --links links.csv --kaikki idwiktionary.jsonl.gz --out review-candidates.json`. Hasil berstatus review dan tidak dibaca aplikasi; perlu review manual sebelum publikasi.

## Version 2: research vocabulary and Wakatobi

- [ABVD — Austronesian Basic Vocabulary Database](https://github.com/lexibank/abvd), Greenhill, S. J., Blust, R. and Gray, R. D. (2008), *The Austronesian Basic Vocabulary Database: From Bioinformatics to Lexomics*, Evolutionary Bioinformatics 4, 271–283, [DOI](https://doi.org/10.4137/EBO.S893). Dataset CC BY 4.0. 4,234 selected lexical records; original forms and source annotations retained, with Indonesian glosses and thematic categories adapted by DarfinLingo. Excludes blank, flagged and uncertain entries; variants are distinct records, not unique concepts. Per-list attribution is in `public/data/lexicon-sources.json` and in the application.
- [ASJP — Automated Similarity Judgment Program](https://github.com/lexibank/asjp), CC BY 4.0. 84 lexical records in the North/South Tukang Besi lists; includes source notation and segmented phonetic data, not locally standardized spelling. ASJP lists: [Northern](https://asjp.clld.org/languages/TUKANG_BESI_NORTHERN), [Southern](https://asjp.clld.org/languages/TUKANG_BESI_SOUTHERN). Source contributors Mark Donohue and Viveka Velupillai. Adaptation: Indonesian glosses and themes.
- Wakatobi: 216 Popalia–Binongko entries from Jim Collins (personal communication, 2005, ABVD 112) + 84 ASJP records. North generally covers Wangi-Wangi/Kaledupa, South Tomia/Binongko; these sources are NOT a separately elicited four-island dialect corpus. Do not attribute individual northern words to Wanci or Kaledupa with certainty. [Official illustrated Wakatobi dictionary](https://slide.kemendikdasmen.go.id/kamusbergambar-wakatobi) is linked as reference, not copied as its redistribution license has not been independently established. Audio by verified local speakers is not included.
- [CC BY 4.0 license](https://creativecommons.org/licenses/by/4.0/): attribution and disclosure of adaptation. The downloadable research JSON files retain source terms, original glosses, annotations where available, and mapping to source metadata. DarfinLingo is not endorsed by the data contributors.
- International expansions: 12 languages × 62 originally compiled vocabulary items and 32 phrases per language. Where useful words include script, romanization and grammatical articles. Some translations vary by region, register and grammatical context; examples are draft material.
- Reproduction: `python scripts/prepare-lexicon.py /path/to/source-data`; input ABVD `raw/ID.xml`, `cldf/parameters.csv`, ASJP `cldf/forms.csv` filtered to rows beginning with `TUKANG_BESI_NORTHERN` or `TUKANG_BESI_SOUTHERN` (without header) and ASJP `cldf/parameters.csv` (asjp-parameters.csv). See script mapping IDs. ASJP forms blob SHA: fdbf78a6b8a336585b48461b40c2fe9836fa221a. IDs for existing material remain unchanged; local storage key remains unchanged.

## Tambahan versi 4

- [NusaX Lexicon](https://github.com/IndoNLP/nusax/tree/main/datasets/lexicon), Winata dkk. (2023), CC BY-SA sesuai repositori. Sebanyak 4.443 pasangan dipilih dari sepuluh bahasa daerah. Tema pilihan dikelompokkan lebih dulu, lalu sisa konsep NusaX Lexicon ditambahkan sekali per konsep di bawah "Kosakata umum". Kosakata disaring untuk mengurangi pengulangan terhadap data riset. ID baris sumber tetap disimpan. Jalankan `python3 scripts/expand-lexicon.py /path/to/nusax/datasets/lexicon`. Adaptasi ini tetap CC BY-SA.
- `public/data/advanced.js` menambahkan 360 contoh yang disusun untuk 12 bahasa, mencakup jadwal, perjalanan, posisi dan keputusan. Perbedaan ragam atau konteks bisa memengaruhi makna. Tinjauan penutur tetap diperlukan.
- Soal kalimat memakai adaptasi CC BY-SA dari 30 kalimat Indonesia NusaX-MT untuk membentuk pilihan jawaban. Pilihan pengecoh tidak ditambahkan sebagai kosakata.
