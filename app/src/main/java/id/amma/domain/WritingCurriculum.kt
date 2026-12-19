package id.amma.domain

import id.amma.domain.model.AgeGroup
import id.amma.domain.model.Surah

data class WritingExercise(
    val label: String,
    val strokes: List<List<TracePoint>>,
    val word: Boolean = false,
    val defaultAssist: WritingAssistLevel = WritingAssistLevel.GUIDED_TRACE,
)

object WritingCurriculum {
    private fun stroke(vararg xy: Int) = xy.toList().chunked(2).map { TracePoint(it[0] / 100f, it[1] / 100f) }

    private val bowl = stroke(80, 47, 77, 65, 65, 73, 42, 74, 23, 69, 17, 55)
    private val cup = stroke(81, 46, 78, 64, 66, 78, 48, 80, 30, 72, 25, 57)
    private val curve = stroke(73, 43, 73, 56, 65, 70, 49, 82, 30, 85)
    private val seen = stroke(82, 42, 79, 61, 70, 66, 62, 46, 59, 65, 49, 69, 41, 49, 38, 67, 30, 82, 16, 83, 9, 72)
    private val seenConnected = stroke(86, 50, 76, 64, 66, 50, 56, 64, 46, 50, 36, 65, 14, 65)
    private val jim = stroke(74, 43, 58, 36, 39, 41, 57, 48, 73, 53, 52, 62, 36, 74, 41, 86, 65, 90)
    private val jimConnected = stroke(82, 46, 60, 40, 42, 47, 66, 64, 16, 65)
    private val sad = stroke(82, 57, 73, 42, 59, 43, 49, 59, 58, 66, 80, 59, 47, 66, 36, 82, 20, 85, 11, 72)
    private val sadConnected = stroke(84, 58, 72, 42, 56, 46, 50, 62, 74, 64, 14, 65)
    private val ain = stroke(72, 39, 57, 30, 46, 38, 50, 49, 70, 51, 48, 63, 35, 77, 47, 88, 72, 87)
    private val ainConnected = stroke(74, 45, 58, 38, 48, 48, 58, 64, 15, 65)
    private val fa = stroke(81, 57, 81, 44, 71, 37, 63, 45, 67, 56, 81, 57, 69, 67, 43, 70, 20, 65, 16, 52)
    private val faConnected = stroke(82, 55, 78, 42, 66, 41, 63, 56, 80, 62, 16, 65)
    private val qaf = stroke(80, 50, 74, 36, 63, 40, 59, 51, 69, 56, 80, 50, 76, 70, 59, 83, 36, 83, 23, 71, 25, 57)
    private val dal = stroke(55, 35, 68, 43, 77, 61, 69, 70, 48, 71, 30, 68)
    private val lam = stroke(70, 18, 70, 40, 70, 61, 65, 77, 51, 85, 33, 81, 25, 69)
    private val lamConnected = stroke(74, 18, 74, 44, 72, 64, 16, 65)
    private val mimConnected = stroke(80, 52, 68, 42, 56, 52, 66, 64, 16, 65)
    private val haMedial = stroke(78, 64, 62, 42, 46, 56, 62, 66, 16, 65)
    private val waw = stroke(76, 58, 76, 43, 65, 37, 56, 46, 61, 58, 76, 58, 70, 71, 52, 82, 37, 83)
    private val ha = stroke(76, 54, 62, 38, 48, 42, 43, 56, 54, 66, 69, 61, 76, 54, 73, 37, 61, 31)
    private fun dot(x: Int, y: Int) = stroke(x, y)
    private val above1 = listOf(dot(51, 31))
    private val above2 = listOf(dot(44, 31), dot(59, 31))
    private val above3 = listOf(dot(44, 31), dot(59, 31), dot(51, 20))
    private val below2 = listOf(dot(43, 88), dot(57, 88))

    val letters: Map<Char, List<List<TracePoint>>> = linkedMapOf(
        'ا' to listOf(stroke(50, 17, 50, 40, 50, 62, 50, 80)),
        'ب' to listOf(bowl, dot(48, 88)),
        'ت' to listOf(bowl) + above2,
        'ث' to listOf(bowl) + above3,
        'ج' to listOf(jim, dot(55, 74)),
        'ح' to listOf(jim),
        'خ' to listOf(jim, dot(55, 24)),
        'د' to listOf(dal),
        'ذ' to listOf(dal, dot(59, 22)),
        'ر' to listOf(curve),
        'ز' to listOf(curve, dot(67, 30)),
        'س' to listOf(seen),
        'ش' to listOf(seen) + above3,
        'ص' to listOf(sad),
        'ض' to listOf(sad, dot(67, 29)),
        'ط' to listOf(stroke(59, 17, 59, 39, 59, 60), stroke(83, 60, 74, 42, 61, 45, 50, 62, 82, 62, 36, 65, 20, 65)),
        'ظ' to listOf(stroke(59, 17, 59, 39, 59, 60), stroke(83, 60, 74, 42, 61, 45, 50, 62, 82, 62, 36, 65, 20, 65), dot(80, 28)),
        'ع' to listOf(ain),
        'غ' to listOf(ain, dot(59, 18)),
        'ف' to listOf(fa, dot(72, 24)),
        'ق' to listOf(qaf, dot(63, 23), dot(78, 23)),
        'ك' to listOf(stroke(74, 18, 74, 45, 73, 63, 60, 72, 32, 72, 20, 59), stroke(60, 32, 46, 45, 57, 50)),
        'ل' to listOf(lam),
        'م' to listOf(stroke(76, 53, 66, 41, 54, 47, 55, 60, 76, 53, 54, 62, 44, 75, 44, 90)),
        'ن' to listOf(cup) + above1,
        'ه' to listOf(ha),
        'و' to listOf(waw),
        'ي' to listOf(stroke(78, 41, 65, 32, 52, 41, 60, 54, 78, 56, 62, 68, 43, 82, 25, 80, 15, 68)) + below2,
    )

