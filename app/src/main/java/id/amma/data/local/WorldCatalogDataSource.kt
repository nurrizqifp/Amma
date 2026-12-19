package id.amma.data.local

import id.amma.R
import id.amma.domain.GamificationEngine
import id.amma.domain.model.GameplayType
import id.amma.domain.model.Quest
import id.amma.domain.model.SurahCatalogItem
import id.amma.domain.model.World

object WorldCatalogDataSource {
    private val worldNames = listOf(
        "Negeri Awan",
        "Negeri Taman",
        "Negeri Kafilah",
        "Negeri Jejak",
        "Negeri Cahaya",
        "Negeri Pagi",
        "Negeri Langit",
        "Negeri Perenungan",
        "Negeri Tanda Alam",
    )

    private val landResIds = listOf(
        R.drawable.land0,
        R.drawable.land1,
        R.drawable.land2,
        R.drawable.land3,
        R.drawable.land4,
        R.drawable.land5,
        R.drawable.land6,
        R.drawable.land7,
        R.drawable.land8,
    )

    private val worldsByLanguage = mutableMapOf<String, List<World>>()
    val worlds: List<World> get() = worldsByLanguage.getOrPut(id.amma.core.locale.AppLocale.code) { buildWorlds() }
    private fun buildWorlds(): List<World> = List(GamificationEngine.TOTAL_WORLDS) { w ->
        World(
            index = w,
            name = id.amma.core.locale.tr(worldNames[w]),
            surahRange = GamificationEngine.surahRangeForWorld(w),
            landResId = landResIds[w],
        )
    }

    private val tokenResIds = listOf(
        R.drawable.token0, R.drawable.token1, R.drawable.token2, R.drawable.token3,
        R.drawable.token4, R.drawable.token5, R.drawable.token6, R.drawable.token7,
        R.drawable.token8, R.drawable.token9, R.drawable.token10, R.drawable.token11,
        R.drawable.token12, R.drawable.token13, R.drawable.token14, R.drawable.token15,
        R.drawable.token16, R.drawable.token17, R.drawable.token18, R.drawable.token19,
        R.drawable.token20, R.drawable.token21, R.drawable.token22, R.drawable.token23,
        R.drawable.token24, R.drawable.token25, R.drawable.token26, R.drawable.token27,
        R.drawable.token28, R.drawable.token29, R.drawable.token30, R.drawable.token31,
        R.drawable.token32, R.drawable.token33, R.drawable.token34, R.drawable.token35,
        R.drawable.token36,
    )

    private val coverResIds = listOf(
        R.drawable.cover0, R.drawable.cover1, R.drawable.cover2, R.drawable.cover3,
        R.drawable.cover4, R.drawable.cover5, R.drawable.cover6, R.drawable.cover7,
        R.drawable.cover8, R.drawable.cover9, R.drawable.cover10, R.drawable.cover11,
        R.drawable.cover12, R.drawable.cover13, R.drawable.cover14, R.drawable.cover15,
        R.drawable.cover16, R.drawable.cover17, R.drawable.cover18, R.drawable.cover19,
        R.drawable.cover20, R.drawable.cover21, R.drawable.cover22, R.drawable.cover23,
        R.drawable.cover24, R.drawable.cover25, R.drawable.cover26, R.drawable.cover27,
        R.drawable.cover28, R.drawable.cover29, R.drawable.cover30, R.drawable.cover31,
        R.drawable.cover32, R.drawable.cover33, R.drawable.cover34, R.drawable.cover35,
        R.drawable.cover36,
    )

