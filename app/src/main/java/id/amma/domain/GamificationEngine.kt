package id.amma.domain

import id.amma.core.locale.tr

import id.amma.domain.model.ClozeQuestion
import id.amma.domain.model.Surah
import id.amma.domain.model.UnlockEvent
import id.amma.domain.model.UserProgress
import kotlin.math.abs
import kotlin.random.Random

val WORLD_STARTS: List<Int> = listOf(0, 4, 8, 12, 16, 20, 25, 30, 34, 37)

data class CompletionOutcome(
    val updatedProgress: UserProgress,
    val isFresh: Boolean,
    val unlockEvent: UnlockEvent?,
)

object GamificationEngine {
    const val TOTAL_SURAHS = 37
    const val TOTAL_WORLDS = 9
    const val XP_PER_SURAH = 30

    fun worldIndexForSurah(surahIndex: Int): Int =
        WORLD_STARTS.indexOfLast { it <= surahIndex }.coerceIn(0, TOTAL_WORLDS - 1)

    fun surahRangeForWorld(worldIndex: Int): IntRange {
        val safeWorld = worldIndex.coerceIn(0, TOTAL_WORLDS - 1)
        return WORLD_STARTS[safeWorld] until WORLD_STARTS[safeWorld + 1]
    }

    fun calculateXp(completedCount: Int): Int =
        completedCount.coerceIn(0, TOTAL_SURAHS) * XP_PER_SURAH

    fun computeActiveStreak(lastEpochDay: Long, savedStreak: Int, todayEpochDay: Long): Int =
        if (lastEpochDay >= todayEpochDay - 1) savedStreak.coerceAtLeast(0) else 0

    fun computeTodayCount(lastEpochDay: Long, savedToday: Int, todayEpochDay: Long): Int =
        if (lastEpochDay == todayEpochDay) savedToday.coerceAtLeast(0) else 0

    fun completeSurah(
        current: UserProgress,
        surahIndex: Int,
        todayEpochDay: Long,
    ): CompletionOutcome {
        val prevDone = current.completedCount.coerceIn(0, TOTAL_SURAHS)
        val isFresh = surahIndex == prevDone && prevDone < TOTAL_SURAHS
        val newDone = if (isFresh) prevDone + 1 else prevDone

        val unlockEvent = if (isFresh) {
            val prevWorld = worldIndexForSurah(surahIndex)
            val unlockedSurah = if (newDone < TOTAL_SURAHS) newDone else null
            val unlockedWorld = if (unlockedSurah != null && worldIndexForSurah(unlockedSurah) > prevWorld) {
                worldIndexForSurah(unlockedSurah)
            } else {
                null
            }
            val bonusLabel = when (newDone) {
                1 -> tr("Bunga Pulauku terbuka!")
                2 -> tr("Air Mancur Pulauku terbuka!")
                4 -> tr("Mahkota Nuri terbuka!")
                else -> null
            }
            if (unlockedSurah != null || unlockedWorld != null || bonusLabel != null) {
                UnlockEvent(
                    unlockedSurahIndex = unlockedSurah,
                    unlockedWorldIndex = unlockedWorld,
                    bonusLabel = bonusLabel,
                )
            } else {
                null
            }
        } else {
            null
        }

        val newStreak = when (current.lastEpochDay) {
            todayEpochDay -> if (current.streakCount > 0) current.streakCount else 1
            todayEpochDay - 1 -> current.streakCount + 1
            else -> 1
        }
        val newToday = if (current.lastEpochDay == todayEpochDay) current.todayCount + 1 else 1

        val updated = current.copy(
            completedCount = newDone,
            streakCount = newStreak,
            todayCount = newToday,
            lastEpochDay = todayEpochDay,
        )
        return CompletionOutcome(
            updatedProgress = updated,
            isFresh = isFresh,
            unlockEvent = unlockEvent,
        )
    }

    fun buildSurahClozeQuestions(
        surahs: List<Surah>,
        surahIndex: Int,
        roundSeed: Int,
        choiceCount: Int = 4,
    ): List<ClozeQuestion> {
        val surah = surahs[surahIndex]
        val surahWordsByVerse = surah.verses.map { verse ->
            verse.text.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
        }
        val wordFreq = mutableMapOf<String, Int>()
        surahWordsByVerse.forEach { words ->
            words.forEach { w -> wordFreq[w] = (wordFreq[w] ?: 0) + 1 }
        }
        val allSurahWords = surahWordsByVerse.flatten().distinct()

        return surah.verses.mapIndexed { vIdx, verse ->
            val words = surahWordsByVerse[vIdx].ifEmpty { listOf(verse.text.trim()) }
            val blankIdx = when {
                words.size <= 1 -> 0
                roundSeed > 0 -> (vIdx + roundSeed) % words.size
                else -> {
                    val longIndices = words.indices.filter { words[it].length >= 3 }
                    val pool = longIndices.ifEmpty { words.indices.toList() }
                    val minFreq = pool.minOf { wordFreq[words[it]] ?: 1 }
                    val rarest = pool.filter { (wordFreq[words[it]] ?: 1) == minFreq }
                    rarest[vIdx % rarest.size]
                }
            }
            val correctWord = words[blankIdx]

            val distractors = mutableListOf<String>()
            allSurahWords
                .filter { it != correctWord }
                .sortedBy { abs(it.length - correctWord.length) }
                .forEach { candidate ->
                    if (distractors.size < 3 && candidate !in distractors) {
                        distractors.add(candidate)
                    }
                }

            var distance = 1
            while (distractors.size < 3 && distance < surahs.size) {
                for (delta in listOf(distance, -distance)) {
                    val neighborIdx = surahIndex + delta
                    if (neighborIdx in surahs.indices) {
                        for (v in surahs[neighborIdx].verses) {
                            val nWords = v.text.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
                            for (w in nWords.sortedBy { abs(it.length - correctWord.length) }) {
                                if (w != correctWord && w !in distractors) {
                                    distractors.add(w)
                                    if (distractors.size >= 3) break
                                }
                            }
                            if (distractors.size >= 3) break
                        }
                    }
                    if (distractors.size >= 3) break
                }
                distance++
            }

            val rng = Random(surahIndex * 1009 + vIdx * 37 + roundSeed * 131)
            val optionCount = choiceCount.coerceIn(2, 4)
            val options = (listOf(correctWord) + distractors.take(optionCount - 1)).shuffled(rng)

            ClozeQuestion(
                verseIndex = vIdx,
                words = words,
                blankIndex = blankIdx,
                correctWord = correctWord,
                options = options,
                translation = verse.translation,
            )
        }
    }
}
