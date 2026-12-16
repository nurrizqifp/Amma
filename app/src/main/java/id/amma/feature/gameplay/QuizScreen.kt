package id.amma.feature.gameplay

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.amma.core.designsystem.AmiriFont
import id.amma.core.designsystem.AmmaBackground
import id.amma.core.designsystem.AmmaError
import id.amma.core.designsystem.AmmaErrorContainer
import id.amma.core.designsystem.AmmaIcons
import id.amma.core.designsystem.AmmaInk
import id.amma.core.designsystem.AmmaOutline
import id.amma.core.designsystem.AmmaSuccess
import id.amma.core.designsystem.AmmaSuccessContainer
import id.amma.core.designsystem.AmmaSurface
import id.amma.core.designsystem.AppTopBar
import id.amma.core.designsystem.InlineFeedbackBanner
import id.amma.core.designsystem.PrimaryButton
import id.amma.core.designsystem.SecondaryButton
import id.amma.core.designsystem.SectionCard
import id.amma.core.designsystem.SurahHeroTints
import id.amma.core.designsystem.SurahIconMedallion
import id.amma.core.designsystem.shakeOnError
import id.amma.domain.model.AgeGroup
import id.amma.domain.model.Surah

@Composable
fun QuizScreen(
    surahs: List<Surah>,
    initialSurahIndex: Int,
    completedCount: Int,
    ageGroup: AgeGroup,
    onBack: () -> Unit,
) {
    var quizIndex by remember { mutableIntStateOf(initialSurahIndex) }
    val surah = surahs[quizIndex]
    val haptic = LocalHapticFeedback.current

    val choices = remember(quizIndex, ageGroup) {
        val distractorCount = (ageGroup.quizChoices - 1).coerceIn(1, 3)
        val distractors = (0 until 37)
            .filter { it != quizIndex && surahs[it].translation != surah.translation }
            .shuffled()
            .take(distractorCount)
        (listOf(quizIndex) + distractors).shuffled()
    }

    var selectedChoice by remember(quizIndex) { mutableStateOf<Int?>(null) }
    var isSolved by remember(quizIndex) { mutableStateOf(false) }
    var wrongShake by remember(quizIndex) { mutableIntStateOf(0) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(SurahHeroTints[quizIndex], AmmaBackground)))
    ) {
        AppTopBar(
            title = "Kuis Makna",
            subtitle = surah.transliteration,
            onBack = onBack,
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            SectionCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    if (ageGroup.showQuizIconHint) {
                        SurahIconMedallion(
                            surahIndex = quizIndex,
                            modifier = Modifier.size(64.dp),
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

            if (isSolved) {
                InlineFeedbackBanner(message = "Hebat! Jawabanmu tepat!", isSuccess = true)
            } else if (wrongShake > 0) {
                InlineFeedbackBanner(message = "Hampir benar! Yuk coba pilihan lain.", isSuccess = false)
            }

            Column(
                modifier = Modifier.fillMaxWidth().shakeOnError(wrongShake),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                choices.forEach { optionIndex ->
                    val option = surahs[optionIndex]
                    val isSelected = selectedChoice == optionIndex
                    val isCorrectOption = optionIndex == quizIndex
                    val bg = when {
                        isSelected && isCorrectOption -> AmmaSuccessContainer
                        isSelected && !isCorrectOption -> AmmaErrorContainer
                        isSolved && isCorrectOption -> AmmaSuccessContainer
                        else -> AmmaSurface
                    }
                    val border = when {
                        isSelected && isCorrectOption -> AmmaSuccess
                        isSelected && !isCorrectOption -> AmmaError
                        isSolved && isCorrectOption -> AmmaSuccess
                        else -> AmmaOutline
                    }

                    SectionCard(
                        modifier = Modifier.fillMaxWidth(),
                        containerColor = bg,
                        borderColor = border,
                        onClick = {
                            if (!isSolved) {
                                selectedChoice = optionIndex
                                if (isCorrectOption) {
                                    isSolved = true
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                } else {
                                    wrongShake++
                                }
                            }
                        },
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = if (ageGroup == AgeGroup.KECIL) 64.dp else 54.dp)
                                .padding(horizontal = 16.dp, vertical = if (ageGroup == AgeGroup.KECIL) 18.dp else 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = option.translation,
                                style = MaterialTheme.typography.titleMedium,
                                color = AmmaInk,
                                modifier = Modifier.weight(1f),
                            )
                            if (isSelected || (isSolved && isCorrectOption)) {
                                Icon(
                                    imageVector = if (isCorrectOption) AmmaIcons.Check else AmmaIcons.Close,
                                    contentDescription = null,
                                    tint = if (isCorrectOption) AmmaSuccess else AmmaError,
                                    modifier = Modifier.size(19.dp),
                                )
                            }
                        }
                    }
                }
            }
        }

        if (isSolved) {
            val maxPool = (completedCount + 1).coerceIn(2, 37)
            Surface(modifier = Modifier.fillMaxWidth(), color = AmmaSurface, shadowElevation = 4.dp) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    SecondaryButton(
                        label = "Kembali",
                        onClick = onBack,
                        modifier = Modifier.weight(0.8f),
                    )
                    PrimaryButton(
                        label = "Berikutnya",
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
