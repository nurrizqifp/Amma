package id.amma.feature.profile

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.amma.core.designsystem.AmmaBackground
import id.amma.core.designsystem.AmmaIcons
import id.amma.core.designsystem.AmmaInk
import id.amma.core.designsystem.AmmaInkSecondary
import id.amma.core.designsystem.AmmaOnPrimaryContainer
import id.amma.core.designsystem.AmmaPrimary
import id.amma.core.designsystem.AmmaPrimaryContainer
import id.amma.core.designsystem.AmmaSuccess
import id.amma.core.designsystem.AmmaSuccessContainer
import id.amma.core.designsystem.AmmaSurfaceSubtle
import id.amma.core.designsystem.AmmaWarmAccent
import id.amma.core.designsystem.AppTopBar
import id.amma.core.designsystem.PillShape
import id.amma.core.designsystem.PrimaryButton
import id.amma.core.designsystem.SecondaryButton
import id.amma.core.designsystem.SectionCard
import id.amma.core.designsystem.TileShape
import id.amma.domain.model.AgeGroup
import id.amma.feature.collection.BadgeCollectionCard

@Composable
fun ProgressScreen(
    uiState: ProfileUiState,
    onSelectAgeGroup: (AgeGroup) -> Unit,
    onOpenSurah: (Int) -> Unit,
    onStartReview: () -> Unit,
    onReplayTutorial: () -> Unit,
    onBack: () -> Unit,
) {
    var showSources by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(AmmaPrimaryContainer.copy(alpha = 0.55f), AmmaBackground)))
    ) {
        AppTopBar(
            title = "Progres",
            subtitle = "${uiState.completedCount}/37",
            onBack = onBack,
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
                        progress = { uiState.completedCount / 37f },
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
                            value = "${uiState.streakCount}h",
                            label = "Streak",
                            modifier = Modifier.weight(1f),
                        )
                        MetricBox(
                            icon = AmmaIcons.Star,
                            iconTint = AmmaPrimary,
                            value = "${uiState.xp}",
                            label = "XP",
                            modifier = Modifier.weight(1f),
                        )
                        MetricBox(
                            icon = AmmaIcons.Check,
                            iconTint = AmmaSuccess,
                            value = "${uiState.todayCount}",
                            label = "Hari ini",
                            modifier = Modifier.weight(1f),
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        PrimaryButton(
                            label = uiState.activeSurah.transliteration,
                            onClick = { onOpenSurah(uiState.activeSurahIndex) },
                            modifier = Modifier.weight(1f),
                            trailingIcon = AmmaIcons.ChevronRight,
                        )
                        if (uiState.completedCount > 0) {
                            SecondaryButton(
                                label = "Murajaah",
                                onClick = onStartReview,
                                modifier = Modifier.weight(0.85f),
                                leadingIcon = AmmaIcons.Refresh,
                            )
                        }
                    }
                }
            }

            BadgeCollectionCard(
                surahs = uiState.surahs,
                completedCount = uiState.completedCount,
                onOpenSurah = onOpenSurah,
            )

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
                            val selected = uiState.ageGroup == group
                            FilterChip(
                                selected = selected,
                                onClick = { onSelectAgeGroup(group) },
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
                        text = uiState.ageGroup.tagline,
                        style = MaterialTheme.typography.bodyMedium,
                        color = AmmaInkSecondary,
                    )
                    SecondaryButton(
                        label = "Ulangi Tutorial",
                        onClick = onReplayTutorial,
                        modifier = Modifier.fillMaxWidth(),
                        leadingIcon = AmmaIcons.Refresh,
                    )
                }
            }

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
