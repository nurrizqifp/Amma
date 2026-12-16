<div align="center">

# ☁️ Amma.

### Jelajahi Negeri Awan, pelajari Juz Amma, dan dengarkan murotal — tanpa internet.

**Android 10+** · **Kotlin** · **Jetpack Compose** · **Offline-first** · **Bahasa Indonesia**

[📦 Unduh APK dari Releases](../../releases) · [📖 Cara menjalankan](#menjalankan-proyek) · [🧪 Pengujian](docs/TESTING.md)

</div>

---

## ✨ Galeri tampilan

Berikut **empat tampilan aplikasi yang benar-benar ditangkap pada emulator Android**. Bukan mockup atau ilustrasi yang belum diimplementasikan. Untuk bagian aplikasi lain yang belum memiliki screenshot terverifikasi, kami tidak menampilkan gambar rekaan.

| Peta Negeri Awan | Misi An-Nas |
|:--:|:--:|
| <img src="docs/screenshots/01-peta-negeri-awan.png" width="245" alt="Peta Negeri Awan, pulau surah dan navigasi" /> | <img src="docs/screenshots/02-misi-an-nas.png" width="245" alt="Layar misi An-Nas dan tombol baca" /> |
| **Gameplay seret perisai** | **Baca dan dengarkan** |
| <img src="docs/screenshots/03-gameplay-seret-perisai.png" width="245" alt="Permainan seret perisai pada misi An-Nas" /> | <img src="docs/screenshots/04-baca-dan-dengarkan.png" width="245" alt="Ayat Arab, terjemahan, dan pemutar offline" /> |

<details>
<summary>Lihat pratinjau gabungan</summary>

![Empat layar pengujian Amma](docs/screenshots/00-semua-tampilan-pengujian.png)

</details>

## 🌈 Apa yang ada di Amma?

- **37 surah Juz Amma** beserta teks Arab dan terjemahan Indonesia.
- **564 file audio ayat** lokal, bisa diputar tanpa jaringan.
- **Sembilan negeri** dan peta pulau bertema petualangan.
- **Misi interaktif:** seret, geser, memasangkan kartu, dan susun ayat.
- **Belajar dan murajaah:** baca, dengar, ulang, refleksi hafalan. Tidak ada penilaian suara otomatis.
- **Progres lokal:** XP, streak, koleksi, dan elemen Pulauku. Tanpa akun dan tanpa cloud.

> Gameplay memakai beberapa mekanisme yang digunakan kembali dengan tema berbeda. Progres XP mengukur penyelesaian aktivitas, bukan mutu bacaan atau hafalan. Narasi misi bukan tafsir Al-Qur'an.

## 🚀 Menjalankan proyek

**Persyaratan:** Android Studio, JDK 17, Android SDK 35, Android Build Tools 35.0.0, serta perangkat/emulator Android 10 (API 29) atau lebih tinggi.

```bash
git clone https://github.com/nurrizqifp/Amma.git
cd Amma
./gradlew assembleDebug
```

Di Windows gunakan `gradlew.bat assembleDebug`. APK debug berada di `app/build/outputs/apk/debug/`. Komputer pengembang memerlukan internet saat Gradle pertama kali mengambil dependensi; **aplikasi yang terpasang bisa berjalan tanpa akses jaringan**.

Untuk rilis bertanda tangan, lihat [panduan release](docs/RELEASE.md). Kunci penandatanganan tidak disertakan dalam repo.

## 🧭 Cara memakai

1. Dari **Negeri Awan**, ketuk pulau surah (mulai dari An-Nas).
2. Sentuh ilustrasi untuk masuk misi; seret objek ke target sesuai instruksi.
3. Buka **Baca & dengarkan** untuk memutar murotal dan membaca terjemahan.
4. Lanjutkan misi, ulangi hafalan, dan kumpulkan XP serta dekorasi Pulauku.

Aplikasi menyimpan progres di perangkat menggunakan `SharedPreferences`. Menghapus data aplikasi atau memasang ulang akan menghapus progres; belum ada sinkronisasi atau cadangan cloud.

## 🧰 Teknologi dan struktur

| Bagian | Teknologi / lokasi |
|---|---|
| UI & navigasi | Kotlin + Jetpack Compose, `app/src/main/java/id/amma/MainActivity.kt` |
| Konfigurasi level | `app/src/main/java/id/amma/Worlds.kt` |
| Materi surah | `app/src/main/assets/book.json` |
| Murotal lokal | `app/src/main/assets/audio/` (564 M4A) |
| Aset peta & karakter | `app/src/main/res/drawable-nodpi/` (WebP) |
| Data progres | Android `SharedPreferences` |
| Optimasi release | R8 `minifyEnabled true`, `shrinkResources true` |

## 🧪 Verifikasi

```bash
python check.py
python verify_apk.py /path/to/Amma-1.0.apk
```

`check.py` membutuhkan FFmpeg untuk mendekode audio. Dokumentasi pengujian beserta batasannya ada di [TESTING.md](docs/TESTING.md).

## 🎨 Desain dan atribusi

Rancangan layar mengacu pada [Figma Amma](https://www.figma.com/design/Fgr1ZvSoC9fRdRjKWgwojy?node-id=2-1622). Aset grafis dikemas sebagai WebP lokal. Informasi sumber dan lisensi font terlampir dalam `app/src/main/assets/Sumber.txt`, `OFL.txt`, dan berkas lisensi terkait.

**Sebelum distribusi publik**, verifikasi kembali izin distribusi audio, ilustrasi, serta lakukan telaah materi bersama pengajar.

## 📋 Status

**v1.0.0 — build pengujian.** Instalasi dan alur utama berhasil diuji pada emulator Android 10; tidak semua level atau perangkat diuji satu per satu. Lihat [changelog](CHANGELOG.md).
