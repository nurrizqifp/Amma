package id.amma.feature.reward

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import id.amma.R
import id.amma.core.designsystem.AmmaBackground
import id.amma.core.designsystem.AmmaIcons
import id.amma.core.designsystem.AmmaInk
import id.amma.core.designsystem.AmmaInkSecondary
import id.amma.core.designsystem.AmmaPrimary
import id.amma.core.designsystem.AmmaPrimaryContainer
import id.amma.core.designsystem.AmmaSuccess
import id.amma.core.designsystem.AmmaSuccessContainer
import id.amma.core.designsystem.AmmaSurface
import id.amma.core.designsystem.AppTopBar
import id.amma.core.designsystem.EaseOutStrong
import id.amma.core.designsystem.PillShape
import id.amma.core.designsystem.PrimaryButton
import id.amma.core.designsystem.SecondaryButton
import id.amma.core.designsystem.SectionCard
import id.amma.core.designsystem.SpringPlayful
import id.amma.core.designsystem.SurahHeroTints
import id.amma.core.designsystem.SurahIconMedallion
import id.amma.core.designsystem.rememberReduceMotion
import id.amma.data.local.WorldCatalogDataSource
import id.amma.domain.GamificationEngine
import id.amma.domain.model.Surah
import id.amma.domain.model.UnlockEvent

