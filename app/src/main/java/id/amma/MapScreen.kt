package id.amma

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MapScreen(appState: AmmaAppState) {
    val pagerState = rememberPagerState(initialPage = appState.viewedWorld) { 9 }
    val scope = rememberCoroutineScope()
    var lockedPromptIndex by remember { mutableStateOf<Int?>(null) }

    LaunchedEffect(appState.viewedWorld) {
        if (pagerState.currentPage != appState.viewedWorld) {
            pagerState.animateScrollToPage(appState.viewedWorld)
        }
    }

    LaunchedEffect(pagerState.settledPage) {
        appState.viewedWorld = pagerState.settledPage
    }

    val currentWorld = pagerState.currentPage
    val worldRange = levels(currentWorld)
    val worldDoneCount = worldRange.count { it < appState.completedCount }
    val activeSurah = appState.surahs[appState.activeSurahIndex]

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(WorldSkyColors[currentWorld], AmmaBackground)))
    ) {
        // Top Header: World selector + Streak + XP
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Surface(
                modifier = Modifier
                    .weight(1f)
                    .clip(PillShape)
                    .clickable { appState.navigate(Route.WorldAtlas) },
                shape = PillShape,
                color = AmmaSurface,
                border = BorderStroke(1.dp, AmmaOutline),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = AmmaIcons.MapExplore,
                        contentDescription = null,
                        tint = AmmaPrimary,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = "${currentWorld + 1}. ${worlds[currentWorld]}",
                        style = MaterialTheme.typography.titleSmall,
                        color = AmmaInk,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                    Icon(
                        imageVector = AmmaIcons.ChevronDown,
                        contentDescription = "Pilih dunia",
                        tint = AmmaInkSecondary,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }

            StatPill(
                icon = AmmaIcons.Flame,
                value = "${appState.streakCount}",
                iconTint = AmmaWarmAccent,
                contentDescription = "Streak ${appState.streakCount} hari",
                onClick = { appState.switchTab(MainTab.PROGRESS) },
            )
            StatPill(
                icon = AmmaIcons.Star,
                value = "${appState.completedCount * 30} XP",
                iconTint = AmmaPrimary,
                contentDescription = "${appState.completedCount * 30} XP",
                onClick = { appState.switchTab(MainTab.PROGRESS) },
            )
        }

        // Winding Level Path Pager
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.weight(1f).fillMaxWidth(),
        ) { w ->
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val width = maxWidth
                val height = maxHeight
                val positions = levels(w).toList()
                val drift = pagerState.currentPage - w + pagerState.currentPageOffsetFraction

                Image(
                    painter = painterResource(R.drawable.clouds),
                    contentDescription = null,
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            translationX = drift * size.width * 0.12f
                            alpha = if (w == 0) 0.72f else 0.22f
                        },
                    contentScale = ContentScale.Crop,
                )

                // Safe padding inside the pager so nodes never touch top bar or bottom dock
                val topMargin = 20.dp
                val bottomMargin = 38.dp
                val usableHeight = (height - topMargin - bottomMargin).coerceAtLeast(240.dp)
                val diameter = minOf(62.dp, (usableHeight / (positions.size + 0.6f)) * 0.62f)
                val stepY = if (positions.size > 1) {
                    (usableHeight - diameter - 26.dp) / (positions.size - 1)
                } else {
                    0.dp
                }

                fun nodeOffsetX(j: Int): Float =
                    if (w == 0) {
                        listOf(0.65f, 0.36f, 0.65f, 0.36f)[j]
                    } else {
                        if (j % 2 == 0) 0.34f else 0.66f
                    }

                fun nodeCenterY(j: Int) =
                    topMargin + usableHeight - diameter / 2 - 26.dp - stepY * j

                if (w != 0) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        for (j in 0 until positions.lastIndex) {
                            val x1 = size.width * nodeOffsetX(j)
                            val y1 = nodeCenterY(j).toPx()
                            val x2 = size.width * nodeOffsetX(j + 1)
                            val y2 = nodeCenterY(j + 1).toPx()
                            val segmentUnlocked = positions[j + 1] <= appState.completedCount
                            val dotColor = if (segmentUnlocked) AmmaSuccess else Color(0xFF93AFC2)
                            for (d in 1..8) {
                                val t = d / 9f
                                drawCircle(
                                    color = dotColor,
                                    radius = 3.2.dp.toPx(),
                                    center = Offset(x1 + (x2 - x1) * t, y1 + (y2 - y1) * t),
                                )
                            }
                        }
                    }
                }

                positions.forEachIndexed { j, surahIdx ->
                    val px = nodeOffsetX(j)
                    val py = nodeCenterY(j)
                    val isDone = surahIdx < appState.completedCount
                    val isActive = surahIdx == appState.completedCount
                    val isUnlocked = surahIdx <= appState.completedCount
                    val boxWidth = minOf(width * 0.44f, 168.dp)

                    Column(
                        modifier = Modifier
                            .offset(x = width * px - boxWidth / 2, y = py - diameter / 2)
                            .width(boxWidth)
                            .clip(CardShape)
                            .clickable {
                                if (isUnlocked) {
                                    appState.navigate(Route.SurahDetail(surahIdx))
                                } else {
                                    lockedPromptIndex = surahIdx
                                }
                            }
                            .padding(vertical = 2.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            val ringColor = when {
                                isActive -> AmmaPrimary
                                isDone -> AmmaSuccess
                                else -> AmmaOutline
                            }
                            val ringWidth = if (isActive) 3.dp else 2.dp
                            Image(
                                painter = painterResource(covers[surahIdx]),
                                contentDescription = appState.surahs[surahIdx].transliteration,
                                modifier = Modifier
                                    .size(diameter)
                                    .clip(CircleShape)
                                    .background(AmmaSurface)
                                    .border(ringWidth, ringColor, CircleShape)
                                    .padding(3.dp)
                                    .clip(CircleShape)
                                    .alpha(if (isUnlocked) 1f else 0.58f),
                                contentScale = ContentScale.Crop,
                            )

                            val badgeColor = when {
                                isDone -> AmmaSuccess
                                isActive -> AmmaPrimary
                                else -> AmmaInkSecondary
                            }
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .offset(x = 2.dp, y = 2.dp)
                                    .size(24.dp)
                                    .clip(CircleShape)
                                    .background(badgeColor)
                                    .border(1.5.dp, AmmaSurface, CircleShape),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = when {
                                        isDone -> AmmaIcons.Check
                                        isActive -> AmmaIcons.Play
                                        else -> AmmaIcons.Lock
                                    },
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(13.dp),
                                )
                            }
                        }

                        Spacer(Modifier.height(4.dp))

                        Surface(
                            shape = PillShape,
                            color = if (isActive) AmmaPrimary else AmmaSurface,
                            border = if (isActive) null else BorderStroke(1.dp, AmmaOutline),
                            shadowElevation = if (isActive) 3.dp else 1.dp,
                        ) {
                            Text(
                                text = appState.surahs[surahIdx].transliteration,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (isActive) Color.White else AmmaInk,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 11.dp, vertical = 4.dp),
                            )
                        }
                    }
                }
            }
        }

        // Sticky Active-Mission Card at bottom of Map
        SectionCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 8.dp),
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = "${worlds[currentWorld]} · $worldDoneCount/${worldRange.count()} selesai",
                        style = MaterialTheme.typography.labelMedium,
                        color = AmmaInkSecondary,
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = {
                                if (currentWorld > 0) {
                                    scope.launch { pagerState.animateScrollToPage(currentWorld - 1) }
                                }
                            },
                            enabled = currentWorld > 0,
                            modifier = Modifier.size(32.dp),
                        ) {
                            Icon(
                                imageVector = AmmaIcons.ArrowBack,
                                contentDescription = "Dunia sebelumnya",
                                tint = if (currentWorld > 0) AmmaInk else AmmaOutline,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                        Text(
                            text = "${currentWorld + 1}/9",
                            style = MaterialTheme.typography.labelMedium,
                            color = AmmaInk,
                        )
                        IconButton(
                            onClick = {
                                if (currentWorld < 8) {
                                    scope.launch { pagerState.animateScrollToPage(currentWorld + 1) }
                                }
                            },
                            enabled = currentWorld < 8,
                            modifier = Modifier.size(32.dp),
                        ) {
                            Icon(
                                imageVector = AmmaIcons.ChevronRight,
                                contentDescription = "Dunia berikutnya",
                                tint = if (currentWorld < 8) AmmaInk else AmmaOutline,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Image(
                        painter = painterResource(covers[activeSurah.index]),
                        contentDescription = activeSurah.transliteration,
                        modifier = Modifier
                            .size(46.dp)
                            .clip(TileShape)
                            .background(SurahHeroTints[activeSurah.index]),
                        contentScale = ContentScale.Crop,
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (appState.completedCount >= 37) {
                                "Semua surah selesai · ${activeSurah.transliteration}"
                            } else {
                                "Berikutnya: ${activeSurah.transliteration}"
                            },
                            style = MaterialTheme.typography.titleSmall,
                            color = AmmaInk,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = "${activeSurah.translation} · ${activeSurah.totalVerses} ayat",
                            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp),
                            color = AmmaInkSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    PrimaryButton(
                        label = if (appState.completedCount >= 37) "Ulangi" else "Mulai",
                        onClick = { appState.navigate(Route.SurahDetail(activeSurah.index)) },
                        trailingIcon = AmmaIcons.ChevronRight,
                    )
                }
            }
        }
    }

    val lockedIdx = lockedPromptIndex
    if (lockedIdx != null) {
        val targetSurah = appState.surahs[lockedIdx]
        val prerequisiteSurah = appState.surahs[(lockedIdx - 1).coerceAtLeast(0)]
        ModalBottomSheet(
            onDismissRequest = { lockedPromptIndex = null },
            containerColor = AmmaSurface,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Image(
                        painter = painterResource(covers[targetSurah.index]),
                        contentDescription = null,
                        modifier = Modifier
                            .size(56.dp)
                            .clip(TileShape)
                            .alpha(0.75f),
                        contentScale = ContentScale.Crop,
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Misi ${targetSurah.transliteration} terkunci",
                            style = MaterialTheme.typography.titleLarge,
                            color = AmmaInk,
                        )
                        Text(
                            text = "${targetSurah.translation} · ${targetSurah.totalVerses} ayat",
                            style = MaterialTheme.typography.bodyMedium,
                            color = AmmaInkSecondary,
                        )
                    }
                }

                Text(
                    text = "Selesaikan misi ${prerequisiteSurah.transliteration} terlebih dahulu untuk membuka misi ini. Kamu tetap bebas membaca dan mendengarkan ayatnya kapan saja.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = AmmaInk,
                )

                PrimaryButton(
                    label = "Buka Misi ${activeSurah.transliteration}",
                    onClick = {
                        lockedPromptIndex = null
                        appState.navigate(Route.SurahDetail(activeSurah.index))
                    },
                    modifier = Modifier.fillMaxWidth(),
                    trailingIcon = AmmaIcons.ChevronRight,
                )
                SecondaryButton(
                    label = "Baca & Dengarkan ${targetSurah.transliteration}",
                    onClick = {
                        lockedPromptIndex = null
                        appState.navigate(Route.Reader(targetSurah.index))
                    },
                    modifier = Modifier.fillMaxWidth(),
                    leadingIcon = AmmaIcons.BookOpen,
                )
            }
        }
    }
}

