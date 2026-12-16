package id.amma

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
        Text(
            text = "Mushaf Juz Amma",
            style = MaterialTheme.typography.headlineMedium,
            color = AmmaInk,
        )
        Text(
            text = "37 surah · bebas dibaca dan didengarkan kapan saja",
            style = MaterialTheme.typography.bodyMedium,
            color = AmmaInkSecondary,
        )

        Spacer(Modifier.height(10.dp))

        if (bookmarkedIdx in 0 until 37) {
            val markedSurah = appState.surahs[bookmarkedIdx]
            val markedVerse = (appState.bookmarkedVerses[bookmarkedIdx] ?: 0) + 1
            SectionCard(
                modifier = Modifier.fillMaxWidth(),
                containerColor = AmmaPrimaryContainer,
                borderColor = AmmaPrimary.copy(alpha = 0.25f),
                onClick = { appState.navigate(Route.Reader(bookmarkedIdx)) },
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(TileShape)
                            .background(AmmaPrimary),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = AmmaIcons.BookmarkFilled,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Lanjutkan Bacaan",
                            style = MaterialTheme.typography.labelMedium,
                            color = AmmaPrimary,
                        )
                        Text(
                            text = "${markedSurah.transliteration} · Ayat $markedVerse",
                            style = MaterialTheme.typography.titleSmall,
                            color = AmmaInk,
                        )
                    }
                    Icon(
                        imageVector = AmmaIcons.ChevronRight,
                        contentDescription = null,
                        tint = AmmaPrimary,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
        }

        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = {
                Text("Cari surah atau arti (mis. An-Nas, 78)", style = MaterialTheme.typography.bodyMedium)
            },
            leadingIcon = {
                Icon(AmmaIcons.Search, contentDescription = null, tint = AmmaInkSecondary, modifier = Modifier.size(20.dp))
            },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { searchQuery = "" }) {
                        Icon(AmmaIcons.Close, contentDescription = "Hapus pencarian", tint = AmmaInkSecondary, modifier = Modifier.size(18.dp))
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
                label = { Text("Mushaf (78–114)", maxLines = 1) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = AmmaPrimaryContainer,
                    selectedLabelColor = AmmaOnPrimaryContainer,
                ),
            )
            FilterChip(
                selected = !sortMushafOrder,
                onClick = { sortMushafOrder = false },
                label = { Text("Terpendek (114–78)", maxLines = 1) },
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
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Surah tidak ditemukan",
                        style = MaterialTheme.typography.titleMedium,
                        color = AmmaInk,
                    )
                    SecondaryButton(label = "Tampilkan Semua", onClick = { searchQuery = "" })
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentPadding = PaddingValues(top = 4.dp, bottom = 14.dp),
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
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(TileShape)
                                    .background(if (isDone) AmmaSuccessContainer else AmmaPrimaryContainer),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = "${surah.number}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = if (isDone) AmmaSuccess else AmmaPrimary,
                                )
                            }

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
                                            modifier = Modifier.size(15.dp),
                                        )
                                    }
                                    if (isDone) {
                                        Icon(
                                            imageVector = AmmaIcons.Check,
                                            contentDescription = "Selesai",
                                            tint = AmmaSuccess,
                                            modifier = Modifier.size(15.dp),
                                        )
                                    }
                                }
                                Text(
                                    text = "${surah.translation} · ${surah.totalVerses} ayat",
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
            subtitle = "Surah ${surah.number} · ${surah.totalVerses} ayat",
            onBack = { appState.popBack() },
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
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        // Audio & Reading Controls Bar
        SectionCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    val isSurahActive = audio.activeSurahIndex == surahIndex && (audio.isPlaying || audio.isPaused)
                    val isChainPlaying = isSurahActive && audio.isChaining && audio.isPlaying
                    val isChainPaused = isSurahActive && audio.isChaining && audio.isPaused

                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clip(ButtonShape)
                            .clickable { audio.toggleSurahChain(surahIndex, surah.totalVerses) },
                        shape = ButtonShape,
                        color = if (isSurahActive) AmmaSuccess else AmmaPrimary,
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                        ) {
                            Icon(
                                imageVector = if (isChainPlaying) AmmaIcons.Pause else AmmaIcons.Play,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = when {
                                    isChainPlaying -> "Jeda Surah (Ayat ${activeVerse + 1})"
                                    isChainPaused -> "Lanjut (Ayat ${activeVerse + 1})"
                                    else -> "Putar Semua Ayat"
                                },
                                style = MaterialTheme.typography.labelLarge.copy(fontSize = 14.sp),
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }

                    if (isSurahActive) {
                        Surface(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(ButtonShape)
                                .clickable { audio.stop() },
                            shape = ButtonShape,
                            color = AmmaErrorContainer,
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = AmmaIcons.Stop,
                                    contentDescription = "Berhenti",
                                    tint = AmmaError,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                    }

                    Surface(
                        modifier = Modifier
                            .clip(ButtonShape)
                            .clickable { audio.cycleRepeat() },
                        shape = ButtonShape,
                        color = AmmaPrimaryContainer,
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 11.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            Icon(
                                imageVector = AmmaIcons.Repeat,
                                contentDescription = "Ulangi ayat",
                                tint = AmmaPrimary,
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = "${audio.repeatCount}×",
                                style = MaterialTheme.typography.labelLarge.copy(fontSize = 14.sp),
                                color = AmmaPrimary,
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clip(TileShape)
                            .clickable { appState.toggleTranslation() },
                        shape = TileShape,
                        color = if (appState.showTranslation) AmmaSuccessContainer else AmmaSurfaceSubtle,
                        border = BorderStroke(1.dp, if (appState.showTranslation) AmmaSuccess.copy(alpha = 0.3f) else AmmaOutline),
                    ) {
                        Text(
                            text = if (appState.showTranslation) "Arti: Tampil" else "Arti: Sembunyi",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (appState.showTranslation) AmmaSuccess else AmmaInkSecondary,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(vertical = 8.dp),
                        )
                    }

                    Surface(
                        modifier = Modifier
                            .clip(TileShape)
                            .clickable { appState.cycleArabicSize() },
                        shape = TileShape,
                        color = AmmaSurfaceSubtle,
                        border = BorderStroke(1.dp, AmmaOutline),
                    ) {
                        Text(
                            text = when (appState.arabicFontSizeSp) {
                                26 -> "Huruf: Kecil"
                                30 -> "Huruf: Sedang"
                                else -> "Huruf: Besar"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = AmmaInk,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        )
                    }
                }
            }
        }

        // Verse List
        LazyColumn(
            state = listState,
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(bottom = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            items(surah.totalVerses, key = { it }) { v ->
                val verse = surah.verses[v]
                val isCurrentVerse = audio.isVerseActive(surahIndex, v)
                val isVersePlaying = isCurrentVerse && audio.isPlaying
                val isBookmarked = appState.isVerseBookmarked(surahIndex, v)

                SectionCard(
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = if (isCurrentVerse) AmmaSuccessContainer.copy(alpha = 0.65f) else AmmaSurface,
                    borderColor = if (isCurrentVerse) AmmaSuccess else AmmaOutline,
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
                                    text = "Ayat ${v + 1}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (isCurrentVerse) Color.White else AmmaPrimary,
                                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.dp),
                                )
                            }

                            if (isCurrentVerse && audio.repeatCount > 1) {
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = "Putaran ${audio.currentRepeatPass}/${audio.repeatCount}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = AmmaSuccess,
                                )
                            }

                            Spacer(Modifier.weight(1f))

                            IconButton(
                                onClick = { appState.toggleBookmark(surahIndex, v) },
                                modifier = Modifier.size(44.dp),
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
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .clickable { audio.toggleVerse(surahIndex, v, surah.totalVerses) },
                                shape = CircleShape,
                                color = if (isCurrentVerse) AmmaSuccess else AmmaPrimaryContainer,
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = if (isVersePlaying) AmmaIcons.Pause else AmmaIcons.Play,
                                        contentDescription = if (isVersePlaying) "Jeda ayat" else "Putar ayat ${v + 1}",
                                        tint = if (isCurrentVerse) Color.White else AmmaPrimary,
                                        modifier = Modifier.size(20.dp),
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