@Composable
fun RewardScreen(
    surahs: List<Surah>,
    surahIndex: Int,
    fresh: Boolean,
    unlockEvent: UnlockEvent?,
    onGoHomeToMap: (Int) -> Unit,
    onOpenNextSurah: (Int) -> Unit,
    onOpenQuiz: (Int) -> Unit,
) {
    val surah = surahs[surahIndex]
    val reduceMotion = rememberReduceMotion()
    val haptic = LocalHapticFeedback.current
    var opened by remember { mutableStateOf(false) }
    var unlockWalkthroughStep by remember(surahIndex, fresh) { mutableIntStateOf(0) }
    val hasNextUnlock = fresh && surahIndex < 36

    val wobbleDeg = if (!opened && !reduceMotion) {
        val transition = rememberInfiniteTransition(label = "giftWobble")
        transition.animateFloat(
            initialValue = -4f,
            targetValue = 4f,
            animationSpec = infiniteRepeatable(
                animation = tween(520, easing = EaseOutStrong),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "giftAngle",
        ).value
    } else {
        0f
    }

    fun openGift() {
        if (!opened) {
            opened = true
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(SurahHeroTints[surahIndex], AmmaBackground)))
    ) {
        AppTopBar(
            title = surah.transliteration,
            onClose = { onGoHomeToMap(GamificationEngine.worldIndexForSurah((surahIndex + 1).coerceAtMost(36))) },
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            SectionCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .pointerInput(opened) {
                        var dy = 0f
                        detectVerticalDragGestures(
                            onDragStart = { dy = 0f },
                            onDragEnd = { if (dy < -36.dp.toPx()) openGift() },
                        ) { change, drag ->
                            change.consume()
                            dy += drag
                        }
                    },
                onClick = if (!opened) { { openGift() } } else null,
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    if (!opened) {
                        Surface(
                            shape = PillShape,
                            color = if (fresh) AmmaSuccessContainer else AmmaPrimaryContainer,
                        ) {
                            Text(
                                text = if (fresh) "+30 XP" else "Selesai",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (fresh) AmmaSuccess else AmmaPrimary,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                            )
                        }
                        Image(
                            painter = painterResource(R.drawable.gift),
                            contentDescription = "Buka hadiah",
                            modifier = Modifier
                                .size(144.dp)
                                .graphicsLayer { rotationZ = wobbleDeg },
                        )
                        Text(
                            text = "Ketuk atau usap ke atas!",
                            style = MaterialTheme.typography.titleMedium,
                            color = AmmaInk,
                            textAlign = TextAlign.Center,
                        )
                    } else if (hasNextUnlock && unlockWalkthroughStep == 1) {
                        val nextIdx = surahIndex + 1
                        val nextSurah = surahs[nextIdx]
                        val nextCatalog = WorldCatalogDataSource.surahCatalog[nextIdx]
                        val unlockedWorld = unlockEvent?.unlockedWorldIndex
                        val bonusLabel = unlockEvent?.bonusLabel

                        AnimatedVisibility(
                            visible = true,
                            enter = fadeIn(tween(220, easing = EaseOutStrong)) +
                                scaleIn(initialScale = 0.9f, animationSpec = SpringPlayful),
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Surface(shape = PillShape, color = AmmaPrimaryContainer) {
                                    Text(
                                        text = "Langkah 2/2 · Level Terbuka",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = AmmaPrimary,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                                    )
                                }

                                SurahIconMedallion(
                                    surahIndex = nextIdx,
                                    modifier = Modifier.size(136.dp),
                                    borderWidth = 3.dp,
                                    borderColor = AmmaSuccess,
                                )

                                Text(
                                    text = "${nextSurah.transliteration} Terbuka!",
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = AmmaInk,
                                    textAlign = TextAlign.Center,
                                )

                                Text(
                                    text = buildString {
                                        append(nextCatalog.emblemDescription)
                                        if (unlockedWorld != null) {
                                            append("\nNegeri baru: ${WorldCatalogDataSource.worlds[unlockedWorld].name}!")
                                        }
                                        if (bonusLabel != null) append("\n$bonusLabel")
                                    },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = AmmaInkSecondary,
                                    textAlign = TextAlign.Center,
                                )
                            }
                        }
                    } else {
                        AnimatedVisibility(
                            visible = true,
                            enter = fadeIn(tween(220, easing = EaseOutStrong)) +
                                scaleIn(initialScale = 0.9f, animationSpec = SpringPlayful),
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Surface(
                                    shape = PillShape,
                                    color = if (fresh) AmmaSuccessContainer else AmmaPrimaryContainer,
                                ) {
                                    Text(
                                        text = if (hasNextUnlock) "Langkah 1/2 · +30 XP" else if (fresh) "+30 XP" else "Selesai",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (fresh) AmmaSuccess else AmmaPrimary,
                                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                                    )
                                }
                                SurahIconMedallion(
                                    surahIndex = surahIndex,
                                    modifier = Modifier.size(144.dp),
                                    borderWidth = 3.dp,
                                    borderColor = AmmaSuccess,
                                )
                                Text(
                                    text = "Hore! Lencana ${surah.transliteration}",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = AmmaInk,
                                    textAlign = TextAlign.Center,
                                )
                            }
                        }
                    }
                }
            }
        }

        if (opened) {
            Surface(modifier = Modifier.fillMaxWidth(), color = AmmaSurface, shadowElevation = 4.dp) {
                if (hasNextUnlock && unlockWalkthroughStep == 0) {
                    PrimaryButton(
                        label = "Lihat Level Baru",
                        onClick = { unlockWalkthroughStep = 1 },
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
                        trailingIcon = AmmaIcons.ChevronRight,
                    )
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        SecondaryButton(
                            label = "Ke Peta",
                            onClick = { onGoHomeToMap(GamificationEngine.worldIndexForSurah((surahIndex + 1).coerceAtMost(36))) },
                            modifier = Modifier.weight(0.8f),
                            leadingIcon = AmmaIcons.MapExplore,
                        )
                        if (surahIndex < 36) {
                            val nextSurah = surahs[surahIndex + 1]
                            PrimaryButton(
                                label = "Main ${nextSurah.transliteration}",
                                onClick = { onOpenNextSurah(surahIndex + 1) },
                                modifier = Modifier.weight(1.2f),
                                trailingIcon = AmmaIcons.ChevronRight,
                            )
                        } else {
                            PrimaryButton(
                                label = "Kuis",
                                onClick = { onOpenQuiz(surahIndex) },
                                modifier = Modifier.weight(1.2f),
                                leadingIcon = AmmaIcons.Quiz,
                            )
                        }
                    }
                }
            }
        }
    }
}
