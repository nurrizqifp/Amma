package id.amma

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun SurahDetailScreen(appState: AmmaAppState, surahIndex: Int) {
    val surah = appState.surahs[surahIndex]
    val worldIdx = world(surahIndex)
    val isDone = surahIndex < appState.completedCount

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(SurahHeroTints[surahIndex], AmmaBackground)))
    ) {
        AppTopBar(
            title = surah.transliteration,
            subtitle = "${worlds[worldIdx]} · Level ${surahIndex + 1}/37",
            onBack = { appState.popBack() },
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            SectionCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .widthIn(max = 220.dp)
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
                        text = "Surah ${surah.transliteration}",
                        style = MaterialTheme.typography.headlineMedium,
                        color = AmmaInk,
                        textAlign = TextAlign.Center,
                    )

                    Text(
                        text = "${surah.translation} · ${surah.totalVerses} ayat · Surah ke-${surah.number}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = AmmaInkSecondary,
                        textAlign = TextAlign.Center,
                    )

                    Surface(
                        shape = PillShape,
                        color = if (isDone) AmmaSuccessContainer else AmmaPrimaryContainer,
                    ) {
                        Text(
                            text = if (isDone) "Misi Selesai · Bisa Diulang" else "Siap Dipelajari (+30 XP)",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (isDone) AmmaSuccess else AmmaPrimary,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                        )
                    }
                }
            }

            PrimaryButton(
                label = if (isDone) "Ulangi Misi" else "Mulai Misi",
                onClick = { appState.navigate(Route.Mission(surahIndex, MissionStep.EXPLORE)) },
                modifier = Modifier.fillMaxWidth(),
                leadingIcon = AmmaIcons.Play,
                trailingIcon = AmmaIcons.ChevronRight,
            )

            // Concise 5-step mission roadmap preview
            SectionCard(modifier = Modifier.fillMaxWidth(), containerColor = AmmaSurfaceSubtle) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Alur Misi (5 Langkah)",
                        style = MaterialTheme.typography.titleSmall,
                        color = AmmaInk,
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        MissionStep.entries.forEach { step ->
                            Column(
                                modifier = Modifier.weight(1f),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(26.dp)
                                        .clip(PillShape)
                                        .background(AmmaPrimaryContainer),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = "${step.stepNumber}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = AmmaPrimary,
                                    )
                                }
                                Text(
                                    text = step.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = AmmaInkSecondary,
                                    textAlign = TextAlign.Center,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }
            }

            // Secondary Quick Actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                QuickActionTile(
                    icon = AmmaIcons.BookOpen,
                    title = "Baca & Dengar",
                    subtitle = "Teks Arab + audio",
                    onClick = { appState.navigate(Route.Reader(surahIndex)) },
                    modifier = Modifier.weight(1f),
                )
                QuickActionTile(
                    icon = AmmaIcons.Refresh,
                    title = "Murajaah",
                    subtitle = "Latihan ingat ayat",
                    onClick = {
                        appState.navigate(
                            Route.Mission(surahIndex, MissionStep.REVIEW, standaloneReview = true)
                        )
                    },
                    modifier = Modifier.weight(1f),
                )
            }

            QuickActionTile(
                icon = AmmaIcons.Quiz,
                title = "Kuis Makna Surah",
                subtitle = "Tebak arti nama surah ${surah.transliteration}",
                onClick = { appState.navigate(Route.Quiz(surahIndex)) },
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(Modifier.height(8.dp))
        }
    }
}

