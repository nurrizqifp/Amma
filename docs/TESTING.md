# Lingkup pengujian

Pemeriksaan yang dilaporkan dalam build awal:

- Instalasi dan peluncuran aplikasi Android 10 di emulator tanpa jaringan.
- Navigasi Negeri Awan ke misi An-Nas dan baca ayat.
- Pemutaran audio lokal dari ayat ke ayat.
- Pemeriksaan 564 file M4A dan tidak adanya izin internet pada APK.

**Belum diverifikasi secara menyeluruh:** seluruh level dan variasi mini-game, semua ukuran layar, aksesibilitas, Android 11–15+, serta pengujian perangkat fisik.

## Pemeriksaan lokal

```bash
python check.py
python verify_apk.py /path/to/Amma-1.0.apk
./gradlew assembleDebug
```

Build pertama membutuhkan jaringan untuk mengunduh dependency developer; aplikasinya sendiri tidak meminta izin internet.
