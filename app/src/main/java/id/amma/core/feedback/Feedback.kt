package id.amma.core.feedback

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import android.os.SystemClock
import androidx.compose.runtime.staticCompositionLocalOf
import id.amma.R
import java.util.concurrent.atomic.AtomicInteger
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

enum class Cue(val resource: Int) {
    CLICK(R.raw.sfx_click), POP(R.raw.sfx_pop), SWIPE(R.raw.sfx_swipe),
    PICKUP(R.raw.sfx_pickup), DROP(R.raw.sfx_drop), CORRECT(R.raw.sfx_correct),
    RETRY(R.raw.sfx_retry), FLIP(R.raw.sfx_flip), MATCH(R.raw.sfx_match),
    REWARD(R.raw.sfx_reward), COLLECT(R.raw.sfx_collect), FINISH(R.raw.sfx_finish)
}

val LocalFeedback = staticCompositionLocalOf<Feedback?> { null }
val LocalReduceMotion = staticCompositionLocalOf { false }

class Feedback(private val context: Context) {
    private val lock = Any()
    private val sessionGen = AtomicInteger(0)
    private val ioScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var pool: SoundPool? = null
    private val samples = mutableMapOf<Cue, Int>()
    private val loaded = mutableSetOf<Int>()
    private var stream = 0
    private var last = -1000L
    private var rewardUntil = 0L

    @Volatile
    var mutedForRecitation = false
        set(value) {
            field = value
            if (value) stop()
        }

    @Volatile
    var volume = 0f
        set(value) {
            field = value.coerceIn(0f, 1f)
            if (field == 0f) stop()
        }

    fun start() {
        synchronized(lock) {
            if (pool != null) return
        }
        val gen = sessionGen.incrementAndGet()
        ioScope.launch {
            // Let first-frame composition & GL shader linking settle before decoding SFX.
            delay(350L)
            if (sessionGen.get() != gen) return@launch
            val audio = SoundPool.Builder().setMaxStreams(1).setAudioAttributes(
                AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build()
            ).build()
            audio.setOnLoadCompleteListener { source, id, status ->
                synchronized(lock) {
                    if (source === pool && status == 0) loaded.add(id)
                }
            }
            val assigned = synchronized(lock) {
                if (sessionGen.get() == gen && pool == null) {
                    pool = audio
                    true
                } else {
                    false
                }
            }
            if (!assigned) {
                audio.release()
                return@launch
            }
            for (cue in Cue.entries) {
                if (sessionGen.get() != gen) break
                val id = audio.load(context, cue.resource, 1)
                synchronized(lock) {
                    if (sessionGen.get() == gen && pool === audio) {
                        samples[cue] = id
                    }
                }
            }
        }
    }

    fun play(cue: Cue, rate: Float = 1f) {
        if (mutedForRecitation || volume <= 0f) return
        synchronized(lock) {
            val audio = pool ?: return
            val id = samples[cue] ?: return
            if (id !in loaded) return
            val now = SystemClock.elapsedRealtime()
            if (now < rewardUntil && cue in listOf(Cue.CLICK, Cue.POP, Cue.SWIPE)) return
            if (cue == Cue.REWARD) rewardUntil = now + 1300L
            if (now - last < 65 && cue in listOf(Cue.CLICK, Cue.POP)) return
            last = now
            if (stream != 0) audio.stop(stream)
            stream = audio.play(id, volume, volume, 1, 0, rate.coerceIn(.5f, 2f))
        }
    }

    private fun stop() {
        synchronized(lock) {
            if (stream != 0) pool?.stop(stream)
            stream = 0
        }
    }

    fun release() {
        sessionGen.incrementAndGet()
        val toRelease: SoundPool?
        synchronized(lock) {
            if (stream != 0) pool?.stop(stream)
            stream = 0
            toRelease = pool
            pool = null
            rewardUntil = 0L
            samples.clear()
            loaded.clear()
        }
        toRelease?.release()
    }
}
