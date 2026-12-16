package id.amma

import android.content.SharedPreferences
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import java.time.LocalDate
import org.json.JSONArray

data class VerseItem(
    val id: Int,
    val text: String,
    val translation: String,
)

data class SurahInfo(
    val index: Int,
    val number: Int,
    val arabicName: String,
    val transliteration: String,
    val translation: String,
    val totalVerses: Int,
    val verses: List<VerseItem>,
)

enum class MainTab(val label: String) {
    MAP("Jelajah"),
    MUSHAF("Mushaf"),
}

enum class MissionStep(val stepNumber: Int, val label: String) {
    EXPLORE(1, "Eksplorasi"),
    STORY(2, "Makna"),
    LISTEN(3, "Dengar"),
    SORT(4, "Susun"),
    REVIEW(5, "Murajaah"),
}

sealed interface Route {
    data class Tab(val tab: MainTab) : Route
    data object WorldAtlas : Route
    data object Island : Route
    data object Progress : Route
    data class SurahDetail(val surahIndex: Int) : Route
    data class Mission(
        val surahIndex: Int,
        val step: MissionStep,
        val standaloneReview: Boolean = false,
    ) : Route
    data class Reward(val surahIndex: Int, val fresh: Boolean) : Route
    data class Reader(val surahIndex: Int) : Route
    data class Quiz(val surahIndex: Int) : Route
    data class Cloze(val surahIndex: Int, val startVerse: Int = 0) : Route
}