    val harakat = linkedMapOf(
        "َ" to listOf(stroke(68, 38, 48, 48, 29, 57)),
        "ِ" to listOf(stroke(68, 58, 48, 68, 29, 77)),
        "ُ" to listOf(stroke(66, 48, 65, 31, 52, 29, 46, 40, 66, 48, 52, 59, 39, 64)),
        "ْ" to listOf(stroke(66, 48, 59, 34, 44, 34, 36, 48, 44, 61, 59, 61, 66, 48)),
        "ّ" to listOf(stroke(75, 35, 72, 54, 63, 59, 52, 46, 48, 61, 35, 64, 26, 50)),
    )

    fun plain(text: String) = text
        .replace('أ', 'ا')
        .replace('إ', 'ا')
        .replace('آ', 'ا')
        .replace('ٱ', 'ا')
        .replace('ى', 'ي')
        .replace('ة', 'ه')
        .filter { it in letters }

    /** Schematic age-adaptive connected-letter practice using contextual initial/medial forms where connected. */
    fun word(
        word: String,
        defaultAssist: WritingAssistLevel = WritingAssistLevel.GHOST_TRACE,
    ): WritingExercise {
        val clean = plain(word).take(4)
        require(clean.isNotEmpty())
        val n = clean.length
        val out = mutableListOf<List<TracePoint>>()
        clean.forEachIndexed { i, c ->
            val x = (n - 1 - i).toFloat() / n
            val connectsTo = i < n - 1 && c !in "ادذرزو"
            val baseDots = letters.getValue(c).drop(1)
            val paths = if (connectsTo) {
                when (c) {
                    'ب', 'ت', 'ث', 'ن', 'ي' -> listOf(stroke(88, 56, 75, 44, 68, 63, 14, 65)) + baseDots
                    'ج', 'ح', 'خ' -> listOf(jimConnected) + baseDots
                    'س', 'ش' -> listOf(seenConnected) + baseDots
                    'ص', 'ض' -> listOf(sadConnected) + baseDots
                    'ع', 'غ' -> listOf(ainConnected) + baseDots
                    'ف', 'ق' -> listOf(faConnected) + baseDots
                    'ل' -> listOf(lamConnected)
                    'م' -> listOf(mimConnected)
                    'ه' -> listOf(haMedial)
                    'ك' -> listOf(stroke(78, 22, 54, 42, 72, 62, 16, 65))
                    else -> letters.getValue(c)
                }
            } else {
                letters.getValue(c)
            }
            paths.forEach { path ->
                out += path.map { p -> TracePoint(0.06f + 0.88f * (x + p.x / n), 0.1f + 0.8f * p.y) }
            }
        }
        return WritingExercise(word, out, word = true, defaultAssist = defaultAssist)
    }

    fun plan(surah: Surah, age: AgeGroup): List<WritingExercise> {
        val tokens = surah.verses.flatMap { it.text.split(Regex("\\s+")) }
        val available = plain(tokens.joinToString("")).toList().distinct()
        val letter = available.getOrNull(surah.index % available.size.coerceAtLeast(1))
            ?: letters.keys.elementAt(surah.index % letters.size)
        val mark = harakat.keys.elementAt(surah.index % harakat.size)
        val foundation = WritingExercise(mark, harakat.getValue(mark), defaultAssist = WritingAssistLevel.GUIDED_TRACE)
        val short = tokens.filter { plain(it).length in 2..4 }
            .ifEmpty { tokens.filter { plain(it).isNotBlank() } }
            .first()
        return when (age) {
            AgeGroup.KECIL -> listOf(
                WritingExercise(letter.toString(), letters.getValue(letter), defaultAssist = WritingAssistLevel.GUIDED_TRACE),
                foundation,
            )
            AgeGroup.TUMBUH -> listOf(
                WritingExercise(letter.toString(), letters.getValue(letter), defaultAssist = WritingAssistLevel.GHOST_TRACE),
                word(short, defaultAssist = WritingAssistLevel.GUIDED_TRACE),
            )
            AgeGroup.MANDIRI -> {
                val secondWord = tokens.filter { plain(it).length in 2..4 && it != short }.firstOrNull()
                val second = if (secondWord != null) {
                    word(secondWord, defaultAssist = WritingAssistLevel.PARTIAL_REFERENCE)
                } else {
                    foundation
                }
                listOf(word(short, defaultAssist = WritingAssistLevel.GHOST_TRACE), second)
            }
        }
    }
}
