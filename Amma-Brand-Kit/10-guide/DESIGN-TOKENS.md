# Design tokens & perilaku UI

- Grid 4dp, margin layar 20–24dp, jarak antarelemen 8–16dp, radius kartu 20–28dp.
- Target sentuh minimum 48dp; ikon tab 24dp dengan label aksesibilitas; gesture hitbox mengikuti objek dengan ruang ekstra.
- Teks navy di permukaan cloud, putih di permukaan navy. Selalu uji rasio kontras terhadap warna komposit aktual, terutama pada foto.
- Urutan baca: judul surah, instruksi pendek, objek utama, progres. Hindari dekorasi di belakang nama surah.
- Animasi feedback 120–220ms; animasi transisi 180–300ms. Hindari animasi looping di layar baca; hormati preferensi reduce motion.
- Gesture-first: drag, swipe, tap, explore. Petunjuk tangan atau animasi singkat sebelum interaksi. Sediakan alternatif berupa aksi semantik Compose untuk TalkBack dan pengguna dengan keterbatasan motorik. Tombol utama dipakai untuk berpindah tab atau menyelesaikan alur.
- Skala font sistem didukung; ayat Arab harus utuh, berarah RTL, dan tidak diperlakukan sebagai elemen hadiah.
- Peta: satu aksen negeri, satu aksen progres, latar netral. Gunakan world-theme.json sebagai rekomendasi baru, bukan konfigurasi yang sudah diimplementasi dalam aplikasi.
