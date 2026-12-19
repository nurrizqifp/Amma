package id.amma.feature.nuri

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import id.amma.R
import id.amma.core.designsystem.AmmaChunkyCard
import id.amma.core.designsystem.AmmaIcons
import id.amma.core.designsystem.AmmaInk
import id.amma.core.designsystem.AmmaInkSecondary
import id.amma.core.designsystem.AmmaMidnightBlue
import id.amma.core.designsystem.AmmaPrimary
import id.amma.core.designsystem.AmmaPrimaryDark
import id.amma.core.designsystem.AmmaSkyBlueDark
import id.amma.core.designsystem.AmmaSkyBlueSoft
import id.amma.core.designsystem.AmmaSpacing
import id.amma.core.designsystem.AmmaSuccess
import id.amma.core.designsystem.AmmaSuccessContainer
import id.amma.core.designsystem.AmmaSuccessDark
import id.amma.core.designsystem.AmmaSuccessOnContainer
import id.amma.core.designsystem.AmmaSunshineDark
import id.amma.core.designsystem.AmmaSurface
import id.amma.core.designsystem.AmmaWarmContainer
import id.amma.core.designsystem.CardShape
import id.amma.core.designsystem.EaseOutStrong
import id.amma.core.designsystem.rememberReduceMotion
import id.amma.core.feedback.LocalReduceMotion
import id.amma.core.locale.tr
import id.amma.feature.onboarding.LocalLearnerProfile
import id.amma.feature.onboarding.NuriAvatar

enum class NuriState {
    IDLE,
    GREETING,
    TEACHING,
    THINKING,
    ENCOURAGING,
    CORRECT,
    RETRY,
    CELEBRATION,
    LISTENING,
    RESTING,
}

enum class NuriPresentation {
    HERO_ONBOARDING,
    FLOATING_COMPANION,
    HINT_BUBBLE,
    TUTORIAL_OVERLAY,
    CELEBRATION,
    MINIMAL_HIDDEN,
}

fun nuriPoseForState(state: NuriState, hasCrown: Boolean = false): Int = when (state) {
    NuriState.GREETING -> R.drawable.nuri_waving
    NuriState.TEACHING, NuriState.THINKING, NuriState.LISTENING -> R.drawable.nuri_thinking
    NuriState.CORRECT, NuriState.ENCOURAGING -> R.drawable.nuri_happy
    NuriState.CELEBRATION -> if (hasCrown) R.drawable.royal else R.drawable.nuri_celebrating
    NuriState.RETRY -> R.drawable.happy
    NuriState.IDLE, NuriState.RESTING -> if (hasCrown) R.drawable.royal else R.drawable.rabbit
}

/**
 * Interactive animated Nuri figure with subtle breathing/speaking/celebration motion
 * respecting Reduce Motion.
 */
@Composable
fun InteractiveNuriFigure(
    state: NuriState,
    modifier: Modifier = Modifier,
    size: Dp = 64.dp,
    hasCrown: Boolean = false,
    onClick: (() -> Unit)? = null,
    contentDescription: String = tr("Nuri"),
) {
    val reduceMotion = rememberReduceMotion()
    val gentleBreath = remember { Animatable(1f) }
    val reactionHop = remember { Animatable(0f) }
    LaunchedEffect(state, reduceMotion) {
        if (!reduceMotion && (state == NuriState.CORRECT || state == NuriState.CELEBRATION)) {
            reactionHop.snapTo(-8f)
            reactionHop.animateTo(0f, tween(280, easing = EaseOutStrong))
        } else if (!reduceMotion && state == NuriState.RETRY) {
            reactionHop.snapTo(4f)
            reactionHop.animateTo(0f, tween(240, easing = EaseOutStrong))
        } else {
            reactionHop.snapTo(0f)
        }
        if (!reduceMotion && (state == NuriState.IDLE || state == NuriState.GREETING || state == NuriState.RESTING)) {
            gentleBreath.snapTo(1f)
            gentleBreath.animateTo(1.032f, tween(600, easing = FastOutSlowInEasing))
            gentleBreath.animateTo(1f, tween(600, easing = FastOutSlowInEasing))
        } else {
            gentleBreath.snapTo(1f)
        }
    }

    val tiltDeg = if (!reduceMotion && state == NuriState.THINKING) -4f else 0f

    Box(
        modifier = modifier
            .size(size)
            .graphicsLayer {
                translationY = reactionHop.value
                this.scaleY = gentleBreath.value
                this.scaleX = 1f
                rotationZ = tiltDeg
            }
            .then(
                if (onClick != null) {
                    Modifier.clickable(role = Role.Button, onClick = onClick)
                } else {
                    Modifier
                }
            ),
        contentAlignment = Alignment.Center,
    ) {
        NuriAvatar(
            modifier = Modifier.fillMaxSize(),
            style = LocalLearnerProfile.current.avatar,
            pose = nuriPoseForState(state, hasCrown),
            contentDescription = contentDescription,
            showContactShadow = true,
        )
    }
}

