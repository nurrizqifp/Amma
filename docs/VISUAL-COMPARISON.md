# Perbandingan Visual Before & After — Amma v1.2.0

Dokumen ini merangkum peningkatan visual, keterbacaan teks Arab, ergonomi ibu jari (*thumb-zone*), dan pengintegrasian aset karakter antara baseline v1.1.x (`before`) dan **v1.2.0 build 9** (`docs/screenshots/`).

---

## 1. Perbaikan Aset Transparan & Penghapusan Latar Kotak (`tools/polish_assets.py`)

Pada versi sebelumnya, 15 aset karakter dan item masih memiliki latar solid persegi atau halo putih di sekitar tepi bulu/objek (terlihat jelas di kartu Nuri & Pulauku). Pada v1.2.0:
- `nuri.webp` diregenerasi menjadi kanvas transparan `400×400` dengan pemisahan foreground bersih dan pelurusan warna tepi (*edge decontamination*).
- 14 aset foreground & item (`rabbit`, `royal`, `happy`, `nuri_waving`, `nuri_happy`, `nuri_thinking`, `nuri_celebrating`, `gift`, `crown`, `trophy`, `flowers`, `fountain`, `plant`, `water`) diproses menggunakan *studio LAB flood-fill + feathering* yang menjaga kebersihan piksel di latar putih, biru langit, maupun navy.

| Aspek | Sebelum (v1.1.x) | Sesudah (v1.2.0) |
|---|---|---|
| **Halaman Pulauku & Nuri** | Latar kotak ungu solid memotong kartu Nuri; ikon mahkota/dekorasi memiliki bingkai persegi (`24_island_nuri`). Switcher `Pulau`/`Nuri` berada di bagian atas layar. | Karakter Nuri & item menyatu mulus berlatar transparan tanpa halo. Switcher dipindahkan ke **dock bawah** yang mudah dijangkau ibu jari ([16_island_pulau.png](screenshots/16_island_pulau.png), [17_island_nuri.png](screenshots/17_island_nuri.png)). |
| **Nuri sebagai Pendamping Aktif** | Gambar Nuri statis berulang di berbagai tempat tanpa konteks suara. | Terintegrasi pada `NuriCompanionBar` dengan tombol putar suara TTS, animasi reaksi halus, dan tidak menghalangi teks ayat atau arena tulis/gambar. |

---

## 2. Perbaikan Keterbacaan Harakat & Arab RTL

| Komponen | Sebelum (v1.1.x) | Sesudah (v1.2.0) |
|---|---|---|
| **Kenali Harakat (`HarakatMatch`)** | Tinggi kartu tetap (`138.dp`) + `.clip(TileShape)` dan *line-height* standar sering memotong tanda baca di atas/bawah huruf (seperti *Fathah*, *Dammah*, atau titik *Ba*). | Tinggi minimum adaptif (`176.dp`), `ArabText` menggunakan `lineHeight = fontSizeSp * 2.55f`, `includeFontPadding = false`, `LineHeightStyle.Trim.None`. Diuji bersih pada skala normal ([10_kenali_harakat.png](screenshots/10_kenali_harakat.png)), **skala aksesibilitas `1.3×`** ([11_kenali_harakat_large_font.png](screenshots/11_kenali_harakat_large_font.png)), dan **Arab RTL** ([22_arabic_rtl_harakat.png](screenshots/22_arabic_rtl_harakat.png)). |
| **Detail Surah & Mushaf** | Navigasi ke Mushaf kurang ringkas saat berada di pembacaan ayat, dan detail surah memakai tata letak linier dengan 4 ubin sekunder. | **Detail Surah Non-Linear**: menampilkan ketujuh aktivitas dengan status & penanda rekomendasi Nuri serta 2 tombol utama di dock bawah ([07_surah_detail_hub.png](screenshots/07_surah_detail_hub.png)). **Reader Mushaf** memiliki bar kontrol bawah tetap (*Putar, Ulang, Arti, Ukuran Huruf*) dengan ikon vektor yang jelas ([09_mushaf_reader.png](screenshots/09_mushaf_reader.png)). |

---

## 3. Tata Letak Gameplay, Ergonomi & Coach Marks

| Fitur | Sebelum (v1.1.x) | Sesudah (v1.2.0) |
|---|---|---|
| **Coach Mark Langkah 1 (Peta)** | Indikator tangan pada peta belum selaras dengan arah gestur *pager*. | Animasi tangan bergerak **horizontal** secara jelas memandu geser antar-negeri ([04_coach_step1_map.png](screenshots/04_coach_step1_map.png)), disusul spotlight nodus level ([05_coach_step2_level.png](screenshots/05_coach_step2_level.png)). |
| **Menulis (`4. Menulis`)** | Kanvas melebar bebas & validasi belum ketat terhadap sentuhan titik tunggal. | Kanvas rasio **1:1**, pratinjau lintasan hidup, 4 tingkat bantuan (*Guided* → *Mandiri*), tanpa tombol lewati instan ([13_menulis_writing.png](screenshots/13_menulis_writing.png)). |
| **Menggambar (`6. Menggambar`)** | Kanvas umum tanpa tema spesifik per surah. | **37 siluet tematik surah** (mis. perisai An-Nas), bar warna/kuas/undo/redo kompak di bawah kanvas, dan validasi cakupan bentuk ([14_menggambar_thematic.png](screenshots/14_menggambar_thematic.png)). |
| **Tantangan (`7. Tantangan`)** | Pengulangan kuis pilihan kata pasif & kartu balik sederhana (*Ingat Lagi*). | **Active Recall** interaktif mencocokkan suara murotal dengan potongan ayat ([15_tantangan_active_recall.png](screenshots/15_tantangan_active_recall.png)), terhubung dengan alur Rumpang ([12_rumpang_cloze.png](screenshots/12_rumpang_cloze.png)). |

---

## 4. Ringkasan Tangkapan Layar Verifikasi (`Pixel_8a`)

| Layar | Berkas | Layar | Berkas |
|---|---|---|---|
| Pemilih Bahasa | [01_language_picker.png](screenshots/01_language_picker.png) | Onboarding Nuri | [03_onboarding_costume.png](screenshots/03_onboarding_costume.png) |
| Peta Negeri Awan | [06_map_negeri_awan.png](screenshots/06_map_negeri_awan.png) | Daftar Mushaf | [08_mushaf_list.png](screenshots/08_mushaf_list.png) |
| Progres & Target | [18_profile_progress.png](screenshots/18_profile_progress.png) | Studio Nuri | [19_studio_nuri.png](screenshots/19_studio_nuri.png) |
| Peta Arab RTL | [20_arabic_rtl_map.png](screenshots/20_arabic_rtl_map.png) | Detail Surah RTL | [21_arabic_rtl_detail.png](screenshots/21_arabic_rtl_detail.png) |
