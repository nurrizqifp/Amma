# Changelog

## v1.1.0 — 16 Desember 2026

- Perombakan arsitektur UI/UX dan navigasi (`Theme.kt`, `Icons.kt`, `Components.kt`, `AudioController.kt`, `AppState.kt`, serta layar modular untuk Peta, Mushaf, Detail Surah, Misi, Pulau, dan Progres).
- Penyederhanaan menjadi 4 tab utama (Jelajah, Mushaf, Pulau, Progres) dengan ikon vektor konsisten tanpa emoji pada navigasi.
- Perbaikan alur misi 5 langkah yang jelas (Eksplorasi → Makna → Dengar → Susun Ayat → Murajaah) beserta progress bar, back stack nyata, dan tombol keluar misi yang konsisten.
- Perbaikan bug logika: swipe peta dunia tidak lagi menimpa surah aktif, kontrol jeda/lanjut audio berfungsi penuh, status bookmark reaktif, serta perbaikan mini-game (`order`, `shake`, `match`, `sort`, dan dekorasi Pulauku tanpa popup drag yang meleset).
- Mushaf mendukung pencarian surah, pengurutan Mushaf (78–114) atau Terpendek (114–78), pintasan Lanjutkan Bacaan, pengatur ukuran huruf Arab, dan toggle terjemahan.

## v1.0.0 — 16 Desember 2026

- Aplikasi Android offline berbasis Kotlin dan Jetpack Compose.
- Atlas Juz Amma: 37 surah dan 564 audio ayat lokal.
- Negeri Awan, layar misi, gestur permainan, dan halaman baca/dengar.
- Progres tersimpan di perangkat tanpa akun.
- Android 10+; konfigurasi release menggunakan R8 minify dan resource shrinking.

> Ini build pengujian, belum dinyatakan lulus pengujian menyeluruh di perangkat fisik.
