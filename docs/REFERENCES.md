# Referensi Ilmiah, Panduan UI/UX, dan Skills — Amma

Dokumen ini merangkum rujukan akademik (jurnal, meta-analisis, panduan HCI/UX anak, dan studi gamifikasi Juz Amma) serta daftar *skills* dan *plugin* relevan yang menjadi acuan perancangan *user flow*, antarmuka mobile ramah anak, dan mekanika pembelajaran di **Amma**.

---

## 1. User Flow, UI/UX Mobile & Interaksi Sentuh untuk Anak

1. **Vatavu, R.-D., Cramariuc, G., & Schipor, D. M. (2015).**  
   *Touch interaction for children aged 3 to 6 years: Experimental findings and relationship to motor skills.*  
   *International Journal of Human-Computer Studies*, 74, 54–76.  
   DOI: [`10.1016/j.ijhcs.2014.10.007`](https://doi.org/10.1016/j.ijhcs.2014.10.007)  
   - **Penerapan di Amma:** target sentuh dan zona seret dibuat lega pada arena *drag-and-drop* dengan *snap* magnetik yang toleran terhadap akurasi motorik halus anak ([MiniGames.kt](../app/src/main/java/id/amma/MiniGames.kt), [IslandScreen.kt](../app/src/main/java/id/amma/IslandScreen.kt)), disertai alternatif *tap-to-place* agar anak tetap dapat menyelesaikan misi tanpa kesulitan menarik objek.

2. **Nielsen Norman Group (NN/g).**  
   *UX Design for Children (Ages 3–12)* & *Design for Kids Based on Their Stage of Physical Development* (`https://www.nngroup.com`).  
   - **Penerapan di Amma:**
     - **Navigasi linear minim langkah:** maksimal 2 tab utama di bagian bawah (**Jelajah** dan **Mushaf**) agar alur pengguna jelas dan tidak membingungkan.
     - **Target sentuh besar & gestur sederhana:** mengandalkan *tap*, *swipe*, dan seret-taruh langsung dengan batas tombol bawah maksimal 2 aksi per layar (*less is more, less text is more*).
     - **Umpan balik instan multi-sensori:** animasi *spring*, perubahan warna status, serta umpan balik haptik di [Motion.kt](../app/src/main/java/id/amma/Motion.kt).

3. **Google Material Design 3 & Android Accessibility Guidelines.**  
   (`https://m3.material.io`, `https://developer.android.com`)  
   - **Penerapan di Amma:** seluruh elemen interaktif mengikuti target minimal `48×48 dp`, kontras komponen grafis ≥ 3:1, pembeda state aktif/nonaktif pada bilah navigasi ([MainActivity.kt](../app/src/main/java/id/amma/MainActivity.kt)), serta deskripsi aksesibilitas semantik untuk semua 37 ikon surah ([SurahEmblems.kt](../app/src/main/java/id/amma/SurahEmblems.kt)).

---

## 2. Game Edukasi Anak, Beban Kognitif & Ilmu Kognitif Hafalan

4. **Sailer, M., & Homner, L. (2020).**  
   *The Gamification of Learning: a Meta-analysis.*  
   *Educational Psychology Review*, 32(1), 77–112.  
   DOI: [`10.1007/s10648-019-09498-w`](https://doi.org/10.1007/s10648-019-09498-w)  
   - **Temuan & Penerapan:** meta-analisis menunjukkan dampak positif gamifikasi terhadap hasil belajar kognitif (g = 0,49), motivasi (g = 0,36), dan perilaku (g = 0,25), dengan **narasi/fiksi permainan** sebagai salah satu penguat utama — diterapkan di Amma lewat konsep 9 Negeri, maskot Nuri, lencana surah, dan Pulauku.

5. **Mayer, R. E. (2022).**  
   *Cognitive Theory of Multimedia Learning.*  
   Dalam *The Cambridge Handbook of Multimedia Learning* (Edisi ke-3).  
   DOI: [`10.1017/9781108894333.008`](https://doi.org/10.1017/9781108894333.008) *(edisi pertama: [`10.1017/CBO9780511816819.004`](https://doi.org/10.1017/CBO9780511816819.004))*  
   - **Penerapan di Amma:** prinsip *dual-coding* dan pengurangan beban kognitif ekstrinsik (*extraneous load*) — menyandingkan ikon visual bertema *main idea* (seperti kaligrafi `الله` pada Al-Ikhlas dan `اقْرَأْ` pada Al-‘Alaq), 564 audio murotal lokal, dan teks antarmuka yang sangat ringkas.

6. **Roediger, H. L., & Karpicke, J. D. (2006) & Karpicke, J. D., & Roediger, H. L. (2008).**  
   *Test-Enhanced Learning: Taking Tests Improves Long-Term Retention.* (*Psychological Science*, 17(3), 249–255; DOI: [`10.1111/j.1467-9280.2006.01693.x`](https://doi.org/10.1111/j.1467-9280.2006.01693.x))  
   *The Critical Importance of Retrieval for Learning.* (*Science*, 319(5865), 966–968; DOI: [`10.1126/science.1152408`](https://doi.org/10.1126/science.1152408))  
   - **Penerapan di Amma:** menjadi landasan fitur **Lengkapi Ayat Rumpang** untuk semua 564 ayat ([ClozeScreen.kt](../app/src/main/java/id/amma/ClozeScreen.kt)), **Susun Ayat**, kartu balik 3D **Murajaah**, dan **Kuis Makna** — menguji ingatan aktif (*retrieval practice*) menghasilkan retensi jangka panjang lebih tinggi daripada sekadar membaca ulang pasif.

7. **Adaptive Scaffolding & Penurunan Beban Kognitif pada Game Edukasi.**  
   - *Effects of adaptive scaffolding on performance, cognitive load and engagement in game-based learning: a randomized controlled trial.* (2024). DOI: [`10.1007/s12909-024-05698-z`](https://doi.org/10.1007/s12909-024-05698-z)  
   - *Can digital games ease cognitive load? A systematic review and meta-analysis in mathematics learning.* (*Jurnal Math Educator Nusantara*, 11(2)). DOI: [`10.29407/jmen.v11i2.27331`](https://doi.org/10.29407/jmen.v11i2.27331)  
   - **Penerapan di Amma:** pembagian misi menjadi 5 langkah mikro berurutan (*Eksplorasi → Makna → Dengar → Susun Ayat → Murajaah*) menjaga memori kerja anak tetap fokus satu tugas pada satu waktu.

---

## 3. Gamifikasi & Aplikasi Mobile Hafalan Al-Qur'an / Juz Amma

8. **Che Hassan, S. H., Wan Shamsuddin, S. N., & Yusof, N. H. (2023).**  
   *Towards Designing a Framework for Adaptive Gamification Learning Analytics in Quranic Memorisation.*  
   *Pertanika Journal of Science and Technology*, 31(1).  
   DOI: [`10.47836/pjst.31.1.16`](https://doi.org/10.47836/pjst.31.1.16)

9. **International Journal on Informatics for Development (2023).**  
   *Quran Memorization Technologies and Methods: Literature Review.*  
   DOI: [`10.14421/ijid.2023.3719`](http://dx.doi.org/10.14421/ijid.2023.3719)

10. **Fanani, L., et al. (2021).**  
    *Gamification for Mobile-Based Al-Quran Writing Learning Applications.*  
    *International Journal of Emerging Trends in Engineering Research (IJETER)*.  
    DOI: [`10.30534/ijeter/2021/06922021`](https://doi.org/10.30534/ijeter/2021/06922021)

11. **Layyinah, R., Muhtadi, A., & Asad, M.**  
    *Juz 'Amma Memorization Board Game: An Educational Media to Enhance Students' Interest and Ability in Qur'an Memorization.*  
    *Profesi Pendidikan Dasar*, 12(3).  
    DOI: [`10.23917/ppd.v12i3.12730`](https://doi.org/10.23917/ppd.v12i3.12730)

12. **Advances in Human-Computer Interaction (2021).**  
    *Alpha Testing of EzHifz Application: Al-Quran Memorization Tool.*  
    DOI: [`10.1155/2021/5567001`](https://doi.org/10.1155/2021/5567001)

- **Relevansi Kolektif di Amma:** menguatkan pemakaian elemen progres bertahap, lencana, *streak*, murotal berulang (`1× / 3× / 5×`), evaluasi mandiri melalui soal rumpang & murajaah, serta arsitektur **100% offline tanpa izin internet dan tanpa iklan** agar aman digunakan anak.

---

## 4. Skills & Plugin Agen yang Relevan untuk Pengembangan Amma

### Skills yang Sudah Terpasang di Lingkungan Kerja
| Skill | Fokus Utama | Penggunaan di Amma |
|---|---|---|
| `impeccable` | Audit UI/UX, *user flow*, aksesibilitas Android, simplifikasi kontrol & hierarki visual | Menjaga navigasi 2 tab, ukuran sentuh ≥ `48 dp`, bahasa antarmuka sederhana, serta kejelasan layar |
| `ui-taste` | Standar *craftsmanship* visual (*anti-UI-slop*), keseimbangan spasi, tipografi & warna | Konsistensi palet Negeri, kartu bersih, serta integrasi ikon 3D *main idea* + `Amiri Quran` |
| `animate` | Pemilihan kurva gerak, durasi *spring*, gestur interaktif, interupsi & *Reduce Motion* | Animasi *spring*, kartu balik 3D *Murajaah* & *Memory*, *drag-and-drop* langsung, serta efek salah ([Motion.kt](../app/src/main/java/id/amma/Motion.kt)) |

### Plugin Tambahan dari Agent Marketplace (Opsional untuk Dipasang)
| Plugin | ID Katalog | Manfaat |
|---|---|---|
| **Mobbin** | `antigravity-plugins-partners/plugin/mobbin` | Referensi pola layar & *user flow* aplikasi mobile produksi nyata (600.000+ layar) untuk membandingkan alur belajar, gamifikasi, dan *empty states* |
| **Android CLI** | `antigravity-plugins-official/plugin/android-cli-plugin` | Perkakas & alur kerja khusus pengembangan Android untuk mempercepat *build*, *debugging*, dan pengujian perangkat |
| **Figma** | `antigravity-plugins-partners/plugin/figma` | Membaca desain Figma Amma secara langsung dan menyinkronkan token desain dengan kode Jetpack Compose |
