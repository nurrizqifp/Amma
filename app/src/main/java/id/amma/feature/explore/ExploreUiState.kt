package id.amma.feature.explore

import id.amma.domain.model.Surah
import id.amma.domain.model.SurahCatalogItem
import id.amma.domain.model.UnlockEvent
import id.amma.domain.model.World

data class ExploreUiState(
    val surahs: List<Surah>,
    val worlds: List<World>,
    val catalog: List<SurahCatalogItem>,
    val completedCount: Int,
    val xp: Int,
    val streakCount: Int,
    val viewedWorld: Int,
    val activeSurahIndex: Int,
    val hasCrown: Boolean,
    val unlockEvent: UnlockEvent?,
) {
    val activeSurah: Surah
        get() = surahs[activeSurahIndex]
}
