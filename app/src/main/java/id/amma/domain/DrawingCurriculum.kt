package id.amma.domain

import id.amma.domain.model.AgeGroup
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

enum class DrawingMode(val key: String) {
    GUIDED("Warnai ilustrasi"),
    FREE("Gambar bebas"),
    STAMP("Stempel");
    val label: String get() = id.amma.core.locale.tr(key)
}

data class DrawingTargetRegion(
    val id: String,
    val points: List<TracePoint>,
    val radius: Float = 0.09f,
)

data class SurahDrawingPrompt(
    val surahIndex: Int,
    val motifKey: String,
    val titleKey: String,
    val hintKey: String,
    val guideLines: List<List<TracePoint>>,
    val regions: List<DrawingTargetRegion>,
)

data class DrawingValidationResult(
    val accepted: Boolean,
    val regionCoverage: Float,
    val shapeCoverage: Float,
    val onTargetRatio: Float,
    val feedbackKey: String,
)

/**
 * Provides distinct thematic visual prompts for all 37 Juz Amma surahs and validates
 * guided silhouette participation vs unrestricted free drawing.
 */
object DrawingCurriculum {
    private fun poly(vararg xy: Float): List<TracePoint> =
        xy.toList().chunked(2).map { TracePoint(it[0], it[1]) }

    private fun circle(cx: Float, cy: Float, r: Float, steps: Int = 18): List<TracePoint> =
        (0..steps).map { i ->
            val rad = (i.toFloat() / steps) * (Math.PI * 2.0)
            TracePoint(
                (cx + cos(rad).toFloat() * r).coerceIn(0.05f, 0.95f),
                (cy + sin(rad).toFloat() * r).coerceIn(0.05f, 0.95f),
            )
        }

    private fun arc(cx: Float, cy: Float, r: Float, startDeg: Float, sweepDeg: Float, steps: Int = 14): List<TracePoint> =
        (0..steps).map { i ->
            val deg = startDeg + (i.toFloat() / steps) * sweepDeg
            val rad = Math.toRadians(deg.toDouble())
            TracePoint(
                (cx + cos(rad).toFloat() * r).coerceIn(0.05f, 0.95f),
                (cy + sin(rad).toFloat() * r).coerceIn(0.05f, 0.95f),
            )
        }

    // Samples cubic outlines once so the canvas and tracing validator use the same artwork.
    private fun contour(x: Float, y: Float, vararg curves: Float): List<TracePoint> = buildList {
        var start = TracePoint(x, y)
        add(start)
        curves.toList().chunked(6).forEach { c ->
            for (step in 1..10) {
                val t = step / 10f
                val u = 1f - t
                add(TracePoint(
                    u * u * u * start.x + 3 * u * u * t * c[0] + 3 * u * t * t * c[2] + t * t * t * c[4],
                    u * u * u * start.y + 3 * u * u * t * c[1] + 3 * u * t * t * c[3] + t * t * t * c[5],
                ))
            }
            start = last()
        }
    }

