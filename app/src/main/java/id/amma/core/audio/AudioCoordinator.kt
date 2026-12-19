package id.amma.core.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.os.Handler
import android.os.Looper
import androidx.compose.runtime.staticCompositionLocalOf
import id.amma.core.feedback.Feedback

val LocalAudioCoordinator = staticCompositionLocalOf<AudioCoordinator?> { null }

/**
 * Coordinates audio focus and SoundPool muting for bundled Quran recitation.
 * Never uses TTS for UI prompts or Quranic recitation.
 */
class AudioCoordinator(
    context: Context,
    private val feedback: Feedback,
) {
    private val mainHandler = Handler(Looper.getMainLooper())
    private val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager

    @Volatile
    var isRecitationActive: Boolean = false
        private set

    private var focusRequest: AudioFocusRequest? = null

    fun onRecitationStartOrResume() {
        isRecitationActive = true
        feedback.mutedForRecitation = true
        requestFocus()
    }

    fun onRecitationPauseOrStop() {
        isRecitationActive = false
        feedback.mutedForRecitation = false
        abandonFocus()
    }

    fun onAppBackground() {
        abandonFocus()
    }

    fun release() {
        abandonFocus()
    }

    private val focusChangeListener = AudioManager.OnAudioFocusChangeListener { _ -> }

    private fun requestFocus() {
        val am = audioManager ?: return
        runCatching {
            val attrs = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_MEDIA)
                .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                .build()
            focusRequest?.let { runCatching { am.abandonAudioFocusRequest(it) } }
            val req = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT)
                .setAudioAttributes(attrs)
                .setAcceptsDelayedFocusGain(false)
                .setWillPauseWhenDucked(false)
                .setOnAudioFocusChangeListener(focusChangeListener, mainHandler)
                .build()
            focusRequest = req
            am.requestAudioFocus(req)
        }
    }

    private fun abandonFocus() {
        val am = audioManager ?: return
        focusRequest?.let { runCatching { am.abandonAudioFocusRequest(it) } }
        focusRequest = null
    }
}
