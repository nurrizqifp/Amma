# Changelog

## v1.2.0 (build 17) — 19 Desember 2026

- **Navbar tanpa kedip:** status aktif tab bawah berganti seketika dan perpindahan tab memakai fade-in di atas layar lama tanpa fade-out ganda.
- **Uji update in-place:** rilis GitHub `v1.1.1` (`versionCode 3`) diperbarui ke `v1.2.0` (`versionCode 17`) dengan `adb install -r`; bookmark An-Naba ayat 2 tetap utuh, tanpa crash.

## v1.2.0 (build 16) — 19 Desember 2026

- **Peta Lebih Bersih:** Menghapus sapaan `Halo, <Nama>!` dan menaikkan *feather* langit atas (148 dp) hingga halus tepat di bawah pil `Negeri Awan ⌄`; bar atas kini melayang di atas peta ([ExploreScreens.kt](app/src/main/java/id/amma/feature/explore/ExploreScreens.kt)).

## v1.2.0 (build 15) — 19 Desember 2026

- **Transisi Latar Peta Mulus Antar Negeri & Perapian Pil Dunia:** Memindahkan `Image(R.drawable.clouds)` beserta *feather* langit atas/bawah ke belakang `HorizontalPager` dengan interpolasi `lerp(WorldSkyColors[currentWorld], WorldSkyColors[targetWorld], blendFraction)` dan *parallax* horizontal kontinu (`scaleX = 1.18f`, `translationX` terarah) sehingga menghilangkan garis sambungan vertikal saat menggeser antar negeri. Membungkus `AmmaChunkyCard` pemilih dunia di dalam `Box(Modifier.weight(1f), contentAlignment = Alignment.CenterStart)` dan menyelaraskan `heightIn(min = 48.dp - shadowSm)` + `padding(horizontal = 16.dp, vertical = 8.dp)` agar pil `Negeri Awan ⌄` pas membungkus teks tanpa ruang kosong berlebih dan sejajar vertikal dengan chip statistik ([ExploreScreens.kt](app/src/main/java/id/amma/feature/explore/ExploreScreens.kt)).

## v1.2.0 (build 14) — 19 Desember 2026

- **Polesan Sapaan & Latar Peta Negeri Awan:** Memperbesar dan menengahkan sapaan `Halo, <Nama>!` di atas Peta Negeri Awan ([ExploreScreens.kt](app/src/main/java/id/amma/feature/explore/ExploreScreens.kt)), menambahkan `clipToBounds()` pada latar awan `graphicsLayer` agar tidak meluap ke area teks/indikator halaman, serta memberi *feather* gradien langit lembut di tepi atas dan bawah di belakang nodus surah.

## v1.2.0 (build 13) — 19 Desember 2026

- **Perbaikan Akurasi Spotlight Coach Marks:** Menggunakan `boundsInWindow`/`positionInWindow`, animasi *morph* `RoundRect` tunggal untuk cutout/border/pulse, pendaftaran target terbatas pada `pagerState.settledPage`, serta pembaruan koordinat otomatis saat tutorial diulang. Seluruh 7 langkah (`1/7`–`7/7`) terverifikasi presisi pada emulator `Pixel_8a`.
- **Input Nama Ketikan Saja & Tanpa Izin Mikrofon:** Menghapus `OfflineNameInput.kt`, tombol mikrofon, waveform suara di onboarding/Pengaturan, serta izin `RECORD_AUDIO` dari `AndroidManifest.xml` (kini tanpa izin runtime sama sekali).
- **Penghapusan Petunjuk Suara TTS:** Menghapus `OfflinePrompt.kt`, integrasi `TextToSpeech` di `AudioCoordinator.kt`, serta tombol speaker panduan mati di onboarding, Nuri, Detail Surah, Misi, Rumpang, Harakat, dan Menulis. **Murotal Al-Qur'an lokal (`564` file `.m4a`) dan efek suara UI tetap dipertahankan penuh.**

## v1.2.0 (build 12) — 18 Desember 2026

