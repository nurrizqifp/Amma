package id.amma.core.navigation

enum class MainTab(val label: String) {
    MAP("Jelajah"),
    MUSHAF("Mushaf"),
}

enum class MissionStep(val stepNumber: Int, val label: String) {
    EXPLORE(1, "Main"),
    STORY(2, "Cerita"),
    LISTEN(3, "Dengar"),
    SORT(4, "Susun"),
    REVIEW(5, "Ingat"),
}

sealed interface AmmaDestination {
    data class Tab(val tab: MainTab) : AmmaDestination
    data object WorldAtlas : AmmaDestination
    data object Island : AmmaDestination
    data object Progress : AmmaDestination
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
