package id.amma

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun SurahDetailScreen(appState: AmmaAppState, surahIndex: Int) {
    val surah = appState.surahs[surahIndex]
    val worldIdx = world(surahIndex)
    val isDone = surahIndex < appState.completedCount

    fun startMission() {
        appState.navigate(Route.Mission(surahIndex, MissionStep.EXPLORE))
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(SurahHeroTints[surahIndex], AmmaBackground)))
    ) {
        AppTopBar(
            title = surah.transliteration,
            subtitle = worlds[worldIdx],
            onBack = { appState.popBack() },
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (!appState.seenDetailGuide) {
                NuriStepGuideCard(
                    steps = listOf(
                        GuideStepContent(
                            title = "Ayo Main Misi!",
                            message = "Ketuk Mulai Misi di bawah untuk belajar sambil main 5 langkah seru.",
                        ),
                        GuideStepContent(
                            title = "Atau Latihan Cepat",
                            message = "Ketuk Baca, Rumpang, Ingat Lagi, atau Kuis langsung di sini.",
                        ),
                    ),
                    visible = true,
                    onDismissOrFinish = { appState.markGuideSeen("guide_detail") },
                )
            }

            SectionCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .pointerInput(surahIndex) {
                        var dy = 0f
                        detectVerticalDragGestures(
                            onDragStart = { dy = 0f },
                            onDragEnd = { if (dy < -44.dp.toPx()) startMission() },
                        ) { change, drag ->
                            change.consume()
                            dy += drag
                        }
                    },
                onClick = { startMission() },
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .widthIn(max = 210.dp)
                            .fillMaxWidth()
                            .aspectRatio(1f)
                            .clip(CardShape)
                            .background(SurahHeroTints[surahIndex]),
                        contentAlignment = Alignment.Center,
                    ) {
                        Image(
                            painter = painterResource(covers[surahIndex]),
                            contentDescription = surah.transliteration,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop,
                        )
                    }

                    Text(
                        text = surah.arabicName,
                        fontFamily = AmiriFont,
                        fontSize = 30.sp,
                        color = AmmaInk,
                    )

                    Text(
                        text = "${surah.translation} · ${surah.totalVerses} ayat",
                        style = MaterialTheme.typography.bodyMedium,
                        color = AmmaInkSecondary,
                        textAlign = TextAlign.Center,
                    )
                }
            }

            // Compact 2x2 quick tiles (icon + 1 word)
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    QuickIconTile(
                        icon = AmmaIcons.BookOpen,
                        label = "Baca",
                        onClick = { appState.navigate(Route.Reader(surahIndex)) },
                        modifier = Modifier.weight(1f),
                    )
                    QuickIconTile(
                        icon = AmmaIcons.BlankFill,
                        label = "Rumpang",
                        onClick = { appState.navigate(Route.Cloze(surahIndex)) },
                        modifier = Modifier.weight(1f),
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    QuickIconTile(
                        icon = AmmaIcons.Refresh,
                        label = "Ingat Lagi",
                        onClick = {
                            appState.navigate(
                                Route.Mission(surahIndex, MissionStep.REVIEW, standaloneReview = true)
                            )
                        },
                        modifier = Modifier.weight(1f),
                    )
                    QuickIconTile(
                        icon = AmmaIcons.Quiz,
                        label = "Kuis",
                        onClick = { appState.navigate(Route.Quiz(surahIndex)) },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }

        // Single clean bottom CTA
        Surface(modifier = Modifier.fillMaxWidth(), color = AmmaSurface, shadowElevation = 4.dp) {
            PrimaryButton(
                label = if (isDone) "Ulangi Misi" else "Mulai Misi",
                onClick = { startMission() },
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
                leadingIcon = AmmaIcons.Play,
                trailingIcon = AmmaIcons.ChevronRight,
            )
        }
    }
}

