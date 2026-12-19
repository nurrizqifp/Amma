# Arsitektur Amma — v1.2.0 (build 9)

Aplikasi Android **Amma** (`id.amma.negeriawan`) menggunakan arsitektur **Feature-Based MVVM dengan Unidirectional Data Flow (UDF)** dalam single Gradle module (`app`), berjalan **100% offline** tanpa `android.permission.INTERNET` maupun dependensi DI/jaringan berat.

---

## 1. Lapisan & Paket Utama (`app/src/main/java/id/amma/`)

| Lapisan | Paket | Tanggung Jawab |
|---|---|---|
| Entry & DI Manual | `id.amma`, `app/` | `MainActivity` (thin host edge-to-edge & locale RTL), `AmmaApplication`, `AppContainer` (manual DI), `AmmaApp` (root Compose host + onboarding/coach mark overlay + modal reward). |
| Design System & Core UI | `core/designsystem/` | Token Brand Kit (`Color.kt`, `Typography.kt`, `Shape.kt`, `Spacing.kt`, `Theme.kt`), ikon vektor (`Icons.kt`), komponen taktil (`AmmaChunkyCard`, `AmmaChunkyButton`, `AmmaIconButton`, `AmmaBottomNavigation`, `ArabText`), `Motion.kt` (menghormati `ReduceMotion`), dan `SurahEmblems.kt`. |
| Audio & Feedback | `core/audio/`, `core/feedback/` | `QuranAudioPlayer` (564 `.m4a` murotal lokal), `AudioCoordinator` (satu instance `TextToSpeech` + `AudioFocusRequest` + pencegahan tabrakan murotal/TTS/mic), `Feedback` (`SoundPool` 12 SFX yang dimuat async via `Dispatchers.IO`), dan `OfflinePrompt` (helper `RecognizerIntent` & panduan suara). |
| Lokalisasi | `core/locale/` | `AppLocale` (`id`, `en`, `zh`, `ar` RTL) dan `LanguagePicker`, membaca kamus `ui_languages.json` (465 entri) dan `meaning_*.json` (37 surah / 564 ayat per bahasa). |
| Navigasi | `core/navigation/` | `AmmaDestination` (typed sealed routes: `Tab`, `WorldAtlas`, `Island`, `Progress`, `Studio`, `SurahDetail`, `Mission`, `Reader`, `Cloze`, `Quiz`, `Reward`) dan `AppNavigator` dengan 7 `MissionStep`. |
| Data & Persistensi | `data/local/`, `data/repository/` | `QuranAssetDataSource`, `WorldCatalogDataSource`, `UserPreferencesDataSource` (`SharedPreferences("awan")`), `FeedbackSettings`, `SurahRepository`, `ProgressRepository`. |
| Domain & Validasi Native | `domain/`, `domain/model/` | `SurahModels`, `UserProgress` (`SurahLearningProgress`, `ActivityState`), `MissionJourney`, `GamificationEngine`, `AdaptiveCloze`, `WritingCurriculum`, `WritingValidation` (`WritingValidator`), `DrawingCurriculum` (`DrawingValidator`), `GestureTraining`, `GuidanceEngine`. |
| Fitur UI | `feature/*` | `explore`, `mission`, `reader`, `gameplay` (+ `gameplay/gesture`), `nuri`, `onboarding`, `island`, `collection`, `profile`, `reward`. |

---

## 2. Alur Belajar & Fitur v1.2.0

### 2.1 Perjalanan Belajar 7 Langkah (`MissionStep`)
Urutan yang direkomendasikan di `SurahDetailScreen` dan `MissionScreen`:

