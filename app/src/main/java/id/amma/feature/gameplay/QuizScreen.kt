package id.amma.feature.gameplay

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.amma.core.audio.AudioPlaybackState
import id.amma.core.designsystem.AmiriFont
import id.amma.core.designsystem.AmmaBackground
import id.amma.core.designsystem.AmmaError
import id.amma.core.designsystem.AmmaErrorContainer
import id.amma.core.designsystem.AmmaIcons
import id.amma.core.designsystem.AmmaInk
import id.amma.core.designsystem.AmmaInkSecondary
import id.amma.core.designsystem.AmmaOnPrimaryContainer
import id.amma.core.designsystem.AmmaOutline
import id.amma.core.designsystem.AmmaPrimary
import id.amma.core.designsystem.AmmaPrimaryContainer
import id.amma.core.designsystem.AmmaSuccess
import id.amma.core.designsystem.AmmaSuccessContainer
import id.amma.core.designsystem.AmmaSuccessDark
import id.amma.core.designsystem.AmmaSuccessOnContainer
import id.amma.core.designsystem.AmmaSurface
import id.amma.core.designsystem.AppTopBar
import id.amma.core.designsystem.ArabText
import id.amma.core.designsystem.PillShape
import id.amma.core.designsystem.PrimaryButton
import id.amma.core.designsystem.SecondaryButton
import id.amma.core.designsystem.SectionCard
import id.amma.core.designsystem.SurahHeroTints
import id.amma.core.designsystem.SurahIconMedallion
import id.amma.core.designsystem.pressScale
import id.amma.core.designsystem.shakeOnError
import id.amma.core.feedback.Cue
import id.amma.core.feedback.LocalFeedback
import id.amma.core.locale.tr
import id.amma.domain.MechanicId
import id.amma.domain.model.AgeGroup
import id.amma.domain.model.Surah
import id.amma.feature.nuri.NuriCompanionBar
import id.amma.feature.nuri.NuriState
import id.amma.feature.onboarding.AdaptiveHintCompanion
import kotlinx.coroutines.delay

private sealed interface ChallengeRound {
    val promptTitle: String

    data class RecitationMatch(
        override val promptTitle: String,
        val targetVerseIndex: Int,
        val options: List<OptionItem>,
        val useVisualEmblems: Boolean,
    ) : ChallengeRound

    data class NextVerseRecall(
        override val promptTitle: String,
        val leadVerseIndex: Int,
        val leadVerseText: String,
        val options: List<OptionItem>,
    ) : ChallengeRound

    data class ThemeMeaningRecall(
        override val promptTitle: String,
        val options: List<OptionItem>,
    ) : ChallengeRound
}

private data class OptionItem(
    val id: Int,
    val title: String,
    val isArabic: Boolean,
    val emblemSurahIndex: Int? = null,
    val isCorrect: Boolean,
)

