<div align="center">

# ☁️ Amma

### Jelajahi Negeri Awan, pelajari Juz Amma, dan dengarkan murotal — tanpa internet.

[![Unduh APK Amma terbaru](https://img.shields.io/badge/UNDUH_APK-AMMA-6947DB?style=for-the-badge&logo=android&logoColor=white)](https://github.com/nurrizqifp/Amma/releases/latest)

**Android 10+** · **Kotlin** · **Jetpack Compose** · **Offline-first** · **Indonesia · 中文 · English · العربية RTL**

**Versi 1.2.0 (build 17)** · [🏗️ Arsitektur](docs/ARCHITECTURE.md) · [🔄 Migrasi Progres](docs/MIGRATION.md) · [🎨 Perbandingan Visual](docs/VISUAL-COMPARISON.md) · [📝 Changelog](CHANGELOG.md)

</div>

---

## Apa yang baru di v1.2.0 (build 17)

- **Navigasi Global 4 Tab Standar Material Design 3:** Navigasi bawah konsisten (**Jelajah · Mushaf · Pulau · Profil**) dengan `AppTopBar` datar terpadu, `MissionSessionTopBar` satu baris di layar misi, *segmented control* Pulau/Nuri di atas, serta layar **Pengaturan** penuh lewat ikon ⚙️ di kanan atas **Profil** (mendukung `imePadding()` & `ImeAction.Done`).
- **Coach Marks Presisi (`1/7`–`7/7`):** Seluruh 7 *spotlight* menggunakan koordinat jendela (`boundsInWindow` / `positionInWindow`) dan animasi *morph* `RoundRect` tunggal yang tepat sasaran, termasuk lingkaran tengah pada nodus surah aktif.
- **Alur Belajar Non-Linear 7 Aktivitas:** Begitu surah terbuka, anak dapat memilih bebas **1. Jelajah → 2. Dengar → 3. Rumpang → 4. Menulis → 5. Susun → 6. Menggambar → 7. Tantangan** sambil mengikuti penanda *Disarankan berikutnya* dari Nuri tanpa mengulang hadiah XP.
- **Tanpa Izin Runtime, Input Ketikan & Tanpa TTS:** Input nama panggilan murni ketikan keyboard (tanpa mikrofon/`RECORD_AUDIO`), seluruh petunjuk suara TTS mati dihapus agar bersih dan andal secara offline, sementara **564 file murotal Al-Qur'an lokal (`.m4a`) dan efek suara UI tetap utuh**.
- **Menulis, Menggambar Tematik & Active Recall:** Kanvas menulis Arab 1:1 empat tingkat bantuan dengan `WritingValidator` native, **37 siluet tematik surah** di **Menggambar** (*Gambar bebas / Warnai ilustrasi / Stempel*) dengan `DrawingValidator`, serta *Kenali Harakat* bebas *clipping* hingga skala font `1.3×` dan tata letak **Arab RTL**.

---

## ✨ Galeri tampilan (Emulator `Pixel_8a` — v1.2.0 build 17)

| Onboarding Nama (Ketikan) | Coach Mark Level (`2/7`) | Peta 4 Tab MD3 | Detail Surah Non-Linear |
|:--:|:--:|:--:|:--:|
| <img src="docs/screenshots/02_onboarding_name.png" width="190" alt="Onboarding nama panggilan ketikan tanpa mikrofon" /> | <img src="docs/screenshots/05_coach_step2_level.png" width="190" alt="Coach Mark 2/7 spotlight lingkaran tepat di tengah level aktif" /> | <img src="docs/screenshots/06_map_negeri_awan.png" width="190" alt="Peta Negeri Awan dengan 4 tab navigasi bawah MD3" /> | <img src="docs/screenshots/07_surah_detail_hub.png" width="190" alt="Detail Surah dengan 7 aktivitas non-linear dan dock bawah" /> |
| **Kenali Harakat (`1.3×`)** | **Lengkapi Ayat Rumpang** | **Menulis Huruf & Kata** | **Menggambar Tematik** |
| <img src="docs/screenshots/11_kenali_harakat_large_font.png" width="190" alt="Kenali Harakat bebas terpotong pada font_scale 1.3x" /> | <img src="docs/screenshots/12_rumpang_cloze.png" width="190" alt="Latihan Lengkapi Ayat Rumpang dengan 3 opsi seimbang" /> | <img src="docs/screenshots/13_menulis_writing.png" width="190" alt="Kanvas Menulis 1:1 bersih dengan label huruf" /> | <img src="docs/screenshots/14_menggambar_thematic.png" width="190" alt="Kanvas Menggambar tematik dengan ruang gambar lega" /> |
| **Pulauku (Tab Pulau)** | **Profil & Ikon ⚙️** | **Pengaturan Penuh** | **Tata Letak Arab RTL** |
| <img src="docs/screenshots/16_island_pulau.png" width="190" alt="Tab Pulau dengan segmented control di bawah header" /> | <img src="docs/screenshots/18_profile_progress.png" width="190" alt="Tab Profil dengan progres, lencana, dan tombol Pengaturan" /> | <img src="docs/screenshots/18b_profile_preferences_top.png" width="190" alt="Halaman Pengaturan penuh untuk nama, gaya Nuri, bahasa, dan usia" /> | <img src="docs/screenshots/20_arabic_rtl_map.png" width="190" alt="Peta Negeri Awan dan 4 tab dalam tata letak Arab RTL" /> |

---

## 🌈 Fitur Utama

- **37 surah Juz Amma** (An-Naba' sampai An-Nas) beserta teks Arab (`Amiri Quran`) dan 564 file audio murotal lokal (`.m4a`) tanpa kompresi ZIP serta pengulangan `1×` / `3×` / `5×`.
- **4 bahasa lokal penuh:** Bahasa Indonesia, Inggris, Mandarin Sederhana, dan Arab (dengan pembalikan tata letak RTL), **483 entri kamus UI**.
- **Onboarding personal & Coach Marks interaktif:** Pemilihan usia (*3–5 / 6–8 / 9–12 tahun*), gaya Nuri, dan tur sorot (*spotlight*) `1/7`–`7/7` di halaman asli aplikasi yang dapat diulang dari menu **Profil → Pengaturan**.
- **Privasi & Offline Penuh (Nol Izin Runtime):** Tanpa iklan, tanpa analitik, tanpa akun cloud, **tanpa `INTERNET` maupun `RECORD_AUDIO`**.
- **Upgrade Aman (*In-Place*):** Teruji langsung dari rilis GitHub **`v1.1.1` (`versionCode 3`) → `v1.2.0` (`versionCode 17`)** dengan sertifikat identik dan data *bookmark* utuh tanpa crash (diuji ulang pada build 17: bookmark An-Naba ayat 2 tetap ada setelah update).

> Catatan pedagogis: Progres XP mengukur penyelesaian aktivitas interaktif, bukan koreksi tajwid atau penilaian hafalan formal. Bacaan tafsir ringkas dan narasi misi bukan pengganti pembelajaran langsung bersama guru/pembimbing.

---

## 🚀 Menjalankan & Memverifikasi Proyek

**Persyaratan:** JDK 21, Android SDK 35, Build Tools `35.0.0`, serta perangkat/emulator Android 10 (API 29) atau lebih tinggi.

```powershell
$env:JAVA_HOME = "C:\Program Files\Eclipse Adoptium\jdk-21.0.9.10-hotspot"
.\gradlew.bat testDebugUnitTest lintRelease assembleRelease --no-daemon
```

Verifikasi integritas aset & APK offline:

```bash
python check.py
python verify_apk.py Amma-v1.2.0.apk
```

Untuk riwayat perubahan lengkap lihat [CHANGELOG.md](CHANGELOG.md), rincian QA teknis di [amma.md](amma.md), arsitektur di [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md), dan kontrak migrasi data di [docs/MIGRATION.md](docs/MIGRATION.md).
