package id.amma.feature.onboarding

import android.content.Context
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.datastore.preferences.core.*
import id.amma.domain.model.AgeGroup
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.*
import java.io.IOException

/** Personal setup uses independent keys in the existing onboarding store; coach marks are untouched. */
data class LearnerProfile(
    val nickname: String = "",
    val group: AgeGroup = AgeGroup.TUMBUH,
    val avatar: Int = 0,
    val dailyGoal: Int = 1,
    val step: Int = 0,
    val completed: Boolean = false,
) {
    fun safe() = copy(nickname = nickname.trim().take(24), avatar = avatar.coerceIn(0, 2),
        dailyGoal = dailyGoal.coerceIn(1, 3), step = step.coerceIn(0, 4))
}

val LocalLearnerProfile = staticCompositionLocalOf { LearnerProfile() }

class LearnerProfileStore(context: Context, scope: CoroutineScope, private val defaultGroup: AgeGroup) {
    private val store = context.onboardingDataStore
    private object Keys {
        val name = stringPreferencesKey("learner_nickname")
        val group = stringPreferencesKey("learner_age_group")
        val avatar = intPreferencesKey("learner_avatar")
        val goal = intPreferencesKey("learner_daily_goal")
        val step = intPreferencesKey("learner_setup_step")
        val done = booleanPreferencesKey("learner_setup_completed")
    }
    val profile: StateFlow<LearnerProfile?> = store.data.catch {
        if (it is IOException) emit(emptyPreferences()) else throw it
    }.map { p ->
        LearnerProfile(p[Keys.name].orEmpty(), p[Keys.group]?.let(AgeGroup::fromKey) ?: defaultGroup,
            p[Keys.avatar] ?: 0, p[Keys.goal] ?: 1, p[Keys.step] ?: 0, p[Keys.done] ?: false).safe()
    }.stateIn(scope, SharingStarted.Eagerly, null)

    suspend fun save(input: LearnerProfile) {
        val p = input.safe()
        store.edit {
            it[Keys.name] = p.nickname
            it[Keys.group] = p.group.prefKey
            it[Keys.avatar] = p.avatar
            it[Keys.goal] = p.dailyGoal
            it[Keys.step] = p.step
            it[Keys.done] = p.completed
        }
    }
}
