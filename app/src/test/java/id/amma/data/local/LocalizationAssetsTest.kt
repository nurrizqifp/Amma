package id.amma.data.local

import java.io.File
import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Test

class LocalizationAssetsTest {
    private val assets = listOf(File("src/main/assets"), File("app/src/main/assets")).first { it.exists() }

    @Test fun allFourLanguagesCoverTheSameSurahsAndVerses() {
        val base = parseSurahsJson(File(assets, "book.json").readText())
        for (lang in listOf("en", "zh", "ar")) {
            val records = JSONArray(File(assets, "meaning_$lang.json").readText())
            assertEquals(37, records.length())
            var total = 0
            base.forEachIndexed { i, surah ->
                val record = records.getJSONObject(i)
                assertEquals(surah.number, record.getInt("id"))
                assertTrue(record.getString("translation").isNotBlank())
                val verses = record.getJSONArray("verses")
                assertEquals(surah.totalVerses, verses.length())
                repeat(verses.length()) { assertTrue(verses.getString(it).isNotBlank()) }
                total += verses.length()
            }
            assertEquals(564, total)
        }
    }

    @Test fun everyLocalizedUiKeyHasThreeTranslationsAndMatchingArguments() {
        val dictionary = JSONObject(File(assets, "ui_languages.json").readText())
        val placeholder = Regex("\\{\\d+}")
        dictionary.keys().forEach { key ->
            val translations = dictionary.getJSONArray(key)
            assertEquals(3, translations.length())
            val args = placeholder.findAll(key).map { it.value }.toSet()
            repeat(3) {
                val value = translations.getString(it)
                assertTrue("$key language $it is empty", value.isNotBlank())
                assertEquals("$key language $it", args, placeholder.findAll(value).map { match -> match.value }.toSet())
            }
        }
    }
    @Test fun everyLiteralTranslationCallIsInDictionary() {
        val root=listOf(File("src/main/java"),File("app/src/main/java")).first{it.exists()}
        val dictionary=JSONObject(File(assets,"ui_languages.json").readText())
        val pattern=Regex("""\btr\("((?:[^"\\]|\\.)*)"""")
        val missing=root.walkTopDown().filter{it.extension=="kt"}.flatMap{pattern.findAll(it.readText()).map{m->m.groupValues[1]}}.filter{!dictionary.has(it)}.toSet()
        assertTrue("Missing UI keys: $missing",missing.isEmpty())
    }
}