/**
 * Context-aware interactive Nuri bar that explains, speaks on demand, reacts to outcomes,
 * and never obstructs gameplay targets or Quranic verses.
 */
@Composable
fun NuriCompanionBar(
    message: String,
    state: NuriState,
    modifier: Modifier = Modifier,
    presentation: NuriPresentation = NuriPresentation.FLOATING_COMPANION,
    onDismiss: (() -> Unit)? = null,
) {
    if (presentation == NuriPresentation.MINIMAL_HIDDEN) return

    val reduceMotion = LocalReduceMotion.current

    val containerBg by animateColorAsState(
        targetValue = when (state) {
            NuriState.CORRECT, NuriState.CELEBRATION -> AmmaSuccessContainer
            NuriState.RETRY, NuriState.ENCOURAGING -> AmmaWarmContainer
            NuriState.TEACHING, NuriState.THINKING -> AmmaSkyBlueSoft
            else -> AmmaSurface
        },
        animationSpec = tween(if (reduceMotion) 0 else 180),
        label = "nuriBarBg",
    )
    val borderColor = when (state) {
        NuriState.CORRECT, NuriState.CELEBRATION -> AmmaSuccess
        NuriState.RETRY, NuriState.ENCOURAGING -> AmmaSunshineDark
        NuriState.TEACHING, NuriState.THINKING -> AmmaSkyBlueDark
        else -> AmmaPrimary
    }
    val shadowColor = when (state) {
        NuriState.CORRECT, NuriState.CELEBRATION -> AmmaSuccessDark
        NuriState.RETRY, NuriState.ENCOURAGING -> AmmaSunshineDark
        NuriState.TEACHING, NuriState.THINKING -> AmmaSkyBlueDark
        else -> AmmaPrimaryDark
    }
    val textColor = when (state) {
        NuriState.CORRECT, NuriState.CELEBRATION -> AmmaSuccessOnContainer
        NuriState.TEACHING, NuriState.THINKING -> AmmaMidnightBlue
        else -> AmmaInk
    }

    AmmaChunkyCard(
        modifier = modifier
            .fillMaxWidth()
            .semantics {
                contentDescription = tr("Nuri: {0}", message)
            },
        containerColor = containerBg,
        borderColor = borderColor,
        shadowColor = shadowColor,
        shape = CardShape,
        shadowHeight = AmmaSpacing.shadowSm,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.85f))
                    .border(
                        width = 1.5.dp,
                        color = borderColor.copy(alpha = 0.45f),
                        shape = CircleShape,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                InteractiveNuriFigure(
                    state = state,
                    size = 44.dp,
                    contentDescription = tr("Nuri"),
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                    color = textColor,
                )
            }

            if (onDismiss != null) {
                Icon(
                    imageVector = AmmaIcons.Close,
                    contentDescription = tr("Tutup"),
                    tint = AmmaInkSecondary,
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .clickable(role = Role.Button, onClick = onDismiss)
                        .padding(8.dp),
                )
            }
        }
    }
}
