package id.amma.feature.gameplay

import id.amma.core.locale.tr

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.VectorConverter
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.amma.core.designsystem.AmiriFont
import id.amma.core.designsystem.AmmaIcons
import id.amma.core.designsystem.AmmaInk
import id.amma.core.designsystem.AmmaInkSecondary
import id.amma.core.designsystem.AmmaOutline
import id.amma.core.designsystem.AmmaPrimary
import id.amma.core.designsystem.AmmaPrimaryContainer
import id.amma.core.designsystem.AmmaPrimaryDark
import id.amma.core.designsystem.AmmaSuccess
import id.amma.core.designsystem.AmmaSuccessContainer
import id.amma.core.designsystem.AmmaSurface
import id.amma.core.designsystem.AmmaSurfaceSubtle
import id.amma.core.designsystem.CardShape
import id.amma.core.designsystem.EaseOutStrong
import id.amma.core.designsystem.PillShape
import id.amma.core.designsystem.SectionCard
import id.amma.core.designsystem.SpringOffset
import id.amma.core.designsystem.SpringPlayful
import id.amma.core.designsystem.TileShape
import id.amma.core.designsystem.WorldSkyColors
import id.amma.core.designsystem.pressScale
import id.amma.core.designsystem.rememberReduceMotion
import id.amma.core.designsystem.shakeOnError
import id.amma.data.local.WorldCatalogDataSource
import id.amma.domain.model.AgeGroup
import id.amma.domain.model.GameplayType
import id.amma.feature.onboarding.GuideStepContent
import id.amma.feature.onboarding.NuriStepGuideCard
import kotlin.math.roundToInt
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
private fun QuestGlyph(text: String, fontSize: TextUnit) {
    val isArabic = text.any { it in '\u0600'..'\u06FF' }
    if (isArabic) {
        Text(
            text = text,
            fontFamily = AmiriFont,
            fontSize = fontSize,
            color = AmmaPrimary,
            textAlign = TextAlign.Center,
        )
    } else {
        Text(text = text, fontSize = fontSize)
    }
}

@Composable
fun ExploreStepContent(
    surahIndex: Int,
    ageGroup: AgeGroup = AgeGroup.TUMBUH,
    showGuide: Boolean = false,
    onGuideDismiss: () -> Unit = {},
    onCompleted: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val catalogItem = WorldCatalogDataSource.surahCatalog[surahIndex]
    val quest = catalogItem.quest

    Column(
        modifier = modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (showGuide) {
            val guideBody = when (quest.gameplayType) {
                GameplayType.FIND -> tr("Cari lalu ketuk gambar yang diminta Nuri di kotak bawah!")
                GameplayType.MATCH -> tr("Ketuk dua kartu untuk mencari pasangan yang sama!")
                GameplayType.ORDER -> tr("Ketuk gambar dari nomor 1, 2, lalu 3 secara berurutan.")
                GameplayType.TAP -> tr("Ketuk gambar besarnya 3 kali!")
                GameplayType.SHAKE -> tr("Geser ke kiri dan kanan sampai dua sisi menyala!")
                GameplayType.DRAG, GameplayType.UP, GameplayType.PAIR, GameplayType.SLIDE ->
                    tr("Seret gambar langsung ke lingkaran target, atau ketuk juga boleh!")
            }
            NuriStepGuideCard(
                steps = listOf(GuideStepContent(title = tr("Cara Main"), message = guideBody)),
                visible = true,
                onDismissOrFinish = onGuideDismiss,
            )
        }

        SectionCard(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = quest.hint,
                style = MaterialTheme.typography.titleLarge,
                color = AmmaInk,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
            )
        }

        when (quest.gameplayType) {
            GameplayType.MATCH -> MemoryGame(surahIndex = surahIndex, ageGroup = ageGroup, onFinish = onCompleted)
            GameplayType.FIND, GameplayType.ORDER, GameplayType.TAP ->
                PickGame(surahIndex = surahIndex, ageGroup = ageGroup, onFinish = onCompleted)
            GameplayType.DRAG, GameplayType.UP, GameplayType.PAIR, GameplayType.SHAKE, GameplayType.SLIDE ->
                DragGame(surahIndex = surahIndex, ageGroup = ageGroup, onFinish = onCompleted, modifier = Modifier.weight(1f))
        }
    }
}

