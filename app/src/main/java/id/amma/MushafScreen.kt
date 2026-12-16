package id.amma

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun MushafScreen(appState: AmmaAppState) {
    var searchQuery by remember { mutableStateOf("") }
    var sortMushafOrder by remember { mutableStateOf(true) }

    val orderedSurahs = remember(sortMushafOrder, appState.surahs) {
        if (sortMushafOrder) appState.surahs.sortedBy { it.number } else appState.surahs
    }

    val filteredSurahs = remember(searchQuery, orderedSurahs) {
        val q = searchQuery.trim().lowercase()
        if (q.isEmpty()) orderedSurahs
        else orderedSurahs.filter { s ->
            s.transliteration.lowercase().contains(q) ||
                s.translation.lowercase().contains(q) ||
                s.number.toString() == q ||
                s.arabicName.contains(q)
        }
    }

    val bookmarkedIdx = if (appState.bookmarkedSurahNumber in 78..114) {
        114 - appState.bookmarkedSurahNumber
    } else {
        -1
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(AmmaPrimaryContainer.copy(alpha = 0.45f), AmmaBackground)))
            .padding(horizontal = 14.dp)
    ) {
        Spacer(Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = "Mushaf",
                style = MaterialTheme.typography.headlineMedium,
                color = AmmaInk,
            )
            if (bookmarkedIdx in 0 until 37) {
                val markedSurah = appState.surahs[bookmarkedIdx]
                val markedVerse = (appState.bookmarkedVerses[bookmarkedIdx] ?: 0) + 1
                Surface(
                    modifier = Modifier.pressScale { appState.navigate(Route.Reader(bookmarkedIdx)) },
                    shape = PillShape,
                    color = AmmaPrimaryContainer,
                    border = BorderStroke(1.dp, AmmaPrimary.copy(alpha = 0.25f)),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = AmmaIcons.BookmarkFilled,
                            contentDescription = null,
                            tint = AmmaPrimary,
                            modifier = Modifier.size(14.dp),
                        )
                        Text(
                            text = "${markedSurah.transliteration} $markedVerse",
                            style = MaterialTheme.typography.labelMedium,
                            color = AmmaPrimary,
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(10.dp))

        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = {
                Text("Cari surah...", style = MaterialTheme.typography.bodyMedium)
            },
            leadingIcon = {
                Icon(AmmaIcons.Search, contentDescription = null, tint = AmmaInkSecondary, modifier = Modifier.size(19.dp))
            },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { searchQuery = "" }) {
                        Icon(AmmaIcons.Close, contentDescription = "Hapus", tint = AmmaInkSecondary, modifier = Modifier.size(18.dp))
                    }
                }
            },
            singleLine = true,
            shape = ButtonShape,
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = AmmaSurface,
                unfocusedContainerColor = AmmaSurface,
                focusedBorderColor = AmmaPrimary,
                unfocusedBorderColor = AmmaOutline,
            ),
        )

        Spacer(Modifier.height(6.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            FilterChip(
                selected = sortMushafOrder,
                onClick = { sortMushafOrder = true },
                label = { Text("78–114", maxLines = 1) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = AmmaPrimaryContainer,
                    selectedLabelColor = AmmaOnPrimaryContainer,
                ),
            )
            FilterChip(
                selected = !sortMushafOrder,
                onClick = { sortMushafOrder = false },
                label = { Text("114–78", maxLines = 1) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = AmmaPrimaryContainer,
                    selectedLabelColor = AmmaOnPrimaryContainer,
                ),
            )
        }

        Spacer(Modifier.height(4.dp))

        if (filteredSurahs.isEmpty()) {
            Box(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentAlignment = Alignment.Center,
            ) {
                SecondaryButton(label = "Reset Pencarian", onClick = { searchQuery = "" })
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentPadding = PaddingValues(top = 4.dp, bottom = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(filteredSurahs, key = { it.number }) { surah ->
                    val isDone = surah.index < appState.completedCount
                    val isBookmarked = appState.bookmarkedSurahNumber == surah.number

                    SectionCard(
                        modifier = Modifier.fillMaxWidth(),
                        onClick = { appState.navigate(Route.Reader(surah.index)) },
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            SurahIconMedallion(
                                surahIndex = surah.index,
                                modifier = Modifier.size(44.dp),
                                shape = TileShape,
                                borderWidth = 1.dp,
                                borderColor = if (isDone) AmmaSuccess.copy(alpha = 0.45f) else AmmaOutline,
                            )

                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Text(
                                        text = surah.transliteration,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = AmmaInk,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    if (isBookmarked) {
                                        Icon(
                                            imageVector = AmmaIcons.BookmarkFilled,
                                            contentDescription = "Ditandai",
                                            tint = AmmaPrimary,
                                            modifier = Modifier.size(14.dp),
                                        )
                                    }
                                    if (isDone) {
                                        Icon(
                                            imageVector = AmmaIcons.Check,
                                            contentDescription = "Selesai",
                                            tint = AmmaSuccess,
                                            modifier = Modifier.size(14.dp),
                                        )
                                    }
                                }
                                Text(
                                    text = "QS ${surah.number} · ${surah.translation} · ${surah.totalVerses} ayat",
                                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp),
                                    color = AmmaInkSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }

                            Text(
                                text = surah.arabicName,
                                fontFamily = AmiriFont,
                                fontSize = 22.sp,
                                color = AmmaInk,
                                textAlign = TextAlign.End,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ReaderScreen(appState: AmmaAppState, surahIndex: Int) {
    val surah = appState.surahs[surahIndex]
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(SurahHeroTints[surahIndex], AmmaBackground)))
    ) {
        AppTopBar(
            title = surah.transliteration,
            subtitle = "${surah.totalVerses} ayat",
            onBack = { appState.popBack() },
            trailing = {
                Surface(
                    modifier = Modifier
                        .padding(end = 6.dp)
                        .heightIn(min = 48.dp)
                        .pressScale { appState.navigate(Route.Cloze(surahIndex)) },
                    shape = PillShape,
                    color = AmmaPrimaryContainer,
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 13.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Icon(
                            imageVector = AmmaIcons.BlankFill,
                            contentDescription = "Latihan ayat rumpang",
                            tint = AmmaPrimary,
                            modifier = Modifier.size(15.dp),
                        )
                        Text(
                            text = "Rumpang",
                            style = MaterialTheme.typography.labelMedium,
                            color = AmmaPrimary,
                        )
                    }
                }
            },
        )
        ReaderContent(
            appState = appState,
            surahIndex = surahIndex,
            modifier = Modifier.weight(1f).fillMaxWidth(),
        )
    }
}

@Composable
fun ReaderContent(
    appState: AmmaAppState,
    surahIndex: Int,
    modifier: Modifier = Modifier,
) {
    val surah = appState.surahs[surahIndex]
    val audio = appState.audio
    val initialVerse = (appState.bookmarkedVerses[surahIndex] ?: 0).coerceIn(0, surah.totalVerses - 1)
    val listState = rememberLazyListState(initialFirstVisibleItemIndex = initialVerse)

    val activeVerse = if (audio.activeSurahIndex == surahIndex) audio.activeVerseIndex else -1
    LaunchedEffect(activeVerse) {
        if (activeVerse in 0 until surah.totalVerses) {
            listState.animateScrollToItem(activeVerse)
        }
    }

    Column(
        modifier = modifier.padding(horizontal = 14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        // Compact 1-Row Audio & Display Control Bar
        SectionCard(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                val isSurahActive = audio.activeSurahIndex == surahIndex && (audio.isPlaying || audio.isPaused)
                val isChainPlaying = isSurahActive && audio.isChaining && audio.isPlaying

                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .pressScale { audio.toggleSurahChain(surahIndex, surah.totalVerses) },
                    shape = TileShape,
                    color = if (isSurahActive) AmmaSuccess else AmmaPrimary,
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                    ) {
                        Icon(
                            imageVector = if (isChainPlaying) AmmaIcons.Pause else AmmaIcons.Play,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(17.dp),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = when {
                                isChainPlaying -> "Jeda"
                                isSurahActive -> "Lanjut"
                                else -> "Putar"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White,
                            maxLines = 1,
                        )
                    }
                }

                if (isSurahActive) {
                    Surface(
                        modifier = Modifier.size(48.dp).pressScale { audio.stop() },
                        shape = TileShape,
                        color = AmmaErrorContainer,
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(AmmaIcons.Stop, contentDescription = "Berhenti", tint = AmmaError, modifier = Modifier.size(18.dp))
                        }
                    }
                }

                Surface(
                    modifier = Modifier.heightIn(min = 48.dp).pressScale { audio.cycleRepeat() },
                    shape = TileShape,
                    color = AmmaPrimaryContainer,
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp)) {
                        Text(
                            text = "${audio.repeatCount}×",
                            style = MaterialTheme.typography.labelMedium,
                            color = AmmaPrimary,
                        )
                    }
                }

                Surface(
                    modifier = Modifier.heightIn(min = 48.dp).pressScale { appState.toggleTranslation() },
                    shape = TileShape,
                    color = if (appState.showTranslation) AmmaSuccessContainer else AmmaSurfaceSubtle,
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp)) {
                        Text(
                            text = "Arti",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (appState.showTranslation) AmmaSuccess else AmmaInkSecondary,
                        )
                    }
                }

                Surface(
                    modifier = Modifier.heightIn(min = 48.dp).pressScale { appState.cycleArabicSize() },
                    shape = TileShape,
                    color = AmmaSurfaceSubtle,
                    border = BorderStroke(1.dp, AmmaOutline),
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp)) {
                        Text(
                            text = "Aa",
                            style = MaterialTheme.typography.labelMedium,
                            color = AmmaInk,
                        )
                    }
                }
            }
        }

        LazyColumn(
            state = listState,
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(bottom = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            items(surah.totalVerses, key = { it }) { v ->
                val verse = surah.verses[v]
                val isCurrentVerse = audio.isVerseActive(surahIndex, v)
                val isVersePlaying = isCurrentVerse && audio.isPlaying
                val isBookmarked = appState.isVerseBookmarked(surahIndex, v)

                val cardBg by animateColorAsState(
                    targetValue = if (isCurrentVerse) AmmaSuccessContainer.copy(alpha = 0.65f) else AmmaSurface,
                    animationSpec = tween(200, easing = EaseOutStrong),
                    label = "verseBg$v",
                )
                val cardBorder by animateColorAsState(
                    targetValue = if (isCurrentVerse) AmmaSuccess else AmmaOutline,
                    animationSpec = tween(200, easing = EaseOutStrong),
                    label = "verseBorder$v",
                )

                SectionCard(
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = cardBg,
                    borderColor = cardBorder,
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Surface(
                                shape = PillShape,
                                color = if (isCurrentVerse) AmmaSuccess else AmmaPrimaryContainer,
                            ) {
                                Text(
                                    text = "${v + 1}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (isCurrentVerse) Color.White else AmmaPrimary,
                                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 4.dp),
                                )
                            }

                            Spacer(Modifier.weight(1f))

                            IconButton(
                                onClick = { appState.toggleBookmark(surahIndex, v) },
                                modifier = Modifier.size(48.dp),
                            ) {
                                Icon(
                                    imageVector = if (isBookmarked) AmmaIcons.BookmarkFilled else AmmaIcons.BookmarkOutline,
                                    contentDescription = "Tandai ayat ${v + 1}",
                                    tint = if (isBookmarked) AmmaPrimary else AmmaInkSecondary,
                                    modifier = Modifier.size(20.dp),
                                )
                            }

                            Surface(
                                modifier = Modifier
                                    .size(48.dp)
                                    .pressScale { audio.toggleVerse(surahIndex, v, surah.totalVerses) },
                                shape = CircleShape,
                                color = if (isCurrentVerse) AmmaSuccess else AmmaPrimaryContainer,
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = if (isVersePlaying) AmmaIcons.Pause else AmmaIcons.Play,
                                        contentDescription = if (isVersePlaying) "Jeda" else "Putar ayat ${v + 1}",
                                        tint = if (isCurrentVerse) Color.White else AmmaPrimary,
                                        modifier = Modifier.size(19.dp),
                                    )
                                }
                            }
                        }

                        ArabText(
                            text = verse.text,
                            fontSizeSp = appState.arabicFontSizeSp,
                        )

                        if (appState.showTranslation) {
                            Text(
                                text = verse.translation,
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Normal,
                                ),
                                color = AmmaInk,
                            )
                        }
                    }
                }
            }
        }
    }
}
