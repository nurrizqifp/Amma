package id.amma.domain

import id.amma.core.navigation.MissionStep
import id.amma.data.local.UserPreferencesDataSource
import id.amma.domain.model.ActivityState
import id.amma.domain.model.AgeGroup
import id.amma.domain.model.UserProgress
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NonLinearProgressionMigrationTest {
    @Test
    fun legacyCheckpointMigratesLosslesslyWithoutResettingCompletedWork() {
        val legacy = UserProgress(
            completedCount = 4,
            missionCheckpoint = 4,
            streakCount = 3,
            todayCount = 2,
            lastEpochDay = 100L,
            ageGroup = AgeGroup.MANDIRI,
            decorMask = 3,
            hasCrown = true,
            bookmarkedSurahNumber = 113,
            bookmarkedVerses = mapOf(1 to 2),
        )

        // Completed surah 0..3 remain completely completed & mastered-ready with claimed reward
        val doneSlp = MissionJourney.progressFor(legacy, 2)
        assertTrue(doneSlp.rewardClaimed)
        assertEquals(MissionJourney.MANDATORY_ACTIVITY_IDS, doneSlp.completedActivities)
        assertEquals(ActivityState.COMPLETED, MissionJourney.activityState(legacy, 2, MissionStep.DRAW))

        // Active surah 4 preserves legacy checkpoint stages without blocking other activities
        val activeSlp = MissionJourney.progressFor(legacy, 4)
        assertFalse(activeSlp.rewardClaimed)
        assertTrue(MissionStep.EXPLORE.activityId in activeSlp.completedActivities)
        assertTrue(MissionStep.LISTEN.activityId in activeSlp.completedActivities)
        assertTrue(MissionStep.SORT.activityId in activeSlp.completedActivities)
        assertEquals(ActivityState.UNLOCKED, MissionJourney.activityState(legacy, 4, MissionStep.CLOZE))
        assertEquals(ActivityState.UNLOCKED, MissionJourney.activityState(legacy, 4, MissionStep.WRITE))

        // Locked future surah 5 remains locked
        assertEquals(ActivityState.LOCKED, MissionJourney.activityState(legacy, 5, MissionStep.EXPLORE))
    }

    @Test
    fun encodingRoundTripPreservesAllSurahLearningFields() {
        val original = UserProgress(completedCount = 1)
        val p1 = MissionJourney.markActivityStarted(original, 1, MissionStep.DRAW)
        assertEquals(ActivityState.IN_PROGRESS, MissionJourney.activityState(p1, 1, MissionStep.DRAW))

        val (p2, canClaim) = MissionJourney.markActivityCompleted(p1, 1, MissionStep.DRAW, mastered = true)
        assertFalse(canClaim)
        val slp = p2.surahProgress.getValue(1)
        val encoded = UserPreferencesDataSource.encodeSurahProgress(slp)
        val decoded = UserPreferencesDataSource.decodeSurahProgress(1, encoded, isUnlocked = true)
        assertEquals(slp, decoded)
    }
}
