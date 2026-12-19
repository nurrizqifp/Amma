package id.amma.feature.profile

import id.amma.core.locale.tr
import id.amma.core.navigation.AmmaDestination
import id.amma.core.navigation.AppNavigator
import id.amma.core.navigation.MissionStep
import id.amma.data.repository.ProgressRepository
import id.amma.data.repository.SurahRepository
import id.amma.domain.model.AgeGroup
import id.amma.domain.model.Surah
import id.amma.feature.onboarding.LearnerProfile
import id.amma.feature.onboarding.LearnerProfileStore
import java.io.IOException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ProfileUiState(
    val surahs: List<Surah>,
    val completedCount: Int,
    val xp: Int,
    val streakCount: Int,
    val todayCount: Int,
    val ageGroup: AgeGroup,
    val activeSurahIndex: Int,
    val showTranslation: Boolean,
    val arabicFontSizeSp: Int,
) {
    val activeSurah: Surah
        get() = surahs[activeSurahIndex]
}

class ProfileViewModel(
    surahRepository: SurahRepository,
    private val progressRepository: ProgressRepository,
    private val learnerProfile: LearnerProfileStore,
    private val navigator: AppNavigator,
    private val showMessage: (String) -> Unit,
    private val onReplayTutorialRequested: () -> Unit,
    private val scope: CoroutineScope,
) {
    private val surahs = surahRepository.getAllSurahs()

    val uiState: StateFlow<ProfileUiState> = progressRepository.progress
        .map { p ->
            ProfileUiState(
                surahs = surahs,
                completedCount = p.completedCount,
                xp = p.xp,
                streakCount = p.streakCount,
                todayCount = if(p.lastEpochDay==java.time.LocalDate.now().toEpochDay()) p.todayCount else 0,
                ageGroup = p.ageGroup,
                activeSurahIndex = p.activeSurahIndex,
                showTranslation = p.showTranslation,
                arabicFontSizeSp = p.arabicFontSizeSp,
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
                    todayCount = if(lastEpochDay==java.time.LocalDate.now().toEpochDay()) todayCount else 0,
                    ageGroup = ageGroup,
                    activeSurahIndex = activeSurahIndex,
                    showTranslation = showTranslation,
                    arabicFontSizeSp = arabicFontSizeSp,
                )
            },
        )

    fun selectAgeGroup(group: AgeGroup) {
        progressRepository.selectAgeGroup(group)
        val current = learnerProfile.profile.value ?: return
        scope.launch {
            try {
                learnerProfile.save(current.copy(group = group, completed = true))
            } catch (_: IOException) {
                showMessage(tr("Pengaturan tidak dapat diakses"))
            }
        }
    }

    fun saveProfile(nickname: String, avatar: Int, dailyGoal: Int, notify: Boolean = true) {
        val current = learnerProfile.profile.value ?: LearnerProfile(group = progressRepository.progress.value.ageGroup)
        val updated = current.copy(
            nickname = nickname,
            group = progressRepository.progress.value.ageGroup,
            avatar = avatar,
            dailyGoal = dailyGoal,
            step = 4,
            completed = true,
        ).safe()
        scope.launch {
            try {
                learnerProfile.save(updated)
                if (notify) showMessage(tr("Profil diperbarui"))
            } catch (_: IOException) {
                showMessage(tr("Pengaturan tidak dapat diakses"))
            }
        }
    }

    fun toggleTranslation() = progressRepository.toggleTranslation()

    fun setArabicFontSize(sizeSp: Int) = progressRepository.setArabicFontSize(sizeSp)

    fun openSettings() = navigator.navigate(AmmaDestination.Settings)

    fun openSurah(surahIndex: Int) = navigator.navigate(AmmaDestination.SurahDetail(surahIndex))

    fun openRandomReview() {
        val count = progressRepository.progress.value.completedCount
        if (count > 0) {
            val randomIdx = (0 until count).random()
            navigator.navigate(AmmaDestination.Mission(randomIdx, MissionStep.QUIZ, standaloneReview = true))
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
