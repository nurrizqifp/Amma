package id.amma

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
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
import kotlin.math.abs
import kotlin.math.min
import kotlin.math.roundToInt

@Composable
fun MissionScreen(appState: AmmaAppState, route: Route.Mission) {
    val surah = appState.surahs[route.surahIndex]

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(SurahHeroTints[route.surahIndex], AmmaBackground)))
    ) {
        AppTopBar(
            title = surah.transliteration,
            subtitle = if (route.standaloneReview) "Murajaah" else null,
            onBack = { appState.stepMissionBackward(route) },
            onClose = if (route.standaloneReview) null else {
                { appState.popBack() }
            },
        )

        if (!route.standaloneReview) {
            StepProgressHeader(
                currentStep = route.step.stepNumber,
                totalSteps = 5,
                stepLabel = route.step.label,
            )
            Spacer(Modifier.height(4.dp))
        }

        AnimatedContent(
            targetState = route.step,
            modifier = Modifier.weight(1f).fillMaxWidth(),
            transitionSpec = {
                (fadeIn(tween(180, easing = EaseOutStrong)) +
                    scaleIn(initialScale = 0.98f, animationSpec = tween(180, easing = EaseOutStrong)))
                    .togetherWith(fadeOut(tween(130, easing = EaseOutStrong)))
            },
            label = "missionStep",
        ) { step ->
            when (step) {
                MissionStep.EXPLORE -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                    ) {
                        ExploreStepContent(
                            surahIndex = route.surahIndex,
                            ageGroup = appState.ageGroup,
                            showGuide = !appState.seenExploreGuide,
                            onGuideDismiss = { appState.markGuideSeen("guide_explore") },
                            onCompleted = { appState.stepMissionForward(route) },
                        )
                    }
                }
                MissionStep.STORY -> {
                    StoryStepContent(
                        appState = appState,
                        surahIndex = route.surahIndex,
                        onNext = { appState.stepMissionForward(route) },
                        modifier = Modifier.fillMaxSize(),
                    )
                }
                MissionStep.LISTEN -> {
                    Column(modifier = Modifier.fillMaxSize()) {
                        ReaderContent(
                            appState = appState,
                            surahIndex = route.surahIndex,
                            modifier = Modifier.weight(1f).fillMaxWidth(),
                        )
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            color = AmmaSurface,
                            shadowElevation = 4.dp,
                        ) {
                            PrimaryButton(
                                label = "Lanjut",
                                onClick = { appState.stepMissionForward(route) },
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
                                trailingIcon = AmmaIcons.ChevronRight,
                            )
                        }
                    }
                }
                MissionStep.SORT -> {
                    SortStepContent(
                        appState = appState,
                        surahIndex = route.surahIndex,
                        onNext = { appState.stepMissionForward(route) },
                        modifier = Modifier.fillMaxSize(),
                    )
                }
                MissionStep.REVIEW -> {
                    ReviewStepContent(
                        appState = appState,
                        surahIndex = route.surahIndex,
                        standalone = route.standaloneReview,
                        onComplete = { appState.stepMissionForward(route) },
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            }
        }
    }
}