@Composable
private fun DragGame(
    surahIndex: Int,
    ageGroup: AgeGroup,
    onFinish: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val catalogItem = WorldCatalogDataSource.surahCatalog[surahIndex]
    val quest = catalogItem.quest
    val mode = quest.gameplayType
    val sfx = id.amma.core.feedback.LocalFeedback.current
    val haptic = LocalHapticFeedback.current
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()
    val reduceMotion = rememberReduceMotion()

    var placed by remember(surahIndex) { mutableStateOf(setOf<Int>()) }
    var selectedTapItem by remember(surahIndex) { mutableStateOf<Int?>(null) }
    var activeDraggingItem by remember(surahIndex) { mutableStateOf<Int?>(null) }
    var isHoveringTarget by remember(surahIndex) { mutableStateOf(false) }

    var reachedLeft by remember(surahIndex) { mutableStateOf(false) }
    var reachedRight by remember(surahIndex) { mutableStateOf(false) }
    var shakeDone by remember(surahIndex) { mutableStateOf(false) }

    val requiredCount = if (mode == GameplayType.PAIR) 2 else 1
    val isComplete = if (mode == GameplayType.SHAKE) shakeDone else placed.size >= requiredCount

    LaunchedEffect(isComplete) {
        if (isComplete) {
            if (mode == GameplayType.SHAKE) sfx?.play(id.amma.core.feedback.Cue.CORRECT)
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            delay(420)
            onFinish()
        }
    }

    LaunchedEffect(reachedLeft, reachedRight) {
        if (mode == GameplayType.SHAKE && reachedLeft && reachedRight && !shakeDone) {
            shakeDone = true
        }
    }

    LaunchedEffect(isHoveringTarget) {
        if (isHoveringTarget) {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        }
    }

    val guideProgress = if (!reduceMotion && activeDraggingItem == null && !isComplete && mode != GameplayType.SHAKE) {
        val transition = rememberInfiniteTransition(label = "dragGuide")
        transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(1400, easing = LinearEasing),
                repeatMode = RepeatMode.Restart,
            ),
            label = "guideDot",
        ).value
    } else {
        0f
    }

    SectionCard(modifier = modifier.fillMaxWidth()) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxSize()
                .padding(10.dp),
        ) {
            val arenaW = constraints.maxWidth.toFloat()
            val arenaH = constraints.maxHeight.toFloat()
            val boxSizeDp = ageGroup.dragItemDp.dp
            val boxSizePx = with(density) { boxSizeDp.toPx() }
            val snapRadiusPx = with(density) { (88f * ageGroup.snapMultiplier).dp.toPx() }
            val shakeThresholdPx = with(density) { 38.dp.toPx() }

            Image(
                painter = painterResource(WorldCatalogDataSource.worlds[catalogItem.worldIndex].landResId),
                contentDescription = null,
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(.78f)
                    .align(Alignment.Center)
                    .clip(TileShape),
                contentScale = ContentScale.Crop,
            )

            val endNorm = when (mode) {
                GameplayType.UP -> Offset(0.5f, 0.19f)
                GameplayType.SLIDE -> Offset(0.80f, 0.50f)
                else -> Offset(0.5f, 0.34f)
            }
            val targetCenter = Offset(arenaW * endNorm.x, arenaH * endNorm.y)

            if (mode != GameplayType.SHAKE) {
                val targetScale by animateFloatAsState(
                    targetValue = when {
                        isComplete -> 1.1f
                        isHoveringTarget -> 1.14f
                        else -> 1f
                    },
                    animationSpec = if (reduceMotion) tween(0) else SpringPlayful,
                    label = "targetScale",
                )
                val targetBorderColor by animateColorAsState(
                    targetValue = if (isComplete || isHoveringTarget) AmmaSuccess else AmmaPrimary,
                    animationSpec = tween(160),
                    label = "targetBorder",
                )

                val draggableIndices = if (mode == GameplayType.PAIR) listOf(0, 2) else listOf(0)
                val guideSourceIdx = draggableIndices.firstOrNull { it !in placed }
                if (guideSourceIdx != null && activeDraggingItem == null && !isComplete && !reduceMotion) {
                    val guideStartNorm = when (mode) {
                        GameplayType.SLIDE -> Offset(0.20f, 0.50f)
                        GameplayType.PAIR -> Offset(if (guideSourceIdx == 0) 0.22f else 0.78f, 0.80f)
                        else -> Offset(0.50f, 0.80f)
                    }
                    val startPx = Offset(arenaW * guideStartNorm.x, arenaH * guideStartNorm.y)
                    val dotPos = Offset(
                        startPx.x + (targetCenter.x - startPx.x) * guideProgress,
                        startPx.y + (targetCenter.y - startPx.y) * guideProgress,
                    )
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawLine(
                            color = AmmaPrimary.copy(alpha = 0.28f),
                            start = startPx,
                            end = targetCenter,
                            strokeWidth = 2.5.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f)),
                        )
                        drawCircle(
                            color = AmmaPrimary.copy(alpha = (1f - guideProgress) * 0.7f),
                            radius = 6.dp.toPx(),
                            center = dotPos,
                        )
                    }
                }

                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawCircle(
                        color = targetBorderColor,
                        radius = 42.dp.toPx() * targetScale,
                        center = targetCenter,
                        style = Stroke(
                            width = if (isHoveringTarget || isComplete) 3.5.dp.toPx() else 2.5.dp.toPx(),
                            pathEffect = if (isComplete || isHoveringTarget) null else PathEffect.dashPathEffect(floatArrayOf(12f, 10f)),
                        ),
                    )
                }

                Surface(
                    modifier = Modifier
                        .offset(
                            x = maxWidth * endNorm.x - boxSizeDp / 2,
                            y = maxHeight * endNorm.y - boxSizeDp / 2,
                        )
                        .size(boxSizeDp)
                        .scale(targetScale)
                        .clip(CircleShape)
                        .clickable {
                            val sel = selectedTapItem
                            if (sel != null && sel !in placed) {
                                placed = placed + sel
                                selectedTapItem = null
                                sfx?.play(id.amma.core.feedback.Cue.DROP)
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            }
                        },
                    shape = CircleShape,
                    color = if (isComplete || isHoveringTarget) AmmaSuccessContainer else AmmaSurface.copy(alpha = 0.95f),
                    border = BorderStroke(
                        width = if (isHoveringTarget || isComplete) 2.5.dp else 1.5.dp,
                        color = when {
                            isComplete || isHoveringTarget -> AmmaSuccess
                            selectedTapItem != null -> AmmaPrimary
                            else -> AmmaOutline
                        },
                    ),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        if (mode == GameplayType.PAIR && surahIndex == 31) {
                            Image(
                                painter = painterResource(catalogItem.tokenResId),
                                contentDescription = quest.icons[1],
                                modifier = Modifier.size(54.dp),
                                contentScale = ContentScale.Fit,
                            )
                        } else {
                            QuestGlyph(text = quest.icons[1], fontSize = 34.sp)
                        }
                        if (mode == GameplayType.PAIR) {
                            Surface(
                                modifier = Modifier.align(Alignment.BottomEnd),
                                shape = PillShape,
                                color = if (isComplete) AmmaSuccess else AmmaPrimary,
                            ) {
                                Text(
                                    text = "${placed.size}/2",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                )
                            }
                        }
                    }
                }
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.TopCenter)
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    val leftScale by animateFloatAsState(
                        targetValue = if (reachedLeft) 1.06f else 1f,
                        animationSpec = if (reduceMotion) tween(0) else SpringPlayful,
                        label = "leftPill",
                    )
                    val rightScale by animateFloatAsState(
                        targetValue = if (reachedRight) 1.06f else 1f,
                        animationSpec = if (reduceMotion) tween(0) else SpringPlayful,
                        label = "rightPill",
                    )
                    Surface(
                        modifier = Modifier.scale(leftScale).pressScale { reachedLeft = true },
                        shape = PillShape,
                        color = if (reachedLeft) AmmaSuccessContainer else AmmaSurface,
                        border = BorderStroke(1.5.dp, if (reachedLeft) AmmaSuccess else AmmaOutline),
                    ) {
                        Text(
                            text = if (reachedLeft) tr("✓ Kiri") else tr("← Kiri"),
                            style = MaterialTheme.typography.labelMedium,
                            color = if (reachedLeft) AmmaSuccess else AmmaInk,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                        )
                    }
                    Surface(
                        modifier = Modifier.scale(rightScale).pressScale { reachedRight = true },
                        shape = PillShape,
                        color = if (reachedRight) AmmaSuccessContainer else AmmaSurface,
                        border = BorderStroke(1.5.dp, if (reachedRight) AmmaSuccess else AmmaOutline),
                    ) {
                        Text(
                            text = if (reachedRight) tr("Kanan ✓") else tr("Kanan →"),
                            style = MaterialTheme.typography.labelMedium,
                            color = if (reachedRight) AmmaSuccess else AmmaInk,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                        )
                    }
                }
            }

            val draggableIndices = if (mode == GameplayType.PAIR) listOf(0, 2) else listOf(0)
            draggableIndices.forEach { itemIdx ->
                if (itemIdx !in placed && !shakeDone) {
                    key(itemIdx) {
                        val startNorm = when (mode) {
                            GameplayType.SLIDE -> Offset(0.20f, 0.50f)
                            GameplayType.SHAKE -> Offset(0.50f, 0.56f)
                            GameplayType.PAIR -> Offset(if (itemIdx == 0) 0.22f else 0.78f, 0.80f)
                            else -> Offset(0.50f, 0.80f)
                        }
                        val baseCenter = Offset(startNorm.x * arenaW, startNorm.y * arenaH)
                        val dragOffset = remember(surahIndex, itemIdx) {
                            Animatable(Offset.Zero, Offset.VectorConverter)
                        }
                        val isDragging = activeDraggingItem == itemIdx

                        val itemScale by animateFloatAsState(
                            targetValue = if (isDragging || selectedTapItem == itemIdx) 1.1f else 1f,
                            animationSpec = if (reduceMotion) tween(0) else SpringPlayful,
                            label = "dragItemScale",
                        )

                        val liveCenter = baseCenter + dragOffset.value
                        val tiltDeg = if (mode == GameplayType.SHAKE && isDragging) {
                            (dragOffset.value.x / 18f).coerceIn(-12f, 12f)
                        } else {
                            0f
                        }

                        Surface(
                            modifier = Modifier
                                .offset {
                                    IntOffset(
                                        (liveCenter.x - boxSizePx / 2).roundToInt(),
                                        (liveCenter.y - boxSizePx / 2).roundToInt(),
                                    )
                                }
                                .size(boxSizeDp)
                                .graphicsLayer {
                                    scaleX = itemScale
                                    scaleY = itemScale
                                    rotationZ = tiltDeg
                                }
                                .pointerInput(arenaW, arenaH, mode) {
                                    detectDragGestures(
                                        onDragStart = {
                                            activeDraggingItem = itemIdx
                                            selectedTapItem = null
                                            sfx?.play(id.amma.core.feedback.Cue.PICKUP)
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        },
                                        onDragCancel = {
                                            activeDraggingItem = null
                                            isHoveringTarget = false
                                            scope.launch { if(reduceMotion) dragOffset.snapTo(Offset.Zero) else dragOffset.animateTo(Offset.Zero, SpringOffset) }
                                        },
                                        onDragEnd = {
                                            val finalCenter = baseCenter + dragOffset.value
                                            activeDraggingItem = null
                                            isHoveringTarget = false
                                            if (mode != GameplayType.SHAKE) {
                                                val dist = (finalCenter - targetCenter).getDistance()
                                                if (dist < snapRadiusPx) {
                                                    scope.launch {
                                                        if(reduceMotion) dragOffset.snapTo(targetCenter - baseCenter) else dragOffset.animateTo(targetCenter - baseCenter, SpringOffset)
                                                    }
                                                    placed = placed + itemIdx
                                                    sfx?.play(id.amma.core.feedback.Cue.DROP)
                                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                } else {
                                                    sfx?.play(id.amma.core.feedback.Cue.RETRY)
                                                    scope.launch { if(reduceMotion) dragOffset.snapTo(Offset.Zero) else dragOffset.animateTo(Offset.Zero, SpringOffset) }
                                                }
                                            } else {
                                                scope.launch { if(reduceMotion) dragOffset.snapTo(Offset.Zero) else dragOffset.animateTo(Offset.Zero, SpringOffset) }
                                            }
                                        },
                                    ) { change, delta ->
                                        change.consume()
                                        val minX = boxSizePx / 2 - baseCenter.x
                                        val maxX = arenaW - boxSizePx / 2 - baseCenter.x
                                        val minY = boxSizePx / 2 - baseCenter.y
                                        val maxY = arenaH - boxSizePx / 2 - baseCenter.y
                                        val next = Offset(
                                            (dragOffset.value.x + delta.x).coerceIn(minX, maxX),
                                            (dragOffset.value.y + delta.y).coerceIn(minY, maxY),
                                        )
                                        scope.launch { dragOffset.snapTo(next) }
                                        if (mode == GameplayType.SHAKE) {
                                            if (next.x < -shakeThresholdPx) reachedLeft = true
                                            if (next.x > shakeThresholdPx) reachedRight = true
                                        } else {
                                            val currentPos = baseCenter + next
                                            isHoveringTarget = (currentPos - targetCenter).getDistance() < snapRadiusPx
                                        }
                                    }
                                }
                                .clickable {
                                    if (mode == GameplayType.SHAKE) {
                                        if (!reachedLeft) reachedLeft = true else reachedRight = true
                                    } else {
                                        selectedTapItem = if (selectedTapItem == itemIdx) null else itemIdx
                                    }
                                },
                            shape = CircleShape,
                            color = AmmaPrimaryContainer,
                            border = BorderStroke(
                                width = 2.5.dp,
                                color = if (isDragging || selectedTapItem == itemIdx) AmmaPrimary else Color.White,
                            ),
                            shadowElevation = if (isDragging) 10.dp else 4.dp,
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                if (itemIdx == 0 && !(mode == GameplayType.PAIR && surahIndex == 31)) {
                                    Image(
                                        painter = painterResource(catalogItem.tokenResId),
                                        contentDescription = quest.icons[itemIdx],
                                        modifier = Modifier.size(54.dp),
                                        contentScale = ContentScale.Fit,
                                    )
                                } else {
                                    QuestGlyph(text = quest.icons[itemIdx], fontSize = 34.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PickGame(
    surahIndex: Int,
    ageGroup: AgeGroup,
    onFinish: () -> Unit,
) {
    val reduceMotion = rememberReduceMotion()
    val catalogItem = WorldCatalogDataSource.surahCatalog[surahIndex]
    val quest = catalogItem.quest
    val mode = quest.gameplayType
    val sfx = id.amma.core.feedback.LocalFeedback.current
    val haptic = LocalHapticFeedback.current

    var step by remember(surahIndex) { mutableIntStateOf(0) }
    var solved by remember(surahIndex) { mutableStateOf(false) }
    var errorShakeCount by remember(surahIndex) { mutableIntStateOf(0) }

    val findCols = ageGroup.findGridCols
    val findRows = ageGroup.findGridRows
    val gridItems = remember(surahIndex, ageGroup) {
        when (mode) {
            GameplayType.FIND -> {
                val total = findCols * findRows
                val distractors = List((total - 1).coerceAtLeast(1)) { i -> if (i % 2 == 0) 1 else 2 }
                (listOf(0) + distractors).shuffled()
            }
            GameplayType.ORDER -> listOf(0, 1, 2).shuffled()
            else -> listOf(0)
        }
    }

    LaunchedEffect(solved) {
        if (solved) {
            sfx?.play(id.amma.core.feedback.Cue.CORRECT)
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            delay(400)
            onFinish()
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth().shakeOnError(errorShakeCount),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(120.dp)
                .clip(CardShape)
                .background(WorldSkyColors[catalogItem.worldIndex]),
            contentAlignment = Alignment.Center,
        ) {
            Image(
                painter = painterResource(WorldCatalogDataSource.worlds[catalogItem.worldIndex].landResId),
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
            )
            Image(
                painter = painterResource(catalogItem.tokenResId),
                contentDescription = null,
                modifier = Modifier.size(66.dp),
                contentScale = ContentScale.Fit,
            )
        }

        if (mode == GameplayType.ORDER) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                for (slot in 0 until 3) {
                    val filled = slot < step
                    val slotScale by animateFloatAsState(
                        targetValue = if (filled) 1.04f else 1f,
                        animationSpec = if (reduceMotion) tween(0) else SpringPlayful,
                        label = "orderSlot$slot",
                    )
                    SectionCard(
                        modifier = Modifier.weight(1f).scale(slotScale),
                        containerColor = if (filled) AmmaSuccessContainer else AmmaSurfaceSubtle,
                        borderColor = if (filled) AmmaSuccess else AmmaOutline,
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text(
                                text = "${slot + 1}",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (filled) AmmaSuccess else AmmaInkSecondary,
                            )
                            Text(
                                text = if (filled) quest.icons[slot] else "·",
                                fontSize = 24.sp,
                            )
                        }
                    }
                }
            }
        }

        when (mode) {
            GameplayType.TAP -> {
                var pulse by remember { mutableStateOf(false) }
                LaunchedEffect(step) {
                    if (step > 0) {
                        pulse = true
                        delay(110)
                        pulse = false
                    }
                }
                val scale by animateFloatAsState(
                    targetValue = if (pulse) 1.1f else 1f,
                    animationSpec = if (reduceMotion) tween(0) else SpringPlayful,
                    label = "tapBounce",
                )
                SectionCard(
                    modifier = Modifier.size(160.dp).scale(scale),
                    containerColor = if (solved) AmmaSuccessContainer else AmmaSurface,
                    borderColor = if (solved) AmmaSuccess else AmmaPrimary,
                    onClick = {
                        if (!solved) {
                            step++
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            if (step >= 3) solved = true
                        }
                    },
                ) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Image(
                            painter = painterResource(catalogItem.tokenResId),
                            contentDescription = quest.hint,
                            modifier = Modifier.size(88.dp),
                            contentScale = ContentScale.Fit,
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    for (dot in 1..3) {
                        val active = step >= dot
                        Box(
                            modifier = Modifier
                                .size(12.dp)
                                .clip(CircleShape)
                                .background(if (active) AmmaSuccess else AmmaOutline),
                        )
                    }
                }
            }
            GameplayType.FIND -> {
                repeat(findRows) { row ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        gridItems.drop(row * findCols).take(findCols).forEach { iconIdx ->
                            val isTarget = iconIdx == 0
                            SectionCard(
                                modifier = Modifier.weight(1f).aspectRatio(1.1f),
                                containerColor = if (solved && isTarget) AmmaSuccessContainer else AmmaSurface,
                                borderColor = if (solved && isTarget) AmmaSuccess else AmmaOutline,
                                onClick = {
                                    if (!solved) {
                                        if (isTarget) solved = true else errorShakeCount++
                                    }
                                },
                            ) {
                                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                    if (isTarget) {
                                        Image(
                                            painter = painterResource(catalogItem.tokenResId),
                                            contentDescription = quest.icons[0],
                                            modifier = Modifier.size(54.dp),
                                            contentScale = ContentScale.Fit,
                                        )
                                    } else {
                                        QuestGlyph(text = quest.icons[iconIdx], fontSize = 34.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            }
            else -> {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    gridItems.forEach { iconIdx ->
                        val alreadyPlaced = iconIdx < step
                        SectionCard(
                            modifier = Modifier.weight(1f).aspectRatio(0.95f),
                            containerColor = if (alreadyPlaced) AmmaSuccessContainer else AmmaSurface,
                            borderColor = if (alreadyPlaced) AmmaSuccess else AmmaOutline,
                            onClick = {
                                if (!solved && !alreadyPlaced) {
                                    if (iconIdx == step) {
                                        step++
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        if (step == 3) solved = true
                                    } else {
                                        errorShakeCount++
                                    }
                                }
                            },
                        ) {
                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                QuestGlyph(text = quest.icons[iconIdx], fontSize = 36.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MemoryGame(
    surahIndex: Int,
    ageGroup: AgeGroup,
    onFinish: () -> Unit,
) {
    val reduceMotion = rememberReduceMotion()
    val catalogItem = WorldCatalogDataSource.surahCatalog[surahIndex]
    val quest = catalogItem.quest
    val sfx = id.amma.core.feedback.LocalFeedback.current
    val haptic = LocalHapticFeedback.current
    val density = LocalDensity.current
    val pairCount = ageGroup.memoryPairs.coerceIn(2, 3)
    val icons = remember(surahIndex, pairCount) {
        (quest.icons + listOf("🌻", "🍃", "🌈")).distinct().take(pairCount)
    }
    val cards = remember(surahIndex, pairCount) { (icons + icons).shuffled() }
    var opened by remember(surahIndex, pairCount) { mutableStateOf(listOf<Int>()) }
    var matched by remember(surahIndex, pairCount) { mutableStateOf(setOf<Int>()) }

    LaunchedEffect(opened) {
        if (opened.size == 2) {
            delay(480)
            if (cards[opened[0]] == cards[opened[1]]) {
                matched = matched + opened
                sfx?.play(id.amma.core.feedback.Cue.MATCH)
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            }
            opened = emptyList()
            if (matched.size == pairCount * 2) {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                delay(350)
                onFinish()
            }
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Surface(shape = PillShape, color = AmmaPrimaryContainer) {
            Text(
                text = "${matched.size / 2} / $pairCount",
                style = MaterialTheme.typography.labelMedium,
                color = AmmaPrimary,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp),
            )
        }

        val cols = if (pairCount == 2) 2 else 3
        repeat(2) { r ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                repeat(cols) { col ->
                    val k = r * cols + col
                    val isMatched = k in matched
                    val isFlipped = isMatched || k in opened
                    val rotationY by animateFloatAsState(
                        targetValue = if (isFlipped) 180f else 0f,
                        animationSpec = tween(if(reduceMotion)0 else 260, easing = EaseOutStrong),
                        label = "cardFlip$k",
                    )
                    val showFront = rotationY > 90f
                    val bg = when {
                        isMatched -> AmmaSuccessContainer
                        showFront -> AmmaSurface
                        else -> AmmaPrimary
                    }
                    val border = when {
                        isMatched -> AmmaSuccess
                        showFront -> AmmaPrimary
                        else -> AmmaPrimaryDark
                    }

                    SectionCard(
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(0.85f)
                            .graphicsLayer {
                                this.rotationY = rotationY
                                cameraDistance = 12f * density.density
                            },
                        containerColor = bg,
                        borderColor = border,
                        onClick = {
                            if (!isFlipped && opened.size < 2) {
                                sfx?.play(id.amma.core.feedback.Cue.FLIP)
                                opened = opened + k
                            }
                        },
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer {
                                    if (showFront) this.rotationY = 180f
                                },
                            contentAlignment = Alignment.Center,
                        ) {
                            if (showFront) {
                                if (cards[k] == quest.icons[0]) {
                                    Image(
                                        painter = painterResource(catalogItem.tokenResId),
                                        contentDescription = cards[k],
                                        modifier = Modifier.size(54.dp),
                                        contentScale = ContentScale.Fit,
                                    )
                                } else {
                                    QuestGlyph(text = cards[k], fontSize = 34.sp)
                                }
                            } else {
                                Icon(
                                    imageVector = AmmaIcons.Sparkle,
                                    contentDescription = tr("Kartu tertutup"),
                                    tint = Color.White.copy(alpha = 0.9f),
                                    modifier = Modifier.size(28.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
