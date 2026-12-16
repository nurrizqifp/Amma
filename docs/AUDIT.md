# Audit UI/UX, User Flow & Game Edukasi Anak — Amma

Audit ini mengevaluasi seluruh alur pengguna (*user flow*), ergonomi sentuh mobile, bahasa antarmuka, dan mekanika permainan di **Amma** menggunakan rujukan ilmiah pada [REFERENCES.md](REFERENCES.md).

---

## 1. Matriks Temuan Audit & Perbaikan (Sebelum → Sesudah)

| Kode | Rujukan Ilmiah Utama | Temuan Audit (Sebelum) | Perbaikan Implementasi (Sesudah) |
|---|---|---|---|
| **A1** | Nielsen Norman Group (*UX Design for Children 3–12*) | Anak langsung masuk ke layar Peta tanpa pengenalan karakter, cara pakai 2 menu, maupun penyesuaian usia. | **Onboarding 3 langkah interaktif** oleh Nuri (`OnboardingScreen.kt`): sapaan → pilih rentang usia (`3–5`, `6–8`, `9–12`) → pengenalan 2 menu utama (**Jelajah** & **Mushaf**). |
| **A2** | *Adaptive Scaffolding RCT* (2024, DOI `10.1007/s12909-024-05698-z`) | Pengguna baru belum memiliki pemandu langkah-demi-langkah di Peta, Detail Surah, Pulauku, maupun Lengkapi Ayat Rumpang. | Menambahkan **`NuriStepGuideCard`** (`GuideCoach.kt`) kontekstual dengan navigasi 1–3 langkah (*Lewati* / *Lanjut* / *Paham!*) yang muncul sekali di layar kunci dan dapat diulang dari **Progres → Ulangi Panduan Nuri**. |
| **A3** | Sailer & Homner (2020, DOI `10.1007/s10648-019-09498-w`) | Setelah menyelesaikan misi, kartu hadiah hanya menampilkan lencana lalu selesai; saat level baru atau negeri baru terbuka tidak ada pemandu lanjutan. | **Unlock Walkthrough 2 langkah** di `RewardScreen` (*Langkah 1/2 Lencana → Langkah 2/2 Level & bonus terbuka*) + **`NuriUnlockBanner`** di Peta yang menuntun langsung ke surah baru. |
| **A4** | Vatavu dkk. (2015, DOI `10.1016/j.ijhcs.2014.10.007`) & NN/g *Age Segmentation* | Tingkat kesulitan mini-game (*Cloze*, *Quiz*, *Sort*, *Find*, *Memory*, ukuran seret, dan *snap radius*) seragam untuk semua umur. | **`AgeGroup` adaptif** (lihat Tabel 2): otomatis menyesuaikan jumlah pilihan jawaban, ukuran grid, ukuran elemen seret, toleransi *snap*, ukuran huruf Arab, dan bantuan arti/ikon. |
| **A5** | Material Design 3 & Android Accessibility (`48×48 dp`) | Beberapa tombol kompak berukuran `38–42 dp` (avatar Nuri bar atas Peta `40 dp`, tombol audio/bookmark `42 dp`, audio Cloze `38 dp`, tombol Rumpang/chip pembaca). | Seluruh kontrol interaktif utama ditingkatkan memenuhi standar sentuh minimal **`≥ 48 dp`** (`size(48.dp)` / `heightIn(min = 48.dp)`). |
| **A6** | Mayer (*Cognitive Theory of Multimedia Learning*, 2022) & *Dual-Coding* | Beberapa label masih beristilah kaku/dewasa (*Murajaah*, *Eksplorasi*, *terkunci*, kuis tanpa petunjuk visual untuk balita). | Disederhanakan ke bahasa ringan ramah anak (**Main**, **Cerita**, **Dengar**, **Susun**, **Ingat Lagi**, *"belum terbuka"*), serta menampilkan medali *main idea* di **Kuis Makna** untuk usia `3–8`. |
| **A7** | Roediger & Karpicke (2006/2008) & *Quran Gamification Studies* | Latihan *retrieval practice* sudah hadir di Rumpang, Susun, Ingat Lagi, Kuis, namun belum terhubung ke profil usia anak. | Seluruh latihan *active recall* (**Lengkapi Ayat Rumpang** untuk 564 ayat, **Susun Ayat**, **Ingat Lagi**, **Kuis Makna**) tersinkronisasi dengan `AgeGroup` dan dipandu Nuri. |

---

## 2. Matriks Adaptasi Usia (`AgeGroup`)

| Parameter Permainan & UI | `3–5 thn` (`KECIL`) | `6–8 thn` (`TUMBUH`) | `9–12 thn` (`MANDIRI`) | Sumber Implementasi |
|---|---|---|---|---|
| Pilihan **Ayat Rumpang** | 2 kata besar (`72 dp`, `26 sp`) | 3 kata (`64 dp`, `24 sp`) | 4 kata (`64 dp`, `24 sp`) | [ClozeScreen.kt](../app/src/main/java/id/amma/ClozeScreen.kt) |
| Bantuan **Arti** di Ayat Rumpang | Aktif otomatis | Opsional (ketuk *Arti*) | Opsional (ketuk *Arti*) | [ClozeScreen.kt](../app/src/main/java/id/amma/ClozeScreen.kt) |
| Pilihan **Kuis Makna** + ikon | 2 pilihan + ikon surah | 3 pilihan + ikon surah | 4 pilihan tanpa bantuan | [SurahDetailScreen.kt](../app/src/main/java/id/amma/SurahDetailScreen.kt) |
| Grid **Cari Gambar** (`find`) | 2×2 (4 kartu) | 3×2 (6 kartu) | 3×3 (9 kartu) | [MiniGames.kt](../app/src/main/java/id/amma/MiniGames.kt) |
| Pasangan **Memory** (`match`) | 2 pasang (4 kartu) | 3 pasang (6 kartu) | 3 pasang (6 kartu) | [MiniGames.kt](../app/src/main/java/id/amma/MiniGames.kt) |
| Ukuran & toleransi **Snap Drag** | `84 dp` · `1,35×` radius | `76 dp` · `1,12×` radius | `70 dp` · `1,0×` radius | [MiniGames.kt](../app/src/main/java/id/amma/MiniGames.kt), [ClozeScreen.kt](../app/src/main/java/id/amma/ClozeScreen.kt) |
| Jumlah **Urutkan Ayat** | 2 ayat | 3 ayat | 4 ayat | [MissionScreens.kt](../app/src/main/java/id/amma/MissionScreens.kt) |
| Ukuran huruf Arab default | `34 sp` | `30 sp` | `28 sp` | [AppState.kt](../app/src/main/java/id/amma/AppState.kt) |

Pengaturan usia tersimpan lokal di `SharedPreferences("awan")` dan dapat diganti kapan saja di **Progres → Usia & Panduan**, berdampingan dengan tombol **Ulangi Panduan Nuri**.

---

## 3. Prinsip Antarmuka yang Dipertahankan
- **Maksimal 2 tab bawah** (**Jelajah**, **Mushaf**) dan **maksimal 2 tombol aksi** di bagian bawah tiap layar (*less is more, less text is more*).
- **100% offline & bebas iklan/internet:** terverifikasi tanpa izin `android.permission.INTERNET`, seluruh 37 surah & 564 audio `.m4a` terbungkus utuh di APK.
