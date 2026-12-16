package id.amma

import android.content.SharedPreferences
import android.media.MediaPlayer
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.*
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.pager.*
import androidx.compose.foundation.shape.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.*
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.*
import androidx.compose.ui.text.style.*
import androidx.compose.ui.unit.*
import java.time.LocalDate
import kotlin.math.*
import kotlinx.coroutines.*
import org.json.JSONArray

private val ink = Color(0xff223e56)
private val violet = Color(0xff6343b5)
private val snow = Color.White
private val ice = Color(0xffedf5ff)
private val mint = Color(0xffcaf4df)
private val round = RoundedCornerShape(24.dp)
private val center = Alignment.CenterHorizontally
private val full = Modifier.fillMaxWidth()
private val arabic = FontFamily(Font(R.font.amiri))
private val themeColors =
    listOf(
        0xffb3eadc,
        0xffffe0ae,
        0xffdcd1ff,
        0xffffbfa6,
        0xffb4ecdf,
        0xffd9dbf6,
        0xffb9e4ff,
        0xffffdfb8,
        0xfffbdcb1,
        0xffd6d5ff,
        0xffc7ecff,
        0xfffff1ba,
        0xffdcc8f4,
        0xffffcedc,
        0xfff4dec9,
        0xffb5e3ec,
        0xffd5eee3,
        0xffb5bee9,
        0xfffce4b8,
        0xffdfcdfa,
        0xffbfe8e6,
        0xffffe9a6,
        0xffc2caf1,
        0xfffff2a7,
        0xffd1e7cd,
        0xffffcf9b,
        0xffffe0ac,
        0xffbdebc2,
        0xffc4cff4,
        0xffbfbfec,
        0xffc2e6ff,
        0xfffbe6b6,
        0xffd6d0fc,
        0xffffd5b2,
        0xffffdce0,
        0xffdbeacd,
        0xffb7e6fe,
    )
private val sky =
    listOf(
        0xffbce6f6,
        0xffffdfc3,
        0xffdcdbfa,
        0xffffe9ca,
        0xffcbefd9,
        0xffceeaf3,
        0xfffce1de,
        0xffc6d2ed,
        0xffc6ebde,
    )

private fun Modifier.panel(bg: Color = snow) = clip(round).background(bg)

@Composable
private fun T(t: String, n: Int = 16, m: Modifier = Modifier, c: Color = ink) {
    Text(
        t,
        m,
        color = c,
        fontSize = n.sp,
        lineHeight = (n * 1.28f).sp,
        textAlign = TextAlign.Center,
        fontFamily = FontFamily(Font(R.font.nunito)),
    )
}

@Composable
private fun Action(label: String, go: () -> Unit) {
    T(label, 17, full.panel(violet).clickable(onClick = go).padding(15.dp), snow)
}

@Composable
private fun Art(id: Int, m: Modifier) {
    Image(painterResource(id), null, m)
}

@Composable
private fun Arab(text: String) {
    Text(
        text,
        full.padding(horizontal = 8.dp),
        fontFamily = arabic,
        fontSize = 31.sp,
        lineHeight = 64.sp,
        color = ink,
        textAlign = TextAlign.Center,
        style = androidx.compose.ui.text.TextStyle(textDirection = TextDirection.Rtl),
    )
}

private fun Modifier.swipe(done: () -> Unit) =
    pointerInput(done) {
        var dx = 0f
        detectHorizontalDragGestures(
            onDragStart = { dx = 0f },
            onDragEnd = { if (abs(dx) > 42.dp.toPx()) done() },
        ) { change, d ->
            change.consume()
            dx += d
        }
    }

class MainActivity : ComponentActivity() {
    private lateinit var prefs: SharedPreferences
    private lateinit var data: JSONArray
    private var page by mutableStateOf("map")
    private var index by mutableIntStateOf(0)
    private var completed by mutableIntStateOf(0)
    private var active by mutableIntStateOf(-1)
    private var repeat by mutableIntStateOf(1)
    private var audio: MediaPlayer? = null
    private var crown by mutableStateOf(false)
    private var fresh = false
    private val quest
        get() = quests[index]

    private val verses
        get() = data.getJSONObject(index).getJSONArray("verses")

    private fun verse(i: Int) = verses.getJSONObject(i).getString("text")

    private fun tr(i: Int) = verses.getJSONObject(i).getString("translation")

