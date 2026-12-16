package id.amma.data.repository

import id.amma.data.local.QuranAssetDataSource
import id.amma.data.local.WorldCatalogDataSource
import id.amma.domain.model.Surah
import id.amma.domain.model.SurahCatalogItem
import id.amma.domain.model.World

class SurahRepository(
    private val assetDataSource: QuranAssetDataSource,
) {
    @Volatile
    private var cachedSurahs: List<Surah>? = null

    fun loadAllSurahs(): List<Surah> {
        cachedSurahs?.let { return it }
        return assetDataSource.loadSurahs().also { cachedSurahs = it }
    }

    fun getAllSurahs(): List<Surah> = cachedSurahs ?: loadAllSurahs()

    fun getSurah(index: Int): Surah = getAllSurahs()[index]

    fun getWorlds(): List<World> = WorldCatalogDataSource.worlds

    fun getWorld(index: Int): World = WorldCatalogDataSource.worlds[index.coerceIn(0, 8)]

    fun getCatalogItem(surahIndex: Int): SurahCatalogItem =
        WorldCatalogDataSource.surahCatalog[surahIndex.coerceIn(0, 36)]
}
