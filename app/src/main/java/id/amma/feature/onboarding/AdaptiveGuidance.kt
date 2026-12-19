package id.amma.feature.onboarding

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import id.amma.core.designsystem.AmmaMidnightBlue
import id.amma.core.designsystem.AmmaPrimary
import id.amma.core.designsystem.AmmaSkyBlue
import id.amma.core.designsystem.AmmaSkyBlueDark
import id.amma.core.designsystem.AmmaSunshine
import id.amma.core.designsystem.rememberReduceMotion
import id.amma.domain.GuidanceLogic
import id.amma.domain.HintLevel
import id.amma.domain.LocalGuidanceEngine
import id.amma.domain.MechanicId
import id.amma.domain.TracePoint
import id.amma.domain.model.AgeGroup
import id.amma.feature.nuri.NuriCompanionBar
import id.amma.feature.nuri.NuriPresentation
import id.amma.feature.nuri.NuriState
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlinx.coroutines.delay

enum class GestureDemoType {
    SWIPE_HORIZONTAL,
    TAP_RIPPLE,
    DRAG_TRAJECTORY,
    TRACE_STROKE,
    RUB_SCRATCH,
    FLING_UP,
    PINCH_ROTATE,
    RHYTHM_TAP,
    FIRST_STROKE,
}

/**
 * Pure Jetpack Compose gesture demonstration overlay showing the actual action path,
 * respecting Reduce Motion with clear static vector guides.
 */
@Composable
fun AnimatedGestureHand(
    demo: GestureDemoType,
    modifier: Modifier = Modifier,
    tracePoints: List<TracePoint> = emptyList(),
    tint: Color = AmmaPrimary,
) {
    val reduceMotion = rememberReduceMotion()
    val phaseState = if (!reduceMotion) {
        val transition = rememberInfiniteTransition(label = "gestureDemo")
        transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1500, easing = FastOutSlowInEasing),
                repeatMode = if (demo == GestureDemoType.SWIPE_HORIZONTAL || demo == GestureDemoType.RUB_SCRATCH) {
                    RepeatMode.Reverse
                } else {
                    RepeatMode.Restart
                },
            ),
            label = "demoPhase",
        )
    } else null

    Canvas(modifier = modifier.fillMaxSize()) {
        val effectivePhase = phaseState?.value ?: 0.5f
        val cx = size.width * 0.5f
        val cy = size.height * 0.5f
        val dash = PathEffect.dashPathEffect(floatArrayOf(14f, 10f), 0f)

        when (demo) {
            GestureDemoType.SWIPE_HORIZONTAL -> {
                val span = (size.width * 0.22f).coerceAtMost(72.dp.toPx())
                val startX = cx - span
                val endX = cx + span
                drawLine(tint.copy(alpha = 0.55f), Offset(startX, cy), Offset(endX, cy), 4.dp.toPx(), cap = StrokeCap.Round, pathEffect = dash)
                val hx = startX + (endX - startX) * effectivePhase
                drawHandPuck(Offset(hx, cy), tint)
            }
            GestureDemoType.TAP_RIPPLE, GestureDemoType.RHYTHM_TAP -> {
                val rippleR = (14.dp.toPx() + effectivePhase * 22.dp.toPx())
                drawCircle(tint.copy(alpha = (1f - effectivePhase) * 0.55f), rippleR, Offset(cx, cy), style = Stroke(3.dp.toPx()))
                drawHandPuck(Offset(cx, cy), tint)
            }
            GestureDemoType.DRAG_TRAJECTORY -> {
                val start = Offset(cx, size.height * 0.78f)
                val end = Offset(cx, size.height * 0.24f)
                drawLine(tint.copy(alpha = 0.65f), start, end, 4.dp.toPx(), cap = StrokeCap.Round, pathEffect = dash)
                drawCircle(tint.copy(alpha = 0.3f), 16.dp.toPx(), end, style = Stroke(2.5.dp.toPx()))
                val pos = Offset(
                    start.x + (end.x - start.x) * effectivePhase,
                    start.y + (end.y - start.y) * effectivePhase,
                )
                drawHandPuck(pos, tint)
            }
            GestureDemoType.FLING_UP -> {
                val start = Offset(cx, size.height * 0.72f)
                val end = Offset(cx, size.height * 0.22f)
                drawLine(tint.copy(alpha = 0.6f), start, end, 4.dp.toPx(), cap = StrokeCap.Round, pathEffect = dash)
                val pos = Offset(cx, start.y + (end.y - start.y) * effectivePhase)
                drawHandPuck(pos, tint)
            }
            GestureDemoType.RUB_SCRATCH -> {
                val ampX = (size.width * 0.22f).coerceAtMost(70.dp.toPx())
                val path = Path().apply {
                    moveTo(cx - ampX, cy - 18.dp.toPx())
                    lineTo(cx + ampX, cy - 4.dp.toPx())
                    lineTo(cx - ampX, cy + 10.dp.toPx())
                    lineTo(cx + ampX, cy + 22.dp.toPx())
                }
                drawPath(path, tint.copy(alpha = 0.5f), style = Stroke(4.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round, pathEffect = dash))
                val hx = cx + sin(effectivePhase * PI * 2.0).toFloat() * ampX
                val hy = cy + (effectivePhase - 0.5f) * 32.dp.toPx()
                drawHandPuck(Offset(hx, hy), tint)
            }
            GestureDemoType.PINCH_ROTATE -> {
                val r = (minOf(size.width, size.height) * 0.26f).coerceAtLeast(36.dp.toPx())
                drawCircle(tint.copy(alpha = 0.45f), r, Offset(cx, cy), style = Stroke(3.dp.toPx(), pathEffect = dash))
                val ang1 = (effectivePhase * 90f) * (PI / 180.0)
                val ang2 = ang1 + PI
                drawHandPuck(Offset(cx + cos(ang1).toFloat() * r, cy + sin(ang1).toFloat() * r), tint)
                drawHandPuck(Offset(cx + cos(ang2).toFloat() * r, cy + sin(ang2).toFloat() * r), AmmaSkyBlueDark)
            }
            GestureDemoType.TRACE_STROKE, GestureDemoType.FIRST_STROKE -> {
                if (tracePoints.size >= 2) {
                    val path = Path().apply {
                        tracePoints.forEachIndexed { idx, tp ->
                            val ox = tp.x * size.width
                            val oy = tp.y * size.height
                            if (idx == 0) moveTo(ox, oy) else lineTo(ox, oy)
                        }
                    }
                    drawPath(path, tint.copy(alpha = 0.48f), style = Stroke(4.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round, pathEffect = dash))
                    val scaled = effectivePhase * (tracePoints.size - 1)
                    val seg = scaled.toInt().coerceIn(0, tracePoints.size - 2)
                    val frac = scaled - seg
                    val a = tracePoints[seg]
                    val b = tracePoints[seg + 1]
                    val pos = Offset(
                        (a.x + (b.x - a.x) * frac) * size.width,
                        (a.y + (b.y - a.y) * frac) * size.height,
                    )
                    drawHandPuck(pos, AmmaSunshine)
                }
            }
        }
    }
}

