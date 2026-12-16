package id.amma

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MapScreen(appState: AmmaAppState) {
    val pagerState = rememberPagerState(initialPage = appState.viewedWorld) { 9 }
    val reduceMotion = rememberReduceMotion()
    var lockedPromptIndex by remember { mutableStateOf<Int?>(null) }

    LaunchedEffect(appState.viewedWorld) {
        if (pagerState.currentPage != appState.viewedWorld) {
            pagerState.animateScrollToPage(appState.viewedWorld)
        }
    }

    LaunchedEffect(pagerState.settledPage) {
        appState.viewedWorld = pagerState.settledPage
    }

    val pulseScale = if (!reduceMotion) {
        val transition = rememberInfiniteTransition(label = "activePulse")
        transition.animateFloat(
            initialValue = 1f,
            targetValue = 1.06f,
            animationSpec = infiniteRepeatable(
                animation = tween(1200, easing = EaseOutStrong),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "nodePulse",
        ).value
    } else {
        1f
    }

    val currentWorld = pagerState.currentPage
    val activeSurah = appState.surahs[appState.activeSurahIndex]

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(WorldSkyColors[currentWorld], AmmaBackground)))
    ) {
        // Minimal Top Bar: World Selector + Nuri Island Avatar + Streak/XP Pill
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Surface(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .pressScale { appState.navigate(Route.WorldAtlas) },
                shape = PillShape,
                color = AmmaSurface,
                border = BorderStroke(1.dp, AmmaOutline),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = AmmaIcons.MapExplore,
                        contentDescription = null,
                        tint = AmmaPrimary,
                        modifier = Modifier.size(17.dp),
                    )
                    Text(
                        text = worlds[currentWorld],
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

            Surface(
                modifier = Modifier
                    .size(48.dp)
                    .semantics { contentDescription = "Pulauku dan Nuri" }
                    .pressScale { appState.navigate(Route.Island) },
                shape = CircleShape,
                color = AmmaSurface,
                border = BorderStroke(1.dp, AmmaOutline),
            ) {
                Image(
                    painter = painterResource(if (appState.hasCrown) R.drawable.royal else R.drawable.nuri),
                    contentDescription = "Pulauku",
                    modifier = Modifier.fillMaxSize().padding(4.dp).clip(CircleShape),
                    contentScale = ContentScale.Crop,
                )
            }

            Surface(
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .semantics { contentDescription = "Progres dan lencana" }
                    .pressScale { appState.navigate(Route.Progress) },
                shape = PillShape,
                color = AmmaSurface,
                border = BorderStroke(1.dp, AmmaOutline),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(AmmaIcons.Flame, contentDescription = null, tint = AmmaWarmAccent, modifier = Modifier.size(15.dp))
                    Text("${appState.streakCount}", style = MaterialTheme.typography.labelMedium, color = AmmaInk)
                    Icon(AmmaIcons.Star, contentDescription = null, tint = AmmaPrimary, modifier = Modifier.size(15.dp))
                    Text("${appState.completedCount * 30}", style = MaterialTheme.typography.labelMedium, color = AmmaInk)
                }
            }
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

                val topMargin = 18.dp
                val bottomMargin = 34.dp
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
                    val boxWidth = minOf(width * 0.44f, 164.dp)

                    Column(
                        modifier = Modifier
                            .offset(x = width * px - boxWidth / 2, y = py - diameter / 2)
                            .width(boxWidth)
                            .scale(if (isActive) pulseScale else 1f)
                            .pressScale {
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
                            SurahIconMedallion(
                                surahIndex = surahIdx,
                                modifier = Modifier.size(diameter),
                                shape = CircleShape,
                                borderWidth = if (isActive) 3.dp else 2.dp,
                                borderColor = ringColor,
                                alpha = if (isUnlocked) 1f else 0.52f,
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
                                    .size(23.dp)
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
                                    modifier = Modifier.size(12.dp),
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

        // Compact 1-Row Bottom Dock + 9-dot world indicator
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                for (dot in 0 until 9) {
                    val selected = dot == currentWorld
                    Box(
                        modifier = Modifier
                            .size(width = if (selected) 16.dp else 6.dp, height = 6.dp)
                            .clip(PillShape)
                            .background(if (selected) AmmaPrimary else AmmaOutline),
                    )
                }
            }

            val unlockedIdx = appState.newlyUnlockedSurahIndex
            val unlockedWorld = appState.newlyUnlockedWorldIndex
            if (!appState.seenMapTour) {
                NuriStepGuideCard(
                    steps = listOf(
                        GuideStepContent(
                            title = "Ketuk Surah Aktif",
                            message = "Ketuk ikon ${activeSurah.transliteration} atau tombol Mulai di bawah ya!",
                        ),
                        GuideStepContent(
                            title = "Geser 9 Negeri",
                            message = "Geser layar ke kiri atau kanan untuk melihat semua negeri Juz Amma.",
                        ),
                        GuideStepContent(
                            title = "Coba Tab Mushaf",
                            message = "Di Mushaf kamu bisa baca, dengar murotal, dan main Ayat Rumpang.",
                        ),
                    ),
                    visible = true,
                    finishLabel = "Ayo Main!",
                    onDismissOrFinish = { appState.markGuideSeen("guide_map") },
                )
            } else if (unlockedIdx != null) {
                val unlockedSurah = appState.surahs[unlockedIdx]
                NuriUnlockBanner(
                    surah = unlockedSurah,
                    surahIndex = unlockedIdx,
                    worldName = unlockedWorld?.let { worlds[it] },
                    bonusLabel = appState.newlyUnlockedBonusLabel,
                    onDismiss = { appState.consumeNewlyUnlocked() },
                    onOpenUnlocked = {
                        appState.consumeNewlyUnlocked()
                        appState.navigate(Route.SurahDetail(unlockedIdx))
                    },
                )
            }

            SectionCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Image(
                        painter = painterResource(covers[activeSurah.index]),
                        contentDescription = activeSurah.transliteration,
                        modifier = Modifier
                            .size(44.dp)
                            .clip(TileShape)
                            .background(SurahHeroTints[activeSurah.index]),
                        contentScale = ContentScale.Crop,
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = activeSurah.transliteration,
                            style = MaterialTheme.typography.titleSmall,
                            color = AmmaInk,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = "${activeSurah.totalVerses} ayat · ${appState.completedCount}/37",
                            style = MaterialTheme.typography.labelSmall,
                            color = AmmaInkSecondary,
                            maxLines = 1,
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
                    .padding(bottom = 26.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Image(
                        painter = painterResource(covers[targetSurah.index]),
                        contentDescription = null,
                        modifier = Modifier.size(50.dp).clip(TileShape).alpha(0.75f),
                        contentScale = ContentScale.Crop,
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${targetSurah.transliteration} belum terbuka",
                            style = MaterialTheme.typography.titleMedium,
                            color = AmmaInk,
                        )
                        Text(
                            text = "Yuk selesaikan ${prerequisiteSurah.transliteration} dulu ya!",
                            style = MaterialTheme.typography.bodyMedium,
                            color = AmmaInkSecondary,
                        )
                    }
                }

                // Max 2 buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    SecondaryButton(
                        label = "Baca Dulu",
                        onClick = {
                            lockedPromptIndex = null
                            appState.navigate(Route.Reader(targetSurah.index))
                        },
                        modifier = Modifier.weight(0.8f),
                        leadingIcon = AmmaIcons.BookOpen,
                    )
                    PrimaryButton(
                        label = "Main ${activeSurah.transliteration}",
                        onClick = {
                            lockedPromptIndex = null
                            appState.navigate(Route.SurahDetail(activeSurah.index))
                        },
                        modifier = Modifier.weight(1.2f),
                    )
                }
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
            subtitle = "${appState.completedCount}/37",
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
                        verticalArrangement = Arrangement.spacedBy(6.dp),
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
                                    text = "${w + 1}",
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
                                        .size(22.dp)
                                        .clip(CircleShape)
                                        .background(AmmaSuccess),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = AmmaIcons.Check,
                                        contentDescription = "Selesai",
                                        tint = Color.White,
                                        modifier = Modifier.size(13.dp),
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = worlds[w],
                                style = MaterialTheme.typography.titleSmall,
                                color = AmmaInk,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f),
                            )
                            Text(
                                text = "$doneInWorld/$totalInWorld",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = if (doneInWorld == totalInWorld) AmmaSuccess else AmmaPrimary,
                            )
                        }
                    }
                }
            }
        }
    }
}
