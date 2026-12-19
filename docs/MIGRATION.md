# Panduan & Kontrak Migrasi Data — Amma v1.2.0

Dokumen ini menjelaskan kompatibilitas mundur penyimpanan progres pengguna dari versi **1.0.0 – 1.1.2** ke model pembelajaran non-linear pada **v1.2.0 (build 9)**.

---

## 1. Key Lama yang Dipertahankan Utuh (`SharedPreferences("awan")`)

`UserPreferencesDataSource` tetap membaca dan menulis key lama berikut tanpa reset maupun penghapusan:

| Key | Tipe | Fungsi | Status v1.2.0 |
|---|---|---|---|
| `done` | `Int` | Jumlah surah selesai (`0..37`) | Dipertahankan & tetap menjadi sumber utama pembukaan surah/dunia. |
| `last` | `Int` | `mission_checkpoint` tahap linier lama (`0..6`) | Tetap disinkronkan dari progres aktivitas agar aman bagi downgrade/kompatibilitas. |
| `streak` | `Int` | Streak belajar harian | Dipertahankan utuh. |
| `today` | `Long` | Epoch day pencapaian harian terakhir | Dipertahankan utuh. |
| `bookmark` | `Int` | Nomor surah yang ditandai di Mushaf | Dipertahankan utuh. |
| `v<surahIndex>` | `Int` | Indeks ayat tersimpan per surah | Dipertahankan utuh. |
| `decor` | `Int` | Bitmask dekorasi Pulauku yang aktif | Dipertahankan utuh. |
| `crown` | `Boolean` | Status mahkota Nuri | Dipertahankan utuh. |
| `xp` | `Int` | Total poin pengalaman | Dipertahankan; pengulangan surah/aktivitas tidak menggandakan XP. |
| `age_group` | `String` | Jenjang usia (`"3_5"`, `"6_8"`, `"9_12"`) | Dipertahankan utuh. |
| `show_translation`, `arabic_size` | `Boolean`, `Int` | Preferensi pembaca Mushaf | Dipertahankan utuh. |
| `guide_detail`, `guide_cloze`, `guide_island`, `guide_explore` | `Boolean` | Status penutupan panduan kontekstual | Dipertahankan utuh. |

---

## 2. Format Baru `SurahLearningProgress` (`slp_<surahIndex>`)

Untuk mendukung pembukaan aktivitas secara bebas (non-linear) per surah sambil menjaga ukuran paket tetap ringan, progres tiap surah disimpan di `SharedPreferences("awan")` pada key `slp_<surahIndex>`:

```text
"<completedCsv>|<masteredCsv>|<lastPlayedActivity>|<rewardClaimed>"
```

- **`completedCsv`**: Daftar ID stabil (`"jelajah"`, `"dengar"`, `"rumpang"`, `"menulis"`, `"susun"`, `"menggambar"`, `"tantangan"`).
- **`masteredCsv`**: Aktivitas yang diselesaikan dengan skor/akurasi tinggi.
- **`lastPlayedActivity`**: ID aktivitas terakhir yang dibuka pada surah tersebut (untuk label *Sedang dikerjakan* / lanjutan).
- **`rewardClaimed`**: Boolean apakah hadiah penyelesaian surah sudah diklaim (mencegah duplikasi XP/hadiah).

---

## 3. Aturan Migrasi Tanpa Kehilangan Data (`MissionJourney`)

Saat `slp_<surahIndex>` belum ada untuk akun pengguna lama:

1. **Surah sudah selesai (`surahIndex < done`)**:
   - Seluruh 7 aktivitas wajib otomatis ditandai `completed`, `unlocked`, dan `rewardClaimed = true`.
   - Surah, pulau, dekorasi, XP, dan lencana tetap utuh tanpa harus mengulang.
2. **Surah aktif saat ini (`surahIndex == done`)**:
   - `MissionJourney.migrateLegacyCheckpoint(missionCheckpoint)` memetakan checkpoint lama ke aktivitas baru yang setara secara konservatif:
     - `checkpoint >= 1` → `"jelajah"` selesai
     - `checkpoint >= 3` → `"dengar"` selesai
     - `checkpoint >= 4` → `"susun"` selesai
     - `checkpoint >= 6` → `"rumpang"` selesai
   - Aktivitas lainnya tetap berstatus `UNLOCKED` dan langsung dapat diakses tanpa paksaan urutan.
3. **Surah terkunci (`surahIndex > done`)**:
   - Mengembalikan `unlockedActivities = emptySet()`, namun tetap dapat dibuka di pembaca **Mushaf** secara bebas.

---

## 4. DataStore Preferences Tambahan

Selain `SharedPreferences("awan")`, penyimpanan terpisah via Jetpack Preferences DataStore mencakup:
- **`amma_onboarding.preferences_pb`**: Key `home_onboarding_completed`, `home_onboarding_version`, `home_onboarding_current_step` (termasuk fitur *Ulangi Tutorial* di Profil tanpa mereset XP/lencana).
- **`amma_guidance`**: Key `familiarity_<mechanic_id>` untuk melacak kebiasaan pengguna (`GuidanceEngine`) agar demonstrasi gestur tidak terus mengulang bagi pengguna yang sudah mahir.
- **`amma_learner` / `amma_feedback`**: Nama/avatar Nuri, target harian, suara efek, volume, dan *Reduce Motion*.

---

## 5. Verifikasi Uji Unit Migrasi

Aturan kompatibilitas di atas diverifikasi oleh rangkaian unit test di `app/src/test/java/id/amma/domain/NonLinearProgressionMigrationTest.kt`, `MissionJourneyTest.kt`, dan `GuidanceEngineTest.kt` (`./gradlew testDebugUnitTest`).
