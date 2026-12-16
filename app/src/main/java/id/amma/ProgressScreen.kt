package id.amma

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun ProgressScreen(appState: AmmaAppState) {
    var showAllBadges by remember { mutableStateOf(false) }
    var showSources by remember { mutableStateOf(false) }
    val activeSurah = appState.surahs[appState.activeSurahIndex]

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(AmmaPrimaryContainer.copy(alpha = 0.55f), AmmaBackground)))
    ) {
        AppTopBar(
            title = "Progres",
            subtitle = "${appState.completedCount}/37",
            onBack = { appState.popBack() },
        )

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
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    LinearProgressIndicator(
                        progress = { appState.completedCount / 37f },
                        modifier = Modifier.fillMaxWidth().height(9.dp).clip(PillShape),
                        color = AmmaSuccess,
                        trackColor = AmmaSuccessContainer,
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        MetricBox(
                            icon = AmmaIcons.Flame,
                            iconTint = AmmaWarmAccent,
                            value = "${appState.streakCount}h",
                            label = "Streak",
                            modifier = Modifier.weight(1f),
                        )
                        MetricBox(
                            icon = AmmaIcons.Star,
                            iconTint = AmmaPrimary,
                            value = "${appState.completedCount * 30}",
                            label = "XP",
                            modifier = Modifier.weight(1f),
                        )
                        MetricBox(
                            icon = AmmaIcons.Check,
                            iconTint = AmmaSuccess,
                            value = "${appState.todayCount}",
                            label = "Hari ini",
                            modifier = Modifier.weight(1f),
                        )
                    }

                    // Max 2 action buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        PrimaryButton(
                            label = activeSurah.transliteration,
                            onClick = { appState.navigate(Route.SurahDetail(activeSurah.index)) },
                            modifier = Modifier.weight(1f),
                            trailingIcon = AmmaIcons.ChevronRight,
                        )
                        if (appState.completedCount > 0) {
                            SecondaryButton(
                                label = "Murajaah",
                                onClick = {
                                    val randomIdx = (0 until appState.completedCount).random()
                                    appState.navigate(
                                        Route.Mission(randomIdx, MissionStep.REVIEW, standaloneReview = true)
                                    )
                                },
                                modifier = Modifier.weight(0.85f),
                                leadingIcon = AmmaIcons.Refresh,
                            )
                        }
                    }
                }
            }

            // Badge Collection
            SectionCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Lencana",
                            style = MaterialTheme.typography.titleMedium,
                            color = AmmaInk,
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            FilterChip(
                                selected = !showAllBadges,
                                onClick = { showAllBadges = false },
                                label = { Text("${appState.completedCount}", maxLines = 1) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = AmmaPrimaryContainer,
                                    selectedLabelColor = AmmaOnPrimaryContainer,
                                ),
                            )
                            FilterChip(
                                selected = showAllBadges,
                                onClick = { showAllBadges = true },
                                label = { Text("37", maxLines = 1) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = AmmaPrimaryContainer,
                                    selectedLabelColor = AmmaOnPrimaryContainer,
                                ),
                            )
                        }
                    }

                    val badgeIndices = if (showAllBadges) (0 until 37).toList() else (0 until appState.completedCount).toList()

                    if (badgeIndices.isEmpty()) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = TileShape,
                            color = AmmaSurfaceSubtle,
                        ) {
                            Text(
                                text = "Belum ada lencana",
                                style = MaterialTheme.typography.bodyMedium,
                                color = AmmaInkSecondary,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(14.dp),
                            )
                        }
                    } else {
                        badgeIndices.chunked(3).forEach { rowItems ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                rowItems.forEach { surahIdx ->
                                    val unlocked = surahIdx < appState.completedCount
                                    SectionCard(
                                        modifier = Modifier.weight(1f),
                                        containerColor = if (unlocked) AmmaSurface else AmmaSurfaceSubtle,
                                        onClick = if (unlocked) {
                                            { appState.navigate(Route.SurahDetail(surahIdx)) }
                                        } else null,
                                    ) {
                                        Column(
                                            modifier = Modifier.fillMaxWidth().padding(8.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(4.dp),
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                SurahIconMedallion(
                                                    surahIndex = surahIdx,
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .aspectRatio(1f),
                                                    shape = TileShape,
                                                    alpha = if (unlocked) 1f else 0.35f,
                                                )
                                                if (!unlocked) {
                                                    Icon(
                                                        imageVector = AmmaIcons.Lock,
                                                        contentDescription = null,
                                                        tint = AmmaInk,
                                                        modifier = Modifier.size(18.dp),
                                                    )
                                                }
                                            }
                                            Text(
                                                text = appState.surahs[surahIdx].transliteration,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (unlocked) AmmaInk else AmmaInkMuted,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                textAlign = TextAlign.Center,
                                            )
                                        }
                                    }
                                }
                                repeat(3 - rowItems.size) {
                                    Spacer(Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }

            // Age Group & Step-by-Step Guide Card
            SectionCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        text = "Usia & Panduan",
                        style = MaterialTheme.typography.titleMedium,
                        color = AmmaInk,
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        AgeGroup.entries.forEach { group ->
                            val selected = appState.ageGroup == group
                            FilterChip(
                                selected = selected,
                                onClick = { appState.selectAgeGroup(group) },
                                label = {
                                    Text(
                                        text = group.shortLabel,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                },
                                modifier = Modifier.weight(1f),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = AmmaPrimaryContainer,
                                    selectedLabelColor = AmmaOnPrimaryContainer,
                                ),
                            )
                        }
                    }
                    Text(
                        text = appState.ageGroup.tagline,
                        style = MaterialTheme.typography.bodyMedium,
                        color = AmmaInkSecondary,
                    )
                    SecondaryButton(
                        label = "Ulangi Panduan Nuri",
                        onClick = { appState.replayOnboardingAndGuides() },
                        modifier = Modifier.fillMaxWidth(),
                        leadingIcon = AmmaIcons.Refresh,
                    )
                }
            }

            // Collapsible Offline & Source Footer
            SectionCard(
                modifier = Modifier.fillMaxWidth(),
                containerColor = AmmaSurfaceSubtle,
                onClick = { showSources = !showSources },
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text("Sumber", style = MaterialTheme.typography.titleSmall, color = AmmaInk)
                            Surface(shape = PillShape, color = AmmaSuccessContainer) {
                                Text(
                                    text = "Offline",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = AmmaSuccess,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                )
                            }
                        }
                        Icon(
                            imageVector = AmmaIcons.ChevronDown,
                            contentDescription = "Lihat sumber",
                            tint = AmmaInkSecondary,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                    AnimatedVisibility(visible = showSources) {
                        Text(
                            text = "Murotal: Misyari Rasyid Alafasy (EveryAyah)\nTeks: Quran JSON 3.1.2 (Risan Bagja Pradana, CC BY-SA 4.0)\nTerjemahan: Kementerian Agama RI\nHuruf: Amiri Quran & Nunito (SIL OFL 1.1)",
                            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp, lineHeight = 18.sp),
                            color = AmmaInkSecondary,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MetricBox(
    icon: ImageVector,
    iconTint: Color,
    value: String,
    label: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = TileShape,
        color = AmmaSurfaceSubtle,
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(17.dp))
            Text(text = value, style = MaterialTheme.typography.titleSmall, color = AmmaInk, maxLines = 1)
            Text(text = label, style = MaterialTheme.typography.labelSmall, color = AmmaInkSecondary, maxLines = 1)
        }
    }
}
