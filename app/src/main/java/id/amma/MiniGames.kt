package id.amma

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt
import kotlinx.coroutines.delay

private val tokenArtLevels = setOf(0, 1, 7, 18, 20, 28, 30, 33)

@Composable
fun ExploreStepContent(
    surahIndex: Int,
    onCompleted: () -> Unit,
) {
    val quest = quests[surahIndex]
    val instructionHelper = when (quest.mode) {
        "drag" -> "Seret ikon ke lingkaran sasaran (atau ketuk ikon lalu ketuk sasaran)"
        "up" -> "Seret ke atas menuju lingkaran sasaran (atau ketuk untuk memindahkan)"
        "slide" -> "Geser ikon ke kanan menuju lingkaran sasaran"
        "pair" -> "Pindahkan kedua benda ke lingkaran sasaran"
        "shake" -> "Geser ikon ke kiri dan ke kanan, atau ketuk kedua arah"
        "find" -> "Ketuk benda yang dicari di dalam kotak"
        "order" -> "Ketuk ketiga kartu secara berurutan dari 1 sampai 3"
        "tap" -> "Ketuk gambar di bawah sebanyak 3 kali"
        "match" -> "Buka dan pasangkan 3 pasang kartu yang sama"
        else -> "Selesaikan tantangan eksplorasi"
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        SectionCard(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = quest.hint,
                    style = MaterialTheme.typography.titleLarge,
                    color = AmmaInk,
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = instructionHelper,
                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp),
                    color = AmmaInkSecondary,
                    textAlign = TextAlign.Center,
                )
            }
        }

        when (quest.mode) {
            "match" -> MemoryGame(surahIndex = surahIndex, onFinish = onCompleted)
            "find", "order", "tap" -> PickGame(surahIndex = surahIndex, onFinish = onCompleted)
            else -> DragGame(surahIndex = surahIndex, onFinish = onCompleted)
        }
    }
}

