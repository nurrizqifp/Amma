package id.amma.feature.island

import id.amma.core.locale.tr

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.VectorConverter
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import id.amma.R
import id.amma.core.designsystem.AmmaBackground
import id.amma.core.designsystem.AmmaIcons
import id.amma.core.designsystem.AmmaInk
import id.amma.core.designsystem.AmmaInkSecondary
import id.amma.core.designsystem.AmmaOutline
import id.amma.core.designsystem.AmmaPrimary
import id.amma.core.designsystem.AmmaPrimaryContainer
import id.amma.core.designsystem.AmmaSuccess
import id.amma.core.designsystem.AmmaSuccessContainer
import id.amma.core.designsystem.AmmaSurface
import id.amma.core.designsystem.AmmaSurfaceSubtle
import id.amma.core.designsystem.AppTopBar
import id.amma.core.designsystem.EaseOutStrong
import id.amma.core.designsystem.PillShape
import id.amma.core.designsystem.SectionCard
import id.amma.core.designsystem.SpringOffset
import id.amma.core.designsystem.SpringPlayful
import id.amma.core.designsystem.TileShape
import id.amma.core.designsystem.WorldSkyColors
import id.amma.core.designsystem.pressScale
import id.amma.core.designsystem.activePulse
import id.amma.core.designsystem.rememberReduceMotion
import id.amma.feature.onboarding.GuideStepContent
import id.amma.feature.onboarding.NuriStepGuideCard
import kotlin.math.roundToInt
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun IslandScreen(
    uiState: IslandUiState,
    onToggleDecor: (Int) -> Unit,
    onToggleCrown: () -> Unit,
    onDismissGuide: () -> Unit,
    onLockedTap: (Int) -> Unit,
    onBack: (() -> Unit)? = null,
) {
    var showNuriRoom by remember { mutableStateOf(false) }
    var petCount by remember { mutableIntStateOf(0) }
    var showSparkleBurst by remember { mutableStateOf(false) }
    var isDropTargetActive by remember { mutableStateOf(false) }
    var targetRect by remember { mutableStateOf(Rect.Zero) }
    val bounce = remember { Animatable(0f) }
    val reduceMotion = rememberReduceMotion()
    val sfx = id.amma.core.feedback.LocalFeedback.current
    val haptic = LocalHapticFeedback.current

    LaunchedEffect(petCount, reduceMotion) {
        if (reduceMotion) { bounce.snapTo(0f); showSparkleBurst = false }
        else if (petCount > 0) {
            showSparkleBurst = true
            bounce.animateTo(-14f, tween(120, easing = EaseOutStrong))
            bounce.animateTo(0f, SpringPlayful)
            delay(500)
            showSparkleBurst = false
        }
    }

    val stageScale by animateFloatAsState(
        targetValue = if (isDropTargetActive && !reduceMotion) 1.03f else 1f,
        animationSpec = SpringPlayful,
        label = "islandTargetScale",
    )
    val stageBorderColor by animateColorAsState(
        targetValue = if (isDropTargetActive) AmmaSuccess else AmmaOutline,
        animationSpec = tween(160),
        label = "islandTargetBorder",
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(WorldSkyColors[uiState.viewedWorld], AmmaBackground)))
    ) {
        AppTopBar(
            title = tr("Pulauku"),
            subtitle = "${uiState.completedCount}/37",
            onBack = onBack,
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            // Segmented control directly below Top Bar so Bottom Navigation stays unambiguous
            SectionCard(modifier = Modifier.fillMaxWidth(), shape = PillShape) {
                Row(modifier = Modifier.fillMaxWidth().padding(4.dp)) {
                    listOf(false to tr("Pulau"), true to "Nuri").forEach { (isNuriTab, title) ->
                        val selected = showNuriRoom == isNuriTab
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .pressScale { showNuriRoom = isNuriTab },
                            shape = PillShape,
                            color = if (selected) AmmaPrimary else Color.Transparent,
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = title,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = if (selected) Color.White else AmmaInkSecondary,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(vertical = 10.dp),
                                )
                            }
                        }
                    }
                }
            }

            if (!uiState.seenIslandGuide) {
                NuriStepGuideCard(
                    steps = listOf(
                        GuideStepContent(
                            title = tr("Hias Pulauku!"),
                            message = tr("Seret hiasan ke pulau, atau ketuk Nuri biar melompat senang!"),
                        ),
                    ),
                    visible = true,
                    onDismissOrFinish = onDismissGuide,
                )
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .onGloballyPositioned { targetRect = it.boundsInRoot() },
                contentAlignment = Alignment.Center,
            ) {
                SectionCard(
                    modifier = Modifier
                        .widthIn(max = 320.dp)
                        .fillMaxWidth()
                        .aspectRatio(1f)
                        .scale(stageScale),
                    borderColor = stageBorderColor,
                ) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        if (showNuriRoom) {
                            val nuriArt = when {
                                uiState.hasCrown -> R.drawable.royal
                                petCount > 0 -> R.drawable.happy
                                else -> R.drawable.rabbit
                            }
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(Brush.verticalGradient(listOf(WorldSkyColors[uiState.viewedWorld], AmmaSurface))),
                                contentAlignment = Alignment.Center,
                            ) {
                                id.amma.feature.onboarding.NuriAvatar(
                                    pose = nuriArt,
                                    contentDescription = tr("Nuri"),
                                    modifier = Modifier
                                        .fillMaxSize(0.84f)
                                        .graphicsLayer { translationY = bounce.value.dp.toPx() }
                                        .activePulse(!showSparkleBurst)
                                        .pointerInput(Unit) {
                                            detectDragGestures(onDragEnd = {
                                                petCount++
                                                sfx?.play(id.amma.core.feedback.Cue.POP)
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            }) { ch, _ -> ch.consume() }
                                        }
                                        .pressScale { petCount++ },
                                )
                            }
                        } else {
                            val islandArt = listOf(
                                R.drawable.base,
                                R.drawable.flowers,
                                R.drawable.fountain,
                                R.drawable.both,
                            )[uiState.decorMask.coerceIn(0, 3)]

                            Image(
                                painter = painterResource(islandArt),
                                contentDescription = tr("Pulauku"),
                                modifier = Modifier
                                    .fillMaxSize()
                                    .graphicsLayer { translationY = bounce.value.dp.toPx() },
                                contentScale = ContentScale.Crop,
                            )
                        }

                        androidx.compose.animation.AnimatedVisibility(
                            visible = showSparkleBurst,
                            enter = fadeIn(tween(120)) + scaleIn(initialScale = 0.7f, animationSpec = SpringPlayful),
                            exit = fadeOut(tween(220)),
                            modifier = Modifier.align(Alignment.TopEnd).padding(14.dp),
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = AmmaSuccessContainer,
                            ) {
                                Icon(
                                    imageVector = AmmaIcons.Sparkle,
                                    contentDescription = null,
                                    tint = AmmaSuccess,
                                    modifier = Modifier.padding(8.dp).size(18.dp),
                                )
                            }
                        }
                    }
                }
            }

            if (!showNuriRoom) {
                Row(
                    modifier = Modifier.fillMaxWidth().zIndex(2f),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    DraggableDecorCard(
                        title = tr("Bunga"),
                        drawableRes = R.drawable.plant,
                        requiredSurahs = 1,
                        completedSurahs = uiState.completedCount,
                        isEquipped = (uiState.decorMask and 1) != 0,
                        targetRect = targetRect,
                        onHoverChange = { isDropTargetActive = it },
                        onToggle = {
                            onToggleDecor(0)
                            petCount++
                            sfx?.play(id.amma.core.feedback.Cue.COLLECT)
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        },
                        onLockedTap = { onLockedTap(1) },
                        modifier = Modifier.weight(1f),
                    )
                    DraggableDecorCard(
                        title = tr("Air Mancur"),
                        drawableRes = R.drawable.water,
                        requiredSurahs = 2,
                        completedSurahs = uiState.completedCount,
                        isEquipped = (uiState.decorMask and 2) != 0,
                        targetRect = targetRect,
                        onHoverChange = { isDropTargetActive = it },
                        onToggle = {
                            onToggleDecor(1)
                            petCount++
                            sfx?.play(id.amma.core.feedback.Cue.COLLECT)
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        },
                        onLockedTap = { onLockedTap(2) },
                        modifier = Modifier.weight(1f),
                    )
                }
            } else {
                DraggableDecorCard(
                    title = tr("Mahkota"),
                    drawableRes = R.drawable.crown,
                    requiredSurahs = 1,
                    completedSurahs = uiState.completedCount,
                    isEquipped = uiState.hasCrown,
                    targetRect = targetRect,
                    onHoverChange = { isDropTargetActive = it },
                    onToggle = {
                        onToggleCrown()
                        petCount++
                        sfx?.play(id.amma.core.feedback.Cue.COLLECT)
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    },
                    onLockedTap = { onLockedTap(1) },
                    modifier = Modifier.fillMaxWidth().zIndex(2f),
                )
            }
        }
    }
}

