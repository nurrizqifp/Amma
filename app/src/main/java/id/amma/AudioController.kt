package id.amma

import android.content.res.AssetManager
import android.media.MediaPlayer
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

class AudioController(
    private val assets: AssetManager,
    private val onError: (String) -> Unit,
) {
    private var player: MediaPlayer? = null

    var activeSurahIndex by mutableIntStateOf(-1)
        private set
    var activeVerseIndex by mutableIntStateOf(-1)
        private set
    var isPlaying by mutableStateOf(false)
        private set
    var isPaused by mutableStateOf(false)
        private set
    var repeatCount by mutableIntStateOf(1)
        private set
    var currentRepeatPass by mutableIntStateOf(1)
        private set
    var isChaining by mutableStateOf(false)
        private set

    fun isVerseActive(surahIndex: Int, verseIndex: Int): Boolean =
        activeSurahIndex == surahIndex && activeVerseIndex == verseIndex

    fun isSurahPlaying(surahIndex: Int): Boolean =
        activeSurahIndex == surahIndex && (isPlaying || isPaused)

    fun cycleRepeat() {
        repeatCount = when (repeatCount) {
            1 -> 3
            3 -> 5
            else -> 1
        }
    }

    fun toggleVerse(surahIndex: Int, verseIndex: Int, totalVerses: Int) {
        if (isVerseActive(surahIndex, verseIndex)) {
            if (isPlaying || isPaused) togglePauseResume()
            else play(surahIndex, verseIndex, totalVerses, chain = false)
        } else {
            play(surahIndex, verseIndex, totalVerses, chain = false)
        }
    }

    fun toggleSurahChain(surahIndex: Int, totalVerses: Int) {
        if (activeSurahIndex == surahIndex && isChaining && (isPlaying || isPaused)) {
            togglePauseResume()
        } else {
            play(surahIndex, 0, totalVerses, chain = true)
        }
    }

    fun togglePauseResume() {
        val current = player ?: return
        try {
            if (isPlaying) {
                current.pause()
                isPlaying = false
                isPaused = true
            } else if (isPaused) {
                current.start()
                isPlaying = true
                isPaused = false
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

        val mp = MediaPlayer()
        player = mp
        activeSurahIndex = surahIndex
        activeVerseIndex = verseIndex
        isChaining = chain
        currentRepeatPass = pass
        isPlaying = false
        isPaused = false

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
                    isPlaying = true
                    isPaused = false
                }
            }
            mp.setOnErrorListener { failedPlayer, _, _ ->
                if (failedPlayer === player) {
                    stop()
                    onError("Audio tidak bisa diputar")
                }
                true
            }
            mp.setOnCompletionListener { finishedPlayer ->
                if (finishedPlayer === player) {
                    when {
                        pass < repeatCount -> {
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
            onError("Audio tidak tersedia")
        }
    }

    fun stop() {
        releasePlayerOnly()
        resetState()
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
        activeSurahIndex = -1
        activeVerseIndex = -1
        isPlaying = false
        isPaused = false
        isChaining = false
        currentRepeatPass = 1
    }
}