    private fun tip(t: String) = Toast.makeText(this, t, Toast.LENGTH_SHORT).show()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        prefs = getSharedPreferences("awan", MODE_PRIVATE)
        completed = prefs.getInt("done", 0).coerceIn(0, 37)
        crown = prefs.getBoolean("crown", false)
        index = minOf(36, completed)
        setContent {
            var ready by remember { mutableStateOf(false) }
            LaunchedEffect(Unit) {
                data =
                    withContext(Dispatchers.IO) {
                        assets.open("book.json").bufferedReader().use { JSONArray(it.readText()) }
                    }
                ready = true
            }
            MaterialTheme {
                if (ready) App()
                else
                    Box(Modifier.fillMaxSize().background(ice), Alignment.Center) {
                        Art(R.drawable.nuri, Modifier.size(140.dp))
                    }
            }
        }
    }

    override fun onStop() {
        stopAudio()
        super.onStop()
    }

    private fun stopAudio() {
        audio?.release()
        audio = null
        active = -1
    }

    private fun play(i: Int, remaining: Int = repeat, chain: Boolean = false) {
        stopAudio()
        if (i !in 0 until verses.length()) return
        val p = MediaPlayer()
        audio = p
        active = i
        try {
            val path =
                "audio/" +
                    (114 - index).toString().padStart(3, '0') +
                    (i + 1).toString().padStart(3, '0') +
                    ".m4a"
            assets.openFd(path).use {
                p.setDataSource(it.fileDescriptor, it.startOffset, it.length)
            }
            p.setOnPreparedListener { if (it === audio) it.start() }
            p.setOnErrorListener { mp, _, _ ->
                if (mp === audio) {
                    stopAudio()
                    tip("Audio tidak bisa diputar")
                }
                true
            }
            p.setOnCompletionListener {
                if (it === audio)
                    when {
                        remaining > 1 -> play(i, remaining - 1, chain)
                        chain -> play(i + 1, repeat, true)
                        else -> stopAudio()
                    }
            }
            p.prepareAsync()
        } catch (e: Exception) {
            stopAudio()
            tip("Audio tidak tersedia")
        }
    }

    private fun go(dest: String) {
        stopAudio()
        page = dest
    }

    private fun back() {
        go(
            when (page) {
                "nuri" -> "island"
                "read" -> "book"
                "story" -> "game"
                "memory" -> "story"
                "listen" -> "memory"
                "sort" -> "listen"
                "review" -> "sort"
                "bonus" -> "intro"
                else -> "map"
            }
        )
    }

    private fun complete() {
        fresh = index == completed
        if (fresh) completed++
        val day = LocalDate.now().toEpochDay()
        val prev = prefs.getLong("last", -1)
        val streak = prefs.getInt("streak", 0)
        prefs
            .edit()
            .putInt("done", completed)
            .putLong("last", day)
            .putInt(
                "streak",
                when (prev) {
                    day -> streak
                    day - 1 -> streak + 1
                    else -> 1
                },
            )
            .putInt("today", if (prev == day) prefs.getInt("today", 0) + 1 else 1)
            .apply()
        go("reward")
    }

    @Composable
    private fun App() {
        BackHandler(page != "map") { back() }
        val tabs = listOf("map", "missions", "island", "collection", "profile")
        val w = world(index)
        Column(
            Modifier.fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(Color(if (page in tabs) sky[w] else themeColors[index]), ice)
                    )
                )
                .safeDrawingPadding(),
            horizontalAlignment = center,
        ) {
            if (page == "atlas" || page == "book" || page == "nuri") {
                Row(full.padding(9.dp).panel(), verticalAlignment = Alignment.CenterVertically) {
                    T("‹", 32, Modifier.size(48.dp).clickable { go("map") })
                    T(
                        when (page) {
                            "atlas" -> "37 surah  ·  9 negeri"
                            "nuri" -> "Teman belajar"
                            else -> "Mushaf"
                        },
                        18,
                        Modifier.weight(1f),
                    )
                    Spacer(Modifier.width(48.dp))
                }
            } else if (page !in tabs) {
                Row(
                    full.padding(12.dp).panel().padding(4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    T("‹", 31, Modifier.size(48.dp).clickable { back() })
                    T(quest.name, 20, Modifier.weight(1f))
                    T("✕", 20, Modifier.size(48.dp).clickable { go("map") }.padding(top = 9.dp))
                }
            }
            Box(Modifier.weight(1f).fillMaxWidth(), Alignment.Center) {
                key(page, index.takeIf { page != "map" }) {
                    when (page) {
                        "map" -> MapView()
                        "read",
                        "listen" -> Reader()
                        "book" -> Books()
                        "atlas" -> Atlas()
                        "collection" -> Stats()
                        "nuri",
                        "island" -> Island()
                        "missions",
                        "profile" -> Stats()
                        else ->
                            Column(
                                full.verticalScroll(rememberScrollState()).padding(18.dp),
                                horizontalAlignment = center,
                                verticalArrangement = Arrangement.spacedBy(14.dp),
                            ) {
                                Stage()
                            }
                    }
                }
            }
            if (page in tabs)
                Row(
                    full.padding(9.dp).panel().padding(5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    tabs.forEachIndexed { i, id ->
                        Column(
                            Modifier.weight(1f)
                                .panel(if (page == id) Color(0xffede7ff) else snow)
                                .clickable { go(id) }
                                .padding(vertical = 7.dp),
                            horizontalAlignment = center,
                        ) {
                            T(listOf("🗺", "🎯", "🌳", "🏆", "🐰")[i], 21)
                            T(
                                listOf("Jelajah", "Misi", "Pulau", "Koleksi", "Profil")[i],
                                11,
                                c = if (page == id) violet else ink,
                            )
                        }
                    }
                }
        }
    }

    @Composable
    private fun MapView() {
        val pager = rememberPagerState(initialPage = world(index)) { 9 }
        LaunchedEffect(pager.settledPage) {
            if (world(index) != pager.settledPage) index = levels(pager.settledPage).first
        }
        HorizontalPager(pager, Modifier.fillMaxSize()) { w ->
            BoxWithConstraints(Modifier.fillMaxSize()) {
                val width = maxWidth
                val height = maxHeight
                val positions = levels(w).toList()
                val rowH = height * 0.73f / positions.size
                val drift = pager.currentPage - w + pager.currentPageOffsetFraction
                Image(
                    painterResource(R.drawable.clouds),
                    null,
                    Modifier.fillMaxSize().graphicsLayer {
                        translationX = drift * size.width * 0.12f
                        alpha = if (w == 0) 0.79f else 0.21f
                    },
                    contentScale = androidx.compose.ui.layout.ContentScale.FillBounds,
                )
                Row(
                    Modifier.align(Alignment.TopCenter).fillMaxWidth().padding(12.dp, 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    T("amma.", 25, Modifier.panel().clickable { go("atlas") }.padding(12.dp, 3.dp))
                    Spacer(Modifier.weight(1f))
                    T(
                        "🔥 " + streak(),
                        13,
                        Modifier.panel().clickable { go("missions") }.padding(12.dp, 8.dp),
                    )
                    T(
                        "⭐ " + completed * 30 + " XP",
                        13,
                        Modifier.panel().clickable { go("profile") }.padding(10.dp, 8.dp),
                    )
                }
                Column(
                    Modifier.align(Alignment.TopCenter)
                        .offset(y = 48.dp)
                        .panel()
                        .clickable { go("atlas") }
                        .padding(13.dp, 3.dp),
                    horizontalAlignment = center,
                ) {
                    T("DUNIA  0" + (w + 1), 10)
                    T(worlds[w], 19)
                }
                T(
                    "🗺 9",
                    13,
                    Modifier.align(Alignment.TopEnd)
                        .offset((-8).dp, 98.dp)
                        .panel()
                        .clickable { go("atlas") }
                        .padding(10.dp, 7.dp),
                )
                if (w != 0)
                    Canvas(Modifier.fillMaxSize()) {
                        for (j in 0 until positions.lastIndex) for (d in 1..9) {
                            val f = d / 10f
                            val px = if (j % 2 == 0) 0.34f + 0.32f * f else 0.66f - 0.32f * f
                            drawCircle(
                                Color(0xff7abaac),
                                3.dp.toPx(),
                                Offset(size.width * px, size.height * 0.87f - rowH.toPx() * (j + f)),
                            )
                        }
                    }
                positions.forEachIndexed { j, i ->
                    val px =
                        if (w == 0) listOf(0.64f, 0.42f, 0.64f, 0.42f)[j]
                        else if (j % 2 == 0) 0.34f else 0.66f
                    val py =
                        if (w == 0) height * listOf(0.886f, 0.668f, 0.445f, 0.225f)[j]
                        else height * 0.874f - rowH * j
                    val wide = minOf(width * 0.46f, 180.dp)
                    val diameter =
                        if (w == 0) minOf(59.dp, height * 0.079f) else minOf(91.dp, rowH * 0.66f)
                    Box(
                        Modifier.offset(width * px - wide / 2, py - diameter / 2 - 5.dp)
                            .size(wide, diameter + 38.dp)
                            .clickable {
                                index = i
                                if (i <= completed) go("intro")
                                else {
                                    tip(
                                        "Selesaikan " +
                                            quests[i - 1].name +
                                            " dulu. Bacaan tetap terbuka."
                                    )
                                    go("read")
                                }
                            }
                    ) {
                        Art(
                            covers[i],
                            Modifier.align(Alignment.TopCenter)
                                .size(diameter)
                                .clip(CircleShape)
                                .background(snow)
                                .padding(3.dp)
                                .clip(CircleShape)
                                .alpha(if (w == 0 || i <= completed) 1f else 0.68f),
                        )
                        Box(
                            Modifier.align(Alignment.TopCenter)
                                .offset(diameter * 0.45f, if (w == 0) diameter * 0.36f else 0.dp)
                                .size(27.dp)
                                .panel(if (i < completed) Color(0xff006655) else Color(0xff384265)),
                            Alignment.Center,
                        ) {
                            T(
                                if (i < completed) "✓" else if (i == completed) "▶" else "🔒",
                                13,
                                c = snow,
                            )
                        }
                        T(
                            quests[i].name,
                            13,
                            Modifier.align(Alignment.TopCenter)
                                .offset(y = diameter + 1.dp)
                                .shadow(2.dp, round)
                                .panel(if (i == completed && w == 0) Color(0xff994209) else snow)
                                .padding(15.dp, 5.dp),
                            if (i == completed && w == 0) snow else ink,
                        )
                    }
                }
                Art(
                    R.drawable.gift,
                    Modifier.align(Alignment.BottomStart)
                        .padding(14.dp, 30.dp)
                        .size(54.dp)
                        .panel()
                        .clickable { go("collection") },
                )
                T(
                    "📖",
                    19,
                    Modifier.align(Alignment.BottomEnd)
                        .padding(10.dp)
                        .panel()
                        .clickable { go("book") }
                        .padding(11.dp),
                )
            }
        }
    }

    @Composable
    private fun Atlas() {
        Column(
            full.verticalScroll(rememberScrollState()).padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            repeat(3) { row ->
                Row(full, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    repeat(3) { col ->
                        val w = row * 3 + col
                        val range = levels(w)
                        Column(
                            Modifier.weight(1f)
                                .panel()
                                .clickable {
                                    index = range.first
                                    go("map")
                                }
                                .padding(6.dp),
                            horizontalAlignment = center,
                        ) {
                            Art(
                                covers[range.first],
                                full.aspectRatio(1f).panel(Color(sky[w])).padding(7.dp),
                            )
                            T(worlds[w], 13, Modifier.heightIn(min = 38.dp).padding(top = 4.dp))
                            T("${range.first+1}–${range.last+1}", 12, Modifier.padding(6.dp))
                        }
                    }
                }
            }
            Action("Baca & dengarkan") { go("book") }
        }
    }

    private fun streak() =
        if (prefs.getLong("last", -1) >= LocalDate.now().toEpochDay() - 1) prefs.getInt("streak", 0)
        else 0

    @Composable
    private fun Books() {
        val start = prefs.getInt("bookmark", 78) - 78
        val list = rememberLazyListState(start.coerceIn(0, 36))
        Column(
            full.padding(15.dp),
            horizontalAlignment = center,
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            T("Juz Amma   •   37 surah", 21, full.panel().padding(14.dp))
            LazyColumn(state = list, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(37) { k ->
                    val i = 36 - k
                    Row(
                        full
                            .panel()
                            .clickable {
                                index = i
                                go("read")
                            }
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        T((k + 78).toString(), 14, Modifier.panel(ice).padding(9.dp))
                        T(quests[i].name, 17, Modifier.weight(1f))
                        T(data.getJSONObject(i).getString("total_verses") + " ayat", 13)
                        if (prefs.getInt("bookmark", 0) == k + 78) T(" 🔖")
                    }
                }
            }
        }
    }

    @Composable
    private fun Reader() {
        val n = verses.length()
        val start = if (page == "read") prefs.getInt("v$index", 0).coerceIn(0, n - 1) else 0
        val list = rememberLazyListState(start)
        LaunchedEffect(active) { if (active >= 0) list.animateScrollToItem(active) }
        Column(
            full.padding(horizontal = 14.dp),
            horizontalAlignment = center,
            verticalArrangement = Arrangement.spacedBy(9.dp),
        ) {
            Row(full.panel().padding(6.dp), verticalAlignment = Alignment.CenterVertically) {
                T(
                    if (active < 0) "▶  Putar surah" else "■  Berhenti",
                    15,
                    Modifier.weight(1f)
                        .panel(mint)
                        .clickable { if (active >= 0) stopAudio() else play(0, chain = true) }
                        .padding(13.dp),
                )
                T(
                    "↻  " + repeat + "×",
                    15,
                    Modifier.clickable {
                            repeat =
                                when (repeat) {
                                    1 -> 3
                                    3 -> 5
                                    else -> 1
                                }
                        }
                        .padding(13.dp),
                )
            }
            LazyColumn(
                Modifier.weight(1f),
                state = list,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(n) { v ->
                    Column(
                        full.panel(if (active == v) mint else snow).padding(14.dp),
                        horizontalAlignment = center,
                    ) {
                        Row(full, verticalAlignment = Alignment.CenterVertically) {
                            T("Ayat " + (v + 1), 14)
                            Spacer(Modifier.weight(1f))
                            T(
                                "🔖",
                                19,
                                Modifier.clickable {
                                        prefs
                                            .edit()
                                            .putInt("bookmark", 114 - index)
                                            .putInt("v$index", v)
                                            .apply()
                                        tip("Ayat ditandai")
                                    }
                                    .padding(12.dp),
                            )
                            T(
                                if (active == v) "■" else "▶",
                                18,
                                Modifier.panel(ice)
                                    .clickable { if (active == v) stopAudio() else play(v) }
                                    .padding(13.dp),
                                violet,
                            )
                        }
                        Arab(verse(v))
                        Text(
                            tr(v),
                            full.padding(6.dp),
                            fontSize = 16.sp,
                            lineHeight = 24.sp,
                            color = ink,
                        )
                    }
                }
            }
            if (page == "listen") Action("Susun ayat  →") { go("sort") }
            Spacer(Modifier.height(4.dp))
        }
    }

    @Composable
    private fun Stage() {
        when (page) {
            "intro" -> {
                Art(
                    covers[index],
                    Modifier.widthIn(max = 284.dp)
                        .fillMaxWidth()
                        .aspectRatio(1f)
                        .panel()
                        .swipe { go("game") }
                        .clickable { go("game") },
                )
                T("↑  Sentuh gambar untuk masuk", 15, Modifier.panel().padding(12.dp))
                T("Misi " + quest.name, 25)
                T(
                    data.getJSONObject(index).getString("translation") +
                        " · " +
                        verses.length() +
                        " ayat",
                    16,
                )
                T(
                    "📖   Baca & dengarkan",
                    16,
                    Modifier.panel().clickable { go("read") }.padding(18.dp),
                )
                T("Kuis bonus", 16, Modifier.panel(mint).clickable { go("bonus") }.padding(15.dp))
            }
            "game" -> {
                T("JELAJAH   •   " + (index + 1) + " / 37", 13, Modifier.panel().padding(13.dp))
                T(quest.hint, 21, full.panel().padding(16.dp))
                when (quest.mode) {
                    "match" -> Memory { go("story") }
                    "find",
                    "order",
                    "tap" -> Pick()
                    else -> DragGame()
                }
            }
            "story" -> {
                val a = quest.ayah - 1
                val pager = rememberPagerState { 2 }
                HorizontalPager(pager, full.height(408.dp)) { i ->
                    Column(
                        Modifier.fillMaxSize()
                            .padding(4.dp)
                            .panel()
                            .verticalScroll(rememberScrollState())
                            .padding(18.dp),
                        horizontalAlignment = center,
                    ) {
                        if (i == 0) {
                            Box(full.height(175.dp), Alignment.TopCenter) {
                                Art(lands[world(index)], Modifier.fillMaxSize())
                                Art(tokens[index], Modifier.size(90.dp))
                            }
                            T(data.getJSONObject(index).getString("translation"), 22)
                            T(stories[index], 16, Modifier.padding(top = 8.dp))
                            T("Geser untuk membaca  →", 14, Modifier.padding(12.dp), violet)
                        } else {
                            T(
                                "Ayat " + (a + 1) + "   🔊",
                                16,
                                Modifier.panel(ice).clickable { play(a) }.padding(12.dp),
                            )
                            Arab(verse(a))
                            T(tr(a), 16)
                        }
                    }
                }
                if (pager.currentPage == 1)
                    Action("Lanjut  →") { go(if (quest.mode == "match") "listen" else "memory") }
            }
            "memory" -> {
                T("Cari tiga pasangan", 21, full.panel().padding(15.dp))
                Memory { go("listen") }
            }
            "sort" -> Sort()
            "review" -> {
                var shown by remember { mutableStateOf(false) }
                var v by remember { mutableIntStateOf(0) }
                T("Murajaah  •  Ayat " + (v + 1), 20, full.panel().padding(15.dp))
                Column(
                    full.panel().swipe { shown = !shown }.padding(18.dp),
                    horizontalAlignment = center,
                ) {
                    if (shown) Arab(verse(v))
                    else {
                        Art(R.drawable.nuri, Modifier.size(135.dp))
                        T("Bacakan, lalu usap untuk cek", 16)
                    }
                    T(
                        "🔊  Dengarkan",
                        16,
                        Modifier.padding(top = 12.dp)
                            .panel(ice)
                            .clickable { play(v) }
                            .padding(15.dp),
                    )
                }
                if (shown) {
                    if (v < verses.length() - 1)
                        T(
                            "Ayat berikutnya  →",
                            16,
                            full
                                .panel()
                                .clickable {
                                    stopAudio()
                                    v++
                                    shown = false
                                }
                                .padding(15.dp),
                        )
                    Action("Selesaikan latihan") { complete() }
                }
            }
            "reward" -> {
                var open by remember { mutableStateOf(false) }
                Column(full.panel().padding(22.dp), horizontalAlignment = center) {
                    T(if (fresh) "Hebat!   +30 XP" else "Latihan selesai", 23)
                    if (open) Art(covers[index], Modifier.size(145.dp).panel())
                    else T("🎁", 80, Modifier.clickable { open = true }.padding(20.dp))
                    T(if (open) "Lencana " + quest.name else "Ketuk hadiah", 17)
                }
                if (open) {
                    Action("Kembali ke peta") {
                        index = minOf(completed, 36)
                        go("map")
                    }
                    T("Kuis bonus", 16, full.panel().clickable { go("bonus") }.padding(14.dp))
                }
            }
            "bonus" -> {
                val choices = remember {
                    listOf(index, (index + 1) % 37, (index + 2) % 37).shuffled()
                }
                T("Apa arti nama surah ini?", 20, full.panel().padding(15.dp))
                choices.forEach { i ->
                    T(
                        data.getJSONObject(i).getString("translation"),
                        17,
                        full
                            .panel()
                            .clickable {
                                if (i == index) {
                                    tip("Tepat!")
                                    go("map")
                                } else tip("Coba lagi")
                            }
                            .padding(18.dp),
                    )
                }
            }
        }
    }

    @Composable
    private fun Memory(finish: () -> Unit) {
        val icons = remember { (quest.icons + listOf("🌻", "🍃", "🌈")).distinct().take(3) }
        val cards = remember { (icons + icons).shuffled() }
        var opened by remember { mutableStateOf(listOf<Int>()) }
        var matched by remember { mutableStateOf(setOf<Int>()) }
        LaunchedEffect(opened) {
            if (opened.size == 2) {
                delay(550)
                if (cards[opened[0]] == cards[opened[1]]) matched = matched + opened
                opened = listOf()
                if (matched.size == 6) finish()
            }
        }
        repeat(2) { r ->
            Row(full, horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                repeat(3) { col ->
                    val k = r * 3 + col
                    val flipped = k in opened || k in matched
                    Box(
                        Modifier.weight(1f)
                            .aspectRatio(0.82f)
                            .panel(if (k in matched) mint else if (flipped) snow else violet)
                            .clickable { if (!flipped && opened.size < 2) opened = opened + k },
                        Alignment.Center,
                    ) {
                        T(if (flipped) cards[k] else "✦", 33, c = snow)
                    }
                }
            }
        }
    }

    @Composable
    private fun Pick() {
        var n by remember { mutableIntStateOf(0) }
        val find = quest.mode == "find"
        val a = remember {
            (if (find) listOf(0, 1, 1, 2, 2, 1, 1, 2, 1) else listOf(0, 1, 2)).shuffled()
        }
        Box(full.height(136.dp), Alignment.TopCenter) {
            Art(lands[world(index)], Modifier.fillMaxSize())
            Art(tokens[index], Modifier.size(66.dp))
        }
        repeat(a.size / 3) { r ->
            Row(full, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                a.drop(3 * r).take(3).forEach { i ->
                    Box(
                        Modifier.weight(1f)
                            .aspectRatio(1f)
                            .panel(if (quest.mode == "order" && i < n) mint else snow)
                            .clickable {
                                if (i == (if (quest.mode == "order") n else 0)) {
                                    n++
                                    if (find || n == 3) go("story")
                                } else tip("Coba lagi")
                            },
                        Alignment.Center,
                    ) {
                        if (i == 0 && index in listOf(0, 1, 7, 18, 20, 28, 30, 33))
                            Art(tokens[index], Modifier.size(60.dp))
                        else T(quest.icons[i], 37)
                    }
                }
            }
        }
        if (!find) T("● ".repeat(n) + "○ ".repeat(3 - n), 18, Modifier.panel().padding(12.dp))
    }

    @Composable
    private fun DragGame() {
        val mode = quest.mode
        var placed by remember { mutableStateOf(setOf<Int>()) }
        BoxWithConstraints(full.height(310.dp)) {
            val end =
                when (mode) {
                    "up" -> Offset(0.5f, 0.17f)
                    "slide" -> Offset(0.83f, 0.5f)
                    else -> Offset(0.5f, 0.41f)
                }
            Art(lands[world(index)], full.height(218.dp).align(Alignment.Center))
            if (mode != "shake")
                T(
                    quest.icons[1],
                    34,
                    Modifier.offset(maxWidth * end.x - 35.dp, maxHeight * end.y - 35.dp)
                        .size(70.dp)
                        .panel()
                        .padding(top = 11.dp),
                )
            for (i in if (mode == "pair") listOf(0, 2) else listOf(0)) {
                val start =
                    when (mode) {
                        "slide" -> Offset(0.17f, 0.5f)
                        "shake" -> Offset(0.5f, 0.51f)
                        "pair" -> Offset(if (i == 0) 0.19f else 0.81f, 0.83f)
                        else -> Offset(0.5f, 0.83f)
                    }
                val w = constraints.maxWidth.toFloat()
                val h = constraints.maxHeight.toFloat()
                if (i !in placed)
                    key(i) {
                        var off by remember { mutableStateOf(Offset.Zero) }
                        Box(
                            Modifier.offset {
                                    IntOffset(
                                        (start.x * w + off.x).roundToInt() - 35.dp.roundToPx(),
                                        (start.y * h + off.y).roundToInt() - 35.dp.roundToPx(),
                                    )
                                }
                                .size(70.dp)
                                .panel(ice)
                                .pointerInput(w, h) {
                                    var left = false
                                    var right = false
                                    detectDragGestures(
                                        onDragCancel = { off = Offset.Zero },
                                        onDragEnd = {
                                            val d =
                                                off +
                                                    Offset(
                                                        (start.x - end.x) * w,
                                                        (start.y - end.y) * h,
                                                    )
                                            if (
                                                if (mode == "shake") left && right
                                                else d.getDistance() < 60.dp.toPx()
                                            ) {
                                                placed = placed + i
                                                if (mode != "pair" || placed.size == 2) go("story")
                                            } else
                                                tip(
                                                    if (mode == "shake")
                                                        "Usap kedua arah tanpa melepas"
                                                    else "Dekatkan ke sasaran"
                                                )
                                            off = Offset.Zero
                                            left = false
                                            right = false
                                        },
                                    ) { ch, delta ->
                                        ch.consume()
                                        off += delta
                                        if (off.x < -32.dp.toPx()) left = true
                                        if (off.x > 32.dp.toPx()) right = true
                                    }
                                },
                            Alignment.Center,
                        ) {
                            if (i == 0 && index in listOf(0, 1, 7, 18, 20, 28, 30, 33))
                                Art(tokens[index], Modifier.size(60.dp))
                            else T(quest.icons[i], 37)
                        }
                    }
            }
        }
    }

    @Composable
    private fun Sort() {
        val first = remember { (quest.ayah - 1).coerceAtMost(verses.length() - 3) }
        val order = remember {
            listOf(0, 1, 2).shuffled().let { if (it == listOf(0, 1, 2)) listOf(1, 2, 0) else it }
        }
        var next by remember { mutableIntStateOf(0) }
        T("Susun ayat " + (first + 1) + "–" + (first + 3), 21, full.panel().padding(14.dp))
        T("Seret ke atas atau ketuk sesuai urutan", 14, full.panel().padding(12.dp))
        T("↓    Ayat " + (first + next + 1) + "    ↓", 16, full.panel(mint).padding(12.dp))
        fun choose(i: Int) {
            if (i != next) {
                tip("Coba ayat lain")
                return
            }
            next++
            if (next == 3) go("review")
        }
        order.forEach { i ->
            key(i) {
                var y by remember { mutableFloatStateOf(0f) }
                if (i < next) T("✓  Ayat " + (first + i + 1), 15, full.panel(mint).padding(10.dp))
                else
                    Box(
                        full
                            .zIndex(if (y < 0) 1f else 0f)
                            .offset { IntOffset(0, y.roundToInt()) }
                            .panel()
                            .pointerInput(next) {
                                detectVerticalDragGestures(
                                    onDragEnd = {
                                        if (y < -46.dp.toPx()) choose(i)
                                        y = 0f
                                    },
                                    onDragCancel = { y = 0f },
                                ) { ch, d ->
                                    ch.consume()
                                    y = min(0f, y + d)
                                }
                            }
                            .clickable { choose(i) }
                            .padding(9.dp)
                    ) {
                        Arab(verse(first + i))
                    }
            }
        }
    }

    @Composable
    private fun Stats() {
        val today =
            if (prefs.getLong("last", -1) == LocalDate.now().toEpochDay()) prefs.getInt("today", 0)
            else 0
        Column(
            full.verticalScroll(rememberScrollState()).padding(18.dp),
            horizontalAlignment = center,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Art(R.drawable.nuri, Modifier.size(125.dp))
            T(
                when (page) {
                    "missions" -> "Misi hari ini"
                    "collection" -> "Koleksi"
                    else -> "Petualang"
                },
                23,
                full.panel().padding(14.dp),
            )
            T(
                "🔥 " +
                    streak() +
                    " hari     ⭐ " +
                    completed * 30 +
                    " XP     🏅 " +
                    completed +
                    "/37",
                16,
                full.panel().padding(16.dp),
            )
            if (page == "missions") {
                T(
                    if (today == 0) "Selesaikan satu latihan" else "✓   $today latihan selesai",
                    17,
                    full.panel(mint).padding(18.dp),
                )
                Action("Lanjutkan petualangan") {
                    index = minOf(36, completed)
                    go("game")
                }
                if (completed > 0)
                    T(
                        "📚  Ulangi hafalan",
                        17,
                        full
                            .panel()
                            .clickable {
                                index = (0 until completed).random()
                                go("review")
                            }
                            .padding(15.dp),
                    )
            }
            T("Koleksi lencana", 18, full.panel().padding(13.dp))
            if (completed == 0)
                T("Selesaikan An-Nas untuk lencana pertama", 14, full.panel().padding(14.dp))
            (0 until completed).chunked(3).forEach { group ->
                Row(full, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    group.forEach { i ->
                        Column(
                            Modifier.weight(1f)
                                .panel()
                                .clickable {
                                    index = i
                                    go("game")
                                }
                                .padding(9.dp),
                            horizontalAlignment = center,
                        ) {
                            Art(covers[i], Modifier.size(65.dp).panel())
                            T(quests[i].name, 12)
                        }
                    }
                }
            }
            if (page == "profile")
                T(
                    "Murotal • Misyari Rasyid Alafasy, EveryAyah\nTeks • Quran JSON 3.1.2, Risan Bagja Pradana\nTerjemahan • Kementerian Agama RI\nData surah 78–114 • CC BY-SA 4.0\ncreativecommons.org/licenses/by-sa/4.0/\nHuruf • Amiri Quran, SIL OFL 1.1",
                    12,
                    full.panel().padding(14.dp),
                )
        }
    }

    @Composable
    private fun Island() {
        var mask by remember { mutableIntStateOf(prefs.getInt("decor", 0)) }
        val personal = page == "nuri"
        var touch by remember { mutableIntStateOf(0) }
        val bounce = remember { Animatable(0f) }
        LaunchedEffect(touch) {
            if (touch > 0) {
                bounce.animateTo(-16f, tween(150))
                bounce.animateTo(0f, spring())
            }
        }
        Column(
            full.verticalScroll(rememberScrollState()).padding(18.dp),
            horizontalAlignment = center,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            T(if (personal) "Nuri" else "Pulauku", 24, Modifier.panel().padding(20.dp, 8.dp))
            T(
                if (personal) if (touch == 0) "Hai, petualang!" else "Terima kasih! ♡"
                else "⭐  $completed surah",
                16,
            )
            var target by remember { mutableStateOf(androidx.compose.ui.geometry.Rect.Zero) }
            Box(
                Modifier.widthIn(max = 350.dp)
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .onGloballyPositioned { target = it.boundsInRoot() }
                    .panel(),
                Alignment.Center,
            ) {
                if (personal)
                    Art(
                        if (crown) R.drawable.royal
                        else if (touch > 0) R.drawable.happy else R.drawable.rabbit,
                        Modifier.fillMaxSize()
                            .offset(y = bounce.value.dp)
                            .pointerInput(Unit) {
                                detectDragGestures(onDragEnd = { touch++ }) { ch, _ ->
                                    ch.consume()
                                }
                            }
                            .clickable { touch++ },
                    )
                else {
                    Art(
                        listOf(
                            R.drawable.base,
                            R.drawable.flowers,
                            R.drawable.fountain,
                            R.drawable.both,
                        )[mask],
                        Modifier.fillMaxSize(),
                    )
                    T(
                        "Nuri",
                        13,
                        Modifier.offset(y = 44.dp)
                            .panel()
                            .clickable { go("nuri") }
                            .padding(14.dp, 4.dp),
                    )
                    Box(Modifier.size(76.dp).clickable { go("nuri") })
                }
            }
            T(
                if (personal) "Usap Nuri atau seret mahkota" else "Sentuh Nuri · seret dekorasi",
                15,
                Modifier.panel().padding(13.dp, 7.dp),
            )
            Row(full, horizontalArrangement = Arrangement.SpaceEvenly) {
                for (i in if (personal) listOf(2) else listOf(0, 1)) {
                    val enabled = completed >= if (i == 1) 2 else 1
                    val placed = if (personal) crown else (mask and (1 shl i)) != 0
                    fun toggle() {
                        if (!enabled) {
                            tip("Selesaikan " + (if (i == 1) 2 else 1) + " surah dulu")
                            return
                        }
                        if (personal) {
                            crown = !crown
                            prefs.edit().putBoolean("crown", crown).apply()
                        } else {
                            mask = mask xor (1 shl i)
                            prefs.edit().putInt("decor", mask).apply()
                        }
                    }
                    var off by remember { mutableStateOf(Offset.Zero) }
                    var base by remember { mutableStateOf(Offset.Zero) }
                    Column(
                        Modifier.width(130.dp).panel(if (placed) mint else snow).padding(8.dp),
                        horizontalAlignment = center,
                    ) {
                        Box(
                            Modifier.size(97.dp)
                                .onGloballyPositioned { base = it.boundsInRoot().center }
                                .pointerInput(placed) {
                                    detectDragGestures(
                                        onDragEnd = {
                                            if (target.contains(base + off)) toggle()
                                            off = Offset.Zero
                                        },
                                        onDragCancel = { off = Offset.Zero },
                                    ) { ch, d ->
                                        ch.consume()
                                        off += d
                                    }
                                }
                                .clickable { toggle() }
                        ) {
                            Art(
                                listOf(R.drawable.plant, R.drawable.water, R.drawable.crown)[i],
                                Modifier.fillMaxSize().panel().alpha(if (enabled) 1f else 0.5f),
                            )
                        }
                        T(listOf("Bunga", "Air mancur", "Mahkota")[i], 15)
                        T(if (!enabled) "🔒" else if (placed) "✓ Terpasang" else "Pasang", 12)
                    }
                    if (off != Offset.Zero)
                        androidx.compose.ui.window.Popup(
                            alignment = Alignment.TopStart,
                            offset =
                                IntOffset(
                                    (base.x + off.x).toInt() - 60,
                                    (base.y + off.y).toInt() - 60,
                                ),
                        ) {
                            Art(
                                listOf(R.drawable.plant, R.drawable.water, R.drawable.crown)[i],
                                Modifier.size(80.dp).panel(),
                            )
                        }
                }
            }
            if (personal) Action("Kembali ke pulau") { go("island") }
        }
    }
}
