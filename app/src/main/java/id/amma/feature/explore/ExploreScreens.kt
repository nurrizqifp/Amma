package id.amma.feature.explore

import id.amma.core.locale.tr

import androidx.compose.animation.core.Animatable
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
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import id.amma.R
import id.amma.core.designsystem.AmmaBackground
import id.amma.core.designsystem.AmmaChunkyCard
import id.amma.core.designsystem.AmmaIcons
import id.amma.core.designsystem.AmmaInk
import id.amma.core.designsystem.AmmaInkSecondary
import id.amma.core.designsystem.AmmaLevelNode
import id.amma.core.designsystem.AmmaOutline
import id.amma.core.designsystem.AmmaPrimary
import id.amma.core.designsystem.AmmaPrimaryDark
import id.amma.core.designsystem.AmmaShadowNeutral
import id.amma.core.designsystem.AmmaSpacing
import id.amma.core.designsystem.AmmaStatChip
import id.amma.core.designsystem.AmmaSuccess
import id.amma.core.designsystem.AmmaSurface
import id.amma.core.designsystem.AmmaWarmAccent
import id.amma.core.designsystem.AppTopBar
import id.amma.core.designsystem.EaseOutStrong
import id.amma.core.designsystem.PillShape
import id.amma.core.designsystem.PrimaryButton
import id.amma.core.designsystem.SecondaryButton
import id.amma.core.designsystem.SectionCard
import id.amma.core.designsystem.SurahHeroTints
import id.amma.core.designsystem.TileShape
import id.amma.core.designsystem.WorldSkyColors
import id.amma.core.designsystem.pressScale
import id.amma.core.designsystem.rememberReduceMotion
import id.amma.feature.onboarding.CoachMarkTargetId
import id.amma.feature.onboarding.NuriUnlockBanner
import id.amma.feature.onboarding.coachMarkTarget

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MapScreen(
    uiState: ExploreUiState,
    onWorldSelected: (Int) -> Unit,
    onOpenAtlas: () -> Unit,
    onOpenProgress: () -> Unit,
    onOpenSurah: (Int) -> Unit,
    onOpenReader: (Int) -> Unit,
    onDismissUnlockBanner: () -> Unit,
    onOpenUnlockedSurah: (Int) -> Unit,
) {
    val pagerState = rememberPagerState(initialPage = uiState.viewedWorld) { uiState.worlds.size }
    val reduceMotion = rememberReduceMotion()
    var lockedPromptIndex by remember { mutableStateOf<Int?>(null) }

    LaunchedEffect(uiState.viewedWorld) {
        if (pagerState.currentPage != uiState.viewedWorld) {
            if(reduceMotion) pagerState.scrollToPage(uiState.viewedWorld) else pagerState.animateScrollToPage(uiState.viewedWorld)
        }
    }

    val feedback = id.amma.core.feedback.LocalFeedback.current
    LaunchedEffect(pagerState.settledPage) {
        if (pagerState.settledPage != uiState.viewedWorld) feedback?.play(id.amma.core.feedback.Cue.SWIPE)
        onWorldSelected(pagerState.settledPage)
    }

    val currentWorld = pagerState.currentPage
    val offset = pagerState.currentPageOffsetFraction
    val targetWorld = (currentWorld + if (offset >= 0f) 1 else -1).coerceIn(0, uiState.worlds.lastIndex)
    val blendFraction = kotlin.math.abs(offset).coerceIn(0f, 1f)
    val blendedSky = lerp(WorldSkyColors[currentWorld], WorldSkyColors[targetWorld], blendFraction)
    val alphaFrom = if (currentWorld == 0) 0.72f else 0.24f
    val alphaTo = if (targetWorld == 0) 0.72f else 0.24f
    val blendedCloudsAlpha = alphaFrom + (alphaTo - alphaFrom) * blendFraction
    val normalizedProgress = ((currentWorld + offset) / (uiState.worlds.size - 1).coerceAtLeast(1)).coerceIn(0f, 1f)
    val activeSurah = uiState.activeSurah
    val pulseScale = remember { Animatable(1f) }
    LaunchedEffect(uiState.completedCount, currentWorld, reduceMotion) {
        pulseScale.snapTo(1f)
        if (!reduceMotion) {
            repeat(2) {
                pulseScale.animateTo(1.055f, tween(650, easing = EaseOutStrong))
                pulseScale.animateTo(1f, tween(650, easing = EaseOutStrong))
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(blendedSky, AmmaBackground)))
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .clipToBounds(),
        ) {
            Image(
                painter = painterResource(R.drawable.clouds),
                contentDescription = null,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        scaleX = 1.18f
                        scaleY = 1.06f
                        translationX = (0.5f - normalizedProgress) * size.width * 0.14f
                        alpha = blendedCloudsAlpha
                    },
                contentScale = ContentScale.Crop,
            )

            // Continuous sky feathers dissolve top (under top bar) and bottom seams seamlessly across all worlds
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .height(148.dp)
                    .background(
                        Brush.verticalGradient(
                            colorStops = arrayOf(
                                0.00f to blendedSky,
                                0.34f to blendedSky,
                                0.56f to blendedSky.copy(alpha = 0.78f),
                                0.80f to blendedSky.copy(alpha = 0.28f),
                                1.00f to Color.Transparent,
                            )
                        )
                    )
            )
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .height(44.dp)
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color.Transparent,
                                AmmaBackground.copy(alpha = 0.7f),
                                AmmaBackground,
                            )
                        )
                    )
            )

            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = 60.dp),
            ) { w ->
                BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                    val width = maxWidth
                    val height = maxHeight
                    val positions = uiState.worlds[w].surahRange.toList()

                    val topMargin = 14.dp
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

                if (w == pagerState.settledPage) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(top = 12.dp)
                            .fillMaxWidth(0.90f)
                            .fillMaxHeight(0.45f)
                            .coachMarkTarget(CoachMarkTargetId.MAP_ADVENTURE),
                    )
                }

                Canvas(modifier = Modifier.fillMaxSize()) {
                    for (j in 0 until positions.lastIndex) {
                        val x1 = size.width * nodeOffsetX(j)
                        val y1 = nodeCenterY(j).toPx()
                        val x2 = size.width * nodeOffsetX(j + 1)
                        val y2 = nodeCenterY(j + 1).toPx()
                        val segmentUnlocked = positions[j + 1] <= uiState.completedCount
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

                positions.forEachIndexed { j, surahIdx ->
                    val px = nodeOffsetX(j)
                    val py = nodeCenterY(j)
                    val isDone = surahIdx < uiState.completedCount
                    val isActive = surahIdx == uiState.completedCount
                    val isUnlocked = surahIdx <= uiState.completedCount
                    val boxWidth = minOf(width * 0.44f, 164.dp)

                    Column(
                        modifier = Modifier
                            .offset(x = width * px - boxWidth / 2, y = py - diameter / 2)
                            .width(boxWidth)
                            .graphicsLayer {
                                val pulse = if (isActive) pulseScale.value else 1f
                                scaleX = pulse; scaleY = pulse
                            }
                            .padding(vertical = 2.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        AmmaLevelNode(
                            surahIndex = surahIdx,
                            diameter = diameter,
                            isDone = isDone,
                            isActive = isActive,
                            isUnlocked = isUnlocked,
                            modifier = if (isActive && w == pagerState.settledPage) {
                                Modifier.coachMarkTarget(CoachMarkTargetId.ACTIVE_LEVEL_NODE)
                            } else {
                                Modifier
                            },
                            onClick = {
                                if (isUnlocked) {
                                    onOpenSurah(surahIdx)
                                } else {
                                    lockedPromptIndex = surahIdx
                                }
                            },
                        )

                        Spacer(Modifier.height(4.dp))

                        Box(
                            modifier = Modifier
                                .clip(PillShape)
                                .background(if (isActive) AmmaPrimary else AmmaSurface)
                                .border(
                                    width = 1.5.dp,
                                    color = if (isActive) AmmaPrimaryDark else AmmaOutline,
                                    shape = PillShape,
                                )
                                .pressScale {
                                    if (isUnlocked) onOpenSurah(surahIdx) else lockedPromptIndex = surahIdx
                                },
                        ) {
                            Text(
                                text = uiState.surahs[surahIdx].transliteration,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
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

            Row(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .padding(horizontal = AmmaSpacing.screen, vertical = AmmaSpacing.sm),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(AmmaSpacing.sm),
            ) {
                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    AmmaChunkyCard(
                        modifier = Modifier
                            .heightIn(min = AmmaSpacing.minTouchTarget)
                            .coachMarkTarget(CoachMarkTargetId.WORLD_ATLAS)
                            .semantics { contentDescription = uiState.worlds[currentWorld].name + " · " + tr("Pilih dunia") },
                        shape = PillShape,
                        shadowHeight = AmmaSpacing.shadowSm,
                        onClick = onOpenAtlas,
                    ) {
                        Row(
                            modifier = Modifier
                                .heightIn(min = AmmaSpacing.minTouchTarget - AmmaSpacing.shadowSm)
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(
                                text = uiState.worlds[currentWorld].name,
                                style = MaterialTheme.typography.titleSmall,
                                color = AmmaInk,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false),
                            )
                            Icon(
                                imageVector = AmmaIcons.ChevronDown,
                                contentDescription = tr("Pilih dunia"),
                                tint = AmmaInkSecondary,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    }
                }

                AmmaStatChip(
                    icon = AmmaIcons.Flame,
                    value = "${uiState.streakCount} · ${uiState.xp}",
                    iconTint = AmmaWarmAccent,
                    contentDescription = tr("Progres dan lencana"),
                    modifier = Modifier.coachMarkTarget(CoachMarkTargetId.XP_INDICATOR),
                    onClick = onOpenProgress,
                )
            }
        }

        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                for (dot in 0 until uiState.worlds.size) {
                    val selected = dot == currentWorld
                    Box(
                        modifier = Modifier
                            .size(width = if (selected) 16.dp else 6.dp, height = 6.dp)
                            .clip(PillShape)
                            .background(if (selected) AmmaPrimary else AmmaOutline),
                    )
                }
            }

            val unlock = uiState.unlockEvent
            val unlockedIdx = unlock?.unlockedSurahIndex
            if (unlockedIdx != null) {
                NuriUnlockBanner(
                    surah = uiState.surahs[unlockedIdx],
                    surahIndex = unlockedIdx,
                    worldName = unlock.unlockedWorldIndex?.let { uiState.worlds[it].name },
                    bonusLabel = unlock.bonusLabel,
                    onDismiss = onDismissUnlockBanner,
                    onOpenUnlocked = { onOpenUnlockedSurah(unlockedIdx) },
                )
            }

            SectionCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .coachMarkTarget(CoachMarkTargetId.MISSION_DOCK),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Image(
                        painter = painterResource(uiState.catalog[activeSurah.index].coverResId),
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
                            text = tr("{0} ayat · {1}/37", activeSurah.totalVerses, uiState.completedCount),
                            style = MaterialTheme.typography.labelSmall,
                            color = AmmaInkSecondary,
                            maxLines = 1,
                        )
                    }
                    PrimaryButton(
                        label = if (uiState.completedCount >= 37) tr("Ulangi") else tr("Mulai"),
                        onClick = { onOpenSurah(activeSurah.index) },
                        trailingIcon = AmmaIcons.ChevronRight,
                    )
                }
            }
        }
    }

    val lockedIdx = lockedPromptIndex
    if (lockedIdx != null) {
        val targetSurah = uiState.surahs[lockedIdx]
        val prerequisiteSurah = uiState.surahs[(lockedIdx - 1).coerceAtLeast(0)]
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
                        painter = painterResource(uiState.catalog[targetSurah.index].coverResId),
                        contentDescription = null,
                        modifier = Modifier.size(50.dp).clip(TileShape).alpha(0.75f),
                        contentScale = ContentScale.Crop,
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = tr("{0} belum terbuka", targetSurah.transliteration),
                            style = MaterialTheme.typography.titleMedium,
                            color = AmmaInk,
                        )
                        Text(
                            text = tr("Yuk selesaikan {0} dulu ya!", prerequisiteSurah.transliteration),
                            style = MaterialTheme.typography.bodyMedium,
                            color = AmmaInkSecondary,
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    SecondaryButton(
                        label = tr("Baca Dulu"),
                        onClick = {
                            lockedPromptIndex = null
                            onOpenReader(targetSurah.index)
                        },
                        modifier = Modifier.weight(0.8f),
                        leadingIcon = AmmaIcons.BookOpen,
                    )
                    PrimaryButton(
                        label = tr("Main {0}", activeSurah.transliteration),
                        leadingIcon = AmmaIcons.Play,
                        onClick = {
                            lockedPromptIndex = null
                            onOpenSurah(activeSurah.index)
                        },
                        modifier = Modifier.weight(1.2f),
                    )
                }
            }
        }
    }
}

@Composable
fun WorldAtlasScreen(
    uiState: ExploreUiState,
    onSelectWorld: (Int) -> Unit,
    onBack: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(WorldSkyColors[uiState.viewedWorld], AmmaBackground)))
    ) {
        AppTopBar(
            title = tr("Atlas 9 Negeri"),
            subtitle = "${uiState.completedCount}/37",
            onBack = onBack,
        )

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(uiState.worlds.size) { w ->
                val world = uiState.worlds[w]
                val range = world.surahRange
                val doneInWorld = range.count { it < uiState.completedCount }
                val totalInWorld = range.count()
                val isCurrent = w == uiState.viewedWorld
                val isWorldUnlocked = range.first <= uiState.completedCount

                SectionCard(
                    modifier = Modifier.fillMaxWidth(),
                    borderColor = if (isCurrent) AmmaPrimary else AmmaOutline,
                    onClick = { onSelectWorld(w) },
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
                                painter = painterResource(uiState.catalog[range.first].coverResId),
                                contentDescription = world.name,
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
                                        contentDescription = tr("Selesai"),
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
                                text = world.name,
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
