package id.amma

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
    val activeSurah = appState.surahs[appState.activeSurahIndex]

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(AmmaPrimaryContainer.copy(alpha = 0.55f), AmmaBackground)))
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // Hero Summary Card
        SectionCard(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Image(
                        painter = painterResource(if (appState.hasCrown) R.drawable.royal else R.drawable.nuri),
                        contentDescription = "Avatar Nuri",
                        modifier = Modifier
                            .size(64.dp)
                            .clip(TileShape)
                            .background(AmmaPrimaryContainer),
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Petualang Juz Amma",
                            style = MaterialTheme.typography.titleLarge,
                            color = AmmaInk,
                        )
                        Text(
                            text = "${appState.completedCount} dari 37 surah telah diselesaikan",
                            style = MaterialTheme.typography.bodyMedium,
                            color = AmmaInkSecondary,
                        )
                    }
                }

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
                        value = "${appState.streakCount} hari",
                        label = "Streak",
                        modifier = Modifier.weight(1f),
                    )
                    MetricBox(
                        icon = AmmaIcons.Star,
                        iconTint = AmmaPrimary,
                        value = "${appState.completedCount * 30}",
                        label = "Total XP",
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
            }
        }

        // Daily Mission Card
        SectionCard(
            modifier = Modifier.fillMaxWidth(),
            containerColor = AmmaSurface,
        ) {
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
                        text = "Latihan Hari Ini",
                        style = MaterialTheme.typography.titleMedium,
                        color = AmmaInk,
                    )
                    Surface(
                        shape = PillShape,
                        color = if (appState.todayCount > 0) AmmaSuccessContainer else AmmaWarmContainer,
                    ) {
                        Text(
                            text = if (appState.todayCount > 0) "${appState.todayCount} selesai" else "Belum mulai",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (appState.todayCount > 0) AmmaSuccess else AmmaWarm,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        )
                    }
                }

                PrimaryButton(
                    label = if (appState.completedCount >= 37) {
                        "Ulangi ${activeSurah.transliteration}"
                    } else {
                        "Lanjutkan: ${activeSurah.transliteration}"
                    },
                    onClick = { appState.navigate(Route.SurahDetail(activeSurah.index)) },
                    modifier = Modifier.fillMaxWidth(),
                    trailingIcon = AmmaIcons.ChevronRight,
                )

                if (appState.completedCount > 0) {
                    SecondaryButton(
                        label = "Murajaah Acak (${appState.completedCount} surah)",
                        onClick = {
                            val randomIdx = (0 until appState.completedCount).random()
                            appState.navigate(
                                Route.Mission(randomIdx, MissionStep.REVIEW, standaloneReview = true)
                            )
                        },
                        modifier = Modifier.fillMaxWidth(),
                        leadingIcon = AmmaIcons.Refresh,
                    )
                }
            }
        }

        // Badge Collection
        SectionCard(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = "Koleksi Lencana",
                    style = MaterialTheme.typography.titleMedium,
                    color = AmmaInk,
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = !showAllBadges,
                        onClick = { showAllBadges = false },
                        label = { Text("Diraih (${appState.completedCount})") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = AmmaPrimaryContainer,
                            selectedLabelColor = AmmaOnPrimaryContainer,
                        ),
                    )
                    FilterChip(
                        selected = showAllBadges,
                        onClick = { showAllBadges = true },
                        label = { Text("Semua (37)") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = AmmaPrimaryContainer,
                            selectedLabelColor = AmmaOnPrimaryContainer,
                        ),
                    )
                }

                val badgeIndices = if (showAllBadges) (0 until 37).toList() else (0 until appState.completedCount).toList()

                if (badgeIndices.isEmpty()) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = TileShape,
                        color = AmmaSurfaceSubtle,
                    ) {
                        Text(
                            text = "Selesaikan misi pertamamu di Surah An-Nas untuk membuka lencana pertama.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = AmmaInkSecondary,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(16.dp),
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
                                    } else {
                                        { appState.showMessage("Selesaikan misi ${appState.surahs[surahIdx].transliteration} untuk membuka lencana ini") }
                                    },
                                ) {
                                    Column(
                                        modifier = Modifier.fillMaxWidth().padding(8.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(5.dp),
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Image(
                                                painter = painterResource(covers[surahIdx]),
                                                contentDescription = appState.surahs[surahIdx].transliteration,
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .aspectRatio(1f)
                                                    .clip(TileShape)
                                                    .alpha(if (unlocked) 1f else 0.38f),
                                                contentScale = ContentScale.Crop,
                                            )
                                            if (!unlocked) {
                                                Icon(
                                                    imageVector = AmmaIcons.Lock,
                                                    contentDescription = "Terkunci",
                                                    tint = AmmaInk,
                                                    modifier = Modifier.size(20.dp),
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

        // Offline & Attribution Info
        SectionCard(modifier = Modifier.fillMaxWidth(), containerColor = AmmaSurfaceSubtle) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = "Tentang Amma.",
                        style = MaterialTheme.typography.titleSmall,
                        color = AmmaInk,
                    )
                    Surface(shape = PillShape, color = AmmaSuccessContainer) {
                        Text(
                            text = "100% Offline",
                            style = MaterialTheme.typography.labelSmall,
                            color = AmmaSuccess,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        )
                    }
                }
                Text(
                    text = "Murotal: Misyari Rasyid Alafasy (EveryAyah)\nTeks Arab: Quran JSON 3.1.2 (Risan Bagja Pradana, CC BY-SA 4.0)\nTerjemahan: Kementerian Agama RI\nHuruf: Amiri Quran (SIL OFL 1.1) & Nunito (SIL OFL 1.1)",
                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp, lineHeight = 18.sp),
                    color = AmmaInkSecondary,
                )
            }
        }

        Spacer(Modifier.height(4.dp))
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
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(18.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall,
                color = AmmaInk,
                maxLines = 1,
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = AmmaInkSecondary,
                maxLines = 1,
            )
        }
    }
}
