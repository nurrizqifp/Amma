package id.amma.domain

import id.amma.domain.model.Ayah
import id.amma.domain.model.GameplayType
import id.amma.domain.model.Surah
import id.amma.domain.model.UserProgress
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GamificationEngineTest {
    @Test
    fun worldRangesCoverAll37SurahsWithoutGapsOrOverlaps() {
        val allIndices = (0 until GamificationEngine.TOTAL_WORLDS).flatMap { w ->
            GamificationEngine.surahRangeForWorld(w).toList()
        }
        assertEquals((0 until 37).toList(), allIndices)
        for (i in 0 until 37) {
            val w = GamificationEngine.worldIndexForSurah(i)
            assertTrue(i in GamificationEngine.surahRangeForWorld(w))
        }
    }

    @Test
    fun freshCompletionGrants30XpAndUnlocksRewards() {
        val start = UserProgress(completedCount = 0, streakCount = 0, todayCount = 0, lastEpochDay = -1L)
        val outcome = GamificationEngine.completeSurah(start, surahIndex = 0, todayEpochDay = 100L)

        assertTrue(outcome.isFresh)
        assertEquals(1, outcome.updatedProgress.completedCount)
        assertEquals(30, outcome.updatedProgress.xp)
        assertEquals(1, outcome.updatedProgress.streakCount)
        assertEquals(1, outcome.updatedProgress.todayCount)
        assertNotNull(outcome.unlockEvent)
        assertEquals(1, outcome.unlockEvent?.unlockedSurahIndex)
        assertNull(outcome.unlockEvent?.unlockedWorldIndex)
        assertEquals("Bunga Pulauku terbuka!", outcome.unlockEvent?.bonusLabel)
    }

    @Test
    fun replayDoesNotGrantDuplicateXpOrResetStreak() {
        val current = UserProgress(completedCount = 4, streakCount = 3, todayCount = 1, lastEpochDay = 99L)
        val outcome = GamificationEngine.completeSurah(current, surahIndex = 1, todayEpochDay = 100L)

        assertFalse(outcome.isFresh)
        assertEquals(4, outcome.updatedProgress.completedCount)
        assertEquals(120, outcome.updatedProgress.xp)
        assertEquals(4, outcome.updatedProgress.streakCount)
        assertEquals(1, outcome.updatedProgress.todayCount)
        assertNull(outcome.unlockEvent)
    }

    @Test
    fun worldUnlockFiresOnTransitionFromWorld0ToWorld1() {
        val before = UserProgress(completedCount = 3, streakCount = 2, todayCount = 0, lastEpochDay = 99L)
        val outcome = GamificationEngine.completeSurah(before, surahIndex = 3, todayEpochDay = 100L)

        assertTrue(outcome.isFresh)
        assertEquals(4, outcome.updatedProgress.completedCount)
        assertEquals(4, outcome.unlockEvent?.unlockedSurahIndex)
        assertEquals(1, outcome.unlockEvent?.unlockedWorldIndex)
        assertEquals("Mahkota Nuri terbuka!", outcome.unlockEvent?.bonusLabel)
    }

    @Test
    fun gameplayTypeEnumRoundTripsAllModes() {
        val keys = listOf("drag", "up", "find", "pair", "tap", "match", "order", "shake", "slide")
        assertEquals(9, keys.size)
        keys.forEach { key ->
            assertEquals(key, GameplayType.fromKey(key).key)
        }
        assertEquals(GameplayType.DRAG, GameplayType.fromKey("unknown"))
    }

    @Test
    fun clozeGeneratorCoversEveryVerseAndContainsCorrectAnswer() {
        val sample = listOf(
            Surah(
                index = 0,
                number = 114,
                arabicName = "الناس",
                transliteration = "An-Nas",
                translation = "Manusia",
                totalVerses = 2,
                verses = listOf(
                    Ayah(1, "قُلْ أَعُوذُ بِرَبِّ النَّاسِ", "Katakanlah aku berlindung"),
                    Ayah(2, "مَلِكِ النَّاسِ", "Raja manusia"),
                ),
            ),
            Surah(
                index = 1,
                number = 113,
                arabicName = "الفلق",
                transliteration = "Al-Falaq",
                translation = "Waktu Subuh",
                totalVerses = 1,
                verses = listOf(
                    Ayah(1, "قُلْ أَعُوذُ بِرَبِّ الْفَلَقِ", "Tuhan waktu subuh"),
                ),
            ),
        )
        val questions = GamificationEngine.buildSurahClozeQuestions(sample, surahIndex = 0, roundSeed = 0, choiceCount = 3)
        assertEquals(2, questions.size)
        questions.forEach { q ->
            assertTrue(q.blankIndex in q.words.indices)
            assertEquals(q.words[q.blankIndex], q.correctWord)
            assertTrue(q.correctWord in q.options)
            assertEquals(3, q.options.size)
        }
    }
}