@Composable
private fun StoryStepContent(
    appState: AmmaAppState,
    surahIndex: Int,
    onNext: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val surah = appState.surahs[surahIndex]
    val quest = quests[surahIndex]
    val ayahIndex = (quest.ayah - 1).coerceIn(0, surah.totalVerses - 1)
    val verse = surah.verses[ayahIndex]
    val isPlayingAyah = appState.audio.isVerseActive(surahIndex, ayahIndex) && appState.audio.isPlaying

    Column(
        modifier = modifier.pointerInput(onNext) {
            var dx = 0f
            detectHorizontalDragGestures(
                onDragStart = { dx = 0f },
                onDragEnd = { if (dx < -48.dp.toPx()) onNext() },
            ) { change, drag ->
                change.consume()
                dx += drag
            }
        }
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            SectionCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(155.dp)
                            .clip(TileShape)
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
                            modifier = Modifier.size(82.dp),
                        )
                    }

                    Text(
                        text = surah.translation,
                        style = MaterialTheme.typography.titleLarge,
                        color = AmmaInk,
                        textAlign = TextAlign.Center,
                    )
                    Text(
                        text = stories[surahIndex],
                        style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Normal),
                        color = AmmaInk,
                        textAlign = TextAlign.Center,
                    )
                }
            }

            SectionCard(
                modifier = Modifier.fillMaxWidth(),
                containerColor = AmmaSurface,
                borderColor = AmmaPrimary.copy(alpha = 0.28f),
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Surface(shape = PillShape, color = AmmaPrimaryContainer) {
                            Text(
                                text = "Ayat ${ayahIndex + 1}",
                                style = MaterialTheme.typography.labelMedium,
                                color = AmmaPrimary,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                            )
                        }
                        Surface(
                            modifier = Modifier
                                .size(48.dp)
                                .pressScale {
                                    appState.audio.toggleVerse(surahIndex, ayahIndex, surah.totalVerses)
                                },
                            shape = CircleShape,
                            color = if (isPlayingAyah) AmmaSuccess else AmmaPrimaryContainer,
                        ) {
                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = if (isPlayingAyah) AmmaIcons.Pause else AmmaIcons.VolumeUp,
                                    contentDescription = "Putar ayat ${ayahIndex + 1}",
                                    tint = if (isPlayingAyah) Color.White else AmmaPrimary,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                    }

                    ArabText(text = verse.text, fontSizeSp = 30)

                    Text(
                        text = verse.translation,
                        style = MaterialTheme.typography.bodyMedium,
                        color = AmmaInkSecondary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }

        Surface(modifier = Modifier.fillMaxWidth(), color = AmmaSurface, shadowElevation = 4.dp) {
            PrimaryButton(
                label = "Lanjut",
                onClick = onNext,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
                trailingIcon = AmmaIcons.ChevronRight,
            )
        }
    }
}

