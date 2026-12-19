package id.amma.core.designsystem

import android.provider.Settings
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.VectorConverter
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp

val EaseOutStrong = CubicBezierEasing(0.23f, 1f, 0.32f, 1f)
val SpringSnappy = spring<Float>(dampingRatio = 0.78f, stiffness = 460f)
val SpringPlayful = spring<Float>(dampingRatio = 0.58f, stiffness = 360f)
val SpringOffset = spring<Offset>(dampingRatio = 0.72f, stiffness = 380f)

@Composable
fun rememberReduceMotion(): Boolean {
    val context = LocalContext.current
    return id.amma.core.feedback.LocalReduceMotion.current || remember(context) {
        try {
            Settings.Global.getFloat(
                context.contentResolver,
                Settings.Global.ANIMATOR_DURATION_SCALE,
                1f,
            ) == 0f
        } catch (_: Exception) {
            false
        }
    }
}

fun Modifier.pressScale(
    enabled: Boolean = true,
    pressedScale: Float = 0.96f,
    hapticOnClick: Boolean = true,
    onClick: () -> Unit,
): Modifier = composed {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val reduceMotion = rememberReduceMotion()
    val haptic = LocalHapticFeedback.current
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled && !reduceMotion) pressedScale else 1f,
        animationSpec = if (pressed) tween(90, easing = EaseOutStrong) else SpringSnappy,
        label = "pressScale",
    )

    this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .clickable(
            interactionSource = interactionSource,
            indication = null,
            enabled = enabled,
            onClick = {
                if (hapticOnClick) {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                }
                onClick()
            },
        )
}

fun Modifier.shakeOnError(trigger: Int): Modifier = composed {
    val reduceMotion = rememberReduceMotion()
    val density = LocalDensity.current
    val shakeX = remember { Animatable(0f) }

    LaunchedEffect(trigger) {
        if (trigger > 0 && !reduceMotion) {
            val amp = with(density) { 10.dp.toPx() }
            val pattern = listOf(-amp, amp, -amp * 0.65f, amp * 0.65f, -amp * 0.3f, 0f)
            for (target in pattern) {
                shakeX.animateTo(target, tween(45, easing = EaseOutStrong))
            }
        }
    }

    this.graphicsLayer { translationX = shakeX.value }
}

/** A restrained one-shot entrance on compact cards and feedback. */
fun Modifier.revealMotion(key: Any? = Unit): Modifier = composed {
    val reduce = rememberReduceMotion()
    val progress = remember(key) { Animatable(if (reduce) 1f else 0f) }
    LaunchedEffect(key, reduce) {
        if (reduce) progress.snapTo(1f)
        else {
            progress.snapTo(0f)
            progress.animateTo(1f, tween(250, easing = EaseOutStrong))
        }
    }
    this.graphicsLayer {
        alpha = progress.value
        translationY = (1f - progress.value) * 8.dp.toPx()
    }
}

/** Small breathing motion for the currently actionable node only. */
fun Modifier.activePulse(active: Boolean): Modifier = composed {
    val reduce = rememberReduceMotion()
    val scale = remember { Animatable(1f) }
    LaunchedEffect(active, reduce) {
        scale.snapTo(1f)
        if (active && !reduce) {
            repeat(3) {
                scale.animateTo(1.06f, tween(700, easing = EaseOutStrong))
                scale.animateTo(1f, tween(700, easing = EaseOutStrong))
            }
        }
    }
    this.graphicsLayer { scaleX = scale.value; scaleY = scale.value }
}
