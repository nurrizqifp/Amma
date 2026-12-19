package id.amma.data.local

import android.content.Context
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import java.io.IOException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

private val Context.feedbackStore by preferencesDataStore(name = "amma_feedback")

data class FeedbackOptions(
    val sound: Boolean = true,
    val haptics: Boolean = true,
    val volume: Float = 0.36f,
    val reduceMotion: Boolean = false,
)

class FeedbackSettings(context: Context, private val scope: CoroutineScope, private val error: () -> Unit) {
    private val store = context.feedbackStore
    private val sound = booleanPreferencesKey("sound")
    private val vibrate = booleanPreferencesKey("haptic")
    private val volume = floatPreferencesKey("volume")
    private val motion = booleanPreferencesKey("reduce_motion")
    val options = store.data.catch {
        if (it is IOException) { error(); emit(emptyPreferences()) } else throw it
    }.map {
        FeedbackOptions(it[sound] ?: true, it[vibrate] ?: true,
            (it[volume] ?: 0.36f).coerceIn(0f, 1f), it[motion] ?: false)
    }.stateIn(scope, SharingStarted.Eagerly, FeedbackOptions(sound = false, haptics = false))

    private fun <T> save(key: Preferences.Key<T>, value: T) {
        scope.launch {
            try { store.edit { it[key] = value } } catch (_: IOException) { error() }
        }
    }

    fun soundOn(value: Boolean) = save(sound, value)
    fun hapticsOn(value: Boolean) = save(vibrate, value)
    fun setVolume(value: Float) = save(volume, value.coerceIn(0f, 1f))
    fun reduceMotion(value: Boolean) = save(motion, value)
}
