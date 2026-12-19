# Amma v1.1.2 — Build 8

**17 Desember 2026 · Kandidat rilis (belum dipublikasikan)**

## What's new

- **Rumpang:** latihan untuk seluruh 564 ayat, disesuaikan dengan TK, SD kelas 1–3 dan SD kelas 4–6. Pilih bunyi akhir/harakat, lengkapi satu hingga tiga kata, sambung ayat; drag, fling atau tap dengan snapping, respons Nuri, suara lokal dan haptic.
- **Menulis:** 28 huruf hijaiyah, lima harakat dan kata dari surah. Tracing menguji awal, arah, urutan serta toleransi lintasan sesuai usia.
- **Menggambar:** gambar bebas, mewarnai, stempel Nuri dan ikon, tiga ketebalan kuas, maksimum lima sentuhan, Undo/Redo per goresan, konfirmasi penghapusan.
- **Misi adaptif:** subaktivitas Studio diintegrasikan pada tahap misi yang relevan; tetap tujuh checkpoint. Studio/Mushaf bebas dan tidak menghasilkan XP; XP dari evaluasi misi.
- **UI:** Chunky Tactile, Nunito dan Amiri Quran lokal, Nuri WebP, kontrol Mushaf selaras, dukungan Reduce Motion dan empat bahasa (Indonesia, English, 简体中文, العربية).
- **Offline:** 37 surah, 564 audio lokal dan arti empat bahasa; tanpa izin INTERNET.

## APK

- Nama: Amma
- Package: `id.amma.negeriawan`
- versionName: 1.1.2; versionCode: 8; minSdk: 29; compile/target SDK: 35
- APK: `Amma-1.1.2.apk`; 22.883.860 byte (22,88 MB).
- SHA-256: `7f4b84c93e468d5c8b674f1fe6577427495184f24b39fb8b5898f20a94eefd99`.
- Build R8 dan shrinkResources: berhasil; `assembleRelease` kandidat dibuat dengan lint vital dilewati di CLI karena dependensi tidak tersedia. Source tetap mengaktifkan lint dan R8.
- Verifikasi tanda tangan APK v3 berhasil. Sertifikat CN=Amma Local Test, SHA-256 `63dc76d85e7d39889554c533d52900b20ee83ee539b70d0850b2c84b1f4b56ee`, sama seperti APK Build 7 yang tersedia di workspace. Cocokkan juga dengan APK rilis GitHub yang sebenarnya.
- Integritas APK: 37 surah, 564 audio tanpa kompresi ZIP identik dengan aset source, 564 ayat per bahasa, 339 entri kamus UI, izin INTERNET tidak ada.

## Verifikasi

- Unit test JVM: **34 lulus**, 0 gagal, 0 error, 0 skip (laporan XML di docs/unit-tests).
- FFmpeg: 564 audio berhasil didekode; durasi total 3375,67 detik.
- Robolectric API 34: **4/4 skenario render lulus**; 44 PNG unik (diverifikasi hash, activity independen per layar) pada 320×640dp Arab RTL, 360×720dp Indonesia dan Mandarin, serta 412×840dp Inggris. Mencakup onboarding, Rumpang, tracing, tiga mode gambar, scratch-off, rotate, ritme, fling dan Studio. Pada layar 320dp, beberapa opsi Rumpang memerlukan gulir. Bukan verifikasi semua layar atau gestur fisik.
- `lintRelease`: **terblokir**, bukan lulus. Gradle membutuhkan `org.codehaus.groovy:groovy:3.0.21`, `com.android.tools:play-sdk-proto:31.7.3`, dan `org.apache.httpcomponents:httpclient:4.5.6`; cache tidak lengkap dan akses Maven dibatasi. Tidak ada konfigurasi lint yang dinonaktifkan di source.
- Kunci checkpoint, progres, profil dan lencana lama dipertahankan. Uji upgrade in-place pada perangkat fisik masih diperlukan.

## Batasan materi dan QA

Rekaman M4A tersedia per ayat, bukan per kata; opsi audio memutar ayat penuh. TTS nama/penjelasan memakai mesin dan paket suara lokal bila tersedia, bukan generator tilawah; penggunaan offline tidak memerlukan download saat belajar. Tracing sambungan masih skematis, bukan model kaligrafi tervalidasi pengajar. Kanvas memakai sebelas keluarga ilustrasi ringan, bukan 37 karya unik. Audit string literal belum membuktikan seluruh pengumuman TalkBack, audio TTS, dan teks dinamis di perangkat. Layar lama menggunakan bahasa visual yang dipertahankan; belum semua layar dirender ulang dalam versi terbaru.

## Sebelum distribusi publik

1. Ekstrak source atau gabungkan perubahan dari baseline Build 7; simpan progres lokal, jangan uninstall aplikasi yang sudah terpasang untuk uji upgrade.
2. Dari root proyek dengan JDK 17 dan SDK 35, jalankan:
   ```powershell
   .\gradlew.bat testDebugUnitTest lintRelease assembleRelease
   python check.py
   ```
3. Tanda tangani dengan **kunci yang sama dengan APK GitHub sebelumnya**. Jangan unggah keystore atau kata sandi.
4. Lakukan uji perangkat fisik: update data lama, alur semua tujuh tahap, 4 bahasa dan RTL, audio, multi-touch, haptic, shake, Reduce Motion, TalkBack, ukuran font besar dan layar kecil. Telaah materi menulis/makna dengan pengajar dan izin distribusi aset.
5. Jalankan `python verify_apk.py path/Amma-1.1.2.apk`, periksa sertifikat dan SHA-256. Setelah semua lulus, terbitkan GitHub release tag `v1.1.2` dengan APK dan checksum.

Tidak ada push, tag, atau publish GitHub yang dilakukan dari sesi ini.
