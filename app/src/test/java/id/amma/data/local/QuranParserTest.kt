package id.amma.data.local

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Test

class QuranParserTest {
    @Test
    fun bookJsonContainsExactly37SurahsAnd564Verses() {
        val candidates = listOf(
            File("src/main/assets/book.json"),
            File("app/src/main/assets/book.json"),
        )
        val bookFile = candidates.firstOrNull { it.exists() }
            ?: error("book.json not found in test working directory")
        val surahs = parseSurahsJson(bookFile.readText())
        assertEquals(37, surahs.size)
        assertEquals(114, surahs.first().number)
        assertEquals(78, surahs.last().number)
        assertEquals(564, surahs.sumOf { it.totalVerses })
        assertEquals(564, surahs.sumOf { it.verses.size })
    }
}