@Composable
private fun DragGame(
    surahIndex: Int,
    onFinish: () -> Unit,
) {
    val quest = quests[surahIndex]
    val mode = quest.mode
    val haptic = LocalHapticFeedback.current
    val density = LocalDensity.current

    var placed by remember(surahIndex) { mutableStateOf(setOf<Int>()) }
    var selectedTapItem by remember(surahIndex) { mutableStateOf<Int?>(null) }
    var feedback by remember(surahIndex) { mutableStateOf<Pair<String, Boolean>?>(null) }

    // For "shake" mode, persist left & right reach across separate drag attempts
    var reachedLeft by remember(surahIndex) { mutableStateOf(false) }
    var reachedRight by remember(surahIndex) { mutableStateOf(false) }
    var shakeDone by remember(surahIndex) { mutableStateOf(false) }

    val requiredCount = if (mode == "pair") 2 else 1
    val isComplete = if (mode == "shake") shakeDone else placed.size >= requiredCount

    LaunchedEffect(isComplete) {
        if (isComplete) {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            feedback = "Hebat! Eksplorasi selesai." to true
            delay(480)
            onFinish()
        }
    }

    LaunchedEffect(reachedLeft, reachedRight) {
        if (mode == "shake" && reachedLeft && reachedRight && !shakeDone) {
            shakeDone = true
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        SectionCard(modifier = Modifier.fillMaxWidth()) {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(290.dp)
                    .padding(10.dp),
            ) {
                val arenaW = constraints.maxWidth.toFloat()
                val arenaH = constraints.maxHeight.toFloat()
                val boxSizePx = with(density) { 74.dp.toPx() }
                val snapRadiusPx = with(density) { 74.dp.toPx() }
                val shakeThresholdPx = with(density) { 36.dp.toPx() }

                Image(
                    painter = painterResource(lands[world(surahIndex)]),
                    contentDescription = null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(205.dp)
                        .align(Alignment.Center)
                        .clip(TileShape),
                    contentScale = ContentScale.Crop,
                )

                val endNorm = when (mode) {
                    "up" -> Offset(0.5f, 0.20f)
                    "slide" -> Offset(0.80f, 0.50f)
                    else -> Offset(0.5f, 0.36f)
                }

                if (mode != "shake") {
                    val targetCenter = Offset(arenaW * endNorm.x, arenaH * endNorm.y)
                    val targetFilled = isComplete

                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawCircle(
                            color = if (targetFilled) AmmaSuccess else AmmaPrimary,
                            radius = 40.dp.toPx(),
                            center = targetCenter,
                            style = Stroke(
                                width = 3.dp.toPx(),
                                pathEffect = if (targetFilled) null else PathEffect.dashPathEffect(floatArrayOf(12f, 10f)),
                            ),
                        )
                    }

                    Surface(
                        modifier = Modifier
                            .offset(
                                x = maxWidth * endNorm.x - 37.dp,
                                y = maxHeight * endNorm.y - 37.dp,
                            )
                            .size(74.dp)
                            .clip(CircleShape)
                            .clickable {
                                val sel = selectedTapItem
                                if (sel != null && sel !in placed) {
                                    placed = placed + sel
                                    selectedTapItem = null
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    feedback = if (mode == "pair" && placed.size < 2) {
                                        "1 dari 2 terpasang! Pindahkan satu lagi." to true
                                    } else {
                                        "Berhasil dipindahkan!" to true
                                    }
                                } else if (!isComplete) {
                                    feedback = "Seret benda ke lingkaran ini (atau ketuk benda dulu)" to false
                                }
                            },
                        shape = CircleShape,
                        color = if (targetFilled) AmmaSuccessContainer else AmmaSurface.copy(alpha = 0.94f),
                        border = BorderStroke(
                            2.dp,
                            if (targetFilled) AmmaSuccess else if (selectedTapItem != null) AmmaPrimary else AmmaOutline,
                        ),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(text = quest.icons[1], fontSize = 34.sp)
                            if (mode == "pair") {
                                Surface(
                                    modifier = Modifier.align(Alignment.BottomEnd),
                                    shape = PillShape,
                                    color = if (targetFilled) AmmaSuccess else AmmaPrimary,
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
                    // Shake left/right targets
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .align(Alignment.TopCenter)
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Surface(
                            modifier = Modifier
                                .clip(PillShape)
                                .clickable { reachedLeft = true },
                            shape = PillShape,
                            color = if (reachedLeft) AmmaSuccessContainer else AmmaSurface,
                            border = BorderStroke(1.5.dp, if (reachedLeft) AmmaSuccess else AmmaOutline),
                        ) {
                            Text(
                                text = if (reachedLeft) "✓ Kiri" else "← Geser Kiri",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (reachedLeft) AmmaSuccess else AmmaInk,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            )
                        }
                        Surface(
                            modifier = Modifier
                                .clip(PillShape)
                                .clickable { reachedRight = true },
                            shape = PillShape,
                            color = if (reachedRight) AmmaSuccessContainer else AmmaSurface,
                            border = BorderStroke(1.5.dp, if (reachedRight) AmmaSuccess else AmmaOutline),
                        ) {
                            Text(
                                text = if (reachedRight) "Kanan ✓" else "Geser Kanan →",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (reachedRight) AmmaSuccess else AmmaInk,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            )
                        }
                    }
                }

                val draggableIndices = if (mode == "pair") listOf(0, 2) else listOf(0)
                draggableIndices.forEach { itemIdx ->
                    if (itemIdx !in placed && !shakeDone) {
                        key(itemIdx) {
                            val startNorm = when (mode) {
                                "slide" -> Offset(0.20f, 0.50f)
                                "shake" -> Offset(0.50f, 0.55f)
                                "pair" -> Offset(if (itemIdx == 0) 0.22f else 0.78f, 0.80f)
                                else -> Offset(0.50f, 0.80f)
                            }
                            var dragOffset by remember { mutableStateOf(Offset.Zero) }
                            var isDragging by remember { mutableStateOf(false) }
                            val scale by animateFloatAsState(
                                targetValue = if (isDragging || selectedTapItem == itemIdx) 1.08f else 1f,
                                animationSpec = spring(),
                                label = "dragScale",
                            )

                            val baseCenterX = startNorm.x * arenaW
                            val baseCenterY = startNorm.y * arenaH
                            val currentCenterX = (baseCenterX + dragOffset.x).coerceIn(boxSizePx / 2, arenaW - boxSizePx / 2)
                            val currentCenterY = (baseCenterY + dragOffset.y).coerceIn(boxSizePx / 2, arenaH - boxSizePx / 2)

                            Surface(
                                modifier = Modifier
                                    .offset {
                                        IntOffset(
                                            (currentCenterX - boxSizePx / 2).roundToInt(),
                                            (currentCenterY - boxSizePx / 2).roundToInt(),
                                        )
                                    }
                                    .size(74.dp)
                                    .scale(scale)
                                    .pointerInput(arenaW, arenaH) {
                                        detectDragGestures(
                                            onDragStart = {
                                                isDragging = true
                                                selectedTapItem = null
                                            },
                                            onDragCancel = {
                                                isDragging = false
                                                dragOffset = Offset.Zero
                                            },
                                            onDragEnd = {
                                                isDragging = false
                                                if (mode != "shake") {
                                                    val targetX = endNorm.x * arenaW
                                                    val targetY = endNorm.y * arenaH
                                                    val dist = Offset(currentCenterX - targetX, currentCenterY - targetY).getDistance()
                                                    if (dist < snapRadiusPx) {
                                                        placed = placed + itemIdx
                                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                        if (mode == "pair" && placed.size < 2) {
                                                            feedback = "1 terpasang! Sekarang pindahkan yang satunya." to true
                                                        }
                                                    } else {
                                                        feedback = "Dekatkan ke lingkaran sasaran" to false
                                                    }
                                                } else if (!(reachedLeft && reachedRight)) {
                                                    feedback = when {
                                                        !reachedLeft -> "Sekarang geser ke kiri juga" to false
                                                        !reachedRight -> "Sekarang geser ke kanan juga" to false
                                                        else -> null
                                                    }
                                                }
                                                dragOffset = Offset.Zero
                                            },
                                        ) { change, delta ->
                                            change.consume()
                                            dragOffset += delta
                                            if (mode == "shake") {
                                                if (dragOffset.x < -shakeThresholdPx) reachedLeft = true
                                                if (dragOffset.x > shakeThresholdPx) reachedRight = true
                                            }
                                        }
                                    }
                                    .clickable {
                                        if (mode == "shake") {
                                            if (!reachedLeft) reachedLeft = true else reachedRight = true
                                        } else {
                                            selectedTapItem = if (selectedTapItem == itemIdx) null else itemIdx
                                            feedback = if (selectedTapItem != null) {
                                                "Sekarang ketuk lingkaran sasaran" to false
                                            } else null
                                        }
                                    },
                                shape = CircleShape,
                                color = AmmaPrimaryContainer,
                                border = BorderStroke(
                                    2.5.dp,
                                    if (selectedTapItem == itemIdx || isDragging) AmmaPrimary else Color.White,
                                ),
                                shadowElevation = if (isDragging) 8.dp else 4.dp,
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    if (itemIdx == 0 && surahIndex in tokenArtLevels) {
                                        Image(
                                            painter = painterResource(tokens[surahIndex]),
                                            contentDescription = quest.icons[itemIdx],
                                            modifier = Modifier.size(54.dp),
                                        )
                                    } else {
                                        Text(text = quest.icons[itemIdx], fontSize = 34.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        val currentFeedback = feedback
        if (currentFeedback != null) {
            InlineFeedbackBanner(
                message = currentFeedback.first,
                isSuccess = currentFeedback.second,
            )
        }
    }
}

@Composable
private fun PickGame(
    surahIndex: Int,
    onFinish: () -> Unit,
) {
    val quest = quests[surahIndex]
    val mode = quest.mode
    val haptic = LocalHapticFeedback.current

    var step by remember(surahIndex) { mutableIntStateOf(0) }
    var solved by remember(surahIndex) { mutableStateOf(false) }
    var feedback by remember(surahIndex) { mutableStateOf<Pair<String, Boolean>?>(null) }

    val gridItems = remember(surahIndex) {
        when (mode) {
            "find" -> listOf(0, 1, 1, 2, 2, 1, 1, 2, 1).shuffled()
            "order" -> listOf(0, 1, 2).shuffled()
            else -> listOf(0)
        }
    }

    LaunchedEffect(solved) {
        if (solved) {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            feedback = "Tepat sekali! Melanjutkan ke makna surah..." to true
            delay(480)
            onFinish()
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(126.dp)
                .clip(CardShape)
                .background(WorldSkyColors[world(surahIndex)]),
            contentAlignment = Alignment.Center,
        ) {
            Image(
                painter = painterResource(lands[world(surahIndex)]),
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
            )
            Image(
                painter = painterResource(tokens[surahIndex]),
                contentDescription = null,
                modifier = Modifier.size(68.dp),
            )
        }

        if (mode == "order") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                for (slot in 0 until 3) {
                    val filled = slot < step
                    SectionCard(
                        modifier = Modifier.weight(1f),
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
                                text = if (filled) quest.icons[slot] else "?",
                                fontSize = 24.sp,
                            )
                        }
                    }
                }
            }
        }

        when (mode) {
            "tap" -> {
                val scale by animateFloatAsState(
                    targetValue = if (step > 0 && !solved) 1.04f else 1f,
                    animationSpec = spring(),
                    label = "tapScale",
                )
                SectionCard(
                    modifier = Modifier
                        .size(164.dp)
                        .scale(scale),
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
                        if (surahIndex in tokenArtLevels) {
                            Image(
                                painter = painterResource(tokens[surahIndex]),
                                contentDescription = quest.hint,
                                modifier = Modifier.size(84.dp),
                            )
                        } else {
                            Text(text = quest.icons[0], fontSize = 56.sp)
                        }
                    }
                }
                Text(
                    text = "Ketukan: $step / 3",
                    style = MaterialTheme.typography.titleMedium,
                    color = if (solved) AmmaSuccess else AmmaPrimary,
                )
            }
            "find" -> {
                repeat(3) { row ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        gridItems.drop(row * 3).take(3).forEach { iconIdx ->
                            val isTarget = iconIdx == 0
                            SectionCard(
                                modifier = Modifier.weight(1f).aspectRatio(1.1f),
                                containerColor = if (solved && isTarget) AmmaSuccessContainer else AmmaSurface,
                                borderColor = if (solved && isTarget) AmmaSuccess else AmmaOutline,
                                onClick = {
                                    if (!solved) {
                                        if (isTarget) {
                                            solved = true
                                        } else {
                                            feedback = "Belum ketemu, cari benda yang dimaksud petunjuk" to false
                                        }
                                    }
                                },
                            ) {
                                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                    if (isTarget && surahIndex in tokenArtLevels) {
                                        Image(
                                            painter = painterResource(tokens[surahIndex]),
                                            contentDescription = quest.icons[0],
                                            modifier = Modifier.size(52.dp),
                                        )
                                    } else {
                                        Text(text = quest.icons[iconIdx], fontSize = 34.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            }
            else -> {
                // "order" mode: 3 cards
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
                                        feedback = null
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        if (step == 3) solved = true
                                    } else {
                                        feedback = "Urutan belum tepat, pilih langkah ke-${step + 1}" to false
                                    }
                                }
                            },
                        ) {
                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                if (iconIdx == 0 && surahIndex in tokenArtLevels) {
                                    Image(
                                        painter = painterResource(tokens[surahIndex]),
                                        contentDescription = quest.icons[0],
                                        modifier = Modifier.size(54.dp),
                                    )
                                } else {
                                    Text(text = quest.icons[iconIdx], fontSize = 36.sp)
                                }
                            }
                        }
                    }
                }
            }
        }

        val currentFeedback = feedback
        if (currentFeedback != null) {
            InlineFeedbackBanner(
                message = currentFeedback.first,
                isSuccess = currentFeedback.second,
            )
        }
    }
}

@Composable
private fun MemoryGame(
    surahIndex: Int,
    onFinish: () -> Unit,
) {
    val quest = quests[surahIndex]
    val haptic = LocalHapticFeedback.current
    val icons = remember(surahIndex) {
        (quest.icons + listOf("🌻", "🍃", "🌈")).distinct().take(3)
    }
    val cards = remember(surahIndex) { (icons + icons).shuffled() }
    var opened by remember(surahIndex) { mutableStateOf(listOf<Int>()) }
    var matched by remember(surahIndex) { mutableStateOf(setOf<Int>()) }

    LaunchedEffect(opened) {
        if (opened.size == 2) {
            delay(500)
            if (cards[opened[0]] == cards[opened[1]]) {
                matched = matched + opened
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            }
            opened = emptyList()
            if (matched.size == 6) {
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
                text = "Pasangan ditemukan: ${matched.size / 2} / 3",
                style = MaterialTheme.typography.labelMedium,
                color = AmmaPrimary,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
            )
        }

        repeat(2) { r ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                repeat(3) { col ->
                    val k = r * 3 + col
                    val isMatched = k in matched
                    val isFlipped = isMatched || k in opened
                    val bg = when {
                        isMatched -> AmmaSuccessContainer
                        isFlipped -> AmmaSurface
                        else -> AmmaPrimary
                    }
                    val border = when {
                        isMatched -> AmmaSuccess
                        isFlipped -> AmmaPrimary
                        else -> AmmaPrimaryDark
                    }

                    SectionCard(
                        modifier = Modifier.weight(1f).aspectRatio(0.85f),
                        containerColor = bg,
                        borderColor = border,
                        onClick = {
                            if (!isFlipped && opened.size < 2) {
                                opened = opened + k
                            }
                        },
                    ) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            if (isFlipped) {
                                Text(text = cards[k], fontSize = 34.sp)
                            } else {
                                Icon(
                                    imageVector = AmmaIcons.Sparkle,
                                    contentDescription = "Kartu tertutup",
                                    tint = Color.White.copy(alpha = 0.9f),
                                    modifier = Modifier.size(28.dp),
                                )
                            }
                        }
                    }
                }
            }
        }

        if (matched.size == 6) {
            InlineFeedbackBanner(
                message = "Semua pasangan ditemukan!",
                isSuccess = true,
            )
        }
    }
}
