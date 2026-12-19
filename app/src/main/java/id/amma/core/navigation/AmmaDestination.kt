package id.amma.core.navigation

enum class MainTab(private val rawLabel: String) {
    MAP("Jelajah"),
    MUSHAF("Mushaf"),
    ISLAND("Pulau"),
    PROFILE("Profil");
    val label get() = id.amma.core.locale.tr(rawLabel)
}

enum class MissionStep(
    val stepNumber: Int,
    val activityId: String,
    private val rawLabel: String,
) {
    EXPLORE(1, "jelajah", "Jelajah"),
    LISTEN(2, "dengar", "Dengar"),
    CLOZE(3, "rumpang", "Rumpang"),
    WRITE(4, "menulis", "Menulis"),
    SORT(5, "susun", "Susun"),
    DRAW(6, "menggambar", "Menggambar"),
    QUIZ(7, "tantangan", "Tantangan");

    val label get() = id.amma.core.locale.tr(rawLabel)

    companion object {
        fun fromActivityId(id: String?): MissionStep? =
            entries.firstOrNull { it.activityId == id }
    }
}

sealed interface AmmaDestination {
    data class Tab(val tab: MainTab) : AmmaDestination
    data object WorldAtlas : AmmaDestination
    data object Settings : AmmaDestination
    data class Studio(val surahIndex: Int) : AmmaDestination
    data class SurahDetail(val surahIndex: Int) : AmmaDestination
    data class Mission(
        val surahIndex: Int,
        val step: MissionStep,
        val standaloneReview: Boolean = false,
    ) : AmmaDestination
    data class Reward(val surahIndex: Int, val fresh: Boolean) : AmmaDestination
    data class Reader(val surahIndex: Int) : AmmaDestination
    data class Quiz(val surahIndex: Int) : AmmaDestination
    data class Cloze(val surahIndex: Int, val startVerse: Int = 0) : AmmaDestination
}

/** A reward changes the modal state, while the challenge remains mounted underneath. */
fun AmmaDestination.contentBehindReward(): AmmaDestination =
    if (this is AmmaDestination.Reward) AmmaDestination.Mission(surahIndex, MissionStep.QUIZ) else this
