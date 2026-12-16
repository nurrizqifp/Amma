<div align="center">

# ☁️ Amma

### Jelajahi Negeri Awan, pelajari Juz Amma, dan dengarkan murotal — tanpa internet.

**Android 10+** · **Kotlin** · **Jetpack Compose** · **JVM 21** · **Offline-first** · **Bahasa Indonesia**

[📦 Unduh APK v1.1.1](https://github.com/nurrizqifp/Amma/releases/tag/v1.1.1) · [🚀 Menjalankan Proyek](#menjalankan-proyek) · [🏗️ Arsitektur](#arsitektur-dan-struktur) · [🧪 Pengujian](docs/TESTING.md) · [📚 Rujukan](docs/REFERENCES.md) · [🔎 Audit UX](docs/AUDIT.md)

</div>

---

## ✨ Galeri Tampilan (`v1.1.1`)

Seluruh tangkapan layar berikut diambil langsung dalam **mode offline** pada emulator `Pixel_8a` dengan antarmuka **chunky tactile** berbasis Amma Brand Kit.

### Beranda, Misi & Latihan

| Peta Negeri Awan | Atlas 9 Negeri | Detail Surah | Lengkapi Ayat Rumpang |
|:--:|:--:|:--:|:--:|
| <img src="docs/screenshots/08_map_negeri_awan.png" width="190" alt="Peta Negeri Awan dengan ikon tematik surah, StatChip XP/Streak, dan navigasi bawah 2 tab" /> | <img src="docs/screenshots/09_atlas_9_negeri.png" width="190" alt="Atlas 9 Negeri Juz Amma" /> | <img src="docs/screenshots/10_surah_detail.png" width="190" alt="Detail Surah An-Nas dengan 4 akses cepat dan panduan Nuri" /> | <img src="docs/screenshots/20_cloze_rumpang.png" width="190" alt="Latihan Lengkapi Ayat Rumpang untuk semua 564 ayat" /> |
| **Misi 1: Eksplorasi Gestur** | **Misi 2: Cerita & Ayat** | **Misi 3: Dengar Murotal** | **Misi 4: Susun Ayat** |
| <img src="docs/screenshots/11_mission_1_explore.png" width="190" alt="Misi eksplorasi drag-and-drop An-Nas" /> | <img src="docs/screenshots/12_mission_2_story.png" width="190" alt="Cerita visual pengantar ayat dan audio" /> | <img src="docs/screenshots/13_mission_3_listen.png" width="190" alt="Pemutar murotal ayat berantai di dalam misi" /> | <img src="docs/screenshots/14_mission_4_sort.png" width="190" alt="Susun urutan ayat dengan pratinjau audio" /> |
| **Misi 5: Ingat Lagi** | **Hadiah Kado** | **Lencana Terbuka** | **Level & Bonus Baru** |
| <img src="docs/screenshots/15_mission_5_review.png" width="190" alt="Kartu balik 3D murajaah ayat" /> | <img src="docs/screenshots/16_reward_gift.png" width="190" alt="Buka kado hadiah setelah misi selesai" /> | <img src="docs/screenshots/17_reward_badge.png" width="190" alt="Lencana An-Nas +30 XP (Langkah 1/2)" /> | <img src="docs/screenshots/18_reward_unlock_next.png" width="190" alt="Walkthrough level dan dekorasi baru terbuka (Langkah 2/2)" /> |
| **Kuis Makna** | **Mushaf 37 Surah** | **Baca & Dengar** | **Progres & 37 Lencana** |
| <img src="docs/screenshots/19_quiz_makna.png" width="190" alt="Kuis makna surah adaptif sesuai kelompok usia" /> | <img src="docs/screenshots/21_mushaf.png" width="190" alt="Daftar Mushaf dengan pencarian dan urutan 78-114 / 114-78" /> | <img src="docs/screenshots/22_reader.png" width="190" alt="Pembaca ayat Arab Amiri Quran, audio 1x/3x/5x, arti, dan bookmark" /> | <img src="docs/screenshots/25_progress_badges.png" width="190" alt="Statistik Streak/XP, koleksi 37 lencana, kelompok usia, dan Ulangi Tutorial" /> |

### Pulauku & Nuri

| Pulauku | Kamar Nuri |
|:--:|:--:|
| <img src="docs/screenshots/23_island_pulau.png" width="190" alt="Pulauku dengan drag-and-drop dekorasi Bunga dan Air Mancur" /> | <img src="docs/screenshots/24_island_nuri.png" width="190" alt="Kamar Nuri dengan interaksi usap/ketuk dan Mahkota" /> |

### Interactive Coach Marks (7 Langkah Tutorial Langsung)

| 1/7 · Dunia Petualangan | 2/7 · Level Surah | 3/7 · XP & Pencapaian | 7/7 · Mushaf & Perjalanan |
|:--:|:--:|:--:|:--:|
| <img src="docs/screenshots/01_coach_step1_map.png" width="190" alt="Coach Mark langkah 1/7 dengan spotlight swipe peta dan Nuri menyapa" /> | <img src="docs/screenshots/02_coach_step2_level.png" width="190" alt="Coach Mark langkah 2/7 dengan spotlight lingkaran pada An-Nas" /> | <img src="docs/screenshots/03_coach_step3_xp.png" width="190" alt="Coach Mark langkah 3/7 menyorot chip Streak dan XP" /> | <img src="docs/screenshots/07_coach_step7_mushaf.png" width="190" alt="Coach Mark langkah 7/7 menyorot tab Mushaf dengan Nuri merayakan" /> |

<details>
<summary>Lihat langkah Coach Marks 4/7 – 6/7</summary>

| 4/7 · Misi Aktif | 5/7 · Pulauku & Nuri | 6/7 · Atlas 9 Negeri |
|:--:|:--:|:--:|
| <img src="docs/screenshots/04_coach_step4_mission.png" width="190" alt="Coach Mark langkah 4/7 menyorot dock misi surah aktif" /> | <img src="docs/screenshots/05_coach_step5_island.png" width="190" alt="Coach Mark langkah 5/7 menyorot pintasan Pulauku" /> | <img src="docs/screenshots/06_coach_step6_atlas.png" width="190" alt="Coach Mark langkah 6/7 menyorot pemilih Atlas 9 Negeri" /> |

</details>

---

## 🌈 Fitur Utama

- **37 Surah Juz Amma & 564 Ayat**: lengkap dari An-Naba' (78) hingga An-Nas (114) menggunakan huruf Arab **Amiri Quran** (RTL) dan terjemahan Indonesia.
- **564 File Audio Murotal Lokal**: pemutaran per ayat atau berantai satu surah penuh (`1×`, `3×`, `5×`) melalui `QuranAudioPlayer` — berjalan **100% offline tanpa izin `INTERNET`**.
- **Interactive Coach Marks (Preferences DataStore)**: tutorial 7 langkah langsung di atas beranda aplikasi menggunakan Jetpack Compose `Canvas` (`BlendMode.Clear` + `CompositingStrategy.Offscreen`), gestur *swipe/tap* di dalam area spotlight, blokir sentuhan di luar spotlight, 4 pose maskot Nuri WebP (*waving, thinking, happy, celebrating*), resume langkah jika aplikasi ditutup, serta tombol **Ulangi Tutorial** di halaman Progres tanpa menghapus progres/XP.
- **Desain Chunky Tactile (Amma Brand Kit)**: komponen reusable (`AmmaChunkyButton`, `AmmaChunkyCard`, `AmmaIconButton`, `AmmaProgressBar`, `AmmaLevelNode`, `AmmaBadge`, `AmmaStatChip`, `AmmaTooltipCard`, `AmmaBottomNavigation`) dengan solid bottom shadow, border 2 dp, minimal target sentuh `≥ 48 dp`, tipografi **Nunito**, dan dukungan *Reduce Motion*.
- **Lengkapi Ayat Rumpang (564 Ayat)**: latihan interaktif *drag-and-drop* maupun *tap* untuk setiap ayat pada seluruh 37 surah, lengkap dengan tombol audio ayat dan petunjuk terjemahan.
- **Adaptasi Kelompok Usia (`AgeGroup`)**: profil **3–5 tahun**, **6–8 tahun**, dan **9–12 tahun** otomatis menyesuaikan jumlah opsi latihan (`2 / 3 / 4`), ukuran kartu/grid, radius *snap*, ukuran huruf Arab, dan petunjuk bantuan.
- **Pulauku, Nuri & Koleksi 37 Lencana**: medali tematik per ide utama surah (termasuk kaligrafi **الله** untuk Al-Ikhlas dan **الأعلى** untuk Al-A'la), *walkthrough* 2 langkah saat level/negeri baru terbuka, serta dekorasi interaktif Pulauku & Nuri.
- **Penyimpanan Lokal Aman**: progres belajar lama dipertahankan utuh di `SharedPreferences("awan")`, sementara status onboarding disimpan terpisah di Preferences DataStore (`amma_onboarding`).

> Gameplay menggunakan sembilan tipe mekanisme interaktif (`GameplayType`: `DRAG`, `UP`, `FIND`, `PAIR`, `TAP`, `MATCH`, `ORDER`, `SHAKE`, `SLIDE`) dengan tema kontekstual tiap surah. XP dan lencana mengukur aktivitas selesai, bukan validasi tajwid atau mutu hafalan. Narasi pengantar bukan tafsir Al-Qur'an.

---

## 🚀 Menjalankan Proyek

**Persyaratan:**
- **JDK 21** (diuji pada Eclipse Temurin OpenJDK `21.0.9`)
- Android Studio / Android Gradle Plugin `8.7.3` + Gradle `8.9`
- Android SDK `35` & Build Tools `35.0.0`
- Perangkat / emulator **Android 10 (API 29)** atau lebih tinggi

```bash
git clone https://github.com/nurrizqifp/Amma.git
cd Amma
./gradlew testDebugUnitTest assembleDebug
```

Di Windows PowerShell:

```powershell
$env:JAVA_HOME = "C:\Program Files\Eclipse Adoptium\jdk-21.0.9.10-hotspot"
$env:ANDROID_HOME = "$env:LOCALAPPDATA\Android\Sdk"
$env:PATH = "$env:JAVA_HOME\bin;$env:PATH"

.\gradlew.bat testDebugUnitTest assembleDebug
.\gradlew.bat assembleRelease
```

APK rilis bertanda tangan **v1.1.1** dapat diunduh langsung di [GitHub Releases](https://github.com/nurrizqifp/Amma/releases/tag/v1.1.1). Panduan signing lokal tersedia di [docs/RELEASE.md](docs/RELEASE.md).

---

## 🧭 Alur Pemakaian

1. Pada peluncuran pertama, **Coach Marks** memandu 7 bagian beranda secara interaktif (dapat digeser/ketuk langsung atau dilewati).
2. Dari tab **Jelajah**, pilih surah aktif di peta (atau ketuk nama negeri untuk membuka **Atlas 9 Negeri**) lalu tekan **Mulai** menuju **Detail Surah**.
3. Di **Detail Surah**, ketuk **Mulai Misi** untuk menempuh 5 langkah (*Main → Cerita → Dengar → Susun → Ingat*), atau akses langsung **Baca**, **Rumpang**, **Ingat Lagi**, dan **Kuis**.
4. Buka tab **Mushaf** kapan saja untuk mencari surah, mengganti urutan (`78–114` / `114–78`), membaca, memutar audio murotal, menandai (*bookmark*) ayat, atau berlatih **Ayat Rumpang**.
5. Ketuk avatar **Nuri** atau chip **Streak · XP** di bar atas untuk menghias **Pulauku**, melihat koleksi **37 Lencana**, memilih kelompok usia, atau menekan **Ulangi Tutorial**.

---

## 🏗️ Arsitektur dan Struktur

Proyek memakai **Single-Module Feature-Based MVVM + Unidirectional Data Flow** tanpa dependency berat (tanpa Hilt/Koin/Room/Retrofit):

| Lapisan / File | Tanggung jawab | Lokasi |
|---|---|---|
| Entry point tipis | Edge-to-edge, lifecycle audio stop, `setContent` | `app/src/main/java/id/amma/MainActivity.kt` |
| App & manual DI | `AmmaApplication`, `AppContainer`, root host `AmmaApp` | `app/src/main/java/id/amma/app/` |
| Design System | Token `Color`, `Typography`, `Shape`, `Spacing`, komponen chunky & `SurahEmblems` | `app/src/main/java/id/amma/core/designsystem/` |
| Audio | `QuranAudioPlayer` (`StateFlow<AudioPlaybackState>`, single `MediaPlayer`) | `app/src/main/java/id/amma/core/audio/QuranAudioPlayer.kt` |
| Navigasi | Typed `AmmaDestination` & `AppNavigator` | `app/src/main/java/id/amma/core/navigation/` |
| Domain | `Surah`, `Ayah`, `World`, `Quest`, `GameplayType`, `UserProgress`, `GamificationEngine` | `app/src/main/java/id/amma/domain/` |
| Data | `QuranAssetDataSource`, `WorldCatalogDataSource`, `UserPreferencesDataSource`, repository | `app/src/main/java/id/amma/data/` |
| Fitur UI | `explore`, `mission`, `gameplay`, `reader`, `island`, `collection`, `profile`, `reward`, `onboarding` | `app/src/main/java/id/amma/feature/` |
| Unit Test JVM | `GamificationEngineTest`, `AppNavigatorTest`, `QuranParserTest`, `OnboardingControllerTest` | `app/src/test/java/id/amma/` |
| Data & Audio | `book.json` (37 surah) + 564 file M4A (`ZIP_STORED`) | `app/src/main/assets/` |
| R8 & Resource | `proguard-rules.pro` (`minifyEnabled true`, `shrinkResources true`) + WebP & font lokal | `app/proguard-rules.pro`, `app/src/main/res/` |

---

## 🧪 Verifikasi & Rilis `v1.1.1`

```bash
./gradlew testDebugUnitTest
python check.py
python verify_apk.py Amma-v1.1.1.apk
```

- **Unit Test JVM**: **12/12 lulus** (`GamificationEngineTest` 6, `OnboardingControllerTest` 3, `AppNavigatorTest` 2, `QuranParserTest` 1).
- **Audio & Aset (`check.py` & `verify_apk.py`)**: seluruh 37 surah dan 564 berkas `.m4a` terdekode (`3362.5 s`), tersimpan tanpa kompresi ZIP, dan **izin `INTERNET` tidak ada**.
- **Metrik APK Rilis (`Amma-v1.1.1.apk`)**:
  - `applicationId`: `id.amma.negeriawan` (`versionCode 3`, `versionName 1.1.1`)
  - Tanda tangan: **APK Signature Scheme v2** (`apksigner verify` PASS)
  - Ukuran APK: **`22.520.618` bytes** (~21,48 MB)
  - SHA-256: `01e32981c3cbfabfdd547145d1b293cf164a9e6b11ec7052602f57b145b55952`

Laporan rinci tersedia di [docs/TESTING.md](docs/TESTING.md).

---

## 🎨 Desain dan Atribusi

Rancangan mengacu pada [Figma Amma](https://www.figma.com/design/Fgr1ZvSoC9fRdRjKWgwojy?node-id=2-1622) serta kajian UX anak, ilmu kognitif, dan gamifikasi pada [docs/REFERENCES.md](docs/REFERENCES.md) dan [docs/AUDIT.md](docs/AUDIT.md). Aset grafis dikemas lokal sebagai WebP; lisensi teks Arab, terjemahan, audio, dan font **Nunito / Amiri Quran** tercantum pada `app/src/main/assets/Sumber.txt`, `Amiri-OFL.txt`, dan `Nunito-OFL.txt`.

> Sebelum distribusi publik luas, verifikasi ulang izin distribusi audio/ilustrasi dan lakukan peninjauan materi bersama pengajar Al-Qur'an.

---

## 📋 Status

**`v1.1.1` — rilis APK bertanda tangan & ter-minify (R8).** Seluruh unit test JVM dan uji visual/fungsional offline (onboarding Coach Marks DataStore, seluruh alur misi, Lengkapi Ayat Rumpang, Mushaf, Reader audio/bookmark, Pulauku, serta Progres/Lencana) lulus diverifikasi pada `Pixel_8a`. Riwayat perubahan tercatat di [CHANGELOG.md](CHANGELOG.md).
