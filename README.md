<div align="center">

# ☁️ Amma.

### Jelajahi Negeri Awan, pelajari Juz Amma, dan dengarkan murotal — tanpa internet.

**Android 10+** · **Kotlin** · **Jetpack Compose** · **Offline-first** · **Bahasa Indonesia**

[📦 Unduh APK v1.1.0](https://github.com/nurrizqifp/Amma/releases/latest) · [📖 Cara menjalankan](#menjalankan-proyek) · [🧪 Pengujian](docs/TESTING.md)

</div>

---

## ✨ Galeri tampilan

Seluruh tangkapan layar berikut diambil langsung dari emulator Android `Pixel_8a`.

| Peta Negeri Awan | Detail Surah | Eksplorasi (Seret) | Susun Ayat |
|:--:|:--:|:--:|:--:|
| <img src="docs/screenshots/01-peta-negeri-awan.png" width="190" alt="Peta Negeri Awan dengan 2 tab utama" /> | <img src="docs/screenshots/02-detail-surah.png" width="190" alt="Detail Surah An-Nas yang ringkas" /> | <img src="docs/screenshots/03-eksplorasi-misi.png" width="190" alt="Eksplorasi drag-and-drop dengan panduan gerak" /> | <img src="docs/screenshots/04-susun-ayat.png" width="190" alt="Susun Ayat dengan pratinjau audio" /> |
| **Mushaf Juz Amma** | **Baca & Dengarkan** | **Pulauku** | **Progres & Lencana** |
| <img src="docs/screenshots/05-mushaf.png" width="190" alt="Daftar Mushaf Juz Amma" /> | <img src="docs/screenshots/06-baca-dengar.png" width="190" alt="Pemutar murotal offline dan terjemahan" /> | <img src="docs/screenshots/07-pulauku.png" width="190" alt="Pulauku dengan drag-and-drop dekorasi" /> | <img src="docs/screenshots/08-progres.png" width="190" alt="Halaman Progres dan koleksi lencana" /> |

## 🌈 Apa yang ada di Amma?

- **37 surah Juz Amma** (An-Naba' sampai An-Nas) beserta teks Arab (`Amiri Quran`) dan terjemahan Indonesia.
- **564 file audio ayat lokal** yang dapat diputar per ayat maupun berantai per surah dengan pengulangan `1×`, `3×`, atau `5×` — tanpa akses jaringan.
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

1. Dari tab **Jelajah**, ketuk surah aktif di Negeri Awan atau tekan **Mulai** untuk membuka detail surah.
2. Tekan **Mulai Misi** (atau usap gambar surah ke atas) dan ikuti 5 langkah interaktif hingga hadiah lencana terbuka.
3. Buka tab **Mushaf** kapan saja untuk mencari, menandai (*bookmark*), membaca, atau mendengarkan murotal surah mana pun secara bebas.
4. Ketuk ikon **Nuri** atau chip **Streak/XP** di bar atas untuk menghias **Pulauku** (seret dekorasi ke pulau) dan melihat koleksi lencana.

Aplikasi menyimpan progres di perangkat menggunakan `SharedPreferences`. Menghapus data aplikasi akan menghapus progres; belum ada sinkronisasi atau cadangan cloud.

## 🧰 Teknologi dan struktur

| Bagian | Teknologi / lokasi |
|---|---|
| Entry point & host navigasi | Kotlin + Jetpack Compose, `app/src/main/java/id/amma/MainActivity.kt` |
| Animasi & gestur | `app/src/main/java/id/amma/Motion.kt` |
| State, back stack & progres | `app/src/main/java/id/amma/AppState.kt` |
| Pemutar audio lokal | `app/src/main/java/id/amma/AudioController.kt` |
| Tema, ikon & komponen UI | `Theme.kt`, `Icons.kt`, `Components.kt` |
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

Rancangan layar mengacu pada [Figma Amma](https://www.figma.com/design/Fgr1ZvSoC9fRdRjKWgwojy?node-id=2-1622). Aset grafis dikemas sebagai WebP lokal. Informasi sumber dan lisensi font terlampir dalam `app/src/main/assets/Sumber.txt`, `OFL.txt`, dan berkas lisensi terkait.

**Sebelum distribusi publik luas**, verifikasi kembali izin distribusi audio, ilustrasi, serta lakukan telaah materi bersama pengajar.

## 📋 Status

**v1.1.0 — rilis uji bertanda tangan.** Build debug/release dan alur utama berhasil diuji pada emulator Android (`Pixel_8a`); detail cakupan ada di [TESTING.md](docs/TESTING.md) dan [changelog](CHANGELOG.md).
