package id.amma.feature.mission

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
import id.amma.R
import id.amma.core.audio.AudioPlaybackState
import id.amma.core.designsystem.AmmaBackground
import id.amma.core.designsystem.AmmaIcons
import id.amma.core.designsystem.AmmaInk
import id.amma.core.designsystem.AmmaInkSecondary
import id.amma.core.designsystem.AmmaOutline
import id.amma.core.designsystem.AmmaPrimary
import id.amma.core.designsystem.AmmaPrimaryContainer
import id.amma.core.designsystem.AmmaProgressBar
import id.amma.core.designsystem.AmmaSpacing
import id.amma.core.designsystem.AmmaSuccess
import id.amma.core.designsystem.AmmaSuccessContainer
import id.amma.core.designsystem.AmmaSurface
import id.amma.core.designsystem.AmmaSurfaceSubtle
import id.amma.core.designsystem.AppTopBar
import id.amma.core.designsystem.ArabText
import id.amma.core.designsystem.EaseOutStrong
import id.amma.core.designsystem.PillShape
import id.amma.core.designsystem.PrimaryButton
import id.amma.core.designsystem.SectionCard
import id.amma.core.designsystem.StepProgressHeader
import id.amma.core.designsystem.SurahHeroTints
import id.amma.core.designsystem.TileShape
import id.amma.core.designsystem.WorldSkyColors
import id.amma.core.designsystem.pressScale
import id.amma.core.designsystem.shakeOnError
import id.amma.core.navigation.AmmaDestination
import id.amma.core.navigation.MissionStep
import id.amma.data.local.WorldCatalogDataSource
import id.amma.domain.model.Surah
import id.amma.feature.gameplay.ExploreStepContent
import id.amma.feature.reader.ReaderContent
import id.amma.feature.reader.ReaderUiState
import kotlin.math.abs
import kotlin.math.min
import kotlin.math.roundToInt

