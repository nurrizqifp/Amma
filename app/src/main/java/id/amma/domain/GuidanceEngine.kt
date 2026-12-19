package id.amma.domain

import android.content.Context
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import id.amma.domain.model.AgeGroup
import id.amma.feature.onboarding.onboardingDataStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

enum class HintLevel(val rank: Int) {
    NONE(0),
    SUBTLE_EMPHASIS(1),
    ANIMATED_GESTURE(2),
    NURI_DEMO(3),
    EXPLICIT_ASSIST(4),
}

enum class MechanicId(val key: String) {
    MAP_SWIPE("map_swipe"),
    CLOZE("cloze"),
    WRITING("writing"),
    DRAWING_GUIDED("drawing_guided"),
    SCRATCH("scratch"),
    FLING("fling"),
    ROTATE("rotate"),
    RHYTHM("rhythm"),
    SORT("sort"),
    TANTANGAN("tantangan"),
}

val LocalGuidanceEngine = staticCompositionLocalOf<GuidanceEngine?> { null }

/**
 * Adaptive contextual hint escalation & per-mechanic familiarity tracking.
 * Confident learners receive zero clutter; unfamiliar or struggling learners get graduated visual/audio help.
 */
object GuidanceLogic {
    fun computeHintLevel(
        familiarityCount: Int,
        idleSeconds: Int,
        wrongAttempts: Int,
        age: AgeGroup,
        dismissed: Boolean = false,
    ): HintLevel {
        if (dismissed) return HintLevel.NONE

        if (wrongAttempts >= 3) return HintLevel.EXPLICIT_ASSIST
        if (wrongAttempts == 2) return HintLevel.NURI_DEMO
        if (wrongAttempts == 1) {
            return if (age == AgeGroup.KECIL) HintLevel.NURI_DEMO else HintLevel.ANIMATED_GESTURE
        }

        // First-time learners get immediate visual demo without waiting
        if (familiarityCount <= 0) {
            return when {
                idleSeconds >= 10 -> HintLevel.NURI_DEMO
                age == AgeGroup.KECIL -> HintLevel.NURI_DEMO
                else -> HintLevel.ANIMATED_GESTURE
            }
        }

        // Developing familiarity (1..2 completions): wait briefly before offering gentle cues
        if (familiarityCount in 1..2) {
            return when {
                idleSeconds >= 12 -> HintLevel.NURI_DEMO
                idleSeconds >= 6 -> HintLevel.ANIMATED_GESTURE
                idleSeconds >= 3 -> HintLevel.SUBTLE_EMPHASIS
                else -> HintLevel.NONE
            }
        }

        // Familiar learners (3+ completions): silent unless noticeably idle
        return when {
            idleSeconds >= 18 -> HintLevel.NURI_DEMO
            idleSeconds >= 11 -> HintLevel.ANIMATED_GESTURE
            idleSeconds >= 7 -> HintLevel.SUBTLE_EMPHASIS
            else -> HintLevel.NONE
        }
    }
}

class GuidanceEngine(
    private val context: Context,
    private val scope: CoroutineScope,
) {
    private val _familiarity = MutableStateFlow<Map<String, Int>>(emptyMap())
    val familiarity: StateFlow<Map<String, Int>> = _familiarity.asStateFlow()

    init {
        scope.launch {
            context.onboardingDataStore.data
                .catch { emit(androidx.datastore.preferences.core.emptyPreferences()) }
                .map { prefs ->
                    MechanicId.entries.associate { m ->
                        m.key to (prefs[intPreferencesKey("familiarity_${m.key}")] ?: 0)
                    }
                }
                .collect { _familiarity.value = it }
        }
    }

    fun countFor(mechanic: MechanicId): Int = _familiarity.value[mechanic.key] ?: 0

    fun recordSuccess(mechanic: MechanicId) {
        val next = countFor(mechanic) + 1
        _familiarity.value = _familiarity.value + (mechanic.key to next)
        scope.launch {
            runCatching {
                context.onboardingDataStore.edit { prefs ->
                    prefs[intPreferencesKey("familiarity_${mechanic.key}")] = next
                }
            }
        }
    }

    fun resetAllFamiliarity() {
        _familiarity.value = emptyMap()
        scope.launch {
            runCatching {
                context.onboardingDataStore.edit { prefs ->
                    MechanicId.entries.forEach { m ->
                        prefs.remove(intPreferencesKey("familiarity_${m.key}"))
                    }
                }
            }
        }
    }
}