@Composable
private fun QuickIconTile(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    SectionCard(modifier = modifier, onClick = onClick) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(TileShape)
                    .background(AmmaPrimaryContainer),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icon, contentDescription = label, tint = AmmaPrimary, modifier = Modifier.size(18.dp))
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = AmmaInk,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
fun RewardScreen(appState: AmmaAppState, surahIndex: Int, fresh: Boolean) {
    val surah = appState.surahs[surahIndex]
    val reduceMotion = rememberReduceMotion()
    val haptic = LocalHapticFeedback.current
    var opened by remember { mutableStateOf(false) }
    var unlockWalkthroughStep by remember(surahIndex, fresh) { mutableIntStateOf(0) }
    val hasNextUnlock = fresh && surahIndex < 36

    val wobbleDeg = if (!opened && !reduceMotion) {
        val transition = rememberInfiniteTransition(label = "giftWobble")
        transition.animateFloat(
            initialValue = -4f,
            targetValue = 4f,
            animationSpec = infiniteRepeatable(
                animation = tween(520, easing = EaseOutStrong),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "giftAngle",
        ).value
    } else {
        0f
    }

    fun openGift() {
        if (!opened) {
            opened = true
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(SurahHeroTints[surahIndex], AmmaBackground)))
    ) {
        AppTopBar(
            title = surah.transliteration,
            onClose = { appState.goHomeToMap(world(appState.activeSurahIndex)) },
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            SectionCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .pointerInput(opened) {
                        var dy = 0f
                        detectVerticalDragGestures(
                            onDragStart = { dy = 0f },
                            onDragEnd = { if (dy < -36.dp.toPx()) openGift() },
                        ) { change, drag ->
                            change.consume()
                            dy += drag
                        }
                    },
                onClick = if (!opened) { { openGift() } } else null,
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    if (!opened) {
                        Surface(
                            shape = PillShape,
                            color = if (fresh) AmmaSuccessContainer else AmmaPrimaryContainer,
                        ) {
                            Text(
                                text = if (fresh) "+30 XP" else "Selesai",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (fresh) AmmaSuccess else AmmaPrimary,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                            )
                        }
                        Image(
                            painter = painterResource(R.drawable.gift),
                            contentDescription = "Buka hadiah",
                            modifier = Modifier
                                .size(144.dp)
                                .graphicsLayer { rotationZ = wobbleDeg },
                        )
                        Text(
                            text = "Ketuk atau usap ke atas!",
                            style = MaterialTheme.typography.titleMedium,
                            color = AmmaInk,
                            textAlign = TextAlign.Center,
                        )
                    } else if (hasNextUnlock && unlockWalkthroughStep == 1) {
                        val nextIdx = surahIndex + 1
                        val nextSurah = appState.surahs[nextIdx]
                        val unlockedWorld = appState.newlyUnlockedWorldIndex
                        val bonusLabel = appState.newlyUnlockedBonusLabel

                        AnimatedVisibility(
                            visible = true,
                            enter = fadeIn(tween(220, easing = EaseOutStrong)) +
                                scaleIn(initialScale = 0.9f, animationSpec = SpringPlayful),
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Surface(shape = PillShape, color = AmmaPrimaryContainer) {
                                    Text(
                                        text = "Langkah 2/2 · Level Terbuka",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = AmmaPrimary,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                                    )
                                }

                                SurahIconMedallion(
                                    surahIndex = nextIdx,
                                    modifier = Modifier.size(136.dp),
                                    borderWidth = 3.dp,
                                    borderColor = AmmaSuccess,
                                )

                                Text(
                                    text = "${nextSurah.transliteration} Terbuka!",
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = AmmaInk,
                                    textAlign = TextAlign.Center,
                                )

                                Text(
                                    text = buildString {
                                        append(surahIdeaDescriptions[nextIdx])
                                        if (unlockedWorld != null) append("\nNegeri baru: ${worlds[unlockedWorld]}!")
                                        if (bonusLabel != null) append("\n$bonusLabel")
                                    },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = AmmaInkSecondary,
                                    textAlign = TextAlign.Center,
                                )
                            }
                        }
                    } else {
                        AnimatedVisibility(
                            visible = true,
                            enter = fadeIn(tween(220, easing = EaseOutStrong)) +
                                scaleIn(initialScale = 0.9f, animationSpec = SpringPlayful),
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Surface(
                                    shape = PillShape,
                                    color = if (fresh) AmmaSuccessContainer else AmmaPrimaryContainer,
                                ) {
                                    Text(
                                        text = if (hasNextUnlock) "Langkah 1/2 · +30 XP" else if (fresh) "+30 XP" else "Selesai",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (fresh) AmmaSuccess else AmmaPrimary,
                                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                                    )
                                }
                                SurahIconMedallion(
                                    surahIndex = surahIndex,
                                    modifier = Modifier.size(144.dp),
                                    borderWidth = 3.dp,
                                    borderColor = AmmaSuccess,
                                )
                                Text(
                                    text = "Hore! Lencana ${surah.transliteration}",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = AmmaInk,
                                    textAlign = TextAlign.Center,
                                )
                            }
                        }
                    }
                }
            }
        }

        // Max 2 buttons at bottom
        if (opened) {
            Surface(modifier = Modifier.fillMaxWidth(), color = AmmaSurface, shadowElevation = 4.dp) {
                if (hasNextUnlock && unlockWalkthroughStep == 0) {
                    PrimaryButton(
                        label = "Lihat Level Baru",
                        onClick = { unlockWalkthroughStep = 1 },
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
                        trailingIcon = AmmaIcons.ChevronRight,
                    )
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        SecondaryButton(
                            label = "Ke Peta",
                            onClick = { appState.goHomeToMap(world(appState.activeSurahIndex)) },
                            modifier = Modifier.weight(0.8f),
                            leadingIcon = AmmaIcons.MapExplore,
                        )
                        if (surahIndex < 36) {
                            val nextSurah = appState.surahs[surahIndex + 1]
                            PrimaryButton(
                                label = "Main ${nextSurah.transliteration}",
                                onClick = {
                                    appState.consumeNewlyUnlocked()
                                    appState.viewedWorld = world(surahIndex + 1)
                                    appState.replaceTop(Route.SurahDetail(surahIndex + 1))
                                },
                                modifier = Modifier.weight(1.2f),
                                trailingIcon = AmmaIcons.ChevronRight,
                            )
                        } else {
                            PrimaryButton(
                                label = "Kuis",
                                onClick = {
                                    appState.consumeNewlyUnlocked()
                                    appState.replaceTop(Route.Quiz(surahIndex))
                                },
                                modifier = Modifier.weight(1.2f),
                                leadingIcon = AmmaIcons.Quiz,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun QuizScreen(appState: AmmaAppState, initialSurahIndex: Int) {
    var quizIndex by remember { mutableIntStateOf(initialSurahIndex) }
    val surah = appState.surahs[quizIndex]
    val ageGroup = appState.ageGroup
    val haptic = LocalHapticFeedback.current

    val choices = remember(quizIndex, ageGroup) {
        val distractorCount = (ageGroup.quizChoices - 1).coerceIn(1, 3)
        val distractors = (0 until 37)
            .filter { it != quizIndex && appState.surahs[it].translation != surah.translation }
            .shuffled()
            .take(distractorCount)
        (listOf(quizIndex) + distractors).shuffled()
    }

    var selectedChoice by remember(quizIndex) { mutableStateOf<Int?>(null) }
    var isSolved by remember(quizIndex) { mutableStateOf(false) }
    var wrongShake by remember(quizIndex) { mutableIntStateOf(0) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(SurahHeroTints[quizIndex], AmmaBackground)))
    ) {
        AppTopBar(
            title = "Kuis Makna",
            subtitle = surah.transliteration,
            onBack = { appState.popBack() },
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            SectionCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    if (ageGroup.showQuizIconHint) {
                        SurahIconMedallion(
                            surahIndex = quizIndex,
                            modifier = Modifier.size(64.dp),
                            borderWidth = 1.5.dp,
                            borderColor = AmmaOutline,
                        )
                    }
                    Text(
                        text = surah.arabicName,
                        fontFamily = AmiriFont,
                        fontSize = 32.sp,
                        color = AmmaInk,
                    )
                    Text(
                        text = surah.transliteration,
                        style = MaterialTheme.typography.titleLarge,
                        color = AmmaInk,
                    )
                }
            }

            if (isSolved) {
                InlineFeedbackBanner(message = "Hebat! Jawabanmu tepat!", isSuccess = true)
            } else if (wrongShake > 0) {
                InlineFeedbackBanner(message = "Hampir benar! Yuk coba pilihan lain.", isSuccess = false)
            }

            Column(
                modifier = Modifier.fillMaxWidth().shakeOnError(wrongShake),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                choices.forEach { optionIndex ->
                    val option = appState.surahs[optionIndex]
                    val isSelected = selectedChoice == optionIndex
                    val isCorrectOption = optionIndex == quizIndex
                    val bg = when {
                        isSelected && isCorrectOption -> AmmaSuccessContainer
                        isSelected && !isCorrectOption -> AmmaErrorContainer
                        isSolved && isCorrectOption -> AmmaSuccessContainer
                        else -> AmmaSurface
                    }
                    val border = when {
                        isSelected && isCorrectOption -> AmmaSuccess
                        isSelected && !isCorrectOption -> AmmaError
                        isSolved && isCorrectOption -> AmmaSuccess
                        else -> AmmaOutline
                    }

                    SectionCard(
                        modifier = Modifier.fillMaxWidth(),
                        containerColor = bg,
                        borderColor = border,
                        onClick = {
                            if (!isSolved) {
                                selectedChoice = optionIndex
                                if (isCorrectOption) {
                                    isSolved = true
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                } else {
                                    wrongShake++
                                }
                            }
                        },
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = if (ageGroup == AgeGroup.KECIL) 64.dp else 54.dp)
                                .padding(horizontal = 16.dp, vertical = if (ageGroup == AgeGroup.KECIL) 18.dp else 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = option.translation,
                                style = MaterialTheme.typography.titleMedium,
                                color = AmmaInk,
                                modifier = Modifier.weight(1f),
                            )
                            if (isSelected || (isSolved && isCorrectOption)) {
                                Icon(
                                    imageVector = if (isCorrectOption) AmmaIcons.Check else AmmaIcons.Close,
                                    contentDescription = null,
                                    tint = if (isCorrectOption) AmmaSuccess else AmmaError,
                                    modifier = Modifier.size(19.dp),
                                )
                            }
                        }
                    }
                }
            }
        }

        if (isSolved) {
            val maxPool = (appState.completedCount + 1).coerceIn(2, 37)
            Surface(modifier = Modifier.fillMaxWidth(), color = AmmaSurface, shadowElevation = 4.dp) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    SecondaryButton(
                        label = "Kembali",
                        onClick = { appState.popBack() },
                        modifier = Modifier.weight(0.8f),
                    )
                    PrimaryButton(
                        label = "Berikutnya",
                        onClick = {
                            val candidates = (0 until maxPool).filter { it != quizIndex }
                            quizIndex = candidates.randomOrNull() ?: ((quizIndex + 1) % 37)
                        },
                        modifier = Modifier.weight(1.2f),
                        trailingIcon = AmmaIcons.ChevronRight,
                    )
                }
            }
        }
    }
}
