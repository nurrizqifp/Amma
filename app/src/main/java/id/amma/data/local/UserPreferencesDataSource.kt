package id.amma.data.local

import android.content.SharedPreferences
import id.amma.domain.GamificationEngine
import id.amma.domain.MissionJourney
import id.amma.domain.model.AgeGroup
import id.amma.domain.model.SurahLearningProgress
import id.amma.domain.model.UserProgress
import java.time.LocalDate

class UserPreferencesDataSource(private val prefs: SharedPreferences) {
    fun loadProgress(todayEpochDay: Long = LocalDate.now().toEpochDay()): UserProgress {
        val last = prefs.getLong("last", -1L)
        val rawStreak = prefs.getInt("streak", 0)
        val rawToday = prefs.getInt("today", 0)
        val completedCount = prefs.getInt("done", 0).coerceIn(0, GamificationEngine.TOTAL_SURAHS)
        val verseBookmarks = buildMap {
            for (i in 0 until GamificationEngine.TOTAL_SURAHS) {
                val saved = prefs.getInt("v$i", -1)
                if (saved >= 0) put(i, saved)
            }
        }
        val savedSurahProgress = buildMap {
            for (i in 0 until GamificationEngine.TOTAL_SURAHS) {
                val raw = prefs.getString("slp_$i", null)
                if (raw != null) {
                    decodeSurahProgress(i, raw, isUnlocked = i <= completedCount)?.let { put(i, it) }
                }
            }
        }
        return UserProgress(
            completedCount = completedCount,
            missionCheckpoint = prefs.getInt("mission_checkpoint", 0).coerceIn(0, 6),
            streakCount = GamificationEngine.computeActiveStreak(last, rawStreak, todayEpochDay),
            todayCount = GamificationEngine.computeTodayCount(last, rawToday, todayEpochDay),
            lastEpochDay = last,
            ageGroup = AgeGroup.fromKey(prefs.getString("age_group", null)),
            decorMask = prefs.getInt("decor", 0).coerceIn(0, 3),
            hasCrown = prefs.getBoolean("crown", false),
            bookmarkedSurahNumber = prefs.getInt("bookmark", 0),
            bookmarkedVerses = verseBookmarks,
            showTranslation = prefs.getBoolean("show_translation", true),
            arabicFontSizeSp = prefs.getInt("arabic_size", 30).coerceIn(24, 38),
            seenDetailGuide = prefs.getBoolean("guide_detail", false),
            seenClozeGuide = prefs.getBoolean("guide_cloze", false),
            seenIslandGuide = prefs.getBoolean("guide_island", false),
            seenExploreGuide = prefs.getBoolean("guide_explore", false),
            surahProgress = savedSurahProgress,
        )
    }

    fun saveMissionCheckpoint(step: Int) { prefs.edit().putInt("mission_checkpoint", step).apply() }

    fun saveSurahProgress(slp: SurahLearningProgress, missionCheckpoint: Int? = null) {
        val editor = prefs.edit().putString("slp_${slp.surahId}", encodeSurahProgress(slp))
        if (missionCheckpoint != null) {
            editor.putInt("mission_checkpoint", missionCheckpoint.coerceIn(0, 6))
        }
        editor.apply()
    }

    fun saveCompletion(
        completedCount: Int,
        lastEpochDay: Long,
        streakCount: Int,
        todayCount: Int,
        missionCheckpoint: Int = 0,
        surahProgress: SurahLearningProgress? = null,
    ) {
        val editor = prefs.edit()
            .putInt("done", completedCount)
            .putInt("mission_checkpoint", missionCheckpoint)
            .putLong("last", lastEpochDay)
            .putInt("streak", streakCount)
            .putInt("today", todayCount)
        if (surahProgress != null) {
            editor.putString("slp_${surahProgress.surahId}", encodeSurahProgress(surahProgress))
        }
        editor.apply()
    }

    fun saveAgeGroup(group: AgeGroup, arabicFontSizeSp: Int?) {
        val editor = prefs.edit().putString("age_group", group.prefKey)
        if (arabicFontSizeSp != null) {
            editor.putInt("arabic_size", arabicFontSizeSp)
        }
        editor.apply()
    }

    fun saveGuideSeen(key: String, seen: Boolean) {
        prefs.edit().putBoolean(key, seen).apply()
    }

    fun resetGuides() {
        prefs.edit()
            .putBoolean("guide_detail", false)
            .putBoolean("guide_cloze", false)
            .putBoolean("guide_island", false)
            .putBoolean("guide_explore", false)
            .apply()
    }

    fun saveBookmark(surahNumber: Int, surahIndex: Int, verseIndex: Int) {
        prefs.edit()
            .putInt("bookmark", surahNumber)
            .putInt("v$surahIndex", verseIndex)
            .apply()
    }

    fun clearBookmark(surahIndex: Int) {
        prefs.edit()
            .remove("bookmark")
            .remove("v$surahIndex")
            .apply()
    }

    fun saveShowTranslation(show: Boolean) {
        prefs.edit().putBoolean("show_translation", show).apply()
    }

    fun saveArabicFontSize(sizeSp: Int) {
        prefs.edit().putInt("arabic_size", sizeSp).apply()
    }

    fun saveDecorMask(mask: Int) {
        prefs.edit().putInt("decor", mask).apply()
    }

    fun saveHasCrown(hasCrown: Boolean) {
        prefs.edit().putBoolean("crown", hasCrown).apply()
    }

    companion object {
        internal fun encodeSurahProgress(slp: SurahLearningProgress): String {
            val comp = slp.completedActivities.joinToString(",")
            val mast = slp.masteredActivities.joinToString(",")
            val last = slp.lastPlayedActivity.orEmpty()
            return "$comp|$mast|$last|${slp.rewardClaimed}"
        }

        internal fun decodeSurahProgress(
            surahIndex: Int,
            raw: String,
            isUnlocked: Boolean,
        ): SurahLearningProgress? {
            val parts = raw.split('|')
            if (parts.size < 4) return null
            val completed = parts[0].split(',').filter { it.isNotBlank() }.toSet()
            val mastered = parts[1].split(',').filter { it.isNotBlank() }.toSet()
            val lastPlayed = parts[2].ifBlank { null }
            val rewardClaimed = parts[3].toBooleanStrictOrNull() ?: false
            return SurahLearningProgress(
                surahId = surahIndex,
                unlockedActivities = if (isUnlocked) MissionJourney.MANDATORY_ACTIVITY_IDS else emptySet(),
                completedActivities = completed,
                masteredActivities = mastered,
                lastPlayedActivity = lastPlayed,
                rewardClaimed = rewardClaimed,
            )
        }
    }
}
