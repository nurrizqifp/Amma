# Panduan merilis APK

Versi 1.1.2 (build 8) dikompilasi dengan `minifyEnabled true` dan `shrinkResources true` di `app/build.gradle`. Distribusi memakai APK yang telah ditandatangani, tidak disimpan dalam Git source. Jangan mengunggah file keystore, kredensial, atau `local.properties`.

1. Jalankan `gradlew.bat testDebugUnitTest lintRelease assembleRelease` (tanpa skip lint). Tinjau status di [RELEASE-v1.1.2.md](RELEASE-v1.1.2.md). Periksa isi build dan lisensi distribusi audio/ilustrasi.
2. Di Android Studio, gunakan **Build > Generate Signed Bundle / APK** dengan kunci pribadi milik proyek.
3. Jalankan `python verify_apk.py path/ke/Amma-1.1.2.apk`.
4. Buat GitHub Release tag `v1.1.2`, judul `Amma v1.1.2`, lampirkan `Amma-1.1.2.apk`.
5. Publikasikan checksum SHA-256 bersama file APK.

**Catatan:** Mengganti kunci penandatanganan mencegah pembaruan in-place pada pemasangan sebelumnya.