    private val stories = listOf(
        "Saat ada bisikan buruk, kepada siapa kita memohon perlindungan?",
        "Langit mulai terang. Kita berlindung kepada Allah, Tuhan yang menguasai subuh.",
        "Surah Al-Ikhlas menegaskan bahwa Allah Maha Esa, tempat bergantung segala sesuatu.",
        "Ranting ini mengingatkan kita pada pembawa kayu bakar dalam kisah Abu Lahab.",
        "Saat mendapat pertolongan dan kemenangan, ingatlah untuk bertasbih dan memohon ampun.",
        "Kita teguh dalam beribadah dan menghormati perbedaan.",
        "Nuri melihat air mengalir ke kebun. Apa saja nikmat yang bisa kamu syukuri?",
        "Temanmu belum makan. Apa yang bisa kamu bagikan?",
        "Kafilah Quraisy melakukan perjalanan pada musim dingin dan musim panas.",
        "Pasukan bergajah datang. Apa yang terjadi dengan rencana mereka?",
        "Sebelum mengirim pesan, baca sekali lagi. Adakah kata yang menyakiti teman?",
        "Dari pagi sampai malam, waktu terus berlalu. Apa kebaikanmu hari ini?",
        "Saat sibuk mengumpulkan barang, masih ingatkah kita untuk bersyukur?",
        "Pada hari kiamat, setiap kebaikan ditimbang. Mari perbanyak amal yang memberatkan timbangan kebaikan.",
        "Dengar derap kuda yang berlari kencang. Perhatikan pembuka surah ini.",
        "Bumi berguncang. Bahkan kebaikan sekecil apa pun akan terlihat balasannya.",
        "Buka lembaran. Surah ini menyebut seorang rasul yang membacakan lembaran suci.",
        "Malam penuh kemuliaan. Kedamaian berlangsung hingga fajar terbit.",
        "Dengan pena, kita mencatat ilmu baru. Apa yang ingin kamu pelajari?",
        "Tin dan zaitun disebut bersama di awal surah ini.",
        "Tas yang berat telah diangkat. Bersama kesulitan ada kemudahan.",
        "Cahaya pagi kembali. Ingatlah untuk menyayangi anak yatim.",
        "Siang berganti malam. Setiap orang menempuh usaha yang berbeda.",
        "Amati cahaya matahari. Benda langit apa yang disebut setelahnya?",
        "Jalan mendaki terasa berat. Salah satu kebaikan ialah memberi makan saat kelaparan.",
        "Saat fajar menyingsing, dengarkan bagaimana surah ini dimulai.",
        "Dari unta hingga langit dan gunung, perhatikan ciptaan Allah di sekitarmu.",
        "Sucikanlah nama Tuhanmu Yang Mahatinggi, Pencipta langit, bumi, dan segala yang tumbuh.",
        "Di malam hari, cahaya bintang menembus gelap.",
        "Pandang langit yang memiliki gugusan bintang.",
        "Langit terbelah. Dengarkan gambaran di awal surah ini.",
        "Saat berjualan, cukupkan takaran untuk setiap pembeli.",
        "Langit terbelah dan bintang-bintang jatuh berserakan.",
        "Bayangkan saat matahari digulung. Dengarkan awal surah ini.",
        "Air turun, tanaman tumbuh. Pernahkah kamu memperhatikan asal makananmu?",
        "Perhatikan air, padang rumput, dan gunung yang terpancang.",
        "Air turun dari awan, lalu tumbuh biji-bijian dan kebun yang lebat.",
    )

    private val emblemDescriptions = listOf(
        "An-Nas: Perisai perlindungan kepada Allah",
        "Al-Falaq: Fajar dan perlindungan dari gelap",
        "Al-Ikhlas: Lafaz Allah, keesaan Allah",
        "Al-Lahab: Api dan ranting pembawa kayu",
        "An-Nasr: Tasbih syukur atas pertolongan Allah",
        "Al-Kafirun: Masjid, keteguhan beribadah",
        "Al-Kautsar: Sungai nikmat yang melimpah",
        "Al-Ma'un: Berbagi makanan kepada sesama",
        "Quraisy: Kafilah unta dagang Quraisy",
        "Al-Fil: Pasukan gajah yang tertahan",
        "Al-Humazah: Hentikan ucapan yang menyakiti",
        "Al-'Asr: Waktu yang sangat berharga",
        "At-Takasur: Harta berlimpah dan rasa syukur",
        "Al-Qari'ah: Timbangan amal kebaikan",
        "Al-'Adiyat: Kuda perang yang berlari kencang",
        "Az-Zalzalah: Guncangan bumi di hari akhir",
        "Al-Bayyinah: Lembaran kitab suci yang nyata",
        "Al-Qadr: Lentera malam kemuliaan dan fajar",
        "Al-'Alaq: Bacalah (Iqra) dengan pena ilmu",
        "At-Tin: Buah tin sebagai sumpah mulia",
        "Asy-Syarh: Hati lapang diterangi kemudahan",
        "Ad-Duha: Cahaya pagi yang memberi harapan",
        "Al-Lail: Malam yang menutup siang",
        "Asy-Syams: Matahari yang bersinar terang",
        "Al-Balad: Negeri mulia dan jalan mendaki",
        "Al-Fajr: Terbit fajar di waktu subuh",
        "Al-Gasyiyah: Gurun, langit, dan ciptaan Allah",
        "Al-A'la: Al-A'la, Tuhan Yang Mahatinggi",
        "At-Tariq: Bintang malam yang menembus gelap",
        "Al-Buruj: Rasi bintang di langit",
        "Al-Insyiqaq: Langit yang terbelah oleh cahaya",
        "Al-Mutaffifin: Timbangan jujur dalam takaran",
        "Al-Infitar: Catatan amal saat bintang berjatuhan",
        "At-Takwir: Matahari yang digulung redup",
        "'Abasa: Mushaf pengingat dan keadilan sikap",
        "An-Nazi'at: Gunung yang terpancang teguh",
        "An-Naba': Berita besar tentang hari kebangkitan",
    )