1. **`EXPLORE` (`1. Jelajah`)**: Tantangan *scratch cloud* (`GestureActivity.SCRATCH`) + kartu cerita visual surah & tombol audio ayat pilihan.
2. **`LISTEN` (`2. Dengar`)**: *Kenali Harakat* (`GestureActivity.HARAKAT`, plus `RHYTHM` untuk usia 4–6) dilanjutkan pembacaan ayat pada `ReaderContent`.
3. **`CLOZE` (`3. Rumpang`)**: `ClozeScreen` adaptif di 564 ayat (*drag-and-drop* / *tap*, mode harakat/akhir ayat/sambung kata sesuai usia).
4. **`WRITE` (`4. Menulis`)**: `WritingScreen` berbasis `WritingCurriculum` (huruf tunggal → huruf bersambung → kata kunci surah) dengan kanvas 1:1 dan validasi geometri `WritingValidator`.
5. **`SORT` (`5. Susun`)**: *Fling* pengantar (usia 6+) dan menyusun potongan ayat berurutan dengan pratinjau audio.
6. **`DRAW` (`6. Menggambar`)**: `CreativeCanvas` dengan 37 tema siluet surah (`DrawingCurriculum`) dan validasi keterlibatan bermakna (`DrawingValidator`).
7. **`QUIZ` (`7. Tantangan`)**: `QuizScreen` dengan mode **Active Recall** (mencocokkan suara ayat, melanjutkan ayat, dan makna surah) + `ROTATE` untuk usia 9+.

### 2.2 Progresi Non-Linear (`SurahLearningProgress`)
- Begitu surah terbuka (`surahIndex <= completedCount`), **seluruh 7 aktivitas langsung dapat dipilih** di `SurahDetailScreen`.
- Setiap aktivitas menyimpan status (`LOCKED`, `UNLOCKED`, `IN_PROGRESS`, `COMPLETED`, `MASTERED`) pada `SurahLearningProgress`.
- Menyelesaikan aktivitas memperbarui `slp_<index>` secara atomik, menjaga aturan **tidak ada XP ganda saat pengulangan**.

---

## 3. Mesin Native & Koordinasi Sistem

### 3.1 `AudioCoordinator` (`core/audio/AudioCoordinator.kt`)
- Menjadi koordinator tunggal antara murotal (`QuranAudioPlayer`), suara Nuri (`TextToSpeech`), efek klik/benarnya (`Feedback` SoundPool), dan input mikrofon (`OfflineNameInput`).
- Saat murotal aktif, suara TTS Nuri dihentikan (`stopNuri()`) dan SFX tombol dibisukan (`mutedForRecitation = true`), sekaligus meminta audio focus yang sesuai.

### 3.2 `NuriCompanion` & `GuidanceEngine`
- `NuriCompanion` (`feature/nuri/NuriCompanion.kt`) memetakan 10 `NuriState` (`IDLE`, `GREETING`, `TEACHING`, `THINKING`, `ENCOURAGING`, `CORRECT`, `RETRY`, `CELEBRATION`, `LISTENING`, `RESTING`) ke pose Nuri transparan serta animasi ringan di layer grafis (tanpa rekomposisi 60 fps saat idle).
- `GuidanceEngine` (`domain/GuidanceEngine.kt`) menggunakan Preferences DataStore untuk melacak *familiarity* tiap `MechanicId` dan `GuidanceLogic.computeHintLevel` mengeskalasi bantuan secara bertahap (Level 0–4) melalui `AdaptiveHintCompanion` dan `AnimatedGestureHand`.

### 3.3 `WritingValidator` & `DrawingValidator`
- `WritingValidator` mengevaluasi goresan ter-resample (sudut arah, cakupan segmen, jarak batas lintasan, rasio ink-coverage) berdasarkan `WritingAssistLevel` dan `AgeGroup` sehingga sentuhan titik tunggal atau coretan acak ditolak pada mode terbimbing.
- `DrawingValidator` memvalidasi cakupan bentuk & persebaran segmen pada 37 `SurahDrawingPrompt` di mode terbimbing (*Warnai ilustrasi*), sementara mode bebas (*Gambar bebas*) tetap menghargai partisipasi kreatif anak.

### 3.4 Optimasi Startup & Performa Layar
- `Feedback.start()` memuat 12 aset `.ogg` ke `SoundPool` di `Dispatchers.IO` dengan jeda singkat (`350ms`) setelah frame pertama agar tidak bersaing dengan shader linking & inisialisasi UI di `onStart()`.
- Animasi peta, `activePulse`, dan ekspresi idle Nuri dibatasi/dipindahkan ke fase draw (`graphicsLayer` / `Canvas`) dan hanya aktif saat relevan sehingga konsumsi CPU idle turun ke ~0%.
