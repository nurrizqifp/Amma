package id.amma.feature.onboarding

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.amma.R
import id.amma.core.designsystem.AmmaBadge
import id.amma.core.designsystem.AmmaChunkyButton
import id.amma.core.designsystem.AmmaIcons
import id.amma.core.designsystem.AmmaInk
import id.amma.core.designsystem.AmmaInkSecondary
import id.amma.core.designsystem.AmmaMidnightBlue
import id.amma.core.designsystem.AmmaOutline
import id.amma.core.designsystem.AmmaSkyBlue
import id.amma.core.designsystem.AmmaSkyBlueDark
import id.amma.core.designsystem.AmmaSkyBlueSoft
import id.amma.core.designsystem.AmmaSpacing
import id.amma.core.designsystem.AmmaTooltipCard
import id.amma.core.designsystem.NunitoFont
import id.amma.core.designsystem.PillShape

@Composable
fun CoachMarkCard(
    step: CoachMarkStep,
    stepIndex: Int,
    totalSteps: Int,
    showGestureSuccess: Boolean,
    onNext: () -> Unit,
    onSkip: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isLast = stepIndex >= totalSteps - 1
    val effectiveExpression = if (showGestureSuccess) NuriExpression.HAPPY else step.nuriExpression
    val mascotDrawable = when (effectiveExpression) {
        NuriExpression.WAVING -> R.drawable.nuri_waving
        NuriExpression.THINKING -> R.drawable.nuri_thinking
        NuriExpression.HAPPY -> R.drawable.nuri_happy
        NuriExpression.CELEBRATING -> R.drawable.nuri_celebrating
    }
    val mascotDesc = when (effectiveExpression) {
        NuriExpression.WAVING -> "Nuri menyapa"
        NuriExpression.THINKING -> "Nuri menjelaskan langkah"
        NuriExpression.HAPPY -> "Nuri senang"
        NuriExpression.CELEBRATING -> "Nuri merayakan"
    }

    AmmaTooltipCard(
        modifier = modifier
            .fillMaxWidth()
            .animateContentSize()
            .semantics {
                liveRegion = LiveRegionMode.Polite
                contentDescription = "Panduan ${stepIndex + 1} dari $totalSteps: ${step.title}. ${step.message}"
            },
        borderColor = AmmaSkyBlue,
        shadowColor = AmmaSkyBlueDark,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(AmmaSpacing.lg),
            verticalArrangement = Arrangement.spacedBy(AmmaSpacing.md),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(AmmaSpacing.md),
            ) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(AmmaSkyBlueSoft)
                        .border(AmmaSpacing.border, AmmaSkyBlue, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Image(
                        painter = painterResource(mascotDrawable),
                        contentDescription = mascotDesc,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape),
                        contentScale = ContentScale.Fit,
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(AmmaSpacing.xs),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = step.title,
                            fontFamily = NunitoFont,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 20.sp,
                            lineHeight = 25.sp,
                            color = AmmaMidnightBlue,
                            modifier = Modifier
                                .weight(1f)
                                .semantics { heading() },
                        )
                        Spacer(Modifier.width(AmmaSpacing.sm))
                        AmmaBadge(
                            text = "${stepIndex + 1}/$totalSteps",
                            containerColor = AmmaSkyBlueSoft,
                            contentColor = AmmaMidnightBlue,
                            borderColor = AmmaSkyBlue,
                        )
                    }

                    Text(
                        text = step.message,
                        fontFamily = NunitoFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        lineHeight = 22.sp,
                        color = AmmaMidnightBlue.copy(alpha = 0.88f),
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    for (i in 0 until totalSteps) {
                        val active = i == stepIndex
                        Box(
                            modifier = Modifier
                                .height(8.dp)
                                .width(if (active) 20.dp else 8.dp)
                                .clip(PillShape)
                                .background(if (active) AmmaSkyBlueDark else AmmaOutline),
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(AmmaSpacing.xs),
                ) {
                    TextButton(
                        onClick = onSkip,
                        modifier = Modifier.heightIn(min = AmmaSpacing.minTouchTarget),
                        contentPadding = PaddingValues(horizontal = AmmaSpacing.md, vertical = 10.dp),
                    ) {
                        Text(
                            text = "Lewati",
                            style = MaterialTheme.typography.labelMedium,
                            color = AmmaInkSecondary,
                        )
                    }

                    AmmaChunkyButton(
                        label = if (isLast) "Selesai" else "Lanjut",
                        onClick = onNext,
                        containerColor = AmmaSkyBlue,
                        contentColor = AmmaInk,
                        borderColor = AmmaSkyBlueDark,
                        shadowColor = AmmaSkyBlueDark,
                        shadowHeight = AmmaSpacing.shadowSm,
                        minHeight = 46.dp,
                        trailingIcon = if (isLast) AmmaIcons.Check else AmmaIcons.ChevronRight,
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                    )
                }
            }
        }
    }
}
