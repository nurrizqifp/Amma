package id.amma

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.abs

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
            subtitle = if (route.standaloneReview) "Murajaah Mandiri" else "Misi ${surah.transliteration}",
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
            Spacer(Modifier.height(6.dp))
        }

        when (route.step) {
            MissionStep.EXPLORE -> {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    ExploreStepContent(
                        surahIndex = route.surahIndex,
                        onCompleted = { appState.stepMissionForward(route) },
                    )
                }
            }
            MissionStep.STORY -> {
                StoryStepContent(
                    appState = appState,
                    surahIndex = route.surahIndex,
                    onNext = { appState.stepMissionForward(route) },
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                )
            }
            MissionStep.LISTEN -> {
                Column(modifier = Modifier.weight(1f).fillMaxWidth()) {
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
                            label = "Lanjut ke Susun Ayat",
                            onClick = { appState.stepMissionForward(route) },
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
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
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                )
            }
            MissionStep.REVIEW -> {
                ReviewStepContent(
                    appState = appState,
                    surahIndex = route.surahIndex,
                    standalone = route.standaloneReview,
                    onComplete = { appState.stepMissionForward(route) },
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                )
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

    Column(modifier = modifier) {
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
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
                            .height(160.dp)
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
                            modifier = Modifier.size(84.dp),
                        )
                    }

                    Text(
                        text = surah.translation,
                        style = MaterialTheme.typography.headlineMedium,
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
                borderColor = AmmaPrimary.copy(alpha = 0.3f),
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Surface(shape = PillShape, color = AmmaPrimaryContainer) {
                            Text(
                                text = "Ayat Kunci · Ayat ${ayahIndex + 1}",
                                style = MaterialTheme.typography.labelMedium,
                                color = AmmaPrimary,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                            )
                        }
                        Surface(
                            modifier = Modifier
                                .clip(PillShape)
                                .clickable {
                                    appState.audio.toggleVerse(surahIndex, ayahIndex, surah.totalVerses)
                                },
                            shape = PillShape,
                            color = if (isPlayingAyah) AmmaSuccess else AmmaPrimaryContainer,
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Icon(
                                    imageVector = if (isPlayingAyah) AmmaIcons.Pause else AmmaIcons.VolumeUp,
                                    contentDescription = "Putar ayat ${ayahIndex + 1}",
                                    tint = if (isPlayingAyah) Color.White else AmmaPrimary,
                                    modifier = Modifier.size(16.dp),
                                )
                                Text(
                                    text = if (isPlayingAyah) "Jeda" else "Dengarkan",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (isPlayingAyah) Color.White else AmmaPrimary,
                                )
                            }
                        }
                    }

                    ArabText(text = verse.text, fontSizeSp = 30)

                    Text(
                        text = verse.translation,
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Normal,
                        ),
                        color = AmmaInk,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }

        Surface(modifier = Modifier.fillMaxWidth(), color = AmmaSurface, shadowElevation = 4.dp) {
            PrimaryButton(
                label = "Lanjut ke Baca & Dengar",
                onClick = onNext,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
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
    val count = minOf(3, surah.totalVerses)
    val first = remember(surahIndex) {
        (quest.ayah - 1).coerceIn(0, (surah.totalVerses - count).coerceAtLeast(0))
    }
    val shuffledOrder = remember(surahIndex) {
        val base = (0 until count).toList()
        if (count <= 1) base
        else base.shuffled().let { if (it == base) base.drop(1) + base.first() else it }
    }

    var nextExpected by remember(surahIndex) { mutableIntStateOf(0) }
    var wrongFeedback by remember(surahIndex) { mutableStateOf(false) }

    val allPlaced = nextExpected >= count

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
                Column(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = "Susun Ayat ${first + 1}–${first + count}",
                        style = MaterialTheme.typography.titleLarge,
                        color = AmmaInk,
                    )
                    Text(
                        text = if (allPlaced) {
                            "Semua ayat tersusun dengan benar!"
                        } else {
                            "Ketuk ayat berikutnya untuk mengisi kotak Ayat ${first + nextExpected + 1}."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (allPlaced) AmmaSuccess else AmmaInkSecondary,
                    )
                }
            }

            // Ordered Answer Slots
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                for (slot in 0 until count) {
                    val isFilled = slot < nextExpected
                    val isCurrentSlot = slot == nextExpected
                    SectionCard(
                        modifier = Modifier.fillMaxWidth(),
                        containerColor = when {
                            isFilled -> AmmaSuccessContainer.copy(alpha = 0.7f)
                            isCurrentSlot -> AmmaPrimaryContainer.copy(alpha = 0.6f)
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
                            verticalArrangement = Arrangement.spacedBy(6.dp),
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
                                } else if (isCurrentSlot) {
                                    Text(
                                        text = "Pilih ayat ini di bawah",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = AmmaPrimary,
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

            if (wrongFeedback) {
                InlineFeedbackBanner(
                    message = "Belum tepat untuk Ayat ${first + nextExpected + 1}. Dengarkan dulu atau pilih ayat lain.",
                    isSuccess = false,
                )
            }

            if (!allPlaced) {
                Text(
                    text = "Pilihan Ayat",
                    style = MaterialTheme.typography.titleSmall,
                    color = AmmaInkSecondary,
                )
                shuffledOrder.filter { it >= nextExpected }.forEach { offsetIdx ->
                    val verseIdx = first + offsetIdx
                    val isPlaying = appState.audio.isVerseActive(surahIndex, verseIdx) && appState.audio.isPlaying

                    SectionCard(
                        modifier = Modifier.fillMaxWidth(),
                        onClick = {
                            if (offsetIdx == nextExpected) {
                                appState.audio.stop()
                                wrongFeedback = false
                                nextExpected++
                            } else {
                                wrongFeedback = true
                            }
                        },
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Surface(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .clickable {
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

        if (allPlaced) {
            Surface(modifier = Modifier.fillMaxWidth(), color = AmmaSurface, shadowElevation = 4.dp) {
                PrimaryButton(
                    label = "Lanjut ke Murajaah",
                    onClick = onNext,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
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
    var verseIdx by remember(surahIndex) { mutableIntStateOf(0) }
    var revealed by remember(surahIndex) { mutableStateOf(false) }
    var hasCheckedAny by remember(surahIndex) { mutableStateOf(false) }

    val verse = surah.verses[verseIdx]
    val isLastVerse = verseIdx >= surah.totalVerses - 1
    val isPlaying = appState.audio.isVerseActive(surahIndex, verseIdx) && appState.audio.isPlaying

    fun toggleReveal() {
        revealed = !revealed
        if (revealed) hasCheckedAny = true
    }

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
                Column(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Murajaah Mandiri",
                            style = MaterialTheme.typography.titleMedium,
                            color = AmmaInk,
                        )
                        Text(
                            text = "Ayat ${verseIdx + 1} dari ${surah.totalVerses}",
                            style = MaterialTheme.typography.labelMedium,
                            color = AmmaPrimary,
                        )
                    }
                    LinearProgressIndicator(
                        progress = { (verseIdx + 1).toFloat() / surah.totalVerses.toFloat() },
                        modifier = Modifier.fillMaxWidth().height(7.dp).clip(PillShape),
                        color = AmmaPrimary,
                        trackColor = AmmaPrimaryContainer,
                    )
                }
            }

            // Flashcard
            SectionCard(
                modifier = Modifier
                    .fillMaxWidth()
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
                    modifier = Modifier.fillMaxWidth().padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    if (revealed) {
                        ArabText(text = verse.text, fontSizeSp = appState.arabicFontSizeSp)
                        Text(
                            text = verse.translation,
                            style = MaterialTheme.typography.bodyLarge.copy(
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Normal,
                            ),
                            color = AmmaInkSecondary,
                            textAlign = TextAlign.Center,
                        )
                    } else {
                        Image(
                            painter = painterResource(R.drawable.nuri),
                            contentDescription = "Nuri menemani murajaah",
                            modifier = Modifier.size(116.dp),
                        )
                        Text(
                            text = "Lafalkan Ayat ${verseIdx + 1}, lalu ketuk kartu ini untuk memeriksa bacaanmu.",
                            style = MaterialTheme.typography.bodyLarge,
                            color = AmmaInk,
                            textAlign = TextAlign.Center,
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        SecondaryButton(
                            label = if (revealed) "Sembunyikan" else "Lihat Ayat",
                            onClick = { toggleReveal() },
                            modifier = Modifier.weight(1f),
                            leadingIcon = AmmaIcons.Eye,
                        )
                        SecondaryButton(
                            label = if (isPlaying) "Jeda" else "Dengar",
                            onClick = {
                                appState.audio.toggleVerse(surahIndex, verseIdx, surah.totalVerses)
                            },
                            modifier = Modifier.weight(1f),
                            leadingIcon = if (isPlaying) AmmaIcons.Pause else AmmaIcons.VolumeUp,
                            containerColor = if (isPlaying) AmmaSuccessContainer else AmmaSurface,
                            contentColor = if (isPlaying) AmmaSuccess else AmmaPrimary,
                            borderColor = if (isPlaying) AmmaSuccess else AmmaPrimary.copy(alpha = 0.35f),
                        )
                    }
                }
            }
        }

        Surface(modifier = Modifier.fillMaxWidth(), color = AmmaSurface, shadowElevation = 4.dp) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                if (!isLastVerse) {
                    PrimaryButton(
                        label = "Ayat Berikutnya (${verseIdx + 2}/${surah.totalVerses})",
                        onClick = {
                            appState.audio.stop()
                            verseIdx++
                            revealed = false
                        },
                        modifier = Modifier.fillMaxWidth(),
                        trailingIcon = AmmaIcons.ChevronRight,
                    )
                    if (hasCheckedAny) {
                        TextButton(onClick = onComplete) {
                            Text(
                                text = if (standalone) "Selesaikan Murajaah Sekarang" else "Selesaikan Misi Sekarang",
                                style = MaterialTheme.typography.labelMedium,
                                color = AmmaInkSecondary,
                            )
                        }
                    }
                } else {
                    PrimaryButton(
                        label = if (standalone) "Selesai Murajaah" else "Selesaikan Misi",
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
