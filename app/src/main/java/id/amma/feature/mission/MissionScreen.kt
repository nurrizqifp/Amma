package id.amma.feature.mission

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import id.amma.core.audio.AudioPlaybackState
import id.amma.core.designsystem.AmmaBackground
import id.amma.core.designsystem.AmmaIcons
import id.amma.core.designsystem.AmmaInk
import id.amma.core.designsystem.AmmaInkSecondary
import id.amma.core.designsystem.AmmaOnPrimaryContainer
import id.amma.core.designsystem.AmmaOutline
import id.amma.core.designsystem.AmmaPrimary
import id.amma.core.designsystem.AmmaPrimaryContainer
import id.amma.core.designsystem.AmmaSpacing
import id.amma.core.designsystem.AmmaSuccess
import id.amma.core.designsystem.AmmaSuccessContainer
import id.amma.core.designsystem.AmmaSuccessDark
import id.amma.core.designsystem.AmmaSuccessOnContainer
import id.amma.core.designsystem.AmmaSurface
import id.amma.core.designsystem.AmmaSurfaceSubtle
import id.amma.core.designsystem.AppTopBar
import id.amma.core.designsystem.ArabText
import id.amma.core.designsystem.CardShape
import id.amma.core.designsystem.EaseOutStrong
import id.amma.core.designsystem.MissionSessionTopBar
import id.amma.core.designsystem.PillShape
import id.amma.core.designsystem.PrimaryButton
import id.amma.core.designsystem.SectionCard
import id.amma.core.designsystem.SurahHeroTints
import id.amma.core.designsystem.pressScale
import id.amma.core.designsystem.rememberReduceMotion
import id.amma.core.designsystem.shakeOnError
import id.amma.core.feedback.Cue
import id.amma.core.feedback.LocalFeedback
import id.amma.core.locale.tr
import id.amma.core.navigation.AmmaDestination
import id.amma.core.navigation.MissionStep
import id.amma.data.local.WorldCatalogDataSource
import id.amma.domain.LocalGuidanceEngine
import id.amma.domain.MechanicId
import id.amma.domain.model.AgeGroup
import id.amma.domain.model.Surah
import id.amma.feature.gameplay.ClozeScreen
import id.amma.feature.gameplay.ExploreStepContent
import id.amma.feature.gameplay.QuizScreen
import id.amma.feature.gameplay.gesture.ArtMode
import id.amma.feature.gameplay.gesture.GestureActivity
import id.amma.feature.gameplay.gesture.GestureChallenge
import id.amma.feature.nuri.NuriCompanionBar
import id.amma.feature.nuri.NuriPresentation
import id.amma.feature.nuri.NuriState
import id.amma.feature.onboarding.AdaptiveHintCompanion
import id.amma.feature.onboarding.GestureDemoType
import id.amma.feature.reader.ReaderContent
import id.amma.feature.reader.ReaderUiState
import kotlin.math.min
import kotlin.math.roundToInt