@Composable
fun MissionScreen(
    destination: AmmaDestination.Mission,
    missionState: MissionUiState,
    readerState: ReaderUiState,
    onStepForward: () -> Unit,
    onStepBackward: () -> Unit,
    onClose: () -> Unit,
    onDismissExploreGuide: () -> Unit,
    onToggleVerseAudio: (Int, Int) -> Unit,
    onStopAudio: () -> Unit,
    onToggleSurahChain: (Int) -> Unit,
    onCycleRepeat: () -> Unit,
    onToggleTranslation: () -> Unit,
    onCycleArabicSize: () -> Unit,
    onToggleBookmark: (Int, Int) -> Unit,
) {
    val surah = missionState.surahs[destination.surahIndex]

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(SurahHeroTints[destination.surahIndex], AmmaBackground)))
    ) {
        AppTopBar(
            title = surah.transliteration,
            subtitle = if (destination.standaloneReview) "Murajaah" else null,
            onBack = onStepBackward,
            onClose = if (destination.standaloneReview) null else onClose,
        )

        if (!destination.standaloneReview) {
            StepProgressHeader(
                currentStep = destination.step.stepNumber,
                totalSteps = 5,
                stepLabel = destination.step.label,
            )
            Spacer(Modifier.height(4.dp))
        }

        AnimatedContent(
            targetState = destination.step,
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
                            surahIndex = destination.surahIndex,
                            ageGroup = missionState.ageGroup,
                            showGuide = !missionState.seenExploreGuide,
                            onGuideDismiss = onDismissExploreGuide,
                            onCompleted = onStepForward,
                        )
                    }
                }
                MissionStep.STORY -> {
                    StoryStepContent(
                        surah = surah,
                        surahIndex = destination.surahIndex,
                        audioState = missionState.audioState,
                        onToggleVerseAudio = { v -> onToggleVerseAudio(destination.surahIndex, v) },
                        onNext = onStepForward,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
                MissionStep.LISTEN -> {
                    Column(modifier = Modifier.fillMaxSize()) {
                        ReaderContent(
                            uiState = readerState,
                            surahIndex = destination.surahIndex,
                            onToggleSurahChain = { onToggleSurahChain(destination.surahIndex) },
                            onToggleVerse = { v -> onToggleVerseAudio(destination.surahIndex, v) },
                            onStopAudio = onStopAudio,
                            onCycleRepeat = onCycleRepeat,
                            onToggleTranslation = onToggleTranslation,
                            onCycleArabicSize = onCycleArabicSize,
                            onToggleBookmark = { v -> onToggleBookmark(destination.surahIndex, v) },
                            modifier = Modifier.weight(1f).fillMaxWidth(),
                        )
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            color = AmmaSurface,
                            shadowElevation = 4.dp,
                        ) {
                            PrimaryButton(
                                label = "Lanjut",
                                onClick = onStepForward,
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
                                trailingIcon = AmmaIcons.ChevronRight,
                            )
                        }
                    }
                }
                MissionStep.SORT -> {
                    SortStepContent(
                        surah = surah,
                        surahIndex = destination.surahIndex,
                        sortCountLimit = missionState.ageGroup.sortCount,
                        audioState = missionState.audioState,
                        onToggleVerseAudio = { v -> onToggleVerseAudio(destination.surahIndex, v) },
                        onStopAudio = onStopAudio,
                        onNext = onStepForward,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
                MissionStep.REVIEW -> {
                    ReviewStepContent(
                        surah = surah,
                        surahIndex = destination.surahIndex,
                        arabicFontSizeSp = missionState.arabicFontSizeSp,
                        standalone = destination.standaloneReview,
                        audioState = missionState.audioState,
                        onToggleVerseAudio = { v -> onToggleVerseAudio(destination.surahIndex, v) },
                        onStopAudio = onStopAudio,
                        onComplete = onStepForward,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            }
        }
    }
}

@Composable
private fun StoryStepContent(
    surah: Surah,
    surahIndex: Int,
    audioState: AudioPlaybackState,
    onToggleVerseAudio: (Int) -> Unit,
    onNext: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val catalogItem = WorldCatalogDataSource.surahCatalog[surahIndex]
    val ayahIndex = (catalogItem.quest.ayah - 1).coerceIn(0, surah.totalVerses - 1)
    val verse = surah.verses[ayahIndex]
    val isPlayingAyah = audioState.isVerseActive(surahIndex, ayahIndex) && audioState.isPlaying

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
                        text = catalogItem.story,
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
                                .pressScale { onToggleVerseAudio(ayahIndex) },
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
    surah: Surah,
    surahIndex: Int,
    sortCountLimit: Int,
    audioState: AudioPlaybackState,
    onToggleVerseAudio: (Int) -> Unit,
    onStopAudio: () -> Unit,
    onNext: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val quest = WorldCatalogDataSource.surahCatalog[surahIndex].quest
    val haptic = LocalHapticFeedback.current
    val count = minOf(sortCountLimit, surah.totalVerses)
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
            onStopAudio()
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
                        val isPlaying = audioState.isVerseActive(surahIndex, verseIdx) && audioState.isPlaying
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
                                        .pressScale { onToggleVerseAudio(verseIdx) },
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
    surah: Surah,
    surahIndex: Int,
    arabicFontSizeSp: Int,
    standalone: Boolean,
    audioState: AudioPlaybackState,
    onToggleVerseAudio: (Int) -> Unit,
    onStopAudio: () -> Unit,
    onComplete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val density = LocalDensity.current
    val haptic = LocalHapticFeedback.current
    var verseIdx by remember(surahIndex) { mutableIntStateOf(0) }
    var revealed by remember(surahIndex) { mutableStateOf(false) }
    var hasCheckedAny by remember(surahIndex) { mutableStateOf(false) }

    val verse = surah.verses[verseIdx]
    val isLastVerse = verseIdx >= surah.totalVerses - 1
    val isPlaying = audioState.isVerseActive(surahIndex, verseIdx) && audioState.isPlaying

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
                    AmmaProgressBar(
                        progress = (verseIdx + 1).toFloat() / surah.totalVerses.toFloat(),
                        modifier = Modifier.weight(1f),
                        fillColor = AmmaPrimary,
                        trackColor = AmmaPrimaryContainer,
                        borderColor = AmmaOutline,
                        height = 12.dp,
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
                        ArabText(text = verse.text, fontSizeSp = arabicFontSizeSp)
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
                            .pressScale { onToggleVerseAudio(verseIdx) },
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
                            onStopAudio()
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
