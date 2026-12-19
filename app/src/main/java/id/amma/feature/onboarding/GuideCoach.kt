package id.amma.feature.onboarding

import id.amma.core.locale.tr

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import id.amma.R
import id.amma.core.designsystem.AmmaBadge
import id.amma.core.designsystem.AmmaChunkyButton
import id.amma.core.designsystem.AmmaIcons
import id.amma.core.designsystem.AmmaInk
import id.amma.core.designsystem.AmmaInkSecondary
import id.amma.core.designsystem.AmmaLavender
import id.amma.core.designsystem.AmmaMintDark
import id.amma.core.designsystem.AmmaOnPrimaryContainer
import id.amma.core.designsystem.AmmaOutline
import id.amma.core.designsystem.AmmaPrimary
import id.amma.core.designsystem.AmmaPrimaryContainer
import id.amma.core.designsystem.AmmaPrimaryDark
import id.amma.core.designsystem.AmmaShadowNeutral
import id.amma.core.designsystem.AmmaSpacing
import id.amma.core.designsystem.AmmaSuccess
import id.amma.core.designsystem.AmmaSuccessContainer
import id.amma.core.designsystem.AmmaSuccessDark
import id.amma.core.designsystem.AmmaSurface
import id.amma.core.designsystem.EaseOutStrong
import id.amma.core.designsystem.SectionCard
import id.amma.core.designsystem.SpringPlayful
import id.amma.core.designsystem.SurahIconMedallion
import id.amma.domain.model.Surah

data class GuideStepContent(
    val title: String,
    val message: String,
)

@Composable
fun NuriStepGuideCard(
    steps: List<GuideStepContent>,
    visible: Boolean,
    onDismissOrFinish: () -> Unit,
    modifier: Modifier = Modifier,
    finishLabel: String = tr("Paham!"),
) {
    if (steps.isEmpty()) return
    var stepIndex by remember(steps) { mutableIntStateOf(0) }
    val safeStep = stepIndex.coerceIn(0, steps.lastIndex)
    val current = steps[safeStep]
    val isLast = safeStep >= steps.lastIndex

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(180, easing = EaseOutStrong)) +
            scaleIn(initialScale = 0.94f, animationSpec = SpringPlayful),
        exit = fadeOut(tween(140, easing = EaseOutStrong)),
        modifier = modifier,
    ) {
        SectionCard(
            modifier = Modifier.fillMaxWidth(),
            containerColor = AmmaSurface,
            borderColor = AmmaPrimary.copy(alpha = 0.45f),
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Surface(
                        modifier = Modifier.size(50.dp),
                        shape = CircleShape,
                        color = AmmaPrimaryContainer,
                        border = BorderStroke(1.5.dp, AmmaPrimary.copy(alpha = 0.35f)),
                    ) {
                        id.amma.feature.nuri.InteractiveNuriFigure(
                            state = id.amma.feature.nuri.NuriState.TEACHING,
                            size = 44.dp,
                            contentDescription = tr("Panduan Nuri"),
                        )
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(
                                text = current.title,
                                style = MaterialTheme.typography.titleSmall,
                                color = AmmaInk,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false),
                            )
                            if (steps.size > 1) {
                                AmmaBadge(
                                    text = "${safeStep + 1}/${steps.size}",
                                    containerColor = AmmaPrimaryContainer,
                                    contentColor = AmmaOnPrimaryContainer,
                                    borderColor = AmmaLavender,
                                )
                            }
                        }
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = current.message,
                            style = MaterialTheme.typography.bodyMedium,
                            color = AmmaInkSecondary,
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    if (steps.size > 1 && !isLast) {
                        AmmaChunkyButton(
                            label = tr("Lewati"),
                            onClick = onDismissOrFinish,
                            modifier = Modifier.weight(0.75f),
                            containerColor = AmmaSurface,
                            contentColor = AmmaInkSecondary,
                            borderColor = AmmaOutline,
                            shadowColor = AmmaShadowNeutral,
                            shadowHeight = AmmaSpacing.shadowSm,
                            minHeight = 48.dp,
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        )
                    }
                    AmmaChunkyButton(
                        label = if (isLast) finishLabel else tr("Lanjut"),
                        onClick = {
                            if (isLast) onDismissOrFinish() else stepIndex++
                        },
                        modifier = Modifier.weight(1.25f),
                        containerColor = AmmaPrimary,
                        contentColor = Color.White,
                        borderColor = AmmaPrimaryDark,
                        shadowColor = AmmaPrimaryDark,
                        minHeight = 48.dp,
                        trailingIcon = if (!isLast) AmmaIcons.ChevronRight else null,
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                    )
                }
            }
        }
    }
}

@Composable
fun NuriUnlockBanner(
    surah: Surah,
    surahIndex: Int,
    worldName: String?,
    bonusLabel: String?,
    onDismiss: () -> Unit,
    onOpenUnlocked: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var step by remember(surahIndex) { mutableIntStateOf(0) }

    SectionCard(
        modifier = modifier.fillMaxWidth(),
        containerColor = AmmaSuccessContainer,
        borderColor = AmmaSuccess,
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Box(contentAlignment = Alignment.BottomEnd) {
                    SurahIconMedallion(
                        surahIndex = surahIndex,
                        modifier = Modifier.size(54.dp),
                        shape = CircleShape,
                        borderWidth = 2.dp,
                        borderColor = AmmaSuccess,
                    )
                    Surface(
                        modifier = Modifier.size(22.dp),
                        shape = CircleShape,
                        color = AmmaSurface,
                        border = BorderStroke(1.dp, AmmaSuccess),
                    ) {
                        NuriAvatar(
                            pose = R.drawable.nuri_happy,
                            contentDescription = null,
                            modifier = Modifier.fillMaxSize().padding(2.dp),
                        )
                    }
                }

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = if (step == 0) tr("Level Baru Terbuka!") else tr("Ayo Mulai {0}", surah.transliteration),
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                            color = AmmaInk,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false),
                        )
                        AmmaBadge(
                            text = "${step + 1}/2",
                            containerColor = AmmaSurface,
                            contentColor = AmmaMintDark,
                            borderColor = AmmaSuccess,
                        )
                    }
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = if (step == 0) {
                            buildString {
                                append(tr("{0} siap dimainkan.", surah.transliteration))
                                if (worldName != null) append(tr(" Negeri {0} terbuka!", worldName))
                                if (bonusLabel != null) append(" $bonusLabel")
                            }
                        } else {
                            tr("Ketuk ikon {0} di peta atau tekan Buka sekarang!", surah.transliteration)
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = AmmaInk,
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                AmmaChunkyButton(
                    label = tr("Tutup"),
                    onClick = onDismiss,
                    modifier = Modifier.weight(0.75f),
                    containerColor = AmmaSurface,
                    contentColor = AmmaMintDark,
                    borderColor = AmmaSuccess,
                    shadowColor = AmmaSuccessDark,
                    shadowHeight = AmmaSpacing.shadowSm,
                    minHeight = 48.dp,
                )
                AmmaChunkyButton(
                    label = if (step == 0) tr("Lihat Caranya") else tr("Buka {0}", surah.transliteration),
                    onClick = {
                        if (step == 0) step = 1 else onOpenUnlocked()
                    },
                    modifier = Modifier.weight(1.25f),
                    containerColor = AmmaSuccess,
                    contentColor = Color.White,
                    borderColor = AmmaSuccessDark,
                    shadowColor = AmmaSuccessDark,
                    minHeight = 48.dp,
                )
            }
        }
    }
}
