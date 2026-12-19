package id.amma.feature.mission

import id.amma.core.audio.AudioPlaybackState
import id.amma.core.audio.QuranAudioPlayer
import id.amma.core.navigation.AmmaDestination
import id.amma.core.navigation.AppNavigator
import id.amma.core.navigation.MissionStep
import id.amma.data.local.WorldCatalogDataSource
import id.amma.data.repository.ProgressRepository
import id.amma.data.repository.SurahRepository
import id.amma.domain.MissionJourney
import id.amma.domain.model.AgeGroup
import id.amma.domain.model.Surah
import id.amma.domain.model.SurahCatalogItem
import id.amma.domain.model.SurahLearningProgress
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class MissionUiState(
    val surahs: List<Surah>,
    val catalog: List<SurahCatalogItem>,
    val completedCount: Int,
    val missionCheckpoint: Int,
    val surahProgress: Map<Int, SurahLearningProgress>,
    val seenClozeGuide: Boolean,
    val ageGroup: AgeGroup,
    val arabicFontSizeSp: Int,
    val seenDetailGuide: Boolean,
    val seenExploreGuide: Boolean,
    val audioState: AudioPlaybackState,
) {
    fun learningProgressFor(surahIndex: Int): SurahLearningProgress =
        surahProgress[surahIndex] ?: SurahLearningProgress(
            surahId = surahIndex,
            unlockedActivities = if (surahIndex <= completedCount) MissionJourney.MANDATORY_ACTIVITY_IDS else emptySet(),
            completedActivities = if (surahIndex < completedCount) MissionJourney.MANDATORY_ACTIVITY_IDS else if (surahIndex == completedCount) MissionJourney.migrateLegacyCheckpoint(missionCheckpoint) else emptySet(),
            masteredActivities = emptySet(),
            rewardClaimed = surahIndex < completedCount,
        )
}

class MissionViewModel(
    surahRepository: SurahRepository,
    private val progressRepository: ProgressRepository,
    private val audioPlayer: QuranAudioPlayer,
    private val navigator: AppNavigator,
    private val showMessage: (String) -> Unit,
    private val onWorldFocused: (Int) -> Unit,
    scope: CoroutineScope,
) {
    private val surahs = surahRepository.getAllSurahs()

    val uiState: StateFlow<MissionUiState> = combine(
        progressRepository.progress,
        audioPlayer.state,
    ) { p, audio ->
        val resolvedProgress = (0..p.activeSurahIndex).associateWith { idx ->
            MissionJourney.progressFor(p, idx)
        }
        MissionUiState(
            surahs = surahs,
            catalog = WorldCatalogDataSource.surahCatalog,
            completedCount = p.completedCount,
            missionCheckpoint = p.missionCheckpoint,
            surahProgress = resolvedProgress,
            seenClozeGuide = p.seenClozeGuide,
            ageGroup = p.ageGroup,
            arabicFontSizeSp = p.arabicFontSizeSp,
            seenDetailGuide = p.seenDetailGuide,
            seenExploreGuide = p.seenExploreGuide,
            audioState = audio,
        )
    }.stateIn(
        scope = scope,
        started = SharingStarted.Eagerly,
        initialValue = with(progressRepository.progress.value) {
            MissionUiState(
                surahs = surahs,
                catalog = WorldCatalogDataSource.surahCatalog,
                completedCount = completedCount,
                missionCheckpoint = missionCheckpoint,
                surahProgress = (0..activeSurahIndex).associateWith { idx -> MissionJourney.progressFor(this, idx) },
                seenClozeGuide = seenClozeGuide,
                ageGroup = ageGroup,
                arabicFontSizeSp = arabicFontSizeSp,
                seenDetailGuide = seenDetailGuide,
                seenExploreGuide = seenExploreGuide,
                audioState = audioPlayer.state.value,
            )
        },
    )

    fun startMission(surahIndex: Int) {
        val p = progressRepository.progress.value
        if (surahIndex !in 0..p.activeSurahIndex) return
        val recommended = MissionJourney.recommendedActivity(p, surahIndex)
        progressRepository.recordActivityStarted(surahIndex, recommended)
        navigator.navigate(AmmaDestination.Mission(surahIndex, recommended))
    }

    fun openActivity(surahIndex: Int, step: MissionStep, standalone: Boolean = false) {
        val p = progressRepository.progress.value
        if (!MissionJourney.canVisit(p, surahIndex, step.ordinal)) return
        if (!standalone) {
            progressRepository.recordActivityStarted(surahIndex, step)
        }
        navigator.navigate(AmmaDestination.Mission(surahIndex, step, standaloneReview = standalone))
    }

    fun openReader(surahIndex: Int) {
        navigator.navigate(AmmaDestination.Reader(surahIndex))
    }

    fun openCloze(surahIndex: Int) {
        navigator.navigate(AmmaDestination.Cloze(surahIndex))
    }

    fun openStandaloneReview(surahIndex: Int) {
        navigator.navigate(AmmaDestination.Mission(surahIndex, MissionStep.QUIZ, standaloneReview = true))
    }

    fun openQuiz(surahIndex: Int) {
        navigator.navigate(AmmaDestination.Quiz(surahIndex))
    }

    fun dismissDetailGuide() = progressRepository.markGuideSeen("guide_detail")

    fun dismissClozeGuide() = progressRepository.markGuideSeen("guide_cloze")

    fun dismissExploreGuide() = progressRepository.markGuideSeen("guide_explore")

    fun toggleVerseAudio(surahIndex: Int, verseIndex: Int) {
        audioPlayer.toggleVerse(surahIndex, verseIndex, surahs[surahIndex].totalVerses)
    }

    fun stopAudio() = audioPlayer.stop()

    fun stepForward(current: AmmaDestination.Mission, mastered: Boolean = false) {
        if (navigator.currentDestination.value != current) return
        if (current.standaloneReview) {
            navigator.popBack()
            return
        }
        val p = progressRepository.progress.value
        if (!MissionJourney.canVisit(p, current.surahIndex, current.step.ordinal)) return

        val result = progressRepository.recordActivityCompleted(
            surahIndex = current.surahIndex,
            step = current.step,
            mastered = mastered,
        )
        if (result.rewardUnlocked) {
            val nextActive = progressRepository.progress.value.activeSurahIndex
            onWorldFocused(WorldCatalogDataSource.surahCatalog[nextActive].worldIndex)
            navigator.replaceTop(AmmaDestination.Reward(current.surahIndex, fresh = result.isFreshSurah))
            return
        }
        val updated = progressRepository.progress.value
        val nextStep = if (result.allMandatoryComplete) {
            val nextOrdinal = current.step.ordinal + 1
            if (nextOrdinal < MissionStep.entries.size) MissionStep.entries[nextOrdinal] else null
        } else {
            val slp = MissionJourney.progressFor(updated, current.surahIndex)
            MissionStep.entries.drop(current.step.ordinal + 1)
                .firstOrNull { it.activityId !in slp.completedActivities }
                ?: MissionJourney.recommendedActivity(updated, current.surahIndex)
        }
        if (nextStep != null && nextStep != current.step) {
            progressRepository.recordActivityStarted(current.surahIndex, nextStep)
            navigator.replaceTop(current.copy(step = nextStep))
        } else {
            navigator.popBack()
        }
    }

    fun stepBackward(current: AmmaDestination.Mission) {
        navigator.stepMissionBackward(current)
    }

    fun popBack() {
        navigator.popBack()
    }
}