- **Standardisasi Navigasi & Tata Letak Global Material Design 3:** Mempromosikan navigasi utama menjadi **4 tab bawah standar MD3** (*Jelajah*, *Mushaf*, *Pulau*, *Profil*) di [AmmaDestination.kt](app/src/main/java/id/amma/core/navigation/AmmaDestination.kt) dan [Components.kt](app/src/main/java/id/amma/core/designsystem/Components.kt), membersihkan Top Bar Peta ([ExploreScreens.kt](app/src/main/java/id/amma/feature/explore/ExploreScreens.kt)), serta menyatukan `AppTopBar` datar rata kiri di seluruh layar.
- **Halaman Profil & Pengaturan Terpisah:** Tab **Profil** sekarang berfokus pada progres, target harian, Studio Nuri, dan lencana dengan tombol **⚙️ Pengaturan** di kanan atas menuju `SettingsScreen` penuh (mendukung `imePadding()`, `ImeAction.Done`, serta seluruh pengaturan profil anak, bahasa, usia, target, huruf Arab, suara, dan ulangi tutorial).
- **Perapian Layar Misi & Aktivitas:** Menghadirkan `MissionSessionTopBar` satu baris pada misi (menggantikan tombol `<` + `×` ganda & progress bar bertumpuk), memindahkan *segmented control* Pulau/Nuri ke bawah header atas, menghilangkan *nested card* di Detail Surah & Menggambar, menyederhanakan opsi ganjil di Rumpang, mengelompokkan Studio Nuri (*Huruf & Ayat* / *Gerak & Kreatif*), dan menyinkronkan 7 target Coach Marks (`ui_languages.json` diperbarui menjadi 483 entri).

## v1.2.0 (build 11) — 18 Desember 2026

- **Halaman Profil & Preferensi Terpadu:** Layar Profil ([ProgressScreen.kt](app/src/main/java/id/amma/feature/profile/ProgressScreen.kt)) diperbarui menjadi dua mode bawah (**Progres** dan **Preferensi**) sehingga pengguna dapat mengubah nama panggilan (ketik manual maupun suara lokal), gaya Nuri, 4 bahasa aplikasi langsung (2×2), jenjang usia & target harian, ukuran huruf Arab + tampilkan terjemahan Mushaf, efek suara/getaran/reduce-motion, serta tombol ulangi tutorial tanpa mengulang wizard onboarding awal.

## v1.2.0 (build 10) — 18 Desember 2026

- **Perbaikan Stabilitas Pra-Peta & Update In-Place (`versionCode 10`):** Menambahkan `OnAudioFocusChangeListener` pada `AudioFocusRequest` (mencegah crash `IllegalStateException` saat panduan TTS / pemutaran audio), mengganti inisialisasi `lateinit` TTS dengan `AtomicReference`, mengamankan pelepasan `SpeechRecognizer`, batas `Canvas.radialGradient` di `NuriAvatar`/`CloudEntrance`, penjagaan step ganda di `PersonalOnboarding`, serta sinkronisasi recreation bahasa di `MainActivity`. Mendukung *update in-place* langsung di atas rilis `v1.1.0`–`v1.2.0 (build 9)`.