private fun DrawScope.drawHandPuck(center: Offset, accent: Color) {
    val r = 13.dp.toPx()
    drawCircle(accent.copy(alpha = 0.28f), r * 1.45f, center, style = Fill)
    drawCircle(Color.White.copy(alpha = 0.96f), r, center, style = Fill)
    drawCircle(AmmaMidnightBlue, r, center, style = Stroke(width = 2.5.dp.toPx()))
    drawCircle(AmmaSkyBlue, r * 0.42f, center, style = Fill)
}

/**
 * Combines GuidanceLogic escalation + NuriCompanionBar for adaptive non-punitive hints.
 */
@Composable
fun AdaptiveHintCompanion(
    mechanic: MechanicId,
    age: AgeGroup,
    wrongAttempts: Int,
    teachingMessage: String,
    assistMessage: String,
    modifier: Modifier = Modifier,
    interactionSerial: Int = 0,
    demoType: GestureDemoType? = null,
    audioAllowed: Boolean = true,
    onDemoVisibilityChanged: (HintLevel) -> Unit = {},
) {
    val engine = LocalGuidanceEngine.current
    val familiarityMap by (engine?.familiarity ?: remember {
        kotlinx.coroutines.flow.MutableStateFlow(emptyMap())
    }).collectAsState()
    val familiarity = familiarityMap[mechanic.key] ?: 0
    var idleSeconds by remember(mechanic, interactionSerial) { mutableIntStateOf(0) }
    var dismissed by remember(mechanic) { mutableStateOf(false) }

    LaunchedEffect(mechanic, interactionSerial, wrongAttempts) {
        idleSeconds = 0
        if (wrongAttempts > 0) dismissed = false
        while (true) {
            delay(1000)
            idleSeconds++
        }
    }

    val hintLevel = GuidanceLogic.computeHintLevel(
        familiarityCount = familiarity,
        idleSeconds = idleSeconds,
        wrongAttempts = wrongAttempts,
        age = age,
        dismissed = dismissed,
    )

    LaunchedEffect(hintLevel) {
        onDemoVisibilityChanged(hintLevel)
    }

    val showBubble = hintLevel >= HintLevel.ANIMATED_GESTURE
    val text = if (hintLevel >= HintLevel.EXPLICIT_ASSIST || wrongAttempts >= 2) {
        assistMessage
    } else {
        teachingMessage
    }
    val nuriState = when {
        wrongAttempts > 0 -> NuriState.RETRY
        hintLevel == HintLevel.NURI_DEMO || hintLevel == HintLevel.EXPLICIT_ASSIST -> NuriState.TEACHING
        else -> NuriState.ENCOURAGING
    }

    AnimatedVisibility(
        visible = showBubble,
        enter = fadeIn(tween(180)),
        exit = fadeOut(tween(140)),
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            NuriCompanionBar(
                message = text,
                state = nuriState,
                presentation = NuriPresentation.HINT_BUBBLE,
                onDismiss = { dismissed = true },
            )
            if (demoType != null && hintLevel >= HintLevel.ANIMATED_GESTURE) {
                Box(modifier = Modifier.fillMaxWidth())
            }
        }
    }
}
