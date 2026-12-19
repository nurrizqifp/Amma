package id.amma.core.audio

import id.amma.core.locale.tr

import android.content.res.AssetManager
import android.media.MediaPlayer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class AudioPlaybackState(
    val activeSurahIndex: Int = -1,
    val activeVerseIndex: Int = -1,
    val isPlaying: Boolean = false,
    val isPaused: Boolean = false,
    val repeatCount: Int = 1,
    val currentRepeatPass: Int = 1,
    val isChaining: Boolean = false,
    val completedVerseSerial: Long = 0,
    val completedSurahIndex: Int = -1,
) {
    fun isVerseActive(surahIndex: Int, verseIndex: Int): Boolean =
        activeSurahIndex == surahIndex && activeVerseIndex == verseIndex

    fun isSurahPlaying(surahIndex: Int): Boolean =
        activeSurahIndex == surahIndex && (isPlaying || isPaused)
}

class QuranAudioPlayer(
    private val assets: AssetManager,
    private val onPlayback: (Boolean) -> Unit = {},
    private val onError: (String) -> Unit,
) {
    private var player: MediaPlayer? = null

    private val _state = MutableStateFlow(AudioPlaybackState())
    val state: StateFlow<AudioPlaybackState> = _state.asStateFlow()

    fun cycleRepeat() {
        _state.update { current ->
            val next = when (current.repeatCount) {
                1 -> 3
                3 -> 5
                else -> 1
            }
            current.copy(repeatCount = next)
        }
    }

    fun toggleVerse(surahIndex: Int, verseIndex: Int, totalVerses: Int) {
        val current = _state.value
        if (current.isVerseActive(surahIndex, verseIndex)) {
            if (current.isPlaying || current.isPaused) {
                togglePauseResume()
            } else {
                play(surahIndex, verseIndex, totalVerses, chain = false)
            }
        } else {
            play(surahIndex, verseIndex, totalVerses, chain = false)
        }
    }

    fun toggleSurahChain(surahIndex: Int, totalVerses: Int) {
        val current = _state.value
        if (current.activeSurahIndex == surahIndex &&
            current.isChaining &&
            (current.isPlaying || current.isPaused)
        ) {
            togglePauseResume()
        } else {
            play(surahIndex, 0, totalVerses, chain = true)
        }
    }

    fun togglePauseResume() {
        val activePlayer = player ?: return
        val current = _state.value
        try {
            if (current.isPlaying) {
                activePlayer.pause()
                onPlayback(false)
                _state.update { it.copy(isPlaying = false, isPaused = true) }
            } else if (current.isPaused) {
                onPlayback(true)
                activePlayer.start()
                _state.update { it.copy(isPlaying = true, isPaused = false) }
            }
        } catch (_: IllegalStateException) {
            stop()
        }
    }

    fun play(
        surahIndex: Int,
        verseIndex: Int,
        totalVerses: Int,
        chain: Boolean = false,
        pass: Int = 1,
    ) {
        releasePlayerOnly()
        if (surahIndex !in 0 until 37 || verseIndex !in 0 until totalVerses) {
            resetState()
            return
        }

        onPlayback(true)
        val mp = MediaPlayer()
        player = mp
        _state.update {
            it.copy(
                activeSurahIndex = surahIndex,
                activeVerseIndex = verseIndex,
                isChaining = chain,
                currentRepeatPass = pass,
                isPlaying = false,
                isPaused = false,
            )
        }

        val surahNumber = (114 - surahIndex).toString().padStart(3, '0')
        val ayahNumber = (verseIndex + 1).toString().padStart(3, '0')
        val assetPath = "audio/$surahNumber$ayahNumber.m4a"

        try {
            assets.openFd(assetPath).use { fd ->
                mp.setDataSource(fd.fileDescriptor, fd.startOffset, fd.length)
            }
            mp.setOnPreparedListener { readyPlayer ->
                if (readyPlayer === player) {
                    readyPlayer.start()
                    _state.update { it.copy(isPlaying = true, isPaused = false) }
                } else {
                    try {
                        readyPlayer.release()
                    } catch (_: Exception) {
                    }
                }
            }
            mp.setOnErrorListener { failedPlayer, _, _ ->
                if (failedPlayer === player) {
                    stop()
                    onError(tr("Audio tidak bisa diputar"))
                }
                true
            }
            mp.setOnCompletionListener { finishedPlayer ->
                if (finishedPlayer === player) {
                    _state.update { it.copy(completedVerseSerial = it.completedVerseSerial + 1, completedSurahIndex = surahIndex) }
                    val repeatTarget = _state.value.repeatCount
                    when {
                        pass < repeatTarget -> {
                            play(surahIndex, verseIndex, totalVerses, chain = chain, pass = pass + 1)
                        }
                        chain && verseIndex + 1 < totalVerses -> {
                            play(surahIndex, verseIndex + 1, totalVerses, chain = true, pass = 1)
                        }
                        else -> stop()
                    }
                }
            }
            mp.prepareAsync()
        } catch (_: Exception) {
            stop()
            onError(tr("Audio tidak tersedia"))
        }
    }

    fun stop() {
        releasePlayerOnly()
        resetState()
    }

    fun release() {
        stop()
    }

    private fun releasePlayerOnly() {
        val current = player
        player = null
        try {
            current?.release()
        } catch (_: Exception) {
        }
    }

    private fun resetState() {
        onPlayback(false)
        _state.update { current ->
            current.copy(
                activeSurahIndex = -1,
                activeVerseIndex = -1,
                isPlaying = false,
                isPaused = false,
                isChaining = false,
                currentRepeatPass = 1,
            )
        }
    }
}
