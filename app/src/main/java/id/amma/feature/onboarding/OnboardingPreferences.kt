package id.amma.feature.onboarding

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

const val HOME_ONBOARDING_VERSION = 1

internal val Context.onboardingDataStore by preferencesDataStore(name = "amma_onboarding")

data class OnboardingPrefsSnapshot(
    val isCompleted: Boolean = false,
    val currentStep: Int = 0,
    val version: Int = HOME_ONBOARDING_VERSION,
)

interface OnboardingPreferences {
    val snapshot: Flow<OnboardingPrefsSnapshot>
    suspend fun setCurrentStep(stepIndex: Int)
    suspend fun markCompleted(version: Int = HOME_ONBOARDING_VERSION)
    suspend fun reset(version: Int = HOME_ONBOARDING_VERSION)
}

class DataStoreOnboardingPreferences(
    private val context: Context,
) : OnboardingPreferences {
    private object Keys {
        val COMPLETED = booleanPreferencesKey("home_onboarding_completed")
        val CURRENT_STEP = intPreferencesKey("home_onboarding_current_step")
        val VERSION = intPreferencesKey("home_onboarding_version")
    }

    override val snapshot: Flow<OnboardingPrefsSnapshot> =
        context.onboardingDataStore.data.map { prefs ->
            val savedVersion = prefs[Keys.VERSION] ?: HOME_ONBOARDING_VERSION
            val isCompleted = prefs[Keys.COMPLETED] == true && savedVersion >= HOME_ONBOARDING_VERSION
            OnboardingPrefsSnapshot(
                isCompleted = isCompleted,
                currentStep = (prefs[Keys.CURRENT_STEP] ?: 0).coerceAtLeast(0),
                version = savedVersion,
            )
        }

    override suspend fun setCurrentStep(stepIndex: Int) {
        context.onboardingDataStore.edit { prefs ->
            prefs[Keys.CURRENT_STEP] = stepIndex.coerceAtLeast(0)
            prefs[Keys.VERSION] = HOME_ONBOARDING_VERSION
        }
    }

    override suspend fun markCompleted(version: Int) {
        context.onboardingDataStore.edit { prefs ->
            prefs[Keys.COMPLETED] = true
            prefs[Keys.CURRENT_STEP] = 0
            prefs[Keys.VERSION] = version
        }
    }

    override suspend fun reset(version: Int) {
        context.onboardingDataStore.edit { prefs ->
            prefs[Keys.COMPLETED] = false
            prefs[Keys.CURRENT_STEP] = 0
            prefs[Keys.VERSION] = version
        }
    }
}