@Composable
private fun DraggableDecorCard(
    title: String,
    drawableRes: Int,
    requiredSurahs: Int,
    completedSurahs: Int,
    isEquipped: Boolean,
    targetRect: Rect,
    onHoverChange: (Boolean) -> Unit,
    onToggle: () -> Unit,
    onLockedTap: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val unlocked = completedSurahs >= requiredSurahs
    val latestUnlocked by rememberUpdatedState(unlocked)
    val latestTargetRect by rememberUpdatedState(targetRect)
    val latestOnToggle by rememberUpdatedState(onToggle)
    val scope = rememberCoroutineScope()
    val sfx = id.amma.core.feedback.LocalFeedback.current
    val haptic = LocalHapticFeedback.current
    val dragOffset = remember { Animatable(Offset.Zero, Offset.VectorConverter) }
    var cardOrigin by remember { mutableStateOf(Offset.Zero) }
    var isDragging by remember { mutableStateOf(false) }

    val scale by animateFloatAsState(
        targetValue = if (isDragging) 1.07f else 1f,
        animationSpec = SpringPlayful,
        label = "decorDragScale",
    )

    SectionCard(
        modifier = modifier
            .zIndex(if (isDragging) 10f else 1f)
            .onGloballyPositioned {
                if (!isDragging && dragOffset.value == Offset.Zero) {
                    cardOrigin = it.boundsInRoot().center
                }
            }
            .offset { IntOffset(dragOffset.value.x.roundToInt(), dragOffset.value.y.roundToInt()) }
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .pointerInput(title) {
                detectDragGestures(
                    onDragStart = {
                        if (!latestUnlocked) return@detectDragGestures
                        isDragging = true
                        sfx?.play(id.amma.core.feedback.Cue.PICKUP)
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    },
                    onDragCancel = {
                        isDragging = false
                        onHoverChange(false)
                        scope.launch { dragOffset.animateTo(Offset.Zero, SpringOffset) }
                    },
                    onDragEnd = {
                        if (!isDragging) return@detectDragGestures
                        val droppedInside = latestTargetRect.contains(cardOrigin + dragOffset.value)
                        isDragging = false
                        onHoverChange(false)
                        if (droppedInside) latestOnToggle()
                        scope.launch { dragOffset.animateTo(Offset.Zero, SpringOffset) }
                    },
                ) { change, delta ->
                    if (!latestUnlocked) return@detectDragGestures
                    change.consume()
                    val next = dragOffset.value + delta
                    scope.launch { dragOffset.snapTo(next) }
                    onHoverChange(latestTargetRect.contains(cardOrigin + next))
                }
            },
        containerColor = when {
            !unlocked -> AmmaSurfaceSubtle
            isEquipped -> AmmaSuccessContainer.copy(alpha = 0.7f)
            else -> AmmaSurface
        },
        borderColor = when {
            !unlocked -> AmmaOutline
            isEquipped -> AmmaSuccess
            else -> AmmaPrimary.copy(alpha = 0.3f)
        },
        onClick = { if (unlocked) onToggle() else onLockedTap() },
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Image(
                painter = painterResource(drawableRes),
                contentDescription = title,
                modifier = Modifier
                    .size(62.dp)
                    .clip(TileShape)
                    .alpha(if (unlocked) 1f else 0.45f),
                contentScale = ContentScale.Crop,
            )

            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = AmmaInk,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
            )

            Surface(
                shape = PillShape,
                color = when {
                    !unlocked -> AmmaOutline.copy(alpha = 0.6f)
                    isEquipped -> AmmaSuccess
                    else -> AmmaPrimaryContainer
                },
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Icon(
                        imageVector = when {
                            !unlocked -> AmmaIcons.Lock
                            isEquipped -> AmmaIcons.Check
                            else -> AmmaIcons.Sparkle
                        },
                        contentDescription = if (!unlocked) tr("{0} surah", requiredSurahs) else if (isEquipped) tr("Terpasang") else tr("Pasang"),
                        tint = when {
                            !unlocked -> AmmaInkSecondary
                            isEquipped -> Color.White
                            else -> AmmaPrimary
                        },
                        modifier = Modifier.size(12.dp),
                    )
                    if (!unlocked) Text(tr("{0} surah", requiredSurahs), style = MaterialTheme.typography.labelSmall, color = AmmaInkSecondary)
                }
            }
        }
    }
}
