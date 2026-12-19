# Lingkup pengujian

## Build 8 — v1.1.2

34 unit test JVM lulus (0 gagal, 0 error, 0 skip). Termasuk 564 ayat × tiga tingkat, 28 huruf dan lima tanda, Undo/Redo, serta audit literal UI. Rincian status APK, render, lint dan uji fisik ada pada [RELEASE-v1.1.2.md](RELEASE-v1.1.2.md).

## Arsip pengujian sebelum Build 7

Status Build 7 ada di amma.md. Data di bawah adalah hasil pengembangan terdahulu, bukan klaim pengujian Build 7.

Pemeriksaan terbaru pada pembaruan animasi, gestur & penyederhanaan UI:

- Build `assembleDebug` dan `assembleRelease` (termasuk `lintVitalRelease`, R8 minify, dan resource shrinking) berhasil dengan JDK 17 & SDK 35.
- `python verify_apk.py` lulus pada APK debug dan release tanpa izin `android.permission.INTERNET`, dengan 564 audio tersimpan tanpa kompresi ZIP.
- Pengujian end-to-end dengan gestur nyata (`adb shell input swipe` dan `tap`) pada emulator `Pixel_8a` (API 37):
  - *Drag-and-drop* langsung perisai ke anak pada Eksplorasi An-Nas tanpa diklik lebih dulu berhasil masuk ke Makna.
  - Usap ke kiri pada Makna berhasil masuk ke Dengar; Susun Ayat, balik kartu 3D Murajaah, dan usap ke atas kotak Hadiah berhasil hingga memperbarui peta & progres (`1/37`, `30 XP`).
  - *Drag-and-drop* dekorasi `Bunga` ke Pulauku dan `Mahkota` ke Nuri berhasil terpasang.
  - **Lengkapi Ayat Rumpang**: verifikasi generasi 4 opsi kata unik untuk seluruh 564 ayat di `book.json`, *drag-and-drop* langsung & penyelesaian penuh 6 ayat An-Nas di emulator, serta tampilan ayat 1-kata pada Surah Al-‘Asr melalui Mushaf.
  - Navigasi 2 tab bawah (`Jelajah`, `Mushaf`), Reader (`An-Naba`), dan Progres terverifikasi pada tangkapan layar.

**Belum diverifikasi secara menyeluruh:** seluruh variasi mini-game pada 36 surah setelah An-Nas satu per satu, TalkBack end-to-end, serta perangkat fisik beragam ukuran layar.

## Pemeriksaan lokal

```bash
python check.py
python verify_apk.py /path/to/Amma-1.0.apk
./gradlew assembleDebug
```

Build pertama membutuhkan jaringan untuk mengunduh dependency developer; aplikasinya sendiri tidak meminta izin internet.