- **Perombakan Aset & Visual:** Menghapus latar kotak dan halo tepi pada `nuri.webp` (`400×400` RGBA) serta 14 aset foreground/item dekorasi melalui `tools/polish_assets.py`.
- **Interactive Nuri & Guidance Engine:** Menambahkan `NuriCompanion` dengan 10 status ekspresi kontekstual, `AdaptiveGuidance` (eskalasi bantuan Level 0–4 + animasi demonstrasi gestur), dan Coach Mark swipe horizontal pada peta.
- **Alur Non-Linear & Active Recall:** Mengatur ulang 7 aktivitas belajar (`Jelajah → Dengar → Rumpang → Menulis → Susun → Menggambar → Tantangan`), memungkinkan akses bebas seluruh aktivitas di surah terbuka dengan migrasi progres lama tanpa kehilangan data (`slp_<index>` & `MissionJourney`), dan mengintegrasikan latihan *Active Recall* pada `QuizScreen`.
- **Menulis & Menggambar Tematik:** Menyatukan kurikulum menulis bertahap (`WritingCurriculum` + `WritingValidator` native) pada kanvas 1:1, serta menghadirkan 37 tema siluet surah (`DrawingCurriculum` + `DrawingValidator`) di `CreativeCanvas`.
- **AudioCoordinator & Ergonomi:** Menyatukan koordinasi murotal, offline TTS Nuri, SoundPool (`Feedback` async I/O loader), dan mikrofon agar audio tidak bertabrakan; memindahkan kontrol utama Reader, Pulau/Nuri, dan Detail Surah ke dock bawah (*thumb zone*).
- **Perbaikan Keterbacaan Harakat & Performa:** Memperbaiki pemotongan vertikal tanda baca Arab pada `Kenali Harakat` (terverifikasi pada `font_scale 1.0`, `1.3`, dan Arab RTL) serta menghilangkan rekomposisi & animasi latar berulang saat idle.

## v1.1.2 (build 8) — 17 Desember 2026

- Rumpang adaptif 564 ayat, tiga kelompok usia, slot bertahap, opsi audio, snap dan feedback.
- Menulis 28 huruf hijaiyah, lima harakat dan latihan kata kunci per surah dengan validasi lintasan.
- Studio: gambar bebas, mewarnai, stempel, ukuran kuas, hingga lima jari dan Undo/Redo per goresan.
- Subaktivitas misi adaptif, kontrol Mushaf selaras dan RTL; empat bahasa serta aset lokal dipertahankan.
- Kontrak checkpoint, XP dan progres lama tetap; lihat docs/RELEASE-v1.1.2.md untuk status verifikasi dan batasan.

## v1.1.1 (build 7) — 17 Desember 2026

- Polish onboarding, mikrofon RMS/pulse, kostum Nuri, transisi awan ke Coach Marks dan misi aktif.
- Validasi tracing, respons harakat, kabut organik, snapping lencana, riak ketukan, fling dan riwayat gambar dengan konfirmasi hapus.
- Invariant mission checkpoint, XP, profil dan lencana tetap kompatibel; tanpa dependensi runtime baru maupun izin internet.


## v1.1.1 (build 6) — 17 Desember 2026

- Onboarding personal 5 langkah, profil lokal dan target misi, 3 kategori pendidikan kompatibel dengan key usia lama.
- Voice-to-text lokal opsional dan panduan suara TTS lokal; izin mikrofon hanya saat diminta.
- Studio Nuri, tracing bentuk huruf dasar, harakat, scratch-off, fling, pinch/rotate, tap jumlah ayat dan kanvas multi-jari dengan stempel dan shake-to-clear opsional.
- Latihan disisipkan ke tahap misi yang relevan tanpa perubahan checkpoint/XP. Perbarui layout arena, kartu, pilihan kuis TK, avatar dan Reduce Motion.
- Tambahkan uji profil dan geometri gestur serta terjemahan UI empat bahasa.

## v1.1.1 (build 5) — 17 Desember 2026

- Dialog achievement otomatis setelah tahap ke-7, dengan lencana surah, progres 7/7, animasi XP, konfeti singkat, chime offline, serta akses peta atau surah berikutnya.
- Pengulangan tidak menambah XP dan memakai cue penyelesaian berbeda.
- Transisi halaman dan kartu lebih halus, gerakan awan/peta lembut, indikator misi aktif, feedback interaksi dan Nuri responsif. Pengaturan suara dan pengurangan gerakan tetap berlaku.
- Nama Amma dan versionName 1.1.1 tidak berubah.

## v1.1.1 (build 4) — 17 Desember 2026

