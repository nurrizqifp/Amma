# Lingkup pengujian

Pemeriksaan terbaru pada pembaruan UI/UX & logika:

- Build `assembleDebug` dan `assembleRelease` (termasuk `lintVitalRelease`, R8 minify, dan resource shrinking) berhasil dengan JDK 17 & SDK 35.
- `python check.py` memverifikasi struktur 37 surah pada `book.json` dan berhasil mendekode 564 file M4A lokal.
- `python verify_apk.py` lulus pada APK debug dan release tanpa izin `android.permission.INTERNET`, dengan 564 audio tersimpan tanpa kompresi ZIP.
- Pengujian end-to-end pada emulator `Pixel_8a` (API 37): Peta Negeri Awan, Mushaf & Reader (An-Naba), Pulauku & Teman Nuri, Progres, seluruh 5 langkah Misi An-Nas hingga Hadiah & pembaruan XP/Streak (`30 XP`, `1/37`), tombol keluar misi (`✕`), serta uji `font_scale = 1.3`.

**Belum diverifikasi secara menyeluruh:** seluruh variasi mini-game pada 36 surah setelah An-Nas satu per satu, TalkBack end-to-end, serta perangkat fisik beragam ukuran layar.

## Pemeriksaan lokal

```bash
python check.py
python verify_apk.py /path/to/Amma-1.0.apk
./gradlew assembleDebug
```

Build pertama membutuhkan jaringan untuk mengunduh dependency developer; aplikasinya sendiri tidak meminta izin internet.
