package id.amma.feature.explore

import id.amma.core.navigation.AmmaDestination
import id.amma.core.navigation.AppNavigator
import id.amma.core.navigation.MainTab
import id.amma.data.local.WorldCatalogDataSource
import id.amma.data.repository.ProgressRepository
import id.amma.data.repository.SurahRepository
import id.amma.domain.GamificationEngine
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

class ExploreViewModel(
    surahRepository: SurahRepository,
    private val progressRepository: ProgressRepository,
    private val navigator: AppNavigator,
    scope: CoroutineScope,
) {
    private val _viewedWorld = MutableStateFlow(
        GamificationEngine.worldIndexForSurah(progressRepository.progress.value.activeSurahIndex)
    )

    val uiState: StateFlow<ExploreUiState> = combine(
        progressRepository.progress,
        progressRepository.unlockEvent,
        _viewedWorld,
    ) { progress, unlockEvent, world ->
        ExploreUiState(
            surahs = surahRepository.getAllSurahs(),
            worlds = surahRepository.getWorlds(),
            catalog = WorldCatalogDataSource.surahCatalog,
            completedCount = progress.completedCount,
            xp = progress.xp,
            streakCount = progress.streakCount,
            viewedWorld = world.coerceIn(0, 8),
            activeSurahIndex = progress.activeSurahIndex,
            hasCrown = progress.hasCrown,
            unlockEvent = unlockEvent,
        )
    }.stateIn(
        scope = scope,
        started = SharingStarted.Eagerly,
        initialValue = ExploreUiState(
            surahs = surahRepository.getAllSurahs(),
            worlds = surahRepository.getWorlds(),
            catalog = WorldCatalogDataSource.surahCatalog,
            completedCount = progressRepository.progress.value.completedCount,
            xp = progressRepository.progress.value.xp,
            streakCount = progressRepository.progress.value.streakCount,
            viewedWorld = _viewedWorld.value,
            activeSurahIndex = progressRepository.progress.value.activeSurahIndex,
            hasCrown = progressRepository.progress.value.hasCrown,
            unlockEvent = progressRepository.unlockEvent.value,
        ),
    )

    fun onWorldSelected(worldIndex: Int) {
        _viewedWorld.value = worldIndex.coerceIn(0, 8)
    }

    fun focusWorldForSurah(surahIndex: Int) {
        _viewedWorld.value = GamificationEngine.worldIndexForSurah(surahIndex)
    }

    fun openAtlas() = navigator.navigate(AmmaDestination.WorldAtlas)

    fun openIsland() = navigator.switchTab(MainTab.ISLAND)

    fun openProgress() = navigator.switchTab(MainTab.PROFILE)

    fun openSurah(surahIndex: Int) = navigator.navigate(AmmaDestination.SurahDetail(surahIndex))

    fun openReader(surahIndex: Int) = navigator.navigate(AmmaDestination.Reader(surahIndex))

    fun dismissUnlockBanner() = progressRepository.consumeUnlockEvent()

    fun openUnlockedSurah(surahIndex: Int) {
        progressRepository.consumeUnlockEvent()
        focusWorldForSurah(surahIndex)
        navigator.navigate(AmmaDestination.SurahDetail(surahIndex))
    }

    fun popBack() {
        navigator.popBack()
    }
}