- Nama aplikasi tetap Amma, versionName 1.1.1 dan versionCode 4.
- Ketujuh tahap wajib untuk misi baru; checkpoint disimpan dan dilanjutkan dari tahap terakhir yang selesai.
- Baca/dengar wajib menyelesaikan pemutaran setidaknya satu ayat, murajaah membuka setiap kartu, rumpang menyelesaikan semua soal, dan kuis menjawab tepat sebelum hadiah.
- Indonesia, Mandarin sederhana, Inggris, Arab dengan tafsir Al-Muyassar serta layout RTL. Semua sumber lokal.
- Kontrol aksi berupa ikon, label aksesibilitas tetap aktif. Teks konten dan pilihan jawaban tetap tersedia.
- Progres lama tetap dipertahankan. Pembaruan tidak memerlukan data online.

## Perubahan sebelumnya

- Menambahkan fitur **Lengkapi Ayat Rumpang** (`ClozeScreen.kt`) yang mencakup seluruh 37 surah dan 564 ayat di Juz Amma, termasuk penanganan ayat pembuka 1-kata dan opsi kata Arab asli tanpa duplikat, dengan dukungan *drag-and-drop* maupun *tap*, audio per ayat, dan petunjuk arti.
- Menambahkan pintasan **Rumpang** di layar Detail Surah dan bar atas Reader (Mushaf) agar semua surah dapat langsung dilatih.
- Menambahkan sistem animasi bersama (`Motion.kt`) yang menghormati setelan *Reduce Motion*, *press-scale* taktil, *shake* saat jawaban salah, transisi layar `AnimatedContent`, serta balik kartu 3D pada *Memory* dan *Murajaah*.
- Memperbaiki bug *drag-and-drop* pada Eksplorasi dan Pulauku agar objek langsung masuk ke sasaran saat dilepas (tanpa perlu diklik dulu), lengkap dengan *snap* magnetik dan *spring snap-back*.
- Menambahkan gestur interaktif tambahan: usap ke kiri pada cerita, usap ke atas pada detail surah & kotak hadiah, usap/seret kartu di *Susun Ayat*, serta elus/seret dekorasi di Pulauku & Nuri.
- Menyederhanakan navigasi bawah menjadi 2 tab utama (**Jelajah** dan **Mushaf**), memindahkan akses **Pulauku/Nuri** dan **Progres** ke bar atas peta, memangkas teks berlebih, dan membatasi maksimal 2 tombol di bagian bawah layar.

## v1.1.0 — 16 Desember 2026

- Perombakan arsitektur UI/UX dan navigasi (`Theme.kt`, `Icons.kt`, `Components.kt`, `AudioController.kt`, `AppState.kt`, serta layar modular untuk Peta, Mushaf, Detail Surah, Misi, Pulau, dan Progres).
- Penyederhanaan menjadi 4 tab utama (Jelajah, Mushaf, Pulau, Progres) dengan ikon vektor konsisten tanpa emoji pada navigasi.
- Perbaikan alur misi 5 langkah yang jelas (Eksplorasi → Makna → Dengar → Susun Ayat → Murajaah) beserta progress bar, back stack nyata, dan tombol keluar misi yang konsisten.
- Perbaikan bug logika: swipe peta dunia tidak lagi menimpa surah aktif, kontrol jeda/lanjut audio berfungsi penuh, status bookmark reaktif, serta perbaikan mini-game (`order`, `shake`, `match`, `sort`, dan dekorasi Pulauku tanpa popup drag yang meleset).
- Mushaf mendukung pencarian surah, pengurutan Mushaf (78–114) atau Terpendek (114–78), pintasan Lanjutkan Bacaan, pengatur ukuran huruf Arab, dan toggle terjemahan.

## v1.0.0 — 16 Desember 2026

- Aplikasi Android offline berbasis Kotlin dan Jetpack Compose.
- Atlas Juz Amma: 37 surah dan 564 audio ayat lokal.
- Negeri Awan, layar misi, gestur permainan, dan halaman baca/dengar.
- Progres tersimpan di perangkat tanpa akun.
- Android 10+; konfigurasi release menggunakan R8 minify dan resource shrinking.

> Ini build pengujian, belum dinyatakan lulus pengujian menyeluruh di perangkat fisik.

