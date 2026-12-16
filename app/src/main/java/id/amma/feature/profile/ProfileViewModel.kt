package id.amma.feature.profile

import id.amma.core.navigation.AmmaDestination
import id.amma.core.navigation.AppNavigator
import id.amma.core.navigation.MissionStep
import id.amma.data.repository.ProgressRepository
import id.amma.data.repository.SurahRepository
import id.amma.domain.model.AgeGroup
import id.amma.domain.model.Surah
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

data class ProfileUiState(
    val surahs: List<Surah>,
    val completedCount: Int,
    val xp: Int,
    val streakCount: Int,
    val todayCount: Int,
    val ageGroup: AgeGroup,
    val activeSurahIndex: Int,
) {
    val activeSurah: Surah
        get() = surahs[activeSurahIndex]
}

class ProfileViewModel(
    surahRepository: SurahRepository,
    private val progressRepository: ProgressRepository,
    private val navigator: AppNavigator,
    private val onReplayTutorialRequested: () -> Unit,
    scope: CoroutineScope,
) {
    private val surahs = surahRepository.getAllSurahs()

    val uiState: StateFlow<ProfileUiState> = progressRepository.progress
        .map { p ->
            ProfileUiState(
                surahs = surahs,
                completedCount = p.completedCount,
                xp = p.xp,
                streakCount = p.streakCount,
                todayCount = p.todayCount,
                ageGroup = p.ageGroup,
                activeSurahIndex = p.activeSurahIndex,
            )
        }
        .stateIn(
            scope = scope,
            started = SharingStarted.Eagerly,
            initialValue = with(progressRepository.progress.value) {
                ProfileUiState(
                    surahs = surahs,
                    completedCount = completedCount,
                    xp = xp,
                    streakCount = streakCount,
                    todayCount = todayCount,
                    ageGroup = ageGroup,
                    activeSurahIndex = activeSurahIndex,
                )
            },
        )

    fun selectAgeGroup(group: AgeGroup) = progressRepository.selectAgeGroup(group)

    fun openSurah(surahIndex: Int) = navigator.navigate(AmmaDestination.SurahDetail(surahIndex))

    fun openRandomReview() {
        val count = progressRepository.progress.value.completedCount
        if (count > 0) {
            val randomIdx = (0 until count).random()
            navigator.navigate(AmmaDestination.Mission(randomIdx, MissionStep.REVIEW, standaloneReview = true))
        }
    }

    fun replayTutorial() {
        progressRepository.resetGuides()
        onReplayTutorialRequested()
        navigator.goHomeToMap()
    }

    fun popBack() {
        navigator.popBack()
    }
}