    private fun motifLines(motif: String): List<List<TracePoint>> = when (motif) {
        "shield" -> listOf(
            contour(0.50f, 0.13f,
                0.62f, 0.20f, 0.74f, 0.24f, 0.80f, 0.25f,
                0.83f, 0.59f, 0.70f, 0.76f, 0.50f, 0.87f,
                0.30f, 0.76f, 0.17f, 0.59f, 0.20f, 0.25f,
                0.26f, 0.24f, 0.38f, 0.20f, 0.50f, 0.13f),
            contour(0.50f, 0.26f,
                0.58f, 0.30f, 0.65f, 0.32f, 0.70f, 0.34f,
                0.70f, 0.54f, 0.62f, 0.67f, 0.50f, 0.74f,
                0.38f, 0.67f, 0.30f, 0.54f, 0.30f, 0.34f,
                0.35f, 0.32f, 0.42f, 0.30f, 0.50f, 0.26f),
        )
        "dawn_hills" -> listOf(
            arc(0.50f, 0.53f, 0.17f, 180f, 180f),
            contour(0.10f, 0.73f, 0.24f, 0.65f, 0.29f, 0.49f, 0.44f, 0.54f,
                0.59f, 0.57f, 0.64f, 0.73f, 0.89f, 0.71f),
            contour(0.10f, 0.81f, 0.32f, 0.85f, 0.43f, 0.70f, 0.63f, 0.78f,
                0.74f, 0.83f, 0.80f, 0.83f, 0.90f, 0.81f),
            poly(0.50f, 0.23f, 0.50f, 0.29f),
            poly(0.27f, 0.34f, 0.32f, 0.38f),
            poly(0.73f, 0.34f, 0.68f, 0.38f),
        )
        "tawhid_book" -> listOf(
            contour(0.50f, 0.45f, 0.39f, 0.37f, 0.29f, 0.36f, 0.18f, 0.40f,
                0.17f, 0.48f, 0.17f, 0.66f, 0.18f, 0.73f,
                0.31f, 0.69f, 0.42f, 0.72f, 0.50f, 0.80f),
            contour(0.50f, 0.45f, 0.61f, 0.37f, 0.71f, 0.36f, 0.82f, 0.40f,
                0.83f, 0.48f, 0.83f, 0.66f, 0.82f, 0.73f,
                0.69f, 0.69f, 0.58f, 0.72f, 0.50f, 0.80f),
            poly(0.50f, 0.45f, 0.50f, 0.80f),
            contour(0.24f, 0.50f, 0.30f, 0.48f, 0.38f, 0.49f, 0.44f, 0.53f),
            contour(0.24f, 0.60f, 0.30f, 0.58f, 0.38f, 0.59f, 0.44f, 0.63f),
            contour(0.56f, 0.53f, 0.62f, 0.49f, 0.70f, 0.48f, 0.76f, 0.50f),
            contour(0.56f, 0.63f, 0.62f, 0.59f, 0.70f, 0.58f, 0.76f, 0.60f),
        )
        "palm_tree" -> listOf(
            poly(0.46f, 0.86f, 0.49f, 0.44f, 0.54f, 0.44f, 0.54f, 0.86f),
            arc(0.36f, 0.38f, 0.16f, 200f, 140f),
            arc(0.66f, 0.38f, 0.16f, 200f, 140f),
            arc(0.50f, 0.32f, 0.18f, 195f, 150f),
        )
        "garden_arch" -> listOf(
            poly(0.24f, 0.82f, 0.24f, 0.44f),
            arc(0.50f, 0.44f, 0.26f, 180f, 180f),
            poly(0.76f, 0.44f, 0.76f, 0.82f),
            poly(0.38f, 0.82f, 0.50f, 0.62f, 0.62f, 0.82f),
        )
        "mosque_dome" -> listOf(
            poly(0.20f, 0.82f, 0.80f, 0.82f, 0.80f, 0.50f, 0.20f, 0.50f, 0.20f, 0.82f),
            arc(0.50f, 0.50f, 0.24f, 180f, 180f),
            poly(0.42f, 0.82f, 0.42f, 0.64f, 0.58f, 0.64f, 0.58f, 0.82f),
        )
        "river_oasis" -> listOf(
            poly(0.16f, 0.58f, 0.36f, 0.50f, 0.62f, 0.64f, 0.86f, 0.54f),
            poly(0.14f, 0.74f, 0.38f, 0.66f, 0.64f, 0.80f, 0.88f, 0.70f),
            circle(0.50f, 0.30f, 0.12f, 14),
        )
        "gift_basket" -> listOf(
            poly(0.24f, 0.48f, 0.76f, 0.48f, 0.68f, 0.82f, 0.32f, 0.82f, 0.24f, 0.48f),
            arc(0.50f, 0.48f, 0.22f, 180f, 180f),
            circle(0.42f, 0.38f, 0.08f, 10),
            circle(0.58f, 0.38f, 0.08f, 10),
        )
        "caravan_tent" -> listOf(
            poly(0.14f, 0.78f, 0.36f, 0.40f, 0.58f, 0.78f, 0.14f, 0.78f),
            poly(0.46f, 0.78f, 0.68f, 0.34f, 0.88f, 0.78f, 0.46f, 0.78f),
            circle(0.24f, 0.24f, 0.09f, 12),
        )
        "elephant" -> listOf(
            contour(0.25f, 0.63f,
                0.14f, 0.51f, 0.20f, 0.31f, 0.38f, 0.30f,
                0.48f, 0.28f, 0.55f, 0.30f, 0.62f, 0.34f,
                0.77f, 0.24f, 0.88f, 0.38f, 0.83f, 0.53f,
                0.80f, 0.62f, 0.90f, 0.66f, 0.91f, 0.57f,
                0.96f, 0.70f, 0.79f, 0.78f, 0.72f, 0.66f),
            contour(0.61f, 0.35f, 0.52f, 0.33f, 0.50f, 0.55f, 0.57f, 0.60f,
                0.65f, 0.64f, 0.71f, 0.45f, 0.61f, 0.35f),
            poly(0.25f, 0.63f, 0.26f, 0.79f, 0.38f, 0.79f, 0.41f, 0.64f,
                0.54f, 0.64f, 0.56f, 0.79f, 0.67f, 0.79f, 0.72f, 0.66f),
            circle(0.74f, 0.43f, 0.022f, 12),
        )
        "kind_heart" -> listOf(
            contour(0.50f, 0.81f,
                0.40f, 0.71f, 0.19f, 0.57f, 0.19f, 0.41f,
                0.19f, 0.25f, 0.40f, 0.20f, 0.50f, 0.36f,
                0.60f, 0.20f, 0.81f, 0.25f, 0.81f, 0.41f,
                0.81f, 0.57f, 0.60f, 0.71f, 0.50f, 0.81f),
            circle(0.50f, 0.52f, 0.10f, 12),
        )
        "clock" -> listOf(
            circle(0.50f, 0.50f, 0.32f, 22),
            poly(0.50f, 0.50f, 0.50f, 0.28f),
            poly(0.50f, 0.50f, 0.68f, 0.56f),
        )
        "garden_trees" -> listOf(
            circle(0.30f, 0.42f, 0.14f, 14),
            poly(0.30f, 0.56f, 0.30f, 0.82f),
            circle(0.68f, 0.38f, 0.16f, 14),
            poly(0.68f, 0.54f, 0.68f, 0.82f),
        )
        "scale_balance" -> listOf(
            poly(0.50f, 0.20f, 0.50f, 0.82f),
            poly(0.22f, 0.36f, 0.78f, 0.36f),
            poly(0.14f, 0.60f, 0.22f, 0.36f, 0.32f, 0.60f, 0.14f, 0.60f),
            poly(0.68f, 0.60f, 0.78f, 0.36f, 0.86f, 0.60f, 0.68f, 0.60f),
        )
        "desert_dunes" -> listOf(
            arc(0.32f, 0.78f, 0.24f, 180f, 180f),
            arc(0.68f, 0.78f, 0.24f, 180f, 180f),
            poly(0.46f, 0.22f, 0.54f, 0.34f, 0.44f, 0.44f),
        )
        "rolling_hills" -> listOf(
            poly(0.10f, 0.72f, 0.30f, 0.48f, 0.52f, 0.72f, 0.74f, 0.44f, 0.90f, 0.72f),
            circle(0.50f, 0.24f, 0.10f, 12),
        )
        "open_book" -> listOf(
            poly(0.16f, 0.28f, 0.50f, 0.36f, 0.50f, 0.78f, 0.16f, 0.72f, 0.16f, 0.28f),
            poly(0.84f, 0.28f, 0.50f, 0.36f, 0.50f, 0.78f, 0.84f, 0.72f, 0.84f, 0.28f),
            poly(0.24f, 0.48f, 0.42f, 0.52f),
            poly(0.58f, 0.52f, 0.76f, 0.48f),
        )
        "crescent_stars" -> listOf(
            arc(0.48f, 0.50f, 0.26f, 45f, 270f),
            circle(0.66f, 0.34f, 0.08f, 10),
            circle(0.74f, 0.56f, 0.06f, 10),
        )
        "pen_scroll" -> listOf(
            poly(0.24f, 0.30f, 0.76f, 0.30f, 0.76f, 0.76f, 0.24f, 0.76f, 0.24f, 0.30f),
            poly(0.62f, 0.18f, 0.40f, 0.62f, 0.36f, 0.66f, 0.44f, 0.64f, 0.68f, 0.24f, 0.62f, 0.18f),
        )
        "fig_olive" -> listOf(
            poly(0.34f, 0.34f, 0.24f, 0.52f, 0.28f, 0.72f, 0.42f, 0.72f, 0.46f, 0.52f, 0.34f, 0.34f),
            circle(0.68f, 0.58f, 0.13f, 14),
            poly(0.54f, 0.42f, 0.70f, 0.32f, 0.76f, 0.42f),
        )
        "morning_sun" -> listOf(
            circle(0.50f, 0.44f, 0.18f, 18),
            poly(0.50f, 0.14f, 0.50f, 0.22f),
            poly(0.24f, 0.44f, 0.16f, 0.44f),
            poly(0.76f, 0.44f, 0.84f, 0.44f),
            poly(0.18f, 0.76f, 0.82f, 0.76f),
        )
        "starry_night" -> listOf(
            circle(0.34f, 0.34f, 0.14f, 14),
            circle(0.68f, 0.30f, 0.08f, 10),
            circle(0.54f, 0.56f, 0.07f, 10),
            poly(0.16f, 0.78f, 0.50f, 0.72f, 0.84f, 0.78f),
        )
        "sun_moon" -> listOf(
            circle(0.34f, 0.42f, 0.16f, 16),
            arc(0.68f, 0.46f, 0.15f, 40f, 260f),
            poly(0.16f, 0.76f, 0.84f, 0.76f),
        )
        "mountain_path" -> listOf(
            poly(0.12f, 0.78f, 0.50f, 0.22f, 0.88f, 0.78f, 0.12f, 0.78f),
            poly(0.40f, 0.78f, 0.52f, 0.58f, 0.44f, 0.42f),
        )
        "piercing_star" -> listOf(
            poly(0.50f, 0.16f, 0.58f, 0.42f, 0.84f, 0.50f, 0.58f, 0.58f, 0.50f, 0.84f, 0.42f, 0.58f, 0.16f, 0.50f, 0.42f, 0.42f, 0.50f, 0.16f),
            circle(0.50f, 0.50f, 0.10f, 12),
        )
        "meadow_stream" -> listOf(
            poly(0.12f, 0.64f, 0.34f, 0.52f, 0.64f, 0.58f, 0.88f, 0.48f),
            poly(0.20f, 0.78f, 0.46f, 0.68f, 0.80f, 0.78f),
            circle(0.34f, 0.34f, 0.10f, 12),
        )
        "constellation" -> listOf(
            poly(0.22f, 0.64f, 0.38f, 0.32f, 0.58f, 0.44f, 0.78f, 0.24f),
            circle(0.22f, 0.64f, 0.06f, 10),
            circle(0.38f, 0.32f, 0.06f, 10),
            circle(0.58f, 0.44f, 0.06f, 10),
            circle(0.78f, 0.24f, 0.06f, 10),
        )
        "clouds_sprout" -> listOf(
            contour(0.25f, 0.41f,
                0.12f, 0.40f, 0.14f, 0.24f, 0.28f, 0.25f,
                0.31f, 0.10f, 0.49f, 0.11f, 0.54f, 0.23f,
                0.66f, 0.17f, 0.76f, 0.23f, 0.76f, 0.31f,
                0.87f, 0.33f, 0.84f, 0.42f, 0.73f, 0.43f,
                0.56f, 0.46f, 0.41f, 0.44f, 0.25f, 0.41f),
            contour(0.49f, 0.83f, 0.52f, 0.76f, 0.53f, 0.69f, 0.51f, 0.62f),
            contour(0.51f, 0.72f, 0.36f, 0.74f, 0.30f, 0.63f, 0.29f, 0.56f,
                0.40f, 0.55f, 0.49f, 0.62f, 0.51f, 0.72f),
            contour(0.51f, 0.66f, 0.52f, 0.57f, 0.63f, 0.52f, 0.73f, 0.53f,
                0.72f, 0.62f, 0.62f, 0.69f, 0.51f, 0.66f),
        )
        else -> listOf(circle(0.50f, 0.50f, 0.28f))
    }

