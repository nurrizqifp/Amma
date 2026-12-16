package id.amma.domain.model

enum class AgeGroup(
    val prefKey: String,
    val shortLabel: String,
    val rangeLabel: String,
    val tagline: String,
    val clozeChoices: Int,
    val quizChoices: Int,
    val sortCount: Int,
    val findGridCols: Int,
    val findGridRows: Int,
    val memoryPairs: Int,
    val snapMultiplier: Float,
    val dragItemDp: Int,
    val defaultArabicSp: Int,
    val showClozeHintByDefault: Boolean,
    val showQuizIconHint: Boolean,
) {
    KECIL("3_5", "3–5 thn", "Usia 3–5 Tahun", "Tombol besar · 2 pilihan · ekstra mudah", 2, 2, 2, 2, 2, 2, 1.35f, 84, 34, true, true),
    TUMBUH("6_8", "6–8 thn", "Usia 6–8 Tahun", "Seimbang · 3 pilihan · dipandu Nuri", 3, 3, 3, 3, 2, 3, 1.12f, 76, 30, false, true),
    MANDIRI("9_12", "9–12 thn", "Usia 9–12 Tahun", "Mandiri · 4 pilihan · tantangan penuh", 4, 4, 4, 3, 3, 3, 1.0f, 70, 28, false, false),
    ;

    companion object {
        fun fromKey(key: String?): AgeGroup = entries.firstOrNull { it.prefKey == key } ?: TUMBUH
    }
}

data class UserProgress(
    val completedCount: Int = 0,
    val streakCount: Int = 0,
    val todayCount: Int = 0,
    val lastEpochDay: Long = -1L,
    val ageGroup: AgeGroup = AgeGroup.TUMBUH,
    val decorMask: Int = 0,
    val hasCrown: Boolean = false,
    val bookmarkedSurahNumber: Int = 0,
    val bookmarkedVerses: Map<Int, Int> = emptyMap(),
    val showTranslation: Boolean = true,
    val arabicFontSizeSp: Int = 30,
    val seenDetailGuide: Boolean = false,
    val seenClozeGuide: Boolean = false,
    val seenIslandGuide: Boolean = false,
    val seenExploreGuide: Boolean = false,
) {
    val xp: Int
        get() = completedCount.coerceIn(0, 37) * 30

    val activeSurahIndex: Int
        get() = completedCount.coerceAtMost(36)

    fun isVerseBookmarked(surahIndex: Int, verseIndex: Int): Boolean {
        val surahNumber = 114 - surahIndex
        return bookmarkedSurahNumber == surahNumber && bookmarkedVerses[surahIndex] == verseIndex
    }
}

data class UnlockEvent(
    val unlockedSurahIndex: Int? = null,
    val unlockedWorldIndex: Int? = null,
    val bonusLabel: String? = null,
)

data class ClozeQuestion(
    val verseIndex: Int,
    val words: List<String>,
    val blankIndex: Int,
    val correctWord: String,
    val options: List<String>,
    val translation: String,
)
