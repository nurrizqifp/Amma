package id.amma.feature.reader

import id.amma.core.locale.tr

import id.amma.core.audio.AudioPlaybackState
import id.amma.core.audio.QuranAudioPlayer
import id.amma.core.navigation.AmmaDestination
import id.amma.core.navigation.AppNavigator
import id.amma.data.repository.ProgressRepository
import id.amma.data.repository.SurahRepository
import id.amma.domain.model.Surah
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class ReaderUiState(
    val surahs: List<Surah>,
    val completedCount: Int,
    val bookmarkedSurahNumber: Int,
    val bookmarkedVerses: Map<Int, Int>,
    val showTranslation: Boolean,
    val arabicFontSizeSp: Int,
    val audioState: AudioPlaybackState,
) {
    fun isVerseBookmarked(surahIndex: Int, verseIndex: Int): Boolean {
        val surahNumber = 114 - surahIndex
        return bookmarkedSurahNumber == surahNumber && bookmarkedVerses[surahIndex] == verseIndex
    }
}

class ReaderViewModel(
    surahRepository: SurahRepository,
    private val progressRepository: ProgressRepository,
    private val audioPlayer: QuranAudioPlayer,
    private val navigator: AppNavigator,
    private val showMessage: (String) -> Unit,
    scope: CoroutineScope,
) {
    private val surahs = surahRepository.getAllSurahs()

    val uiState: StateFlow<ReaderUiState> = combine(
        progressRepository.progress,
        audioPlayer.state,
    ) { progress, audio ->
        ReaderUiState(
            surahs = surahs,
            completedCount = progress.completedCount,
            bookmarkedSurahNumber = progress.bookmarkedSurahNumber,
            bookmarkedVerses = progress.bookmarkedVerses,
            showTranslation = progress.showTranslation,
            arabicFontSizeSp = progress.arabicFontSizeSp,
            audioState = audio,
        )
    }.stateIn(
        scope = scope,
        started = SharingStarted.Eagerly,
        initialValue = with(progressRepository.progress.value) {
            ReaderUiState(
                surahs = surahs,
                completedCount = completedCount,
                bookmarkedSurahNumber = bookmarkedSurahNumber,
                bookmarkedVerses = bookmarkedVerses,
                showTranslation = showTranslation,
                arabicFontSizeSp = arabicFontSizeSp,
                audioState = audioPlayer.state.value,
            )
        },
    )

    fun openReader(surahIndex: Int) = navigator.navigate(AmmaDestination.Reader(surahIndex))

    fun openCloze(surahIndex: Int) = navigator.navigate(AmmaDestination.Cloze(surahIndex))

    fun toggleSurahChain(surahIndex: Int) {
        val total = surahs[surahIndex].totalVerses
        audioPlayer.toggleSurahChain(surahIndex, total)
    }

    fun toggleVerse(surahIndex: Int, verseIndex: Int) {
        val total = surahs[surahIndex].totalVerses
        audioPlayer.toggleVerse(surahIndex, verseIndex, total)
    }

    fun stopAudio() = audioPlayer.stop()

    fun cycleRepeat() = audioPlayer.cycleRepeat()

    fun toggleTranslation() = progressRepository.toggleTranslation()

    fun cycleArabicSize() = progressRepository.cycleArabicSize()

    fun toggleBookmark(surahIndex: Int, verseIndex: Int) {
        val saved = progressRepository.toggleBookmark(surahIndex, verseIndex)
        if (saved) {
            showMessage(tr("Tanda ayat disimpan: {0} {1}", surahs[surahIndex].transliteration, verseIndex + 1))
        } else {
            showMessage(tr("Penanda dihapus"))
        }
    }

    fun popBack() {
        navigator.popBack()
    }
}
