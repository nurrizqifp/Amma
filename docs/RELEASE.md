# Panduan merilis APK

Versi 1.0.0 dikompilasi dengan `minifyEnabled true` dan `shrinkResources true` di `app/build.gradle`. Distribusi memakai APK yang telah ditandatangani, tidak disimpan dalam Git source. Jangan mengunggah file keystore, kredensial, atau `local.properties`.

1. Periksa isi build dan lisensi distribusi audio/ilustrasi.
2. Di Android Studio, gunakan **Build > Generate Signed Bundle / APK** dengan kunci pribadi milik proyek.
3. Jalankan `python verify_apk.py path/ke/Amma-1.0.apk`.
4. Buat GitHub Release tag `v1.0.0`, judul `Amma. 1.0.0`, lampirkan `Amma-1.0.apk`.
5. Publikasikan checksum SHA-256 bersama file APK.

**Catatan:** Mengganti kunci penandatanganan mencegah pembaruan in-place pada pemasangan sebelumnya.
