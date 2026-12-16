package id.amma.feature.mission

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.amma.core.designsystem.AmiriFont
import id.amma.core.designsystem.AmmaBackground
import id.amma.core.designsystem.AmmaIcons
import id.amma.core.designsystem.AmmaInk
import id.amma.core.designsystem.AmmaInkSecondary
import id.amma.core.designsystem.AmmaPrimary
import id.amma.core.designsystem.AmmaPrimaryContainer
import id.amma.core.designsystem.AmmaSurface
import id.amma.core.designsystem.AppTopBar
import id.amma.core.designsystem.CardShape
import id.amma.core.designsystem.PrimaryButton
import id.amma.core.designsystem.SectionCard
import id.amma.core.designsystem.SurahHeroTints
import id.amma.core.designsystem.TileShape
import id.amma.data.local.WorldCatalogDataSource
import id.amma.feature.onboarding.GuideStepContent
import id.amma.feature.onboarding.NuriStepGuideCard

@Composable
fun SurahDetailScreen(
    uiState: MissionUiState,
    surahIndex: Int,
    onStartMission: () -> Unit,
    onOpenReader: () -> Unit,
    onOpenCloze: () -> Unit,
    onOpenReview: () -> Unit,
    onOpenQuiz: () -> Unit,
    onDismissGuide: () -> Unit,
    onBack: () -> Unit,
) {
    val surah = uiState.surahs[surahIndex]
    val catalogItem = uiState.catalog[surahIndex]
    val worldIdx = catalogItem.worldIndex
    val isDone = surahIndex < uiState.completedCount

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(SurahHeroTints[surahIndex], AmmaBackground)))
    ) {
        AppTopBar(
            title = surah.transliteration,
            subtitle = WorldCatalogDataSource.worlds[worldIdx].name,
            onBack = onBack,
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (!uiState.seenDetailGuide) {
                NuriStepGuideCard(
                    steps = listOf(
                        GuideStepContent(
                            title = "Ayo Main Misi!",
                            message = "Ketuk Mulai Misi di bawah untuk belajar sambil main 5 langkah seru.",
                        ),
                        GuideStepContent(
                            title = "Atau Latihan Cepat",
                            message = "Ketuk Baca, Rumpang, Ingat Lagi, atau Kuis langsung di sini.",
                        ),
                    ),
                    visible = true,
                    onDismissOrFinish = onDismissGuide,
                )
            }

            SectionCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .pointerInput(surahIndex) {
                        var dy = 0f
                        detectVerticalDragGestures(
                            onDragStart = { dy = 0f },
                            onDragEnd = { if (dy < -44.dp.toPx()) onStartMission() },
                        ) { change, drag ->
                            change.consume()
                            dy += drag
                        }
                    },
                onClick = onStartMission,
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .widthIn(max = 210.dp)
                            .fillMaxWidth()
                            .aspectRatio(1f)
                            .clip(CardShape)
                            .background(SurahHeroTints[surahIndex]),
                        contentAlignment = Alignment.Center,
                    ) {
                        Image(
                            painter = painterResource(catalogItem.coverResId),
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
                        text = "${surah.translation} · ${surah.totalVerses} ayat",
                        style = MaterialTheme.typography.bodyMedium,
                        color = AmmaInkSecondary,
                        textAlign = TextAlign.Center,
                    )
                }
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    QuickIconTile(
                        icon = AmmaIcons.BookOpen,
                        label = "Baca",
                        onClick = onOpenReader,
                        modifier = Modifier.weight(1f),
                    )
                    QuickIconTile(
                        icon = AmmaIcons.BlankFill,
                        label = "Rumpang",
                        onClick = onOpenCloze,
                        modifier = Modifier.weight(1f),
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    QuickIconTile(
                        icon = AmmaIcons.Refresh,
                        label = "Ingat Lagi",
                        onClick = onOpenReview,
                        modifier = Modifier.weight(1f),
                    )
                    QuickIconTile(
                        icon = AmmaIcons.Quiz,
                        label = "Kuis",
                        onClick = onOpenQuiz,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }

        Surface(modifier = Modifier.fillMaxWidth(), color = AmmaSurface, shadowElevation = 4.dp) {
            PrimaryButton(
                label = if (isDone) "Ulangi Misi" else "Mulai Misi",
                onClick = onStartMission,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
                leadingIcon = AmmaIcons.Play,
                trailingIcon = AmmaIcons.ChevronRight,
            )
        }
    }
}

@Composable
private fun QuickIconTile(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    SectionCard(modifier = modifier, onClick = onClick) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(TileShape)
                    .background(AmmaPrimaryContainer),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icon, contentDescription = label, tint = AmmaPrimary, modifier = Modifier.size(18.dp))
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = AmmaInk,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