@Composable
private fun SortStepContent(
    appState: AmmaAppState,
    surahIndex: Int,
    onNext: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val surah = appState.surahs[surahIndex]
    val quest = quests[surahIndex]
    val haptic = LocalHapticFeedback.current
    val count = minOf(appState.ageGroup.sortCount, surah.totalVerses)
    val first = remember(surahIndex, count) {
        (quest.ayah - 1).coerceIn(0, (surah.totalVerses - count).coerceAtLeast(0))
    }
    val shuffledOrder = remember(surahIndex, count) {
        val base = (0 until count).toList()
        if (count <= 1) base
        else base.shuffled().let { if (it == base) base.drop(1) + base.first() else it }
    }

    var nextExpected by remember(surahIndex) { mutableIntStateOf(0) }
    var wrongShakeCount by remember(surahIndex) { mutableIntStateOf(0) }

    val allPlaced = nextExpected >= count

    fun tryChoose(offsetIdx: Int) {
        if (offsetIdx == nextExpected) {
            appState.audio.stop()
            nextExpected++
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        } else {
            wrongShakeCount++
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        }
    }

    Column(modifier = modifier) {
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            SectionCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = "Urutkan Ayat ${first + 1}–${first + count}",
                        style = MaterialTheme.typography.titleMedium,
                        color = AmmaInk,
                    )
                    Surface(
                        shape = PillShape,
                        color = if (allPlaced) AmmaSuccessContainer else AmmaPrimaryContainer,
                    ) {
                        Text(
                            text = if (allPlaced) "Pas ✓" else "$nextExpected/$count",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (allPlaced) AmmaSuccess else AmmaPrimary,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                for (slot in 0 until count) {
                    val isFilled = slot < nextExpected
                    val isCurrentSlot = slot == nextExpected
                    SectionCard(
                        modifier = Modifier.fillMaxWidth(),
                        containerColor = when {
                            isFilled -> AmmaSuccessContainer.copy(alpha = 0.7f)
                            isCurrentSlot -> AmmaPrimaryContainer.copy(alpha = 0.55f)
                            else -> AmmaSurfaceSubtle
                        },
                        borderColor = when {
                            isFilled -> AmmaSuccess
                            isCurrentSlot -> AmmaPrimary
                            else -> AmmaOutline
                        },
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Surface(
                                    shape = PillShape,
                                    color = if (isFilled) AmmaSuccess else if (isCurrentSlot) AmmaPrimary else AmmaOutline,
                                ) {
                                    Text(
                                        text = "Ayat ${first + slot + 1}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isFilled || isCurrentSlot) Color.White else AmmaInkSecondary,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                                    )
                                }
                                if (isFilled) {
                                    Icon(
                                        imageVector = AmmaIcons.Check,
                                        contentDescription = null,
                                        tint = AmmaSuccess,
                                        modifier = Modifier.size(16.dp),
                                    )
                                }
                            }
                            if (isFilled) {
                                ArabText(text = surah.verses[first + slot].text, fontSizeSp = 26)
                            }
                        }
                    }
                }
            }

            if (!allPlaced) {
                Column(
                    modifier = Modifier.fillMaxWidth().shakeOnError(wrongShakeCount),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    shuffledOrder.filter { it >= nextExpected }.forEach { offsetIdx ->
                        val verseIdx = first + offsetIdx
                        val isPlaying = appState.audio.isVerseActive(surahIndex, verseIdx) && appState.audio.isPlaying
                        var dragY by remember(verseIdx) { mutableFloatStateOf(0f) }

                        SectionCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .offset { IntOffset(0, dragY.roundToInt()) }
                                .pointerInput(nextExpected) {
                                    detectVerticalDragGestures(
                                        onDragCancel = { dragY = 0f },
                                        onDragEnd = {
                                            if (dragY < -44.dp.toPx()) {
                                                tryChoose(offsetIdx)
                                            }
                                            dragY = 0f
                                        },
                                    ) { change, delta ->
                                        change.consume()
                                        dragY = min(0f, dragY + delta)
                                    }
                                },
                            onClick = { tryChoose(offsetIdx) },
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Surface(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .pressScale {
                                            appState.audio.toggleVerse(surahIndex, verseIdx, surah.totalVerses)
                                        },
                                    shape = CircleShape,
                                    color = if (isPlaying) AmmaSuccess else AmmaPrimaryContainer,
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = if (isPlaying) AmmaIcons.Pause else AmmaIcons.Play,
                                            contentDescription = "Putar cuplikan",
                                            tint = if (isPlaying) Color.White else AmmaPrimary,
                                            modifier = Modifier.size(18.dp),
                                        )
                                    }
                                }

                                Box(modifier = Modifier.weight(1f)) {
                                    ArabText(
                                        text = surah.verses[verseIdx].text,
                                        fontSizeSp = 26,
                                        textAlign = TextAlign.Center,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        if (allPlaced) {
            Surface(modifier = Modifier.fillMaxWidth(), color = AmmaSurface, shadowElevation = 4.dp) {
                PrimaryButton(
                    label = "Lanjut",
                    onClick = onNext,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
                    trailingIcon = AmmaIcons.ChevronRight,
                )
            }
        }
    }
}

@Composable
private fun ReviewStepContent(
    appState: AmmaAppState,
    surahIndex: Int,
    standalone: Boolean,
    onComplete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val surah = appState.surahs[surahIndex]
    val density = LocalDensity.current
    val haptic = LocalHapticFeedback.current
    var verseIdx by remember(surahIndex) { mutableIntStateOf(0) }
    var revealed by remember(surahIndex) { mutableStateOf(false) }
    var hasCheckedAny by remember(surahIndex) { mutableStateOf(false) }

    val verse = surah.verses[verseIdx]
    val isLastVerse = verseIdx >= surah.totalVerses - 1
    val isPlaying = appState.audio.isVerseActive(surahIndex, verseIdx) && appState.audio.isPlaying

    fun toggleReveal() {
        revealed = !revealed
        if (revealed) hasCheckedAny = true
        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
    }

    val flipRotation by animateFloatAsState(
        targetValue = if (revealed) 180f else 0f,
        animationSpec = tween(280, easing = EaseOutStrong),
        label = "reviewFlip",
    )
    val showBackFace = flipRotation > 90f

    Column(modifier = modifier) {
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            SectionCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    LinearProgressIndicator(
                        progress = { (verseIdx + 1).toFloat() / surah.totalVerses.toFloat() },
                        modifier = Modifier.weight(1f).height(7.dp).clip(PillShape),
                        color = AmmaPrimary,
                        trackColor = AmmaPrimaryContainer,
                    )
                    Text(
                        text = "${verseIdx + 1}/${surah.totalVerses}",
                        style = MaterialTheme.typography.labelMedium,
                        color = AmmaPrimary,
                    )
                }
            }

            SectionCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .graphicsLayer {
                        rotationY = flipRotation
                        cameraDistance = 12f * density.density
                    }
                    .pointerInput(verseIdx) {
                        var dx = 0f
                        detectHorizontalDragGestures(
                            onDragStart = { dx = 0f },
                            onDragEnd = {
                                if (abs(dx) > 40.dp.toPx()) toggleReveal()
                            },
                        ) { change, drag ->
                            change.consume()
                            dx += drag
                        }
                    },
                onClick = { toggleReveal() },
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .graphicsLayer {
                            if (showBackFace) rotationY = 180f
                        }
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    if (showBackFace) {
                        ArabText(text = verse.text, fontSizeSp = appState.arabicFontSizeSp)
                        Text(
                            text = verse.translation,
                            style = MaterialTheme.typography.bodyMedium,
                            color = AmmaInkSecondary,
                            textAlign = TextAlign.Center,
                        )
                    } else {
                        Image(
                            painter = painterResource(R.drawable.nuri),
                            contentDescription = "Nuri",
                            modifier = Modifier.size(116.dp),
                        )
                        Text(
                            text = "Ayat ${verseIdx + 1} · ketuk atau geser",
                            style = MaterialTheme.typography.titleMedium,
                            color = AmmaInk,
                            textAlign = TextAlign.Center,
                        )
                    }

                    Surface(
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .pressScale {
                                appState.audio.toggleVerse(surahIndex, verseIdx, surah.totalVerses)
                            },
                        shape = PillShape,
                        color = if (isPlaying) AmmaSuccessContainer else AmmaPrimaryContainer,
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                imageVector = if (isPlaying) AmmaIcons.Pause else AmmaIcons.VolumeUp,
                                contentDescription = "Dengar",
                                tint = if (isPlaying) AmmaSuccess else AmmaPrimary,
                                modifier = Modifier.size(17.dp),
                            )
                            Text(
                                text = if (isPlaying) "Jeda" else "Dengar",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (isPlaying) AmmaSuccess else AmmaPrimary,
                            )
                        }
                    }
                }
            }
        }

        // Max 2 actions at bottom
        Surface(modifier = Modifier.fillMaxWidth(), color = AmmaSurface, shadowElevation = 4.dp) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (!isLastVerse) {
                    if (hasCheckedAny) {
                        TextButton(
                            onClick = onComplete,
                            modifier = Modifier.weight(0.65f),
                        ) {
                            Text(
                                text = "Selesai",
                                style = MaterialTheme.typography.labelLarge,
                                color = AmmaInkSecondary,
                            )
                        }
                    }
                    PrimaryButton(
                        label = "Berikutnya",
                        onClick = {
                            appState.audio.stop()
                            verseIdx++
                            revealed = false
                        },
                        modifier = Modifier.weight(1f),
                        trailingIcon = AmmaIcons.ChevronRight,
                    )
                } else {
                    PrimaryButton(
                        label = if (standalone) "Selesai" else "Selesaikan Misi",
                        onClick = onComplete,
                        enabled = revealed || hasCheckedAny,
                        modifier = Modifier.fillMaxWidth(),
                        leadingIcon = AmmaIcons.Check,
                    )
                }
            }
        }
    }
}
