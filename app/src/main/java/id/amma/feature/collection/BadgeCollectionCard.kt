package id.amma.feature.collection

import id.amma.core.locale.tr

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import id.amma.core.designsystem.AmmaIcons
import id.amma.core.designsystem.AmmaInk
import id.amma.core.designsystem.AmmaInkMuted
import id.amma.core.designsystem.AmmaInkSecondary
import id.amma.core.designsystem.AmmaOnPrimaryContainer
import id.amma.core.designsystem.AmmaPrimaryContainer
import id.amma.core.designsystem.AmmaSurface
import id.amma.core.designsystem.AmmaSurfaceSubtle
import id.amma.core.designsystem.SectionCard
import id.amma.core.designsystem.SurahIconMedallion
import id.amma.core.designsystem.TileShape
import id.amma.domain.model.Surah

@Composable
fun BadgeCollectionCard(
    surahs: List<Surah>,
    completedCount: Int,
    onOpenSurah: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    var showAllBadges by remember { mutableStateOf(false) }
    val badgeIndices = if (showAllBadges) (0 until 37).toList() else (0 until completedCount).toList()

    SectionCard(modifier = modifier.fillMaxWidth()) {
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
                    text = tr("Lencana"),
                    style = MaterialTheme.typography.titleMedium,
                    color = AmmaInk,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(false to "$completedCount", true to "37").forEach { (isAll, countLabel) ->
                        val active = showAllBadges == isAll
                        Surface(
                            modifier = Modifier.heightIn(min = 48.dp),
                            shape = id.amma.core.designsystem.PillShape,
                            color = if (active) AmmaPrimaryContainer else AmmaSurfaceSubtle,
                            border = androidx.compose.foundation.BorderStroke(
                                1.5.dp,
                                if (active) id.amma.core.designsystem.AmmaPrimary else id.amma.core.designsystem.AmmaOutline,
                            ),
                            onClick = { showAllBadges = isAll },
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                            ) {
                                Text(
                                    text = countLabel,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (active) AmmaOnPrimaryContainer else AmmaInkSecondary,
                                    maxLines = 1,
                                )
                            }
                        }
                    }
                }
            }

            if (badgeIndices.isEmpty()) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = TileShape,
                    color = AmmaSurfaceSubtle,
                ) {
                    Text(
                        text = tr("Belum ada lencana"),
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
                            val unlocked = surahIdx < completedCount
                            SectionCard(
                                modifier = Modifier.weight(1f),
                                containerColor = if (unlocked) AmmaSurface else AmmaSurfaceSubtle,
                                onClick = if (unlocked) {
                                    { onOpenSurah(surahIdx) }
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
                                        text = surahs[surahIdx].transliteration,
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
}