    private data class MotifSpec(
        val motif: String,
        val titleKey: String,
        val hintKey: String,
    )

    // 1-to-1 coverage for all 37 surahs (index 0 = An-Nas 114 .. index 36 = An-Naba 78)
    private val specs: List<MotifSpec> = listOf(
        MotifSpec("shield", "Perisai Perlindungan", "Warnai bagian luar dan dalam perisai An-Nas."),
        MotifSpec("dawn_hills", "Cahaya Subuh", "Warnai fajar yang terbit di balik bukit."),
        MotifSpec("tawhid_book", "Kitab Al-Ikhlas", "Warnai kedua halaman kitab Al-Ikhlas."),
        MotifSpec("palm_tree", "Pohon dan Ranting", "Warnai batang dan pelepah pohon pada ilustrasi."),
        MotifSpec("garden_arch", "Gerbang Kemenangan", "Warnai lengkung taman tasbih dan syukur."),
        MotifSpec("mosque_dome", "Kubah Ibadah", "Warnai kubah dan pintu tempat ibadah."),
        MotifSpec("river_oasis", "Sungai Al-Kautsar", "Warnai aliran sungai nikmat dan mataharinya."),
        MotifSpec("gift_basket", "Keranjang Berbagi", "Warnai keranjang bekal untuk berbagi kebaikan."),
        MotifSpec("caravan_tent", "Tenda Kafilah", "Warnai kemah kafilah Quraisy dan matahari."),
        MotifSpec("elephant", "Gajah Al-Fil", "Warnai tubuh gajah, kepala, dan belalainya."),
        MotifSpec("kind_heart", "Hati yang Baik", "Warnai hati yang menjaga ucapan lembut."),
        MotifSpec("clock", "Jam Waktu Al-'Asr", "Warnai lingkaran jam dan jarum waktunya."),
        MotifSpec("garden_trees", "Kebun Bersyukur", "Warnai pepohonan rimbun sebagai pengingat syukur."),
        MotifSpec("scale_balance", "Timbangan Amal", "Warnai tiang dan dua sisi timbangan amal."),
        MotifSpec("desert_dunes", "Bukit Padang Pasir", "Warnai bukit pasir dan percikan cahayanya."),
        MotifSpec("rolling_hills", "Gelombang Bumi", "Warnai bukit dan lingkaran cahaya di atasnya."),
        MotifSpec("open_book", "Kitab Terbuka", "Warnai kedua halaman kitab yang terbuka."),
        MotifSpec("crescent_stars", "Malam Lailatul Qadr", "Warnai bulan sabit dan bintang malam mulia."),
        MotifSpec("pen_scroll", "Pena dan Lembaran", "Warnai lembaran ilmu dan pena pembuka surah."),
        MotifSpec("fig_olive", "Buah Tin dan Zaitun", "Warnai buah tin, zaitun, dan daunnya."),
        MotifSpec("morning_sun", "Cahaya Kelapangan", "Warnai matahari harapan dan garis cakrawala."),
        MotifSpec("morning_sun", "Sinar Pagi Ad-Duha", "Warnai matahari pagi yang hangat dan ceria."),
        MotifSpec("starry_night", "Malam yang Tenang", "Warnai bulan, bintang, dan horizon malam."),
        MotifSpec("sun_moon", "Matahari dan Bulan", "Warnai matahari dan bulan yang beriringan."),
        MotifSpec("mountain_path", "Jalan Mendaki", "Warnai puncak gunung dan jalur mendakinya."),
        MotifSpec("dawn_hills", "Terbit Fajar", "Warnai fajar pagi di antara dua bukit."),
        MotifSpec("clouds_sprout", "Langit dan Awan", "Warnai awan lembut dan tunas ciptaan Allah."),
        MotifSpec("meadow_stream", "Padang Rumput Hijau", "Warnai padang rumput dan aliran airnya."),
        MotifSpec("piercing_star", "Bintang Penembus Malam", "Warnai bintang terang surah At-Tariq."),
        MotifSpec("constellation", "Gugusan Bintang", "Hubungkan dan warnai gugusan bintang di langit."),
        MotifSpec("dawn_hills", "Langit Terbelah Cahaya", "Warnai lengkung langit dan cahayanya."),
        MotifSpec("scale_balance", "Timbangan Jujur", "Warnai timbangan takaran yang seimbang."),
        MotifSpec("starry_night", "Bintang Malam Infitar", "Warnai langit malam dan bintang-bintangnya."),
        MotifSpec("sun_moon", "Matahari dan Cakrawala", "Warnai matahari bundar dan garis cakrawala."),
        MotifSpec("garden_trees", "Kebun Panen Berkah", "Warnai pohon rindang yang menumbuhkan buah."),
        MotifSpec("mountain_path", "Gunung Terpancang", "Warnai puncak gunung yang berdiri kokoh."),
        MotifSpec("clouds_sprout", "Awan Hujan dan Tunas", "Warnai awan hujan dan tanaman yang tumbuh."),
    )