@Composable
private fun QuickActionTile(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    SectionCard(modifier = modifier, onClick = onClick) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(TileShape)
                    .background(AmmaPrimaryContainer),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icon, contentDescription = null, tint = AmmaPrimary, modifier = Modifier.size(19.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = AmmaInk,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = AmmaInkSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
fun RewardScreen(appState: AmmaAppState, surahIndex: Int, fresh: Boolean) {
    val surah = appState.surahs[surahIndex]
    var opened by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(SurahHeroTints[surahIndex], AmmaBackground)))
    ) {
        AppTopBar(
            title = "Misi ${surah.transliteration}",
            subtitle = if (fresh) "Pencapaian baru!" else "Latihan selesai",
            onClose = { appState.goHomeToMap(world(appState.activeSurahIndex)) },
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            SectionCard(
                modifier = Modifier.fillMaxWidth(),
                onClick = if (!opened) { { opened = true } } else null,
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Surface(
                        shape = PillShape,
                        color = if (fresh) AmmaSuccessContainer else AmmaPrimaryContainer,
                    ) {
                        Text(
                            text = if (fresh) "+30 XP Diraih" else "Latihan Selesai",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (fresh) AmmaSuccess else AmmaPrimary,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                        )
                    }

                    if (!opened) {
                        Image(
                            painter = painterResource(R.drawable.gift),
                            contentDescription = "Buka hadiah lencana",
                            modifier = Modifier.size(136.dp),
                        )
                        Text(
                            text = "Ketuk kotak hadiah untuk membuka lencana",
                            style = MaterialTheme.typography.titleMedium,
                            color = AmmaInk,
                            textAlign = TextAlign.Center,
                        )
                        PrimaryButton(
                            label = "Buka Hadiah",
                            onClick = { opened = true },
                            leadingIcon = AmmaIcons.Sparkle,
                        )
                    } else {
                        AnimatedVisibility(visible = true, enter = fadeIn() + scaleIn()) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Image(
                                    painter = painterResource(covers[surahIndex]),
                                    contentDescription = "Lencana ${surah.transliteration}",
                                    modifier = Modifier
                                        .size(148.dp)
                                        .clip(CardShape)
                                        .background(SurahHeroTints[surahIndex]),
                                    contentScale = ContentScale.Crop,
                                )
                                Text(
                                    text = "Lencana ${surah.transliteration}",
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = AmmaInk,
                                    textAlign = TextAlign.Center,
                                )
                                Text(
                                    text = "Misi selesai! Lencana ini sekarang tersimpan di koleksi dan siap dilihat di Pulauku.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = AmmaInkSecondary,
                                    textAlign = TextAlign.Center,
                                )
                            }
                        }
                    }
                }
            }

            if (opened) {
                if (surahIndex < 36) {
                    val nextSurah = appState.surahs[surahIndex + 1]
                    PrimaryButton(
                        label = "Lanjut ke ${nextSurah.transliteration}",
                        onClick = {
                            appState.viewedWorld = world(surahIndex + 1)
                            appState.replaceTop(Route.SurahDetail(surahIndex + 1))
                        },
                        modifier = Modifier.fillMaxWidth(),
                        trailingIcon = AmmaIcons.ChevronRight,
                    )
                }

                SecondaryButton(
                    label = "Kembali ke Peta",
                    onClick = { appState.goHomeToMap(world(appState.activeSurahIndex)) },
                    modifier = Modifier.fillMaxWidth(),
                    leadingIcon = AmmaIcons.MapExplore,
                )

                SecondaryButton(
                    label = "Coba Kuis Makna",
                    onClick = { appState.replaceTop(Route.Quiz(surahIndex)) },
                    modifier = Modifier.fillMaxWidth(),
                    leadingIcon = AmmaIcons.Quiz,
                )
            }
        }
    }
}

@Composable
fun QuizScreen(appState: AmmaAppState, initialSurahIndex: Int) {
    var quizIndex by remember { mutableIntStateOf(initialSurahIndex) }
    val surah = appState.surahs[quizIndex]

    val choices = remember(quizIndex) {
        val distractors = (0 until 37)
            .filter { it != quizIndex && appState.surahs[it].translation != surah.translation }
            .shuffled()
            .take(3)
        (listOf(quizIndex) + distractors).shuffled()
    }

    var selectedChoice by remember(quizIndex) { mutableStateOf<Int?>(null) }
    var isSolved by remember(quizIndex) { mutableStateOf(false) }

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
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            SectionCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = "Apa arti nama surah ini?",
                        style = MaterialTheme.typography.titleMedium,
                        color = AmmaInkSecondary,
                    )
                    Text(
                        text = surah.arabicName,
                        fontFamily = AmiriFont,
                        fontSize = 32.sp,
                        color = AmmaInk,
                    )
                    Text(
                        text = surah.transliteration,
                        style = MaterialTheme.typography.headlineMedium,
                        color = AmmaInk,
                    )
                }
            }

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
                            if (isCorrectOption) isSolved = true
                        }
                    },
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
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
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                }
            }

            if (selectedChoice != null) {
                InlineFeedbackBanner(
                    message = if (isSolved) {
                        "Tepat! ${surah.transliteration} berarti \"${surah.translation}\"."
                    } else {
                        "Belum tepat, coba pilih arti lainnya."
                    },
                    isSuccess = isSolved,
                )
            }

            if (isSolved) {
                val maxPool = (appState.completedCount + 1).coerceIn(2, 37)
                PrimaryButton(
                    label = "Kuis Surah Berikutnya",
                    onClick = {
                        val candidates = (0 until maxPool).filter { it != quizIndex }
                        quizIndex = candidates.randomOrNull() ?: ((quizIndex + 1) % 37)
                    },
                    modifier = Modifier.fillMaxWidth(),
                    trailingIcon = AmmaIcons.ChevronRight,
                )
                SecondaryButton(
                    label = "Kembali",
                    onClick = { appState.popBack() },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}
