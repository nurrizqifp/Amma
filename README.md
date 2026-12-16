<div align="center">

# ☁️ Amma.

### Jelajahi Negeri Awan, pelajari Juz Amma, dan dengarkan murotal — tanpa internet.

**Android 10+** · **Kotlin** · **Jetpack Compose** · **Offline-first** · **Bahasa Indonesia**

[📦 Unduh APK v1.1.0](https://github.com/nurrizqifp/Amma/releases/latest) · [📖 Cara menjalankan](#menjalankan-proyek) · [🧪 Pengujian](docs/TESTING.md) · [📚 Rujukan](docs/REFERENCES.md) · [🔎 Audit UX](docs/AUDIT.md)

</div>

---

## ✨ Galeri tampilan

Seluruh tangkapan layar berikut diambil langsung dari emulator Android `Pixel_8a`.

| Peta Negeri Awan | Atlas 9 Negeri | Detail Surah | Lengkapi Ayat Rumpang |
|:--:|:--:|:--:|:--:|
| <img src="docs/screenshots/01-peta-negeri-awan.png" width="190" alt="Peta Negeri Awan dengan ikon main-idea dan 2 tab bawah" /> | <img src="docs/screenshots/02-atlas-negeri.png" width="190" alt="Atlas 9 Negeri Juz Amma" /> | <img src="docs/screenshots/03-detail-surah.png" width="190" alt="Detail Surah Al-Ikhlas dengan kaligrafi lafaz Allah dan 4 akses cepat" /> | <img src="docs/screenshots/04-lengkapi-ayat-rumpang.png" width="190" alt="Latihan Lengkapi Ayat Rumpang untuk semua ayat" /> |
| **Eksplorasi Misi** | **Susun Ayat** | **Murajaah 3D** | **Kuis Makna** |
| <img src="docs/screenshots/05-eksplorasi-misi.png" width="190" alt="Eksplorasi Al-Ikhlas mencari medali lafaz Allah" /> | <img src="docs/screenshots/06-susun-ayat.png" width="190" alt="Susun Ayat dengan pratinjau audio" /> | <img src="docs/screenshots/07-murajaah.png" width="190" alt="Kartu balik 3D Murajaah per ayat" /> | <img src="docs/screenshots/08-kuis-surah.png" width="190" alt="Kuis makna surah pilihan ganda" /> |
| **Mushaf Juz Amma** | **Baca & Dengar** | **Pulauku** | **Progres & 37 Lencana** |
| <img src="docs/screenshots/09-mushaf.png" width="190" alt="Daftar Mushaf Juz Amma dengan ikon main-idea" /> | <img src="docs/screenshots/10-baca-dengar.png" width="190" alt="Pemutar murotal offline, terjemahan, dan tombol Rumpang" /> | <img src="docs/screenshots/11-pulauku.png" width="190" alt="Pulauku dengan drag-and-drop dekorasi" /> | <img src="docs/screenshots/12-progres-lencana.png" width="190" alt="Halaman Progres dan koleksi 37 lencana surah" /> |
| **Onboarding Pilih Usia** | **Panduan Level Baru** |  |  |
| <img src="docs/screenshots/00-onboarding-usia.png" width="190" alt="Onboarding Nuri memilih usia 3-5, 6-8, atau 9-12 tahun" /> | <img src="docs/screenshots/13-panduan-level-baru.png" width="190" alt="Panduan bertahap saat level dan hadiah Pulauku terbuka" /> |  |  |

## 🌈 Apa yang ada di Amma?

- **37 surah Juz Amma** (An-Naba' sampai An-Nas) beserta teks Arab (`Amiri Quran`) dan terjemahan Indonesia.
- **564 file audio ayat lokal** yang dapat diputar per ayat maupun berantai per surah dengan pengulangan `1×`, `3×`, atau `5×` — tanpa akses jaringan.
- **Onboarding & panduan bertahap Nuri:** alur pengenalan 3 langkah (*Sapaan → Pilih Usia `3–5 / 6–8 / 9–12` → 2 Menu Utama*), panduan kontekstual di layar kunci (*Peta, Detail, Ayat Rumpang, Eksplorasi, Pulauku*), serta panduan *unlock* 2 langkah setiap level/negeri baru terbuka.
- **Adaptasi tingkat kesulitan berdasar usia (`AgeGroup`):** otomatis menyesuaikan jumlah pilihan (*2 / 3 / 4*), ukuran grid, radius *snap* magnetik, ukuran tombol sentuh (standar minimal `≥ 48 dp`), bantuan *Arti* & ikon, serta ukuran huruf Arab.
- **Navigasi ringkas (2 tab bawah):** **Jelajah** (peta 9 negeri + pintasan *Pulauku/Nuri* dan *Progres* di header atas) dan **Mushaf** (pencarian, urutan `78–114` / `114–78`, pintasan *bookmark*).
- **Animasi & gestur interaktif:** *drag-and-drop* langsung dengan *snap* magnetik dan *spring*, **Lengkapi Ayat Rumpang** untuk semua 564 ayat (*drag-and-drop* atau *tap*), balik kartu 3D pada *Memory* & *Murajaah*, usap cerita, *shake* saat salah, serta penghormatan setelan *Reduce Motion*.
- **Progres lokal:** XP, streak, *bookmark* ayat, lencana, dan dekorasi Pulauku disimpan di perangkat tanpa akun dan tanpa cloud.

> Gameplay memakai beberapa mekanisme yang digunakan kembali dengan tema berbeda. Progres XP mengukur penyelesaian aktivitas, bukan mutu bacaan atau hafalan. Narasi misi bukan tafsir Al-Qur'an.

## 🚀 Menjalankan proyek

**Persyaratan:** Android Studio, JDK 17, Android SDK 35, Android Build Tools 35.0.0, serta perangkat/emulator Android 10 (API 29) atau lebih tinggi.

```bash
git clone https://github.com/nurrizqifp/Amma.git
cd Amma
./gradlew assembleDebug
```

Di Windows gunakan `gradlew.bat assembleDebug`. APK debug berada di `app/build/outputs/apk/debug/`. Komputer pengembang memerlukan internet saat Gradle pertama kali mengambil dependensi; **aplikasi yang terpasang berjalan 100% offline tanpa izin internet**.

Untuk merilis APK bertanda tangan, lihat [panduan release](docs/RELEASE.md) atau unduh APK rilis terbaru di [GitHub Releases](https://github.com/nurrizqifp/Amma/releases/latest).

## 🧭 Alur pemakaian

1. Dari tab **Jelajah**, ketuk surah aktif di Negeri Awan (atau pemilih dunia untuk membuka **Atlas 9 Negeri**) lalu tekan **Mulai** untuk masuk ke **Detail Surah**.
2. Di **Detail Surah**, pilih **Mulai Misi** (atau usap sampul surah ke atas) untuk mengikuti 5 langkah interaktif (*Eksplorasi → Makna → Dengar → Susun Ayat → Murajaah*), atau gunakan akses cepat **Baca**, **Rumpang** (*Lengkapi Ayat Rumpang* untuk semua 564 ayat via *drag-and-drop* / *tap*), **Murajaah**, dan **Kuis**.
3. Buka tab **Mushaf** kapan saja untuk mencari, menandai (*bookmark*), membaca, mendengarkan murotal, atau langsung menekan tombol **Rumpang** di pojok kanan atas pembaca surah mana pun secara bebas.
4. Ketuk ikon **Nuri** atau chip **Streak/XP** di bar atas untuk menghias **Pulauku** (seret dekorasi ke pulau) dan melihat koleksi **37 Lencana** berbasis *main idea* surah.

Aplikasi menyimpan progres di perangkat menggunakan `SharedPreferences`. Menghapus data aplikasi akan menghapus progres; belum ada sinkronisasi atau cadangan cloud.

## 🧰 Teknologi dan struktur

| Bagian | Teknologi / lokasi |
|---|---|
| Entry point & host navigasi | Kotlin + Jetpack Compose, `app/src/main/java/id/amma/MainActivity.kt` |
| Animasi & gestur | `app/src/main/java/id/amma/Motion.kt` |
| State, back stack & progres | `app/src/main/java/id/amma/AppState.kt` |
| Pemutar audio lokal | `app/src/main/java/id/amma/AudioController.kt` |
| Tema, ikon & medali surah | `Theme.kt`, `Icons.kt`, `Components.kt`, `SurahEmblems.kt`, `GuideCoach.kt` |
| Onboarding & adaptasi usia | `OnboardingScreen.kt`, `AppState.kt` (`AgeGroup`) |
| Layar utama & alur misi | `MapScreen.kt`, `MushafScreen.kt`, `SurahDetailScreen.kt`, `ClozeScreen.kt`, `MissionScreens.kt`, `MiniGames.kt`, `IslandScreen.kt`, `ProgressScreen.kt` |
| Konfigurasi level & dunia | `app/src/main/java/id/amma/Worlds.kt` |
| Materi surah | `app/src/main/assets/book.json` |
| Murotal lokal | `app/src/main/assets/audio/` (564 M4A) |
| Aset peta & karakter | `app/src/main/res/drawable-nodpi/` (WebP) |
| Optimasi release | R8 `minifyEnabled true`, `shrinkResources true` |

## 🧪 Verifikasi

```bash
python check.py
python verify_apk.py Amma-1.1.0.apk
```

`check.py` membutuhkan FFmpeg untuk mendekode seluruh 564 audio. Ringkasan cakupan uji dan batasannya tersedia di [TESTING.md](docs/TESTING.md).

## 🎨 Desain dan atribusi

Rancangan layar mengacu pada [Figma Amma](https://www.figma.com/design/Fgr1ZvSoC9fRdRjKWgwojy?node-id=2-1622), dengan rujukan jurnal UX anak, gamifikasi, dan ilmu kognitif yang dirangkum di [REFERENCES.md](docs/REFERENCES.md). Aset grafis dikemas sebagai WebP lokal. Informasi sumber dan lisensi font terlampir dalam `app/src/main/assets/Sumber.txt`, `OFL.txt`, dan berkas lisensi terkait.

**Sebelum distribusi publik luas**, verifikasi kembali izin distribusi audio, ilustrasi, serta lakukan telaah materi bersama pengajar.

## 📋 Status

**v1.1.0 — rilis uji bertanda tangan.** Build debug/release dan alur utama berhasil diuji pada emulator Android (`Pixel_8a`); detail cakupan ada di [TESTING.md](docs/TESTING.md) dan [changelog](CHANGELOG.md).
