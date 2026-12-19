package id.amma.feature.reward

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import id.amma.core.designsystem.*
import id.amma.core.feedback.Cue
import id.amma.core.feedback.LocalFeedback
import id.amma.core.locale.tr
import id.amma.data.local.WorldCatalogDataSource
import id.amma.domain.GamificationEngine
import id.amma.domain.model.Surah
import id.amma.domain.model.UnlockEvent
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.roundToInt

/**
 * Reward is presented over the completed quiz. Progress is committed before opening this
 * dialog; closing it does not award more XP. Replay completion is celebrated without new XP.
 */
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
    val nextIndex = (surahIndex + 1).takeIf { it < surahs.size }
    val reduceMotion = rememberReduceMotion()
    val feedback = LocalFeedback.current
    val haptic = LocalHapticFeedback.current
    var greeted by rememberSaveable(surahIndex, fresh) { mutableStateOf(false) }
    val reveal = remember(surahIndex) { Animatable(if (reduceMotion) 1f else 0f) }
    val badge = remember(surahIndex) { Animatable(if (reduceMotion) 1f else 0.72f) }
    val burst = remember(surahIndex) { Animatable(if (reduceMotion) 1f else 0f) }
    val xp = remember(surahIndex) { Animatable(if (reduceMotion && fresh) GamificationEngine.XP_PER_SURAH.toFloat() else 0f) }
    val map = { onGoHomeToMap(GamificationEngine.worldIndexForSurah(nextIndex ?: surahIndex)) }

    LaunchedEffect(surahIndex, fresh) {
        if (!greeted) {
            greeted = true
            feedback?.play(if (fresh) Cue.REWARD else Cue.FINISH)
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        }
    }
    LaunchedEffect(surahIndex, reduceMotion) {
        if (reduceMotion) {
            reveal.snapTo(1f); badge.snapTo(1f); burst.snapTo(1f)
            xp.snapTo(if (fresh) GamificationEngine.XP_PER_SURAH.toFloat() else 0f)
        } else coroutineScope {
            launch { reveal.animateTo(1f, tween(280, easing = EaseOutStrong)) }
            launch { badge.animateTo(1f, SpringPlayful) }
            launch { burst.animateTo(1f, tween(1250, easing = EaseOutStrong)) }
            if (fresh) launch { xp.animateTo(GamificationEngine.XP_PER_SURAH.toFloat(), tween(680, delayMillis = 120, easing = EaseOutStrong)) }
        }
    }

    Dialog(
        onDismissRequest = map,
        properties = DialogProperties(dismissOnClickOutside = false, usePlatformDefaultWidth = false),
    ) {
        Box(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp), contentAlignment = Alignment.Center) {
            Column(
                Modifier.widthIn(max = 360.dp).fillMaxWidth()
                    .graphicsLayer {
                        alpha = reveal.value
                        scaleX = 0.94f + reveal.value * 0.06f
                        scaleY = scaleX
                        translationY = (1f - reveal.value) * 24.dp.toPx()
                    }
            ) {
                SectionCard(
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = AmmaSurface,
                    borderColor = AmmaSunshineDark,
                ) {
                    Column(
                        Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        AmmaBadge(
                            text = if (fresh) tr("Pencapaian baru!") else tr("Misi selesai!"),
                            containerColor = AmmaSunshineSoft,
                            contentColor = AmmaWarm,
                            borderColor = AmmaSunshine,
                        )
                        Box(Modifier.fillMaxWidth().height(144.dp), contentAlignment = Alignment.Center) {
                            Box(
                                Modifier.size(132.dp).clip(PillShape).background(AmmaSunshineSoft),
                            )
                            SurahIconMedallion(
                                surahIndex = surahIndex,
                                modifier = Modifier.size(108.dp).graphicsLayer {
                                    scaleX = badge.value; scaleY = badge.value
                                },
                                borderWidth = 3.dp,
                                borderColor = AmmaSunshineDark,
                            )
                            CelebrationBurst(progress = burst.value, modifier = Modifier.fillMaxSize())
                        }
                        Text(
                            text = if (fresh) tr("Hore! Lencana {0}", surah.transliteration) else surah.transliteration,
                            style = MaterialTheme.typography.titleLarge,
                            color = AmmaInk,
                            textAlign = TextAlign.Center,
                        )
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            RewardMetric(
                                icon = AmmaIcons.Check,
                                text = "7/7",
                                modifier = Modifier.weight(1f),
                                tint = AmmaSuccessOnContainer,
                                background = AmmaSuccessContainer,
                            )
                            RewardMetric(
                                icon = AmmaIcons.Star,
                                text = if (fresh) "+${xp.value.roundToInt()} XP" else tr("Selesai"),
                                modifier = Modifier.weight(1f),
                                tint = AmmaWarm,
                                background = AmmaSunshineSoft,
                            )
                        }
                        if (fresh && nextIndex != null) {
                            Row(
                                Modifier.fillMaxWidth().clip(TileShape).background(AmmaPrimaryContainer).padding(9.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(9.dp),
                            ) {
                                SurahIconMedallion(nextIndex, Modifier.size(40.dp), borderWidth = 1.dp, borderColor = AmmaPrimary)
                                Column(Modifier.weight(1f)) {
                                    Text(tr("{0} Terbuka!", surahs[nextIndex].transliteration), style = MaterialTheme.typography.titleSmall, color = AmmaInk)
                                    val world = unlockEvent?.unlockedWorldIndex
                                    if (world != null) Text(WorldCatalogDataSource.worlds[world].name, style = MaterialTheme.typography.labelSmall, color = AmmaInkSecondary)
                                }
                                Icon(AmmaIcons.Check, null, tint = AmmaSuccess, modifier = Modifier.size(19.dp))
                            }
                        }
                        if (fresh && unlockEvent?.bonusLabel != null) {
                            Text(unlockEvent.bonusLabel, style = MaterialTheme.typography.labelMedium, color = AmmaWarm, textAlign = TextAlign.Center)
                        }
                        if (fresh && nextIndex == null) {
                            Text(tr("37 surah selesai!"), style = MaterialTheme.typography.titleMedium, color = AmmaSuccessDark)
                        }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            SecondaryButton(label = tr("Ke Peta"), onClick = map, modifier = Modifier.weight(0.75f), leadingIcon = AmmaIcons.MapExplore)
                            PrimaryButton(
                                label = if (nextIndex != null) tr("Main {0}", surahs[nextIndex].transliteration) else tr("Kuis"),
                                onClick = { if (nextIndex != null) onOpenNextSurah(nextIndex) else onOpenQuiz(surahIndex) },
                                modifier = Modifier.weight(1.25f),
                                trailingIcon = if (nextIndex != null) AmmaIcons.ChevronRight else AmmaIcons.Quiz,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RewardMetric(icon: androidx.compose.ui.graphics.vector.ImageVector, text: String, modifier: Modifier, tint: Color, background: Color) {
    Row(
        modifier.clip(TileShape).background(background).padding(horizontal = 8.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, null, tint = tint, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(5.dp))
        Text(text, style = MaterialTheme.typography.titleSmall, color = tint, maxLines = 1)
    }
}

/** Short, deterministic particles. No infinite loop or asset dependency. */
@Composable
private fun CelebrationBurst(progress: Float, modifier: Modifier = Modifier) {
    val palette = listOf(AmmaSunshineDark, AmmaMintAction, AmmaLavender, AmmaSkyBlueDark, AmmaPeachDark)
    Canvas(modifier) {
        if (progress >= 0.999f) return@Canvas
        val p = progress.coerceIn(0f, 1f)
        val opacity = (1f - p).coerceIn(0f, 1f)
        repeat(26) { i ->
            val angle = i * 2.0 * PI / 26.0
            val distance = size.minDimension * (0.40f + p * (0.18f + (i % 3) * 0.07f))
            val point = Offset(center.x + (cos(angle) * distance).toFloat(), center.y + (sin(angle) * distance).toFloat() + size.height * p * p * 0.09f)
            val color = palette[i % palette.size].copy(alpha = opacity)
            if (i % 2 == 0) {
                drawCircle(color, radius = 2.7.dp.toPx(), center = point)
            } else rotate(i * 33f + p * 140f, pivot = point) {
                drawRoundRect(color, topLeft = point - Offset(2.dp.toPx(), 4.dp.toPx()), size = Size(4.dp.toPx(), 8.dp.toPx()), cornerRadius = androidx.compose.ui.geometry.CornerRadius(1.5.dp.toPx()))
            }
        }
    }
}