@Composable
fun WorldAtlasScreen(appState: AmmaAppState) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(WorldSkyColors[appState.viewedWorld], AmmaBackground)))
    ) {
        AppTopBar(
            title = "Atlas 9 Negeri",
            subtitle = "${appState.completedCount} dari 37 surah selesai",
            onBack = { appState.popBack() },
        )

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(9) { w ->
                val range = levels(w)
                val doneInWorld = range.count { it < appState.completedCount }
                val totalInWorld = range.count()
                val isCurrent = w == appState.viewedWorld
                val isWorldUnlocked = range.first <= appState.completedCount

                SectionCard(
                    modifier = Modifier.fillMaxWidth(),
                    borderColor = if (isCurrent) AmmaPrimary else AmmaOutline,
                    onClick = {
                        appState.viewedWorld = w
                        appState.popBack()
                    },
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(1.1f)
                                .clip(TileShape)
                                .background(WorldSkyColors[w]),
                            contentAlignment = Alignment.Center,
                        ) {
                            Image(
                                painter = painterResource(covers[range.first]),
                                contentDescription = worlds[w],
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(10.dp)
                                    .clip(TileShape)
                                    .alpha(if (isWorldUnlocked) 1f else 0.65f),
                                contentScale = ContentScale.Crop,
                            )
                            Surface(
                                modifier = Modifier.align(Alignment.TopStart).padding(6.dp),
                                shape = PillShape,
                                color = AmmaSurface,
                            ) {
                                Text(
                                    text = "Dunia ${w + 1}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = AmmaInk,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                )
                            }
                            if (doneInWorld == totalInWorld) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(6.dp)
                                        .size(24.dp)
                                        .clip(CircleShape)
                                        .background(AmmaSuccess),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = AmmaIcons.Check,
                                        contentDescription = "Selesai",
                                        tint = Color.White,
                                        modifier = Modifier.size(14.dp),
                                    )
                                }
                            }
                        }

                        Text(
                            text = worlds[w],
                            style = MaterialTheme.typography.titleSmall,
                            color = AmmaInk,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "Level ${range.first + 1}–${range.last + 1}",
                                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                                color = AmmaInkSecondary,
                            )
                            Text(
                                text = "$doneInWorld/$totalInWorld",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = if (doneInWorld == totalInWorld) AmmaSuccess else AmmaPrimary,
                            )
                        }
                    }
                }
            }
        }
    }
}