    private val rawQuests = """
An-Nas|Seret perisai ke anak|🛡 👦 🌳|drag|1
Al-Falaq|Angkat matahari ke langit|☀️ ☁️ 🌊|up|1
Al-Ikhlas|Temukan lafaz Allah|الله 🌙 ☁️|find|1
Al-Lahab|Kumpulkan ranting ke keranjang|🌿 🧺 🍂|pair|4
An-Nasr|Sentuh tasbih tiga kali|📿 🌷 🌱|tap|3
Al-Kafirun|Temukan pasangan simbol ibadah|🕌 🌙 📿|match|6
Al-Kautsar|Alirkan air ke kebun|💧 🌱 🌵|drag|1
Al-Ma’un|Bagikan kedua bekal|🍞 👧 🍎|pair|3
Quraisy|Ikuti perjalanan musim dingin ke panas|❄️ 🐪 ☀️|order|2
Al-Fil|Cari gajah di antara pohon|🐘 🌲 🌳|find|1
Al-Humazah|Tutup ucapan yang menyakiti|🤐 💬 💰|drag|1
Al-‘Asr|Ikuti waktu dari pagi ke malam|🌅 ☀️ 🌙|order|1
At-Takasur|Pasangkan pengingat syukur|🪙 💧 🏠|match|8
Al-Qari’ah|Temukan timbangan amal|⚖️ 🍂 🌿|find|6
Al-‘Adiyat|Ketuk kuda mengikuti derapnya|🐎 🌄 🌪|tap|1
Az-Zalzalah|Geser tanah ke kiri dan kanan|🌍 🏔 🌋|shake|1
Al-Bayyinah|Buka lembaran dengan usapan|📜 📖 ✨|slide|2
Al-Qadr|Telusuri malam hingga fajar|🌙 ⭐ 🌅|order|5
Al-‘Alaq|Seret pena ke buku|🖋 📖 🍃|drag|4
At-Tin|Temukan pasangan buah dan gunung|🍈 🌿 ⛰|match|1
Asy-Syarh|Angkat beban hingga hati lapang|💛 ☁️ 🌱|up|2
Ad-Duha|Usap malam menuju pagi|🌙 🌅 🌿|slide|1
Al-Lail|Ikuti senja sampai malam|☀️ 🌇 🌙|order|1
Asy-Syams|Cari matahari di balik awan|☀️ ☁️ 🌥|find|1
Al-Balad|Bawa bekal ke puncak|🍞 ⛰ 🌳|up|14
Al-Fajr|Bangunkan fajar dengan tiga ketukan|🌄 🌙 🌌|tap|1
Al-Gasyiyah|Amati unta, langit, lalu gunung|🐪 ☁️ ⛰|order|17
Al-A‘la|Pasangkan tanda kebesaran-Nya|الأعلى 🌿 ☁️|match|1
At-Tariq|Naikkan bintang menembus malam|🌟 🌌 🌙|up|3
Al-Buruj|Pasangkan benda langit|🌠 🌙 ⭐|match|1
Al-Insyiqaq|Geser awan membuka langit|🌌 ☁️ 🌙|slide|1
Al-Mutaffifin|Letakkan dua buah pada timbangan|🍎 ⚖️ 🍎|pair|3
Al-Infitar|Temukan bintang yang tersebar|⭐ ☁️ 🌙|find|2
At-Takwir|Geser matahari ke balik bukit|☀️ 🌄 🌑|slide|1
‘Abasa|Ikuti hujan hingga panen|🌧 🌱 🍇|order|25
An-Nazi‘at|Susun bentang bumi dan gunung|🌊 🌍 ⛰|pair|32
An-Naba’|Urutkan awan, hujan dan tanaman|☁️ 💧 🌱|order|14
""".trim().lines()

    private val catalogByLanguage = mutableMapOf<String, List<SurahCatalogItem>>()
    val surahCatalog: List<SurahCatalogItem> get() = catalogByLanguage.getOrPut(id.amma.core.locale.AppLocale.code) { buildCatalog() }
    private fun buildCatalog(): List<SurahCatalogItem> = rawQuests.mapIndexed { idx, line ->
        val parts = line.split('|')
        val quest = Quest(
            surahName = parts[0],
            hint = id.amma.core.locale.tr(parts[1]),
            icons = parts[2].split(' '),
            gameplayType = GameplayType.fromKey(parts[3]),
            ayah = parts[4].toInt(),
        )
        SurahCatalogItem(
            index = idx,
            worldIndex = GamificationEngine.worldIndexForSurah(idx),
            quest = quest,
            story = id.amma.core.locale.tr(stories[idx]),
            emblemDescription = if (id.amma.core.locale.AppLocale.code == "id") emblemDescriptions[idx] else id.amma.core.locale.tr(stories[idx]),
            tokenResId = tokenResIds[idx],
            coverResId = coverResIds[idx],
        )
    }
}
