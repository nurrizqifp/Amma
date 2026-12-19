package id.amma.domain

import id.amma.core.navigation.MissionStep
import id.amma.domain.model.ActivityState
import id.amma.domain.model.SurahLearningProgress
import id.amma.domain.model.UserProgress

/**
 * Guided non-linear learning progression engine across 7 core activities per surah.
 * All 7 activities of any unlocked surah can be explored freely in any order while
 * recommending the next uncompleted activity. Backward-compatible with legacy checkpoints.
 */
object MissionJourney {
    const val REQUIRED_STAGES = 7

    val ALL_ACTIVITY_IDS: List<String> = MissionStep.entries.map { it.activityId }
    val MANDATORY_ACTIVITY_IDS: Set<String> = ALL_ACTIVITY_IDS.toSet()

    fun migrateLegacyCheckpoint(checkpoint: Int): Set<String> = buildSet {
        if (checkpoint >= 1) add(MissionStep.EXPLORE.activityId)
        if (checkpoint >= 3) add(MissionStep.LISTEN.activityId)
        if (checkpoint >= 4) add(MissionStep.SORT.activityId)
        if (checkpoint >= 6) add(MissionStep.CLOZE.activityId)
    }

    fun progressFor(progress: UserProgress, surahIndex: Int): SurahLearningProgress {
        if (surahIndex !in 0 until GamificationEngine.TOTAL_SURAHS) {
            return SurahLearningProgress(
                surahId = surahIndex,
                unlockedActivities = emptySet(),
                completedActivities = emptySet(),
                masteredActivities = emptySet(),
            )
        }
        val isLocked = surahIndex > progress.completedCount
        if (isLocked) {
            return SurahLearningProgress(
                surahId = surahIndex,
                unlockedActivities = emptySet(),
                completedActivities = emptySet(),
                masteredActivities = emptySet(),
            )
        }
        val stored = progress.surahProgress[surahIndex]
        if (stored != null) {
            val allCompleted = if (surahIndex < progress.completedCount) {
                stored.completedActivities + MANDATORY_ACTIVITY_IDS
            } else {
                stored.completedActivities
            }
            return stored.copy(
                unlockedActivities = MANDATORY_ACTIVITY_IDS,
                completedActivities = allCompleted,
                rewardClaimed = stored.rewardClaimed || surahIndex < progress.completedCount,
            )
        }
        return if (surahIndex < progress.completedCount) {
            SurahLearningProgress(
                surahId = surahIndex,
                unlockedActivities = MANDATORY_ACTIVITY_IDS,
                completedActivities = MANDATORY_ACTIVITY_IDS,
                masteredActivities = emptySet(),
                rewardClaimed = true,
            )
        } else {
            SurahLearningProgress(
                surahId = surahIndex,
                unlockedActivities = MANDATORY_ACTIVITY_IDS,
                completedActivities = migrateLegacyCheckpoint(progress.missionCheckpoint),
                masteredActivities = emptySet(),
                rewardClaimed = false,
            )
        }
    }

    fun activityState(progress: UserProgress, surahIndex: Int, step: MissionStep): ActivityState {
        val slp = progressFor(progress, surahIndex)
        val id = step.activityId
        return when {
            id !in slp.unlockedActivities -> ActivityState.LOCKED
            id in slp.masteredActivities -> ActivityState.MASTERED
            id in slp.completedActivities -> ActivityState.COMPLETED
            slp.lastPlayedActivity == id -> ActivityState.IN_PROGRESS
            else -> ActivityState.UNLOCKED
        }
    }

    fun recommendedActivity(progress: UserProgress, surahIndex: Int): MissionStep {
        val slp = progressFor(progress, surahIndex)
        return MissionStep.entries.firstOrNull { it.activityId !in slp.completedActivities }
            ?: MissionStep.EXPLORE
    }

    fun canVisit(progress: UserProgress, surahIndex: Int, stepIndex: Int): Boolean =
        surahIndex in 0 until GamificationEngine.TOTAL_SURAHS &&
            stepIndex in 0 until REQUIRED_STAGES &&
            surahIndex <= progress.completedCount

    fun markActivityStarted(progress: UserProgress, surahIndex: Int, step: MissionStep): UserProgress {
        if (surahIndex !in 0..progress.completedCount) return progress
        val slp = progressFor(progress, surahIndex)
        val updated = slp.copy(lastPlayedActivity = step.activityId)
        return progress.copy(surahProgress = progress.surahProgress + (surahIndex to updated))
    }

    fun markActivityCompleted(
        progress: UserProgress,
        surahIndex: Int,
        step: MissionStep,
        mastered: Boolean = false,
    ): Pair<UserProgress, Boolean> {
        if (surahIndex !in 0 until GamificationEngine.TOTAL_SURAHS || surahIndex > progress.completedCount) {
            return progress to false
        }
        val slp = progressFor(progress, surahIndex)
        val nextCompleted = slp.completedActivities + step.activityId
        val nextMastered = if (mastered) slp.masteredActivities + step.activityId else slp.masteredActivities
        val canClaimReward = nextCompleted.containsAll(MANDATORY_ACTIVITY_IDS) && !slp.rewardClaimed
        val updatedSlp = slp.copy(
            unlockedActivities = MANDATORY_ACTIVITY_IDS,
            completedActivities = nextCompleted,
            masteredActivities = nextMastered,
            lastPlayedActivity = step.activityId,
            rewardClaimed = slp.rewardClaimed || canClaimReward,
        )
        val syncedCheckpoint = if (surahIndex == progress.completedCount) {
            if (canClaimReward) 0 else nextCompleted.size.coerceIn(0, REQUIRED_STAGES - 1)
        } else {
            progress.missionCheckpoint
        }
        val updatedProgress = progress.copy(
            missionCheckpoint = syncedCheckpoint,
            surahProgress = progress.surahProgress + (surahIndex to updatedSlp),
        )
        return updatedProgress to canClaimReward
    }

    fun afterStage(progress: UserProgress, surahIndex: Int, finishedStep: Int): Int {
        if (surahIndex != progress.completedCount || finishedStep !in 1..REQUIRED_STAGES) {
            return progress.missionCheckpoint
        }
        val step = MissionStep.entries.getOrNull(finishedStep - 1) ?: return progress.missionCheckpoint
        val slp = progressFor(progress, surahIndex)
        return (slp.completedActivities + step.activityId).size.coerceIn(0, REQUIRED_STAGES - 1)
    }

    fun canFinish(progress: UserProgress, surahIndex: Int): Boolean {
        if (surahIndex !in 0 until GamificationEngine.TOTAL_SURAHS) return false
        if (surahIndex < progress.completedCount) return true
        val slp = progressFor(progress, surahIndex)
        return slp.completedActivities.containsAll(MANDATORY_ACTIVITY_IDS) ||
            progress.missionCheckpoint >= REQUIRED_STAGES - 1
    }
}