@Composable
fun QuizScreen(
    surahs: List<Surah>,
    initialSurahIndex: Int,
    completedCount: Int,
    ageGroup: AgeGroup,
    audioState: AudioPlaybackState = AudioPlaybackState(),
    onToggleVerseAudio: (Int) -> Unit = {},
    onStopAudio: () -> Unit = {},
    standaloneReview: Boolean = false,
    onBack: () -> Unit,
    onMissionComplete: (() -> Unit)? = null,
) {
    var quizIndex by remember { mutableIntStateOf(initialSurahIndex) }
    val surah = surahs[quizIndex]
    val sfx = LocalFeedback.current
    val haptic = LocalHapticFeedback.current

    val rounds = remember(quizIndex, ageGroup) {
        buildRecallRounds(surahs, quizIndex, ageGroup)
    }

    var roundIndex by remember(quizIndex, ageGroup) { mutableIntStateOf(0) }
    val activeRound = rounds[roundIndex.coerceIn(0, rounds.lastIndex)]

    var selectedOptionId by remember(quizIndex, roundIndex) { mutableStateOf<Int?>(null) }
    var roundSolved by remember(quizIndex, roundIndex) { mutableStateOf(false) }
    var allSolved by remember(quizIndex) { mutableStateOf(false) }
    var wrongShake by remember(quizIndex, roundIndex) { mutableIntStateOf(0) }

    val latestCompletion by rememberUpdatedState(onMissionComplete)
    LaunchedEffect(allSolved, onMissionComplete != null) {
        if (allSolved && onMissionComplete != null) {
            delay(520)
            onStopAudio()
            latestCompletion?.invoke()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(SurahHeroTints[quizIndex], AmmaBackground)))
    ) {
        if (onMissionComplete == null) {
            AppTopBar(
                title = if (standaloneReview) tr("Murajaah") else tr("Tantangan"),
                subtitle = "${surah.transliteration} · ${roundIndex + 1}/${rounds.size}",
                onBack = onBack,
            )
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 14.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            // Round indicator pills
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = activeRound.promptTitle,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = AmmaInk,
                    modifier = Modifier.weight(1f),
                )
                Surface(shape = PillShape, color = AmmaPrimaryContainer) {
                    Text(
                        text = "${roundIndex + 1}/${rounds.size}",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = AmmaOnPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
            }

            if (roundSolved) {
                NuriCompanionBar(
                    message = if (roundIndex >= rounds.lastIndex) tr("Hebat! Jawabanmu tepat!") else tr("Bagus! Lanjut soal berikutnya."),
                    state = NuriState.CORRECT,
                )
            } else {
                AdaptiveHintCompanion(
                    mechanic = MechanicId.TANTANGAN,
                    age = ageGroup,
                    wrongAttempts = wrongShake,
                    teachingMessage = when (activeRound) {
                        is ChallengeRound.RecitationMatch -> tr("Putar suaranya lalu pilih jawaban yang cocok!")
                        is ChallengeRound.NextVerseRecall -> tr("Ingat bunyi ayat selanjutnya setelah ayat ini.")
                        is ChallengeRound.ThemeMeaningRecall -> tr("Ingat arti nama dan pesan utama surah ini.")
                    },
                    assistMessage = tr("Dengarkan bacaan ayat dengan pelan sebelum memilih."),
                    interactionSerial = roundIndex,
                    audioAllowed = !audioState.isPlaying,
                )
            }

            // Prompt Card
            SectionCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    when (activeRound) {
                        is ChallengeRound.RecitationMatch -> {
                            val vIdx = activeRound.targetVerseIndex
                            val isPlaying = audioState.isVerseActive(quizIndex, vIdx) && audioState.isPlaying
                            if (activeRound.useVisualEmblems) {
                                SurahIconMedallion(
                                    surahIndex = quizIndex,
                                    modifier = Modifier.size(92.dp),
                                    borderWidth = 1.5.dp,
                                    borderColor = AmmaOutline,
                                )
                            }
                            Text(
                                text = surah.arabicName,
                                fontFamily = AmiriFont,
                                fontSize = 30.sp,
                                color = AmmaInk,
                            )
                            Text(
                                text = "${surah.transliteration} · ${tr("Ayat {0}", vIdx + 1)}",
                                style = MaterialTheme.typography.titleMedium,
                                color = AmmaInkSecondary,
                            )
                            PrimaryButton(
                                label = if (isPlaying) tr("Jeda") else tr("Dengarkan ayat"),
                                onClick = { onToggleVerseAudio(vIdx) },
                                leadingIcon = if (isPlaying) AmmaIcons.Pause else AmmaIcons.VolumeUp,
                                containerColor = if (isPlaying) AmmaSuccessDark else AmmaPrimary,
                            )
                        }
                        is ChallengeRound.NextVerseRecall -> {
                            val leadIdx = activeRound.leadVerseIndex
                            val isPlaying = audioState.isVerseActive(quizIndex, leadIdx) && audioState.isPlaying
                            Surface(shape = PillShape, color = AmmaPrimaryContainer) {
                                Text(
                                    text = tr("Ayat {0}", leadIdx + 1),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = AmmaOnPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                )
                            }
                            ArabText(text = activeRound.leadVerseText, fontSizeSp = if (ageGroup == AgeGroup.KECIL) 30 else 26)
                            Surface(
                                modifier = Modifier.size(48.dp).pressScale { onToggleVerseAudio(leadIdx) },
                                shape = CircleShape,
                                color = if (isPlaying) AmmaSuccessDark else AmmaPrimaryContainer,
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = if (isPlaying) AmmaIcons.Pause else AmmaIcons.Play,
                                        contentDescription = tr("Dengarkan ayat"),
                                        tint = if (isPlaying) Color.White else AmmaOnPrimaryContainer,
                                        modifier = Modifier.size(20.dp),
                                    )
                                }
                            }
                        }
                        is ChallengeRound.ThemeMeaningRecall -> {
                            if (ageGroup.showQuizIconHint) {
                                SurahIconMedallion(
                                    surahIndex = quizIndex,
                                    modifier = Modifier.size(84.dp),
                                    borderWidth = 1.5.dp,
                                    borderColor = AmmaOutline,
                                )
                            }
                            Text(
                                text = surah.arabicName,
                                fontFamily = AmiriFont,
                                fontSize = 32.sp,
                                color = AmmaInk,
                            )
                            Text(
                                text = surah.transliteration,
                                style = MaterialTheme.typography.titleLarge,
                                color = AmmaInk,
                            )
                        }
                    }
                }
            }

            // Options
            val options = when (activeRound) {
                is ChallengeRound.RecitationMatch -> activeRound.options
                is ChallengeRound.NextVerseRecall -> activeRound.options
                is ChallengeRound.ThemeMeaningRecall -> activeRound.options
            }
            Column(
                modifier = Modifier.fillMaxWidth().shakeOnError(wrongShake),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                options.forEach { option ->
                    val isSelected = selectedOptionId == option.id
                    val bg = when {
                        isSelected && option.isCorrect -> AmmaSuccessContainer
                        isSelected && !option.isCorrect -> AmmaErrorContainer
                        roundSolved && option.isCorrect -> AmmaSuccessContainer
                        else -> AmmaSurface
                    }
                    val border = when {
                        isSelected && option.isCorrect -> AmmaSuccess
                        isSelected && !option.isCorrect -> AmmaError
                        roundSolved && option.isCorrect -> AmmaSuccess
                        else -> AmmaOutline
                    }

                    SectionCard(
                        modifier = Modifier.fillMaxWidth(),
                        containerColor = bg,
                        borderColor = border,
                        onClick = {
                            if (!roundSolved) {
                                selectedOptionId = option.id
                                if (option.isCorrect) {
                                    roundSolved = true
                                    sfx?.play(Cue.CORRECT)
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    if (roundIndex >= rounds.lastIndex) {
                                        allSolved = true
                                    }
                                } else {
                                    sfx?.play(Cue.RETRY)
                                    wrongShake++
                                }
                            }
                        },
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = if (ageGroup == AgeGroup.KECIL) 64.dp else 56.dp)
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            if (option.emblemSurahIndex != null) {
                                SurahIconMedallion(option.emblemSurahIndex, Modifier.size(52.dp))
                            }
                            if (option.isArabic) {
                                Box(modifier = Modifier.weight(1f)) {
                                    ArabText(text = option.title, fontSizeSp = if (ageGroup == AgeGroup.KECIL) 28 else 24)
                                }
                            } else {
                                Text(
                                    text = option.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = if ((isSelected || roundSolved) && option.isCorrect) AmmaSuccessOnContainer else AmmaInk,
                                    modifier = Modifier.weight(1f),
                                )
                            }
                            if (isSelected || (roundSolved && option.isCorrect)) {
                                Icon(
                                    imageVector = if (option.isCorrect) AmmaIcons.Check else AmmaIcons.Close,
                                    contentDescription = null,
                                    tint = if (option.isCorrect) AmmaSuccessOnContainer else AmmaError,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                    }
                }
            }
        }

        if (roundSolved && !allSolved) {
            Surface(modifier = Modifier.fillMaxWidth(), color = AmmaSurface, shadowElevation = 4.dp) {
                PrimaryButton(
                    label = tr("Lanjut"),
                    onClick = {
                        onStopAudio()
                        roundIndex++
                    },
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
                    trailingIcon = AmmaIcons.ChevronRight,
                )
            }
        } else if (allSolved && onMissionComplete == null) {
            val maxPool = (completedCount + 1).coerceIn(2, 37)
            Surface(modifier = Modifier.fillMaxWidth(), color = AmmaSurface, shadowElevation = 4.dp) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    SecondaryButton(
                        label = tr("Kembali"),
                        onClick = onBack,
                        modifier = Modifier.weight(0.8f),
                    )
                    PrimaryButton(
                        label = tr("Berikutnya"),
                        onClick = {
                            val candidates = (0 until maxPool).filter { it != quizIndex }
                            quizIndex = candidates.randomOrNull() ?: ((quizIndex + 1) % 37)
                        },
                        modifier = Modifier.weight(1.2f),
                        trailingIcon = AmmaIcons.ChevronRight,
                    )
                }
            }
        }
    }
}

