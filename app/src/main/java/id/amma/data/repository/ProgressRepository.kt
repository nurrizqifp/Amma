package id.amma.data.repository

import id.amma.core.navigation.MissionStep
import id.amma.data.local.UserPreferencesDataSource
import id.amma.domain.GamificationEngine
import id.amma.domain.MissionJourney
import id.amma.domain.model.AgeGroup
import id.amma.domain.model.UnlockEvent
import id.amma.domain.model.UserProgress
import java.time.LocalDate
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class ProgressRepository(
    private val prefsDataSource: UserPreferencesDataSource,
) {
    private val _progress = MutableStateFlow(prefsDataSource.loadProgress())
    val progress: StateFlow<UserProgress> = _progress.asStateFlow()

    private val _unlockEvent = MutableStateFlow<UnlockEvent?>(null)
    val unlockEvent: StateFlow<UnlockEvent?> = _unlockEvent.asStateFlow()

    fun selectAgeGroup(group: AgeGroup, applyFontDefault: Boolean = true) {
        val nextFont = if (applyFontDefault) group.defaultArabicSp else null
        _progress.update { current ->
            current.copy(
                ageGroup = group,
                arabicFontSizeSp = nextFont ?: current.arabicFontSizeSp,
            )
        }
        prefsDataSource.saveAgeGroup(group, nextFont)
    }

    fun markGuideSeen(key: String) {
        _progress.update { current ->
            when (key) {
                "guide_detail" -> current.copy(seenDetailGuide = true)
                "guide_cloze" -> current.copy(seenClozeGuide = true)
                "guide_island" -> current.copy(seenIslandGuide = true)
                "guide_explore" -> current.copy(seenExploreGuide = true)
                else -> current
            }
        }
        prefsDataSource.saveGuideSeen(key, true)
    }

    fun resetGuides() {
        _progress.update { current ->
            current.copy(
                seenDetailGuide = false,
                seenClozeGuide = false,
                seenIslandGuide = false,
                seenExploreGuide = false,
            )
        }
        prefsDataSource.resetGuides()
    }

    fun consumeUnlockEvent() {
        _unlockEvent.value = null
    }

    fun toggleBookmark(surahIndex: Int, verseIndex: Int): Boolean {
        val current = _progress.value
        val surahNumber = 114 - surahIndex
        val alreadyMarked = current.bookmarkedSurahNumber == surahNumber &&
            current.bookmarkedVerses[surahIndex] == verseIndex
        if (alreadyMarked) {
            _progress.update {
                it.copy(
                    bookmarkedSurahNumber = 0,
                    bookmarkedVerses = it.bookmarkedVerses - surahIndex,
                )
            }
            prefsDataSource.clearBookmark(surahIndex)
            return false
        } else {
            _progress.update {
                it.copy(
                    bookmarkedSurahNumber = surahNumber,
                    bookmarkedVerses = it.bookmarkedVerses + (surahIndex to verseIndex),
                )
            }
            prefsDataSource.saveBookmark(surahNumber, surahIndex, verseIndex)
            return true
        }
    }

    fun toggleTranslation() {
        val next = !_progress.value.showTranslation
        _progress.update { it.copy(showTranslation = next) }
        prefsDataSource.saveShowTranslation(next)
    }

    fun cycleArabicSize() {
        val next = when (_progress.value.arabicFontSizeSp) {
            26 -> 30
            30 -> 36
            else -> 26
        }
        setArabicFontSize(next)
    }

    fun setArabicFontSize(sizeSp: Int) {
        val valid = when (sizeSp) {
            26, 30, 36 -> sizeSp
            else -> 30
        }
        if (_progress.value.arabicFontSizeSp == valid) return
        _progress.update { it.copy(arabicFontSizeSp = valid) }
        prefsDataSource.saveArabicFontSize(valid)
    }

    fun toggleDecor(bit: Int) {
        val nextMask = _progress.value.decorMask xor (1 shl bit)
        _progress.update { it.copy(decorMask = nextMask) }
        prefsDataSource.saveDecorMask(nextMask)
    }

    fun toggleCrown() {
        val nextCrown = !_progress.value.hasCrown
        _progress.update { it.copy(hasCrown = nextCrown) }
        prefsDataSource.saveHasCrown(nextCrown)
    }

    fun advanceMissionCheckpoint(surahIndex: Int, finishedStep: Int) {
        val p = _progress.value
        val step = MissionStep.entries.getOrNull(finishedStep - 1)
        if (step != null) {
            recordActivityCompleted(surahIndex, step, mastered = false)
            return
        }
        val next = MissionJourney.afterStage(p, surahIndex, finishedStep)
        if (next == p.missionCheckpoint) return
        prefsDataSource.saveMissionCheckpoint(next)
        _progress.value = p.copy(missionCheckpoint = next)
    }

    fun recordActivityStarted(surahIndex: Int, step: MissionStep) {
        val updated = MissionJourney.markActivityStarted(_progress.value, surahIndex, step)
        if (updated == _progress.value) return
        _progress.value = updated
        updated.surahProgress[surahIndex]?.let { prefsDataSource.saveSurahProgress(it) }
    }

    data class ActivityCompletionResult(
        val rewardUnlocked: Boolean,
        val isFreshSurah: Boolean,
        val allMandatoryComplete: Boolean,
    )

    fun recordActivityCompleted(
        surahIndex: Int,
        step: MissionStep,
        mastered: Boolean = false,
        todayEpochDay: Long = LocalDate.now().toEpochDay(),
    ): ActivityCompletionResult {
        val current = _progress.value
        val (markedProgress, canClaimReward) = MissionJourney.markActivityCompleted(
            progress = current,
            surahIndex = surahIndex,
            step = step,
            mastered = mastered,
        )
        val slp = markedProgress.surahProgress[surahIndex]
        val allDone = slp?.completedActivities?.containsAll(MissionJourney.MANDATORY_ACTIVITY_IDS) == true
        if (canClaimReward || (allDone && step == MissionStep.QUIZ && surahIndex < current.completedCount)) {
            val outcome = GamificationEngine.completeSurah(
                current = markedProgress,
                surahIndex = surahIndex,
                todayEpochDay = todayEpochDay,
            )
            val finalProgress = if (outcome.isFresh) outcome.updatedProgress.copy(missionCheckpoint = 0) else outcome.updatedProgress
            _progress.value = finalProgress
            _unlockEvent.value = outcome.unlockEvent
            prefsDataSource.saveCompletion(
                completedCount = finalProgress.completedCount,
                lastEpochDay = finalProgress.lastEpochDay,
                streakCount = finalProgress.streakCount,
                todayCount = finalProgress.todayCount,
                missionCheckpoint = finalProgress.missionCheckpoint,
                surahProgress = finalProgress.surahProgress[surahIndex],
            )
            return ActivityCompletionResult(
                rewardUnlocked = true,
                isFreshSurah = outcome.isFresh,
                allMandatoryComplete = true,
            )
        }
        _progress.value = markedProgress
        if (slp != null) {
            prefsDataSource.saveSurahProgress(
                slp = slp,
                missionCheckpoint = if (surahIndex == markedProgress.completedCount) markedProgress.missionCheckpoint else null,
            )
        }
        return ActivityCompletionResult(
            rewardUnlocked = false,
            isFreshSurah = false,
            allMandatoryComplete = allDone,
        )
    }

    fun completeSurah(surahIndex: Int, todayEpochDay: Long = LocalDate.now().toEpochDay()): Boolean {
        if (!MissionJourney.canFinish(_progress.value, surahIndex)) return false
        val current = _progress.value
        val slp = MissionJourney.progressFor(current, surahIndex).copy(
            completedActivities = MissionJourney.MANDATORY_ACTIVITY_IDS,
            rewardClaimed = true,
        )
        val outcome = GamificationEngine.completeSurah(
            current = current.copy(surahProgress = current.surahProgress + (surahIndex to slp)),
            surahIndex = surahIndex,
            todayEpochDay = todayEpochDay,
        )
        _progress.value = if (outcome.isFresh) outcome.updatedProgress.copy(missionCheckpoint = 0) else outcome.updatedProgress
        _unlockEvent.value = outcome.unlockEvent
        prefsDataSource.saveCompletion(
            completedCount = outcome.updatedProgress.completedCount,
            lastEpochDay = outcome.updatedProgress.lastEpochDay,
            streakCount = outcome.updatedProgress.streakCount,
            todayCount = outcome.updatedProgress.todayCount,
            missionCheckpoint = _progress.value.missionCheckpoint,
            surahProgress = slp,
        )
        return outcome.isFresh
    }
}
