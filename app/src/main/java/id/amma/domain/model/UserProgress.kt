package id.amma.domain.model

enum class AgeGroup(
    val prefKey: String,
    private val rawShortlabel: String,
    private val rawRangelabel: String,
    private val rawTagline: String,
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
    KECIL("3_5", "TK · 4–6", "TK (4–6 Tahun)", "Tombol besar · 2 pilihan · ekstra mudah", 2, 2, 2, 2, 2, 2, 1.35f, 84, 34, true, true),
    TUMBUH("6_8", "SD 1–3", "SD Kelas 1–3", "Seimbang · 3 pilihan · dipandu Nuri", 3, 3, 3, 3, 2, 3, 1.12f, 76, 30, false, true),
    MANDIRI("9_12", "SD 4–6", "SD Kelas 4–6", "Mandiri · 4 pilihan · tantangan penuh", 4, 4, 4, 3, 3, 3, 1.0f, 70, 28, false, false),
    ;

    val shortLabel get() = id.amma.core.locale.tr(rawShortlabel)
    val rangeLabel get() = id.amma.core.locale.tr(rawRangelabel)
    val tagline get() = id.amma.core.locale.tr(rawTagline)

    companion object {
        fun fromKey(key: String?): AgeGroup = entries.firstOrNull { it.prefKey == key } ?: TUMBUH
    }
}

enum class ActivityState {
    LOCKED,
    UNLOCKED,
    IN_PROGRESS,
    COMPLETED,
    MASTERED,
}

data class SurahLearningProgress(
    val surahId: Int,
    val unlockedActivities: Set<String>,
    val completedActivities: Set<String>,
    val masteredActivities: Set<String>,
    val lastPlayedActivity: String? = null,
    val rewardClaimed: Boolean = false,
)

data class UserProgress(
    val completedCount: Int = 0,
    val missionCheckpoint: Int = 0,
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
    val surahProgress: Map<Int, SurahLearningProgress> = emptyMap(),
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
