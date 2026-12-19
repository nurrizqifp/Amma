package id.amma.domain

import id.amma.core.navigation.MissionStep
import id.amma.domain.model.UserProgress
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MissionJourneyTest {
    @Test
    fun allSurahsAllowNonLinearAccessWhileRequiringAllSevenMandatoryActivities() {
        assertEquals(7, MissionStep.entries.size)
        var progress = UserProgress()
        for (surah in 0 until GamificationEngine.TOTAL_SURAHS) {
            assertFalse(MissionJourney.canFinish(progress, surah))
            assertFalse(MissionJourney.canVisit(progress, surah + 1, 0))
            // All 7 steps on unlocked surah are freely accessible in any order
            for (stepIdx in 0 until MissionJourney.REQUIRED_STAGES) {
                assertTrue(MissionJourney.canVisit(progress, surah, stepIdx))
            }
            // Complete out of order (reverse)
            var claimable = false
            for (step in MissionStep.entries.reversed()) {
                val (nextP, canClaim) = MissionJourney.markActivityCompleted(progress, surah, step, mastered = true)
                progress = nextP
                claimable = canClaim
            }
            assertTrue(claimable)
            assertTrue(MissionJourney.canFinish(progress, surah))
            progress = GamificationEngine.completeSurah(progress, surah, 5000L)
                .updatedProgress.copy(missionCheckpoint = 0)
        }
        assertEquals(37, progress.completedCount)
    }

    @Test
    fun replayDoesNotChangeActiveCheckpointOrDuplicateXp() {
        val progress = UserProgress(completedCount = 5, missionCheckpoint = 3)
        val initialXp = progress.xp
        assertTrue(MissionJourney.canFinish(progress, 2))
        assertFalse(MissionJourney.canFinish(progress, 5))
        assertFalse(MissionJourney.canFinish(progress, 6))

        val replayOutcome = GamificationEngine.completeSurah(progress, 2, 5000L)
        assertFalse(replayOutcome.isFresh)
        assertEquals(initialXp, replayOutcome.updatedProgress.xp)
    }
}