private fun buildRecallRounds(
    surahs: List<Surah>,
    surahIndex: Int,
    age: AgeGroup,
): List<ChallengeRound> {
    val surah = surahs[surahIndex]
    val choiceCount = age.quizChoices.coerceIn(2, 4)

    // Round 1: Recitation audio -> match verse (or emblem + meaning for KECIL)
    val matchRound = if (age == AgeGroup.KECIL) {
        val distractors = (0 until surahs.size)
            .filter { it != surahIndex && surahs[it].translation != surah.translation }
            .shuffled()
            .take(choiceCount - 1)
        val opts = (listOf(surahIndex) + distractors).shuffled().map { idx ->
            OptionItem(
                id = idx,
                title = surahs[idx].translation,
                isArabic = false,
                emblemSurahIndex = idx,
                isCorrect = idx == surahIndex,
            )
        }
        ChallengeRound.RecitationMatch(
            promptTitle = tr("Pilih gambar yang sama"),
            targetVerseIndex = 0,
            options = opts,
            useVisualEmblems = true,
        )
    } else {
        val targetV = if (surah.totalVerses >= 3) 1 else 0
        val sameSurahDistractors = surah.verses.indices.filter { it != targetV && surah.verses[it].text != surah.verses[targetV].text }
            .map { surah.verses[it].text }
        val neighborDistractors = surahs[(surahIndex + 1) % surahs.size].verses.map { it.text }
        val distractors = (sameSurahDistractors + neighborDistractors)
            .distinct()
            .filter { it != surah.verses[targetV].text }
            .take(choiceCount - 1)
        val opts = (listOf(surah.verses[targetV].text to true) + distractors.map { it to false })
            .shuffled()
            .mapIndexed { i, (text, ok) ->
                OptionItem(id = i, title = text, isArabic = true, isCorrect = ok)
            }
        ChallengeRound.RecitationMatch(
            promptTitle = tr("Cocokkan suara dengan ayat"),
            targetVerseIndex = targetV,
            options = opts,
            useVisualEmblems = false,
        )
    }

    // Round 2: Next-verse prediction active recall
    val nextRound = if (surah.totalVerses >= 2) {
        val leadIdx = (surahIndex % (surah.totalVerses - 1)).coerceIn(0, surah.totalVerses - 2)
        val correctIdx = leadIdx + 1
        val correctText = surah.verses[correctIdx].text
        val localDistractors = surah.verses.indices
            .filter { it != correctIdx && it != leadIdx && surah.verses[it].text != correctText }
            .map { surah.verses[it].text }
        val otherDistractors = surahs[(surahIndex + 2) % surahs.size].verses.map { it.text }
        val distractors = (localDistractors + otherDistractors)
            .distinct()
            .filter { it != correctText }
            .take(choiceCount - 1)
        val opts = (listOf(correctText to true) + distractors.map { it to false })
            .shuffled()
            .mapIndexed { i, (text, ok) ->
                OptionItem(id = 100 + i, title = text, isArabic = true, isCorrect = ok)
            }
        ChallengeRound.NextVerseRecall(
            promptTitle = tr("Apa ayat selanjutnya?"),
            leadVerseIndex = leadIdx,
            leadVerseText = surah.verses[leadIdx].text,
            options = opts,
        )
    } else null

    // Round 3: Surah theme / meaning recall (for TUMBUH / MANDIRI, or fallback for KECIL)
    val meaningDistractors = (0 until surahs.size)
        .filter { it != surahIndex && surahs[it].translation != surah.translation }
        .shuffled()
        .take(choiceCount - 1)
    val meaningOpts = (listOf(surahIndex) + meaningDistractors).shuffled().map { idx ->
        OptionItem(
            id = 200 + idx,
            title = surahs[idx].translation,
            isArabic = false,
            emblemSurahIndex = if (age == AgeGroup.KECIL) idx else null,
            isCorrect = idx == surahIndex,
        )
    }
    val meaningRound = ChallengeRound.ThemeMeaningRecall(
        promptTitle = tr("Apa arti surah ini?"),
        options = meaningOpts,
    )

    return buildList {
        add(matchRound)
        if (nextRound != null) add(nextRound)
        if (age != AgeGroup.KECIL || nextRound == null) add(meaningRound)
    }
}
