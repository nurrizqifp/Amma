package id.amma.data.local

import android.content.res.AssetManager
import id.amma.domain.model.Ayah
import id.amma.domain.model.Surah
import org.json.JSONArray

fun parseSurahsJson(rawJson: String): List<Surah> {
    val array = JSONArray(rawJson)
    return List(array.length()) { index ->
        val obj = array.getJSONObject(index)
        val versesJson = obj.getJSONArray("verses")
        val verseList = List(versesJson.length()) { vIdx ->
            val vObj = versesJson.getJSONObject(vIdx)
            Ayah(
                id = vObj.getInt("id"),
                text = vObj.getString("text"),
                translation = vObj.getString("translation"),
            )
        }
        Surah(
            index = index,
            number = obj.getInt("id"),
            arabicName = obj.getString("name"),
            transliteration = obj.getString("transliteration"),
            translation = obj.getString("translation"),
            totalVerses = obj.getInt("total_verses"),
            verses = verseList,
        )
    }
}

class QuranAssetDataSource(private val assets: AssetManager) {
    fun loadSurahs(): List<Surah> {
        val raw = assets.open("book.json").bufferedReader().use { it.readText() }
        return parseSurahsJson(raw)
    }
}