@Composable
fun MissionScreen(
    destination: AmmaDestination.Mission,
    missionState: MissionUiState,
    readerState: ReaderUiState,
    onStepForward: (MissionStep) -> Unit,
    onStepBackward: () -> Unit,
    onClose: () -> Unit,
    onDismissExploreGuide: () -> Unit,
    onDismissClozeGuide: () -> Unit,
    onToggleVerseAudio: (Int, Int) -> Unit,
    onStopAudio: () -> Unit,
    onToggleSurahChain: (Int) -> Unit,
    onCycleRepeat: () -> Unit,
    onToggleTranslation: () -> Unit,
    onCycleArabicSize: () -> Unit,
    onToggleBookmark: (Int, Int) -> Unit,
) {
    val surah = missionState.surahs[destination.surahIndex]
    val catalogItem = WorldCatalogDataSource.surahCatalog[destination.surahIndex]
    val reduceMotion = rememberReduceMotion()
    val guidance = LocalGuidanceEngine.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(SurahHeroTints[destination.surahIndex], AmmaBackground)))
    ) {
        MissionSessionTopBar(
            title = surah.transliteration,
            subtitle = if (destination.standaloneReview) tr("Murajaah") else destination.step.label,
            currentStep = destination.step.stepNumber,
            totalSteps = MissionStep.entries.size,
            standaloneReview = destination.standaloneReview,
            onBack = onStepBackward,
            onClose = onClose,
        )
        Spacer(Modifier.height(2.dp))

        AnimatedContent(
            targetState = destination.step,
            modifier = Modifier.weight(1f).fillMaxWidth(),
            transitionSpec = {
                (fadeIn(tween(if (reduceMotion) 0 else 210, easing = EaseOutStrong)) +
                    scaleIn(
                        initialScale = if (reduceMotion) 1f else 0.985f,
                        animationSpec = tween(if (reduceMotion) 0 else 210, easing = EaseOutStrong),
                    ))
                    .togetherWith(fadeOut(tween(if (reduceMotion) 0 else 145, easing = EaseOutStrong)))
            },
            label = "missionStep",
        ) { step ->
            val advance = { onStepForward(step) }
            val preGestures = if (destination.standaloneReview) {
                emptyList()
            } else {
                when (step) {
                    MissionStep.EXPLORE -> listOf(GestureActivity.SCRATCH)
                    MissionStep.LISTEN -> if (missionState.ageGroup == AgeGroup.KECIL) {
                        listOf(GestureActivity.HARAKAT, GestureActivity.RHYTHM)
                    } else {
                        listOf(GestureActivity.HARAKAT)
                    }
                    MissionStep.SORT -> if (missionState.ageGroup == AgeGroup.KECIL) {
                        emptyList()
                    } else {
                        listOf(GestureActivity.FLING)
                    }
                    MissionStep.QUIZ -> if (missionState.ageGroup == AgeGroup.MANDIRI) {
                        listOf(GestureActivity.ROTATE)
                    } else {
                        emptyList()
                    }
                    else -> emptyList()
                }
            }
            var gestureIndex by rememberSaveable(destination.surahIndex, step, missionState.ageGroup) {
                mutableIntStateOf(0)
            }

            if (gestureIndex < preGestures.size) {
                GestureChallenge(
                    mode = preGestures[gestureIndex],
                    surah = surah,
                    easy = missionState.ageGroup == AgeGroup.KECIL,
                    onComplete = { gestureIndex++ },
                    age = missionState.ageGroup,
                    artMode = ArtMode.COLOR,
                )
            } else {
                when (step) {
                    MissionStep.EXPLORE -> {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 16.dp, vertical = 6.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            // Thematic visual & audio story card (replaces isolated Story stage cleanly)
                            val storyAyahIdx = (catalogItem.quest.ayah - 1).coerceIn(0, surah.totalVerses - 1)
                            val isPlayingAyah = missionState.audioState.isVerseActive(destination.surahIndex, storyAyahIdx) &&
                                missionState.audioState.isPlaying
                            SectionCard(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    Image(
                                        painter = painterResource(catalogItem.coverResId),
                                        contentDescription = surah.transliteration,
                                        modifier = Modifier.size(56.dp).clip(CardShape),
                                        contentScale = ContentScale.Crop,
                                    )
                                    Text(
                                        text = catalogItem.story,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = AmmaInk,
                                        modifier = Modifier.weight(1f),
                                    )
                                    Surface(
                                        modifier = Modifier.size(48.dp).pressScale {
                                            onToggleVerseAudio(destination.surahIndex, storyAyahIdx)
                                        },
                                        shape = CircleShape,
                                        color = if (isPlayingAyah) AmmaSuccessDark else AmmaPrimaryContainer,
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = if (isPlayingAyah) AmmaIcons.Pause else AmmaIcons.VolumeUp,
                                                contentDescription = tr("Dengarkan ayat"),
                                                tint = if (isPlayingAyah) Color.White else AmmaOnPrimaryContainer,
                                                modifier = Modifier.size(20.dp),
                                            )
                                        }
                                    }
                                }
                            }

                            ExploreStepContent(
                                surahIndex = destination.surahIndex,
                                ageGroup = missionState.ageGroup,
                                showGuide = !missionState.seenExploreGuide,
                                onGuideDismiss = onDismissExploreGuide,
                                onCompleted = advance,
                                modifier = Modifier.weight(1f).fillMaxWidth(),
                            )
                        }
                    }

                    MissionStep.LISTEN -> {
                        val baseline = remember(destination.surahIndex) { readerState.audioState.completedVerseSerial }
                        var listened by remember(destination.surahIndex) { mutableStateOf(false) }
                        LaunchedEffect(readerState.audioState.completedVerseSerial) {
                            if (readerState.audioState.completedSurahIndex == destination.surahIndex &&
                                readerState.audioState.completedVerseSerial > baseline
                            ) {
                                listened = true
                            }
                        }
                        Column(modifier = Modifier.fillMaxSize()) {
                            if (!listened) {
                                Box(modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp)) {
                                    NuriCompanionBar(
                                        message = tr("Tekan Putar di bawah dan dengarkan minimal satu ayat ya!"),
                                        state = NuriState.LISTENING,
                                    )
                                }
                            }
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
                            Surface(modifier = Modifier.fillMaxWidth(), color = AmmaSurface, shadowElevation = 4.dp) {
                                PrimaryButton(
                                    label = if (listened) tr("Lanjut") else tr("Dengarkan satu ayat"),
                                    enabled = listened,
                                    onClick = advance,
                                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                                    trailingIcon = AmmaIcons.ChevronRight,
                                )
                            }
                        }
                    }

                    MissionStep.CLOZE -> ClozeScreen(
                        surahs = missionState.surahs,
                        surahIndex = destination.surahIndex,
                        startVerse = 0,
                        ageGroup = missionState.ageGroup,
                        seenClozeGuide = missionState.seenClozeGuide,
                        audioState = missionState.audioState,
                        onDismissGuide = onDismissClozeGuide,
                        onToggleVerseAudio = { v -> onToggleVerseAudio(destination.surahIndex, v) },
                        onStopAudio = onStopAudio,
                        onBack = onStepBackward,
                        onMissionComplete = {
                            guidance?.recordSuccess(MechanicId.CLOZE)
                            advance()
                        },
                    )

                    MissionStep.WRITE -> GestureChallenge(
                        mode = GestureActivity.TRACE,
                        surah = surah,
                        easy = missionState.ageGroup == AgeGroup.KECIL,
                        onComplete = {
                            guidance?.recordSuccess(MechanicId.WRITING)
                            advance()
                        },
                        age = missionState.ageGroup,
                    )

                    MissionStep.SORT -> SortStepContent(
                        surah = surah,
                        surahIndex = destination.surahIndex,
                        ageGroup = missionState.ageGroup,
                        sortCountLimit = missionState.ageGroup.sortCount,
                        audioState = missionState.audioState,
                        onToggleVerseAudio = { v -> onToggleVerseAudio(destination.surahIndex, v) },
                        onStopAudio = onStopAudio,
                        onNext = {
                            guidance?.recordSuccess(MechanicId.SORT)
                            advance()
                        },
                        modifier = Modifier.fillMaxSize(),
                    )

                    MissionStep.DRAW -> GestureChallenge(
                        mode = GestureActivity.DRAW,
                        surah = surah,
                        easy = missionState.ageGroup == AgeGroup.KECIL,
                        onComplete = {
                            guidance?.recordSuccess(MechanicId.DRAWING_GUIDED)
                            advance()
                        },
                        age = missionState.ageGroup,
                        artMode = ArtMode.COLOR,
                    )

                    MissionStep.QUIZ -> QuizScreen(
                        surahs = missionState.surahs,
                        initialSurahIndex = destination.surahIndex,
                        completedCount = missionState.completedCount,
                        ageGroup = missionState.ageGroup,
                        audioState = missionState.audioState,
                        onToggleVerseAudio = { v -> onToggleVerseAudio(destination.surahIndex, v) },
                        onStopAudio = onStopAudio,
                        standaloneReview = destination.standaloneReview,
                        onBack = onStepBackward,
                        onMissionComplete = {
                            guidance?.recordSuccess(MechanicId.TANTANGAN)
                            advance()
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun SortStepContent(
    surah: Surah,
    surahIndex: Int,
    ageGroup: AgeGroup,
    sortCountLimit: Int,
    audioState: AudioPlaybackState,
    onToggleVerseAudio: (Int) -> Unit,
    onStopAudio: () -> Unit,
    onNext: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val quest = WorldCatalogDataSource.surahCatalog[surahIndex].quest
    val sfx = LocalFeedback.current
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
            sfx?.play(Cue.CORRECT)
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        } else {
            wrongShakeCount++
            sfx?.play(Cue.RETRY)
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
            AdaptiveHintCompanion(
                mechanic = MechanicId.SORT,
                age = ageGroup,
                wrongAttempts = wrongShakeCount,
                teachingMessage = tr("Dengarkan ayat atau geser ke atas sesuai urutannya!"),
                assistMessage = tr("Dengarkan bacaan ayat pertama lalu pilih kartu yang cocok."),
                interactionSerial = nextExpected,
                demoType = GestureDemoType.FLING_UP,
                audioAllowed = !audioState.isPlaying,
            )

            SectionCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = tr("Urutkan Ayat {0}–{1}", first + 1, first + count),
                        style = MaterialTheme.typography.titleMedium,
                        color = AmmaInk,
                    )
                    Surface(
                        shape = PillShape,
                        color = if (allPlaced) AmmaSuccessContainer else AmmaPrimaryContainer,
                    ) {
                        Text(
                            text = if (allPlaced) tr("Pas") else "$nextExpected/$count",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = if (allPlaced) AmmaSuccessOnContainer else AmmaOnPrimaryContainer,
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
                                    color = if (isFilled) AmmaSuccessDark else if (isCurrentSlot) AmmaPrimary else AmmaOutline,
                                ) {
                                    Text(
                                        text = tr("Ayat {0}", first + slot + 1),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isFilled || isCurrentSlot) Color.White else AmmaInkSecondary,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                                    )
                                }
                                if (isFilled) {
                                    Icon(
                                        imageVector = AmmaIcons.Check,
                                        contentDescription = null,
                                        tint = AmmaSuccessOnContainer,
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
                                    var startTime = 0L
                                    detectVerticalDragGestures(
                                        onDragStart = { startTime = android.os.SystemClock.elapsedRealtime() },
                                        onDragCancel = { dragY = 0f },
                                        onDragEnd = {
                                            if (dragY < -44.dp.toPx() || (dragY < -22.dp.toPx() && android.os.SystemClock.elapsedRealtime() - startTime < 220L)) {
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
                                    color = if (isPlaying) AmmaSuccessDark else AmmaPrimaryContainer,
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = if (isPlaying) AmmaIcons.Pause else AmmaIcons.Play,
                                            contentDescription = tr("Putar cuplikan"),
                                            tint = if (isPlaying) Color.White else AmmaOnPrimaryContainer,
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
                    label = tr("Lanjut"),
                    onClick = onNext,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
                    trailingIcon = AmmaIcons.ChevronRight,
                )
            }
        }
    }
}
