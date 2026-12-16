package id.amma

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.VectorConverter
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.random.Random
import kotlinx.coroutines.launch

data class ClozeQuestion(
    val verseIndex: Int,
    val words: List<String>,
    val blankIndex: Int,
    val correctWord: String,
    val options: List<String>,
    val translation: String,
)

fun buildSurahClozeQuestions(
    surahs: List<SurahInfo>,
    surahIndex: Int,
    roundSeed: Int,
    choiceCount: Int = 4,
): List<ClozeQuestion> {
    val surah = surahs[surahIndex]
    val surahWordsByVerse = surah.verses.map { verse ->
        verse.text.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
    }
    val wordFreq = mutableMapOf<String, Int>()
    surahWordsByVerse.forEach { words ->
        words.forEach { w -> wordFreq[w] = (wordFreq[w] ?: 0) + 1 }
    }
    val allSurahWords = surahWordsByVerse.flatten().distinct()

    return surah.verses.mapIndexed { vIdx, verse ->
        val words = surahWordsByVerse[vIdx].ifEmpty { listOf(verse.text.trim()) }
        val blankIdx = when {
            words.size <= 1 -> 0
            roundSeed > 0 -> (vIdx + roundSeed) % words.size
            else -> {
                val longIndices = words.indices.filter { words[it].length >= 3 }
                val pool = longIndices.ifEmpty { words.indices.toList() }
                val minFreq = pool.minOf { wordFreq[words[it]] ?: 1 }
                val rarest = pool.filter { (wordFreq[words[it]] ?: 1) == minFreq }
                rarest[vIdx % rarest.size]
            }
        }
        val correctWord = words[blankIdx]

        val distractors = mutableListOf<String>()
        allSurahWords
            .filter { it != correctWord }
            .sortedBy { abs(it.length - correctWord.length) }
            .forEach { candidate ->
                if (distractors.size < 3 && candidate !in distractors) {
                    distractors.add(candidate)
                }
            }

        var distance = 1
        while (distractors.size < 3 && distance < surahs.size) {
            for (delta in listOf(distance, -distance)) {
                val neighborIdx = surahIndex + delta
                if (neighborIdx in surahs.indices) {
                    for (v in surahs[neighborIdx].verses) {
                        val nWords = v.text.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
                        for (w in nWords.sortedBy { abs(it.length - correctWord.length) }) {
                            if (w != correctWord && w !in distractors) {
                                distractors.add(w)
                                if (distractors.size >= 3) break
                            }
                        }
                        if (distractors.size >= 3) break
                    }
                }
                if (distractors.size >= 3) break
            }
            distance++
        }

        val rng = Random(surahIndex * 1009 + vIdx * 37 + roundSeed * 131)
        val optionCount = choiceCount.coerceIn(2, 4)
        val options = (listOf(correctWord) + distractors.take(optionCount - 1)).shuffled(rng)

        ClozeQuestion(
            verseIndex = vIdx,
            words = words,
            blankIndex = blankIdx,
            correctWord = correctWord,
            options = options,
            translation = verse.translation,
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ClozeScreen(
    appState: AmmaAppState,
    surahIndex: Int,
    startVerse: Int = 0,
) {
    val surah = appState.surahs[surahIndex]
    val ageGroup = appState.ageGroup
    val haptic = LocalHapticFeedback.current

    var roundSeed by remember(surahIndex) { mutableIntStateOf(0) }
    val questions = remember(surahIndex, roundSeed, ageGroup) {
        buildSurahClozeQuestions(appState.surahs, surahIndex, roundSeed, ageGroup.clozeChoices)
    }

    var currentVerseIdx by remember(surahIndex, roundSeed) {
        mutableIntStateOf(startVerse.coerceIn(0, (surah.totalVerses - 1).coerceAtLeast(0)))
    }
    var solvedVerses by remember(surahIndex, roundSeed) { mutableStateOf(emptySet<Int>()) }
    var showAllCompleted by remember(surahIndex, roundSeed) { mutableStateOf(false) }
    var wrongShake by remember(surahIndex, currentVerseIdx, roundSeed) { mutableIntStateOf(0) }
    var wrongOptionIdx by remember(surahIndex, currentVerseIdx, roundSeed) { mutableStateOf<Int?>(null) }
    var showClueTranslation by remember(surahIndex, currentVerseIdx, roundSeed, ageGroup) {
        mutableStateOf(questions.getOrNull(currentVerseIdx)?.words?.size == 1 || ageGroup.showClozeHintByDefault)
    }

    var dropTargetRect by remember { mutableStateOf(Rect.Zero) }
    var isHoveringDropTarget by remember { mutableStateOf(false) }

    val stripListState = rememberLazyListState()
    LaunchedEffect(currentVerseIdx) {
        stripListState.animateScrollToItem(currentVerseIdx.coerceIn(0, (surah.totalVerses - 1).coerceAtLeast(0)))
    }

    val question = questions[currentVerseIdx]
    val isCurrentSolved = currentVerseIdx in solvedVerses
    val allSolved = solvedVerses.size >= surah.totalVerses

    fun selectAnswer(optionIndex: Int, word: String) {
        if (isCurrentSolved) return
        if (word == question.correctWord) {
            wrongOptionIdx = null
            solvedVerses = solvedVerses + currentVerseIdx
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        } else {
            wrongOptionIdx = optionIndex
            wrongShake++
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        }
    }

    fun goNextVerse() {
        appState.audio.stop()
        val nextUnsolved = (currentVerseIdx + 1 until surah.totalVerses).firstOrNull { it !in solvedVerses }
            ?: (0 until surah.totalVerses).firstOrNull { it !in solvedVerses }
        if (nextUnsolved != null) {
            currentVerseIdx = nextUnsolved
        } else {
            showAllCompleted = true
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(SurahHeroTints[surahIndex], AmmaBackground)))
    ) {
        AppTopBar(
            title = surah.transliteration,
            subtitle = "Rumpang · ${solvedVerses.size}/${surah.totalVerses}",
            onBack = { appState.popBack() },
        )

        if (showAllCompleted) {
            // Completion State
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                SectionCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Surface(shape = PillShape, color = AmmaSuccessContainer) {
                            Text(
                                text = "${surah.totalVerses}/${surah.totalVerses} ayat",
                                style = MaterialTheme.typography.labelLarge,
                                color = AmmaSuccess,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                            )
                        }
                        Image(
                            painter = painterResource(covers[surahIndex]),
                            contentDescription = surah.transliteration,
                            modifier = Modifier.size(136.dp).clip(CardShape),
                        )
                        Text(
                            text = "${surah.transliteration} Lengkap!",
                            style = MaterialTheme.typography.titleLarge,
                            color = AmmaInk,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            }

            Surface(modifier = Modifier.fillMaxWidth(), color = AmmaSurface, shadowElevation = 4.dp) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    SecondaryButton(
                        label = "Ulangi",
                        onClick = {
                            roundSeed++
                            showAllCompleted = false
                        },
                        modifier = Modifier.weight(0.9f),
                        leadingIcon = AmmaIcons.Refresh,
                    )
                    PrimaryButton(
                        label = "Kembali",
                        onClick = { appState.popBack() },
                        modifier = Modifier.weight(1.1f),
                    )
                }
            }
        } else {
            // Progress Bar + Verse Selector Strip
            Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                LinearProgressIndicator(
                    progress = { solvedVerses.size.toFloat() / surah.totalVerses.coerceAtLeast(1).toFloat() },
                    modifier = Modifier.fillMaxWidth().height(6.dp).clip(PillShape),
                    color = AmmaSuccess,
                    trackColor = AmmaInk.copy(alpha = 0.14f),
                )

                LazyRow(
                    state = stripListState,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    contentPadding = PaddingValues(horizontal = 2.dp),
                ) {
                    items(surah.totalVerses) { v ->
                        val isSelected = v == currentVerseIdx
                        val isSolved = v in solvedVerses
                        Surface(
                            modifier = Modifier
                                .heightIn(min = 42.dp)
                                .pressScale {
                                    appState.audio.stop()
                                    currentVerseIdx = v
                                },
                            shape = PillShape,
                            color = when {
                                isSolved -> AmmaSuccessContainer
                                isSelected -> AmmaPrimary
                                else -> AmmaSurface
                            },
                            border = BorderStroke(
                                width = if (isSelected && isSolved) 1.5.dp else 1.dp,
                                color = when {
                                    isSelected && isSolved -> AmmaSuccess
                                    isSelected -> AmmaPrimary
                                    isSolved -> AmmaSuccess.copy(alpha = 0.4f)
                                    else -> AmmaOutline
                                },
                            ),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                if (isSolved) {
                                    Icon(
                                        imageVector = AmmaIcons.Check,
                                        contentDescription = null,
                                        tint = AmmaSuccess,
                                        modifier = Modifier.size(12.dp),
                                    )
                                }
                                Text(
                                    text = "${v + 1}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = when {
                                        isSolved -> AmmaSuccess
                                        isSelected -> Color.White
                                        else -> AmmaInkSecondary
                                    },
                                )
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(8.dp))

            // Non-scrolling Interactive Area (allows seamless vertical drag-and-drop!)
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                if (!appState.seenClozeGuide) {
                    NuriStepGuideCard(
                        steps = listOf(
                            GuideStepContent(
                                title = "Dengar Dulu Yuk",
                                message = "Ketuk ikon suara untuk mendengar bacaan ayat ini.",
                            ),
                            GuideStepContent(
                                title = "Lengkapi Kata Kosong",
                                message = "Seret atau ketuk kata Arab di bawah ke kotak kosong!",
                            ),
                        ),
                        visible = true,
                        onDismissOrFinish = { appState.markGuideSeen("guide_cloze") },
                    )
                }

                // Drop Target Wrapper (measured unscaled!)
                val cardScale by animateFloatAsState(
                    targetValue = if (isHoveringDropTarget) 1.02f else 1f,
                    animationSpec = SpringPlayful,
                    label = "clozeCardScale",
                )
                val cardBorderColor by animateColorAsState(
                    targetValue = when {
                        isCurrentSolved || isHoveringDropTarget -> AmmaSuccess
                        else -> AmmaOutline
                    },
                    animationSpec = tween(160),
                    label = "clozeCardBorder",
                )

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .onGloballyPositioned { dropTargetRect = it.boundsInRoot() },
                    contentAlignment = Alignment.Center,
                ) {
                    SectionCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .scale(cardScale)
                            .pointerInput(currentVerseIdx, isCurrentSolved) {
                                var dx = 0f
                                detectHorizontalDragGestures(
                                    onDragStart = { dx = 0f },
                                    onDragEnd = {
                                        if (isCurrentSolved && dx < -46.dp.toPx()) {
                                            goNextVerse()
                                        }
                                    },
                                ) { change, drag ->
                                    change.consume()
                                    dx += drag
                                }
                            },
                        borderColor = cardBorderColor,
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            // Card header: Ayat chip + Arti toggle + Audio play
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Surface(
                                    shape = PillShape,
                                    color = if (isCurrentSolved) AmmaSuccessContainer else AmmaPrimaryContainer,
                                ) {
                                    Text(
                                        text = "Ayat ${currentVerseIdx + 1}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (isCurrentSolved) AmmaSuccess else AmmaPrimary,
                                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.dp),
                                    )
                                }

                                Spacer(Modifier.weight(1f))

                                Surface(
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .pressScale { showClueTranslation = !showClueTranslation },
                                    shape = PillShape,
                                    color = if (showClueTranslation) AmmaPrimaryContainer else AmmaSurfaceSubtle,
                                ) {
                                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)) {
                                        Text(
                                            text = "Arti",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = if (showClueTranslation) AmmaPrimary else AmmaInkSecondary,
                                        )
                                    }
                                }

                                val isPlaying = appState.audio.isVerseActive(surahIndex, currentVerseIdx) &&
                                    appState.audio.isPlaying
                                Surface(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .pressScale {
                                            appState.audio.toggleVerse(surahIndex, currentVerseIdx, surah.totalVerses)
                                        },
                                    shape = CircleShape,
                                    color = if (isPlaying) AmmaSuccess else AmmaPrimaryContainer,
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = if (isPlaying) AmmaIcons.Pause else AmmaIcons.VolumeUp,
                                            contentDescription = "Dengar ayat ${currentVerseIdx + 1}",
                                            tint = if (isPlaying) Color.White else AmmaPrimary,
                                            modifier = Modifier.size(20.dp),
                                        )
                                    }
                                }
                            }

                            // RTL FlowRow Verse Display with Blank Slot
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(max = 185.dp)
                                    .verticalScroll(rememberScrollState()),
                                contentAlignment = Alignment.Center,
                            ) {
                                AnimatedContent(
                                    targetState = currentVerseIdx,
                                    transitionSpec = {
                                        (fadeIn(tween(180, easing = EaseOutStrong)) +
                                            scaleIn(initialScale = 0.98f, animationSpec = tween(180, easing = EaseOutStrong)))
                                            .togetherWith(fadeOut(tween(120, easing = EaseOutStrong)))
                                    },
                                    label = "clozeVerseSwap",
                                ) { vIdx ->
                                    val q = questions[vIdx]
                                    val solvedHere = vIdx in solvedVerses
                                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                        FlowRow(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                                            verticalArrangement = Arrangement.spacedBy(10.dp),
                                        ) {
                                            q.words.forEachIndexed { wIdx, word ->
                                                if (wIdx == q.blankIndex) {
                                                    val slotBg by animateColorAsState(
                                                        targetValue = when {
                                                            solvedHere || isHoveringDropTarget -> AmmaSuccessContainer
                                                            else -> AmmaPrimaryContainer
                                                        },
                                                        animationSpec = tween(180),
                                                        label = "slotBg",
                                                    )
                                                    val slotBorder by animateColorAsState(
                                                        targetValue = when {
                                                            solvedHere || isHoveringDropTarget -> AmmaSuccess
                                                            else -> AmmaPrimary
                                                        },
                                                        animationSpec = tween(180),
                                                        label = "slotBorder",
                                                    )
                                                    Surface(
                                                        shape = TileShape,
                                                        color = slotBg,
                                                        border = BorderStroke(1.5.dp, slotBorder),
                                                        modifier = Modifier.widthIn(min = 84.dp),
                                                    ) {
                                                        Text(
                                                            text = if (solvedHere) q.correctWord else "  ···  ",
                                                            fontFamily = AmiriFont,
                                                            fontSize = 27.sp,
                                                            lineHeight = 42.sp,
                                                            color = if (solvedHere) AmmaSuccess else AmmaPrimary,
                                                            textAlign = TextAlign.Center,
                                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp),
                                                        )
                                                    }
                                                } else {
                                                    Text(
                                                        text = word,
                                                        fontFamily = AmiriFont,
                                                        fontSize = 28.sp,
                                                        lineHeight = 44.sp,
                                                        color = AmmaInk,
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            if (showClueTranslation) {
                                Text(
                                    text = question.translation,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = AmmaInkSecondary,
                                    textAlign = TextAlign.Center,
                                    maxLines = 3,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }

                // 2x2 Draggable & Tappable Word Options
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .zIndex(2f)
                        .shakeOnError(wrongShake),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    question.options.chunked(2).forEachIndexed { rowIdx, rowOptions ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            rowOptions.forEachIndexed { colIdx, word ->
                                val optIdx = rowIdx * 2 + colIdx
                                key(currentVerseIdx, roundSeed, optIdx) {
                                    DraggableWordChip(
                                        word = word,
                                        isCorrectSolved = isCurrentSolved && word == question.correctWord,
                                        isWrongMarked = wrongOptionIdx == optIdx,
                                        enabled = !isCurrentSolved,
                                        targetRect = dropTargetRect,
                                        snapMultiplier = ageGroup.snapMultiplier,
                                        chipMinHeightDp = if (ageGroup == AgeGroup.KECIL) 72 else 64,
                                        chipFontSp = if (ageGroup == AgeGroup.KECIL) 26 else 24,
                                        onHoverChange = { isHoveringDropTarget = it },
                                        onChoose = { selectAnswer(optIdx, word) },
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(4.dp))
            }

            // Bottom Action Bar (Max 1 button here when solved)
            if (isCurrentSolved) {
                Surface(modifier = Modifier.fillMaxWidth(), color = AmmaSurface, shadowElevation = 4.dp) {
                    PrimaryButton(
                        label = if (allSolved) "Selesai" else "Berikutnya",
                        onClick = { goNextVerse() },
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
                        trailingIcon = if (allSolved) AmmaIcons.Check else AmmaIcons.ChevronRight,
                    )
                }
            }
        }
    }
}

@Composable
private fun DraggableWordChip(
    word: String,
    isCorrectSolved: Boolean,
    isWrongMarked: Boolean,
    enabled: Boolean,
    targetRect: Rect,
    snapMultiplier: Float,
    chipMinHeightDp: Int,
    chipFontSp: Int,
    onHoverChange: (Boolean) -> Unit,
    onChoose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val latestEnabled by rememberUpdatedState(enabled)
    val latestTargetRect by rememberUpdatedState(targetRect.inflate(26f * snapMultiplier))
    val latestOnHoverChange by rememberUpdatedState(onHoverChange)
    val latestOnChoose by rememberUpdatedState(onChoose)
    val scope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current

    val dragOffset = remember { Animatable(Offset.Zero, Offset.VectorConverter) }
    var chipOrigin by remember { mutableStateOf(Offset.Zero) }
    var isDragging by remember { mutableStateOf(false) }

    val scale by animateFloatAsState(
        targetValue = if (isDragging) 1.07f else 1f,
        animationSpec = SpringPlayful,
        label = "wordChipScale",
    )

    val bg = when {
        isCorrectSolved -> AmmaSuccessContainer
        isWrongMarked -> AmmaErrorContainer
        else -> AmmaSurface
    }
    val border = when {
        isCorrectSolved -> AmmaSuccess
        isWrongMarked -> AmmaError
        isDragging -> AmmaPrimary
        else -> AmmaOutline
    }

    SectionCard(
        modifier = modifier
            .zIndex(if (isDragging) 10f else 1f)
            .onGloballyPositioned {
                if (!isDragging && dragOffset.value == Offset.Zero) {
                    chipOrigin = it.boundsInRoot().center
                }
            }
            .offset { IntOffset(dragOffset.value.x.roundToInt(), dragOffset.value.y.roundToInt()) }
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .pointerInput(word) {
                detectDragGestures(
                    onDragStart = {
                        if (!latestEnabled) return@detectDragGestures
                        isDragging = true
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    },
                    onDragCancel = {
                        isDragging = false
                        latestOnHoverChange(false)
                        scope.launch { dragOffset.animateTo(Offset.Zero, SpringOffset) }
                    },
                    onDragEnd = {
                        if (!isDragging) return@detectDragGestures
                        val droppedOnCard = latestTargetRect.contains(chipOrigin + dragOffset.value)
                        isDragging = false
                        latestOnHoverChange(false)
                        if (droppedOnCard) latestOnChoose()
                        scope.launch { dragOffset.animateTo(Offset.Zero, SpringOffset) }
                    },
                ) { change, delta ->
                    if (!latestEnabled) return@detectDragGestures
                    change.consume()
                    val next = dragOffset.value + delta
                    scope.launch { dragOffset.snapTo(next) }
                    latestOnHoverChange(latestTargetRect.contains(chipOrigin + next))
                }
            },
        containerColor = bg,
        borderColor = border,
        onClick = { if (enabled) onChoose() },
    ) {
        Box(
            modifier = Modifier.fillMaxWidth().heightIn(min = chipMinHeightDp.dp).padding(horizontal = 10.dp, vertical = 10.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = word,
                fontFamily = AmiriFont,
                fontSize = chipFontSp.sp,
                lineHeight = (chipFontSp + 12).sp,
                color = if (isCorrectSolved) AmmaSuccess else if (isWrongMarked) AmmaError else AmmaInk,
                textAlign = TextAlign.Center,
                style = androidx.compose.ui.text.TextStyle(textDirection = TextDirection.Rtl),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