class AmmaAppState(
    private val prefs: SharedPreferences,
    val surahs: List<SurahInfo>,
    val audio: AudioController,
) {
    val backStack = mutableStateListOf<Route>(Route.Tab(MainTab.MAP))

    val currentRoute: Route
        get() = backStack.lastOrNull() ?: Route.Tab(MainTab.MAP)

    var completedCount by mutableIntStateOf(prefs.getInt("done", 0).coerceIn(0, 37))
        private set

    val activeSurahIndex: Int
        get() = completedCount.coerceAtMost(36)

    var viewedWorld by mutableIntStateOf(world(completedCount.coerceAtMost(36)))

    var decorMask by mutableIntStateOf(prefs.getInt("decor", 0).coerceIn(0, 3))
        private set

    var hasCrown by mutableStateOf(prefs.getBoolean("crown", false))
        private set

    var bookmarkedSurahNumber by mutableIntStateOf(prefs.getInt("bookmark", 0))
        private set

    val bookmarkedVerses = mutableStateMapOf<Int, Int>().apply {
        for (i in 0 until 37) {
            val saved = prefs.getInt("v$i", -1)
            if (saved >= 0) put(i, saved)
        }
    }

    var showTranslation by mutableStateOf(prefs.getBoolean("show_translation", true))
        private set

    var arabicFontSizeSp by mutableIntStateOf(prefs.getInt("arabic_size", 30).coerceIn(24, 38))
        private set

    var streakCount by mutableIntStateOf(computeActiveStreak())
        private set

    var todayCount by mutableIntStateOf(computeTodayCount())
        private set

    var snackbarMessage by mutableStateOf<String?>(null)
        private set

    fun showMessage(msg: String) {
        snackbarMessage = msg
    }

    fun consumeMessage() {
        snackbarMessage = null
    }

    private fun computeActiveStreak(): Int {
        val last = prefs.getLong("last", -1)
        val today = LocalDate.now().toEpochDay()
        return if (last >= today - 1) prefs.getInt("streak", 0) else 0
    }

    private fun computeTodayCount(): Int {
        val last = prefs.getLong("last", -1)
        val today = LocalDate.now().toEpochDay()
        return if (last == today) prefs.getInt("today", 0) else 0
    }

    fun navigate(route: Route) {
        audio.stop()
        backStack.add(route)
    }

    fun replaceTop(route: Route) {
        audio.stop()
        if (backStack.isNotEmpty()) {
            backStack[backStack.lastIndex] = route
        } else {
            backStack.add(route)
        }
    }

    fun switchTab(tab: MainTab) {
        audio.stop()
        backStack.clear()
        backStack.add(Route.Tab(tab))
    }

    fun goHomeToMap(targetWorld: Int? = null) {
        audio.stop()
        if (targetWorld != null) {
            viewedWorld = targetWorld.coerceIn(0, 8)
        }
        backStack.clear()
        backStack.add(Route.Tab(MainTab.MAP))
    }

    fun popBack(): Boolean {
        audio.stop()
        if (backStack.size > 1) {
            backStack.removeAt(backStack.lastIndex)
            return true
        }
        val root = backStack.firstOrNull()
        if (root is Route.Tab && root.tab != MainTab.MAP) {
            backStack[0] = Route.Tab(MainTab.MAP)
            return true
        }
        return false
    }

    fun canHandleBack(): Boolean {
        if (backStack.size > 1) return true
        val root = backStack.firstOrNull()
        return root is Route.Tab && root.tab != MainTab.MAP
    }

    fun toggleBookmark(surahIndex: Int, verseIndex: Int) {
        val surahNumber = 114 - surahIndex
        val alreadyMarked = bookmarkedSurahNumber == surahNumber && bookmarkedVerses[surahIndex] == verseIndex
        if (alreadyMarked) {
            bookmarkedSurahNumber = 0
            bookmarkedVerses.remove(surahIndex)
            prefs.edit()
                .remove("bookmark")
                .remove("v$surahIndex")
                .apply()
            showMessage("Penanda dihapus")
        } else {
            bookmarkedSurahNumber = surahNumber
            bookmarkedVerses[surahIndex] = verseIndex
            prefs.edit()
                .putInt("bookmark", surahNumber)
                .putInt("v$surahIndex", verseIndex)
                .apply()
            showMessage("Ditandai: ${surahs[surahIndex].transliteration} ${verseIndex + 1}")
        }
    }

    fun isVerseBookmarked(surahIndex: Int, verseIndex: Int): Boolean {
        val surahNumber = 114 - surahIndex
        return bookmarkedSurahNumber == surahNumber && bookmarkedVerses[surahIndex] == verseIndex
    }

    fun toggleTranslation() {
        showTranslation = !showTranslation
        prefs.edit().putBoolean("show_translation", showTranslation).apply()
    }

    fun cycleArabicSize() {
        arabicFontSizeSp = when (arabicFontSizeSp) {
            26 -> 30
            30 -> 36
            else -> 26
        }
        prefs.edit().putInt("arabic_size", arabicFontSizeSp).apply()
    }

    fun toggleDecor(bit: Int) {
        decorMask = decorMask xor (1 shl bit)
        prefs.edit().putInt("decor", decorMask).apply()
    }

    fun toggleCrown() {
        hasCrown = !hasCrown
        prefs.edit().putBoolean("crown", hasCrown).apply()
    }

    fun completeSurah(surahIndex: Int) {
        val isFresh = surahIndex == completedCount && completedCount < 37
        if (isFresh) {
            completedCount++
        }
        val day = LocalDate.now().toEpochDay()
        val prevDay = prefs.getLong("last", -1)
        val prevStreak = prefs.getInt("streak", 0)
        val newStreak = when (prevDay) {
            day -> if (prevStreak > 0) prevStreak else 1
            day - 1 -> prevStreak + 1
            else -> 1
        }
        val newToday = if (prevDay == day) prefs.getInt("today", 0) + 1 else 1

        prefs.edit()
            .putInt("done", completedCount)
            .putLong("last", day)
            .putInt("streak", newStreak)
            .putInt("today", newToday)
            .apply()

        streakCount = newStreak
        todayCount = newToday
        viewedWorld = world(activeSurahIndex)

        replaceTop(Route.Reward(surahIndex = surahIndex, fresh = isFresh))
    }

    fun stepMissionForward(current: Route.Mission) {
        when (current.step) {
            MissionStep.EXPLORE -> replaceTop(current.copy(step = MissionStep.STORY))
            MissionStep.STORY -> replaceTop(current.copy(step = MissionStep.LISTEN))
            MissionStep.LISTEN -> replaceTop(current.copy(step = MissionStep.SORT))
            MissionStep.SORT -> replaceTop(current.copy(step = MissionStep.REVIEW))
            MissionStep.REVIEW -> {
                if (current.standaloneReview) {
                    showMessage("Murajaah ${surahs[current.surahIndex].transliteration} selesai")
                    popBack()
                } else {
                    completeSurah(current.surahIndex)
                }
            }
        }
    }

    fun stepMissionBackward(current: Route.Mission) {
        if (current.standaloneReview) {
            popBack()
            return
        }
        when (current.step) {
            MissionStep.EXPLORE -> popBack()
            MissionStep.STORY -> replaceTop(current.copy(step = MissionStep.EXPLORE))
            MissionStep.LISTEN -> replaceTop(current.copy(step = MissionStep.STORY))
            MissionStep.SORT -> replaceTop(current.copy(step = MissionStep.LISTEN))
            MissionStep.REVIEW -> replaceTop(current.copy(step = MissionStep.SORT))
        }
    }
}

fun parseSurahsJson(rawJson: String): List<SurahInfo> {
    val array = JSONArray(rawJson)
    return List(array.length()) { index ->
        val obj = array.getJSONObject(index)
        val versesJson = obj.getJSONArray("verses")
        val verseList = List(versesJson.length()) { vIdx ->
            val vObj = versesJson.getJSONObject(vIdx)
            VerseItem(
                id = vObj.getInt("id"),
                text = vObj.getString("text"),
                translation = vObj.getString("translation"),
            )
        }
        SurahInfo(
            index = index,
            number = obj.getInt("id"),
            arabicName = obj.getString("name"),
            transliteration = obj.getString("transliteration"),
            translation = obj.getString("translation"),
            totalVerses = obj.getInt("total_verses"),
            verses = verseList,
        )
    }
}