    fun promptFor(surahIndex: Int): SurahDrawingPrompt {
        val safeIdx = surahIndex.coerceIn(0, specs.lastIndex)
        val spec = specs[safeIdx]
        val guide = motifLines(spec.motif)
        val regions = guide.mapIndexed { idx, pts ->
            DrawingTargetRegion(
                id = "${spec.motif}_$idx",
                points = pts,
                radius = 0.095f,
            )
        }
        return SurahDrawingPrompt(
            surahIndex = safeIdx,
            motifKey = spec.motif,
            titleKey = spec.titleKey,
            hintKey = spec.hintKey,
            guideLines = guide,
            regions = regions,
        )
    }
}

/**
 * Validates guided thematic drawings and non-judgmental free-drawing participation.
 * Single taps, single tiny dots, or full-screen scribbles are reliably rejected in guided mode.
 */
object DrawingValidator {
    fun evaluateGuided(
        strokes: List<List<TracePoint>>,
        prompt: SurahDrawingPrompt,
        age: AgeGroup,
    ): DrawingValidationResult {
        if (strokes.size < 2) {
            return DrawingValidationResult(
                accepted = false,
                regionCoverage = 0f,
                shapeCoverage = 0f,
                onTargetRatio = 0f,
                feedbackKey = "Warnai beberapa bagian ilustrasi dulu ya.",
            )
        }
        val allPoints = strokes.flatten()
        val totalLen = strokes.sumOf { WritingValidator.pathLength(it).toDouble() }.toFloat()
        if (allPoints.size < 8 || totalLen < 0.55f) {
            return DrawingValidationResult(
                accepted = false,
                regionCoverage = 0f,
                shapeCoverage = 0f,
                onTargetRatio = 0f,
                feedbackKey = "Tambahkan goresan pada bentuk yang tersedia.",
            )
        }

        val tol = when (age) {
            AgeGroup.KECIL -> 0.135f
            AgeGroup.TUMBUH -> 0.112f
            AgeGroup.MANDIRI -> 0.095f
        }

        // Sample drawn strokes densely so long strokes check full line segment rather than sparse vertices.
        val sampledDrawn = strokes.flatMap { stroke ->
            if (stroke.size >= 2) WritingValidator.resample(stroke, 20) else stroke
        }
        val targetSamples = prompt.regions.map { region ->
            if (region.points.size >= 2) WritingValidator.resample(region.points, 16) else region.points
        }

        var coveredRegions = 0
        var totalShapeSamples = 0
        var coveredShapeSamples = 0
        for (regionSamples in targetSamples) {
            var regionHits = 0
            for (tp in regionSamples) {
                totalShapeSamples++
                val hit = sampledDrawn.any { dp -> tp.distance(dp) <= tol }
                if (hit) {
                    coveredShapeSamples++
                    regionHits++
                }
            }
            val ratio = if (regionSamples.isNotEmpty()) regionHits.toFloat() / regionSamples.size else 0f
            if (ratio >= 0.30f) coveredRegions++
        }

        val regionCoverage = if (prompt.regions.isNotEmpty()) {
            coveredRegions.toFloat() / prompt.regions.size
        } else 1f
        val shapeCoverage = if (totalShapeSamples > 0) {
            coveredShapeSamples.toFloat() / totalShapeSamples
        } else 1f

        val allTargetPts = targetSamples.flatten()
        val onTargetCount = sampledDrawn.count { dp ->
            allTargetPts.any { tp -> dp.distance(tp) <= tol * 1.3f }
        }
        val onTargetRatio = if (sampledDrawn.isNotEmpty()) onTargetCount.toFloat() / sampledDrawn.size else 0f

        // Compute rough 16x16 ink grid coverage to catch screen-filling mindless scribbles
        val inkCells = sampledDrawn.map { p ->
            val gx = (p.x * 16).toInt().coerceIn(0, 15)
            val gy = (p.y * 16).toInt().coerceIn(0, 15)
            gy * 16 + gx
        }.toSet().size
        val gridDensity = inkCells / 256f

        if (gridDensity > 0.70f && onTargetRatio < 0.28f) {
            return DrawingValidationResult(
                accepted = false,
                regionCoverage = regionCoverage,
                shapeCoverage = shapeCoverage,
                onTargetRatio = onTargetRatio,
                feedbackKey = "Ikuti bagian gambar perlahan ya.",
            )
        }

        val minRegion = when (age) {
            AgeGroup.KECIL -> 0.50f
            AgeGroup.TUMBUH -> 0.65f
            AgeGroup.MANDIRI -> 0.75f
        }
        val minShape = when (age) {
            AgeGroup.KECIL -> 0.34f
            AgeGroup.TUMBUH -> 0.44f
            AgeGroup.MANDIRI -> 0.54f
        }

        val accepted = regionCoverage >= minRegion && shapeCoverage >= minShape && onTargetRatio >= 0.22f
        val feedback = if (accepted) {
            "Keren! Ilustrasi surah selesai diwarnai."
        } else {
            "Lanjutkan mewarnai bagian yang masih kosong."
        }
        return DrawingValidationResult(
            accepted = accepted,
            regionCoverage = regionCoverage,
            shapeCoverage = shapeCoverage,
            onTargetRatio = onTargetRatio,
            feedbackKey = feedback,
        )
    }

    fun evaluateFree(
        strokes: List<List<TracePoint>>,
        stampCount: Int,
    ): DrawingValidationResult {
        val totalActions = strokes.size + stampCount
        val totalLen = strokes.sumOf { WritingValidator.pathLength(it).toDouble() }.toFloat()
        val span = WritingValidator.boundingBox(strokes.flatten())
        val accepted = totalActions >= 3 && (totalLen >= 0.70f && span >= 0.16f || stampCount >= 3)
        return DrawingValidationResult(
            accepted = accepted,
            regionCoverage = if (accepted) 1f else 0f,
            shapeCoverage = if (accepted) 1f else 0f,
            onTargetRatio = 1f,
            feedbackKey = if (accepted) "Karya indah siap disimpan!" else "Tambahkan beberapa goresan atau stempel karyamu dulu.",
        )
    }
}
