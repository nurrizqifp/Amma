package id.amma.feature.onboarding

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import id.amma.core.designsystem.AmmaMidnightBlue
import id.amma.core.designsystem.AmmaSkyBlue
import id.amma.core.designsystem.AmmaSpacing
import id.amma.core.designsystem.rememberReduceMotion
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun CoachMarkOverlay(
    controller: OnboardingController,
    modifier: Modifier = Modifier,
) {
    val state by controller.state.collectAsState()
    val step = if (state.isActive && !state.isCompleted) {
        controller.steps.getOrNull(state.currentStep)
    } else {
        null
    }
    val rawTargetRect = step?.let { controller.targetBounds[it.id] }

    val reduceMotion = rememberReduceMotion()
    val density = LocalDensity.current
    val sfx = id.amma.core.feedback.LocalFeedback.current
    val haptic = LocalHapticFeedback.current
    val insets = WindowInsets.safeDrawing

    var overlayOrigin by remember { mutableStateOf(Offset.Zero) }
    var overlaySize by remember { mutableStateOf(IntSize.Zero) }
    var cardSize by remember { mutableStateOf(IntSize.Zero) }
    var hadTarget by remember { mutableStateOf(false) }

    val animL = remember { Animatable(0f) }
    val animT = remember { Animatable(0f) }
    val animR = remember { Animatable(0f) }
    val animB = remember { Animatable(0f) }
    val animCorner = remember { Animatable(0f) }

    LaunchedEffect(state.isActive) {
        if (!state.isActive) hadTarget = false
    }

    LaunchedEffect(state.isActive, state.currentStep, rawTargetRect == null) {
        if (state.isActive && rawTargetRect == null) {
            delay(1500)
            if (state.isActive && controller.currentTargetRectOrNull() == null) {
                controller.advance()
            }
        }
    }

    val isReady = state.isActive && step != null && rawTargetRect != null && overlaySize.width > 0
    val overlayAlpha by animateFloatAsState(
        targetValue = if (isReady) 1f else 0f,
        animationSpec = tween(durationMillis = if (reduceMotion) 0 else 200),
        label = "coachOverlayAlpha",
    )

    if (!state.isActive || step == null || rawTargetRect == null) {
        if (state.isActive) {
            Box(
                modifier = modifier
                    .fillMaxSize()
                    .onGloballyPositioned { coords ->
                        if (coords.isAttached) {
                            overlayOrigin = coords.positionInWindow()
                            overlaySize = coords.size
                        }
                    },
            )
        }
        return
    }

    val localRaw = Rect(
        left = rawTargetRect.left - overlayOrigin.x,
        top = rawTargetRect.top - overlayOrigin.y,
        right = rawTargetRect.right - overlayOrigin.x,
        bottom = rawTargetRect.bottom - overlayOrigin.y,
    )
    val padPx = with(density) { step.paddingDp.dp.toPx() }
    val targetRect = remember(localRaw, step.shape, padPx, overlaySize) {
        val padded = when (step.shape) {
            CoachMarkShape.Circle -> {
                val radius = max(localRaw.width, localRaw.height) / 2f + padPx
                val cx = localRaw.center.x
                val cy = localRaw.center.y
                Rect(cx - radius, cy - radius, cx + radius, cy + radius)
            }
            is CoachMarkShape.RoundedRect, CoachMarkShape.Rect -> {
                Rect(
                    left = localRaw.left - padPx,
                    top = localRaw.top - padPx,
                    right = localRaw.right + padPx,
                    bottom = localRaw.bottom + padPx,
                )
            }
        }
        Rect(
            left = padded.left.coerceIn(4f, (overlaySize.width - 12f).coerceAtLeast(4f)),
            top = padded.top.coerceIn(4f, (overlaySize.height - 12f).coerceAtLeast(4f)),
            right = padded.right.coerceIn(12f, overlaySize.width.toFloat().coerceAtLeast(12f)),
            bottom = padded.bottom.coerceIn(12f, overlaySize.height.toFloat().coerceAtLeast(12f)),
        )
    }

    val targetCornerPx = with(density) {
        when (val s = step.shape) {
            CoachMarkShape.Circle -> max(targetRect.width, targetRect.height) / 2f
            is CoachMarkShape.RoundedRect -> s.cornerRadiusDp.dp.toPx()
            CoachMarkShape.Rect -> 10.dp.toPx()
        }
    }

    LaunchedEffect(targetRect, targetCornerPx, reduceMotion) {
        if (!hadTarget || reduceMotion) {
            animL.snapTo(targetRect.left)
            animT.snapTo(targetRect.top)
            animR.snapTo(targetRect.right)
            animB.snapTo(targetRect.bottom)
            animCorner.snapTo(targetCornerPx)
            hadTarget = true
        } else {
            val spec = tween<Float>(durationMillis = 220, easing = FastOutSlowInEasing)
            launch { animL.animateTo(targetRect.left, spec) }
            launch { animT.animateTo(targetRect.top, spec) }
            launch { animR.animateTo(targetRect.right, spec) }
            launch { animB.animateTo(targetRect.bottom, spec) }
            launch { animCorner.animateTo(targetCornerPx, spec) }
        }
    }

    val animRect = Rect(animL.value, animT.value, animR.value, animB.value)
    val clampedCornerPx = animCorner.value.coerceIn(0f, (min(animRect.width, animRect.height) / 2f).coerceAtLeast(0f))

    val infiniteTransition = rememberInfiniteTransition(label = "coachCues")
    val pulsePhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "pulsePhase",
    )
    val handPhase by infiniteTransition.animateFloat(
        initialValue = -1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1150, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "handPhase",
    )

    val latestStep by rememberUpdatedState(step)
    val latestTargetRect by rememberUpdatedState(targetRect)
    val latestReduceMotion by rememberUpdatedState(reduceMotion)

    val safeTopPx = insets.getTop(density) + with(density) { 12.dp.toPx() }
    val safeBottomPx = overlaySize.height - insets.getBottom(density) - with(density) { 12.dp.toPx() }
    val gapPx = with(density) { 14.dp.toPx() }
    val swipeThresholdPx = with(density) { 36.dp.toPx() }
    val tapSlopPx = with(density) { 24.dp.toPx() }

    val cardTopPx = remember(animRect, cardSize, overlaySize, safeTopPx, safeBottomPx) {
        val ch = cardSize.height.toFloat().coerceAtLeast(with(density) { 188.dp.toPx() })
        val minY = safeTopPx
        val maxY = (safeBottomPx - ch).coerceAtLeast(minY)
        val availBelow = safeBottomPx - animRect.bottom - gapPx
        val availAbove = animRect.top - safeTopPx - gapPx
        val screenMidY = (safeTopPx + safeBottomPx) / 2f

        val desiredY = when {
            availBelow >= ch && (animRect.center.y <= screenMidY || availAbove < ch) ->
                animRect.bottom + gapPx
            availAbove >= ch ->
                animRect.top - ch - gapPx
            availBelow >= availAbove ->
                animRect.bottom + gapPx
            else ->
                animRect.top - ch - gapPx
        }
        desiredY.coerceIn(minY, maxY)
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .onGloballyPositioned { coords ->
                if (coords.isAttached) {
                    overlayOrigin = coords.positionInWindow()
                    overlaySize = coords.size
                }
            },
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(controller) {
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false)
                        down.consume()
                        val s = latestStep
                        val rect = latestTargetRect
                        val startedInside = isPointInsideSpotlight(down.position, s.shape, rect)
                        var maxTravel = 0f
                        var totalDelta = Offset.Zero

                        while (true) {
                            val event = awaitPointerEvent()
                            var anyPressed = false
                            event.changes.forEach { change ->
                                if (change.pressed) anyPressed = true
                                val delta = change.position - change.previousPosition
                                totalDelta += delta
                                maxTravel = max(maxTravel, hypot(totalDelta.x, totalDelta.y))
                                change.consume()
                            }
                            if (!anyPressed) break
                        }

                        if (startedInside) {
                            when (s.interaction) {
                                CoachMarkInteraction.SWIPE -> {
                                    if (maxTravel >= swipeThresholdPx) {
                                        sfx?.play(id.amma.core.feedback.Cue.SWIPE)
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        controller.completeGesture(reduceMotion = latestReduceMotion)
                                    }
                                }
                                CoachMarkInteraction.TAP,
                                CoachMarkInteraction.TAP_OR_NEXT -> {
                                    if (maxTravel <= tapSlopPx) {
                                        sfx?.play(if (s.id == controller.steps.lastOrNull()?.id) id.amma.core.feedback.Cue.FINISH else id.amma.core.feedback.Cue.POP)
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        controller.completeGesture(reduceMotion = latestReduceMotion)
                                    }
                                }
                            }
                        }
                    }
                },
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen },
            ) {
                if (animRect.width <= 1f || animRect.height <= 1f) return@Canvas
                // Midnight Blue scrim at 72% opacity
                drawRect(color = AmmaMidnightBlue.copy(alpha = 0.72f * overlayAlpha))

                // Unified RoundRect cutout + crisp Sky Blue border + pulse (smooth shape morphing)
                val cr = CornerRadius(clampedCornerPx, clampedCornerPx)
                val spotlightPath = Path().apply {
                    addRoundRect(RoundRect(rect = animRect, cornerRadius = cr))
                }
                drawPath(path = spotlightPath, color = Color.Transparent, blendMode = BlendMode.Clear)

                val tl = Offset(animRect.left, animRect.top)
                val sz = Size(animRect.width, animRect.height)
                if (!reduceMotion && step.cue == CoachMarkCue.PULSE) {
                    val expand = pulsePhase * 9.dp.toPx()
                    drawRoundRect(
                        color = AmmaSkyBlue.copy(alpha = (1f - pulsePhase) * 0.48f * overlayAlpha),
                        topLeft = Offset(tl.x - expand, tl.y - expand),
                        size = Size(sz.width + expand * 2f, sz.height + expand * 2f),
                        cornerRadius = CornerRadius(clampedCornerPx + expand, clampedCornerPx + expand),
                        style = Stroke(width = 2.5.dp.toPx()),
                    )
                }
                drawRoundRect(
                    color = AmmaSkyBlue.copy(alpha = 0.94f * overlayAlpha),
                    topLeft = tl,
                    size = sz,
                    cornerRadius = cr,
                    style = Stroke(width = 2.5.dp.toPx()),
                )

                // Native Compose horizontal swipe & tap cues matching the real HorizontalPager and targets
                if (!reduceMotion && step.cue == CoachMarkCue.SWIPE_HAND) {
                    val handCx = animRect.center.x + handPhase * 42.dp.toPx()
                    val handCy = animRect.center.y

                    drawLine(
                        color = AmmaSkyBlue.copy(alpha = 0.65f * overlayAlpha),
                        start = Offset(animRect.center.x - 52.dp.toPx(), handCy),
                        end = Offset(animRect.center.x + 52.dp.toPx(), handCy),
                        strokeWidth = 4.dp.toPx(),
                        cap = StrokeCap.Round,
                    )

                    val pointerR = 16.dp.toPx()
                    drawCircle(
                        color = Color.White.copy(alpha = 0.96f * overlayAlpha),
                        radius = pointerR,
                        center = Offset(handCx, handCy),
                        style = Fill,
                    )
                    drawCircle(
                        color = AmmaMidnightBlue.copy(alpha = overlayAlpha),
                        radius = pointerR,
                        center = Offset(handCx, handCy),
                        style = Stroke(width = 2.5.dp.toPx()),
                    )
                    val arrow = Path().apply {
                        val lx = handCx - 5.dp.toPx()
                        moveTo(lx + 3.dp.toPx(), handCy - 5.dp.toPx())
                        lineTo(lx - 2.dp.toPx(), handCy)
                        lineTo(lx + 3.dp.toPx(), handCy + 5.dp.toPx())
                        val rx = handCx + 5.dp.toPx()
                        moveTo(rx - 3.dp.toPx(), handCy - 5.dp.toPx())
                        lineTo(rx + 2.dp.toPx(), handCy)
                        lineTo(rx - 3.dp.toPx(), handCy + 5.dp.toPx())
                    }
                    drawPath(
                        path = arrow,
                        color = AmmaMidnightBlue.copy(alpha = overlayAlpha),
                        style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
                    )
                } else if (!reduceMotion && step.interaction == CoachMarkInteraction.TAP) {
                    val rippleR = 12.dp.toPx() + pulsePhase * 18.dp.toPx()
                    drawCircle(
                        color = Color.White.copy(alpha = (1f - pulsePhase) * 0.72f * overlayAlpha),
                        radius = rippleR,
                        center = animRect.center,
                        style = Stroke(width = 2.5.dp.toPx()),
                    )
                }
            }
        }

        if (overlaySize.width > 0 && overlaySize.height > 0) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(horizontal = AmmaSpacing.screen)
                    .offset { IntOffset(0, cardTopPx.roundToInt()) }
                    .onSizeChanged { cardSize = it },
            ) {
                AnimatedContent(
                    targetState = state.currentStep,
                    transitionSpec = {
                        val dur = if (reduceMotion) 0 else 200
                        (fadeIn(tween(dur)) + slideInVertically(tween(dur)) { it / 12 })
                            .togetherWith(fadeOut(tween(if (reduceMotion) 0 else 120)))
                    },
                    label = "coachCardStep",
                ) { idx ->
                    val activeStep = controller.steps.getOrNull(idx) ?: step
                    CoachMarkCard(
                        step = activeStep,
                        stepIndex = idx,
                        totalSteps = controller.steps.size,
                        showGestureSuccess = state.showGestureSuccess,
                        onNext = { if (state.currentStep == state.totalSteps - 1) sfx?.play(id.amma.core.feedback.Cue.FINISH)
                            controller.advance() },
                        onSkip = { controller.skip() },
                    )
                }
            }
        }
    }
}

private fun isPointInsideSpotlight(
    point: Offset,
    shape: CoachMarkShape,
    rect: Rect,
): Boolean =
    when (shape) {
        CoachMarkShape.Circle -> {
            val r = max(rect.width, rect.height) / 2f
            (point - rect.center).getDistance() <= r
        }
        is CoachMarkShape.RoundedRect, CoachMarkShape.Rect -> {
            rect.contains(point)
        }
    }
