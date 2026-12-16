package id.amma.feature.mission

import id.amma.core.audio.AudioPlaybackState
import id.amma.core.audio.QuranAudioPlayer
import id.amma.core.navigation.AmmaDestination
import id.amma.core.navigation.AppNavigator
import id.amma.core.navigation.MissionStep
import id.amma.data.local.WorldCatalogDataSource
import id.amma.data.repository.ProgressRepository
import id.amma.data.repository.SurahRepository
import id.amma.domain.model.AgeGroup
import id.amma.domain.model.Surah
import id.amma.domain.model.SurahCatalogItem
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class MissionUiState(
    val surahs: List<Surah>,
    val catalog: List<SurahCatalogItem>,
    val completedCount: Int,
    val ageGroup: AgeGroup,
    val arabicFontSizeSp: Int,
    val seenDetailGuide: Boolean,
    val seenExploreGuide: Boolean,
    val audioState: AudioPlaybackState,
)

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
        MissionUiState(
            surahs = surahs,
            catalog = WorldCatalogDataSource.surahCatalog,
            completedCount = p.completedCount,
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
                ageGroup = ageGroup,
                arabicFontSizeSp = arabicFontSizeSp,
                seenDetailGuide = seenDetailGuide,
                seenExploreGuide = seenExploreGuide,
                audioState = audioPlayer.state.value,
            )
        },
    )

    fun startMission(surahIndex: Int) {
        navigator.navigate(AmmaDestination.Mission(surahIndex, MissionStep.EXPLORE))
    }

    fun openReader(surahIndex: Int) {
        navigator.navigate(AmmaDestination.Reader(surahIndex))
    }

    fun openCloze(surahIndex: Int) {
        navigator.navigate(AmmaDestination.Cloze(surahIndex))
    }

    fun openStandaloneReview(surahIndex: Int) {
        navigator.navigate(AmmaDestination.Mission(surahIndex, MissionStep.REVIEW, standaloneReview = true))
    }

    fun openQuiz(surahIndex: Int) {
        navigator.navigate(AmmaDestination.Quiz(surahIndex))
    }

    fun dismissDetailGuide() = progressRepository.markGuideSeen("guide_detail")

    fun dismissExploreGuide() = progressRepository.markGuideSeen("guide_explore")

    fun toggleVerseAudio(surahIndex: Int, verseIndex: Int) {
        audioPlayer.toggleVerse(surahIndex, verseIndex, surahs[surahIndex].totalVerses)
    }

    fun stopAudio() = audioPlayer.stop()

    fun stepForward(current: AmmaDestination.Mission) {
        when (current.step) {
            MissionStep.EXPLORE -> navigator.replaceTop(current.copy(step = MissionStep.STORY))
            MissionStep.STORY -> navigator.replaceTop(current.copy(step = MissionStep.LISTEN))
            MissionStep.LISTEN -> navigator.replaceTop(current.copy(step = MissionStep.SORT))
            MissionStep.SORT -> navigator.replaceTop(current.copy(step = MissionStep.REVIEW))
            MissionStep.REVIEW -> {
                if (current.standaloneReview) {
                    showMessage("Hore! Ingat lagi ${surahs[current.surahIndex].transliteration} selesai!")
                    navigator.popBack()
                } else {
                    val isFresh = progressRepository.completeSurah(current.surahIndex)
                    onWorldFocused(WorldCatalogDataSource.surahCatalog[progressRepository.progress.value.activeSurahIndex].worldIndex)
                    navigator.replaceTop(AmmaDestination.Reward(current.surahIndex, fresh = isFresh))
                }
            }
        }
    }

    fun stepBackward(current: AmmaDestination.Mission) {
        navigator.stepMissionBackward(current)
    }

    fun popBack() {
        navigator.popBack()
    }
}
