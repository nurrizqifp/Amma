package id.amma.feature.island

import id.amma.core.locale.tr

import id.amma.core.navigation.AppNavigator
import id.amma.data.repository.ProgressRepository
import id.amma.domain.GamificationEngine
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

data class IslandUiState(
    val completedCount: Int,
    val viewedWorld: Int,
    val decorMask: Int,
    val hasCrown: Boolean,
    val seenIslandGuide: Boolean,
)

class IslandViewModel(
    private val progressRepository: ProgressRepository,
    private val navigator: AppNavigator,
    private val showMessage: (String) -> Unit,
    scope: CoroutineScope,
) {
    val uiState: StateFlow<IslandUiState> = progressRepository.progress
        .map { p ->
            IslandUiState(
                completedCount = p.completedCount,
                viewedWorld = GamificationEngine.worldIndexForSurah(p.activeSurahIndex),
                decorMask = p.decorMask,
                hasCrown = p.hasCrown,
                seenIslandGuide = p.seenIslandGuide,
            )
        }
        .stateIn(
            scope = scope,
            started = SharingStarted.Eagerly,
            initialValue = with(progressRepository.progress.value) {
                IslandUiState(
                    completedCount = completedCount,
                    viewedWorld = GamificationEngine.worldIndexForSurah(activeSurahIndex),
                    decorMask = decorMask,
                    hasCrown = hasCrown,
                    seenIslandGuide = seenIslandGuide,
                )
            },
        )

    fun toggleDecor(bit: Int) = progressRepository.toggleDecor(bit)

    fun toggleCrown() = progressRepository.toggleCrown()

    fun dismissGuide() = progressRepository.markGuideSeen("guide_island")

    fun notifyLocked(requiredSurahs: Int) = showMessage(tr("Selesaikan {0} surah dulu", requiredSurahs))

    fun popBack() {
        navigator.popBack()
    }
}
