package id.amma.feature.mission

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.amma.core.designsystem.AmiriFont
import id.amma.core.designsystem.AmmaBackground
import id.amma.core.designsystem.AmmaIcons
import id.amma.core.designsystem.AmmaInk
import id.amma.core.designsystem.AmmaInkSecondary
import id.amma.core.designsystem.AmmaOnPrimaryContainer
import id.amma.core.designsystem.AmmaOutline
import id.amma.core.designsystem.AmmaPrimary
import id.amma.core.designsystem.AmmaPrimaryContainer
import id.amma.core.designsystem.AmmaSkyBlueSoft
import id.amma.core.designsystem.AmmaSuccess
import id.amma.core.designsystem.AmmaSuccessContainer
import id.amma.core.designsystem.AmmaSuccessOnContainer
import id.amma.core.designsystem.AmmaSunshineDark
import id.amma.core.designsystem.AmmaSurface
import id.amma.core.designsystem.AmmaSurfaceSubtle
import id.amma.core.designsystem.AmmaWarmContainer
import id.amma.core.designsystem.AppTopBar
import id.amma.core.designsystem.CardShape
import id.amma.core.designsystem.PillShape
import id.amma.core.designsystem.PrimaryButton
import id.amma.core.designsystem.SecondaryButton
import id.amma.core.designsystem.SectionCard
import id.amma.core.designsystem.SurahHeroTints
import id.amma.core.designsystem.TileShape
import id.amma.core.designsystem.activePulse
import id.amma.core.designsystem.revealMotion
import id.amma.core.locale.tr
import id.amma.core.navigation.MissionStep
import id.amma.data.local.WorldCatalogDataSource
import id.amma.domain.MissionJourney
import id.amma.domain.model.ActivityState
import id.amma.feature.nuri.NuriCompanionBar
import id.amma.feature.nuri.NuriPresentation
import id.amma.feature.nuri.NuriState

@Composable
fun SurahDetailScreen(
    uiState: MissionUiState,
    surahIndex: Int,
    onStartMission: () -> Unit,
    onOpenActivity: (MissionStep) -> Unit,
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
    val unlocked = surahIndex <= uiState.completedCount
    val isDone = surahIndex < uiState.completedCount
    val slp = uiState.learningProgressFor(surahIndex)
    val doneSteps = slp.completedActivities.size.coerceIn(0, MissionStep.entries.size)
    val recommended = MissionStep.entries.firstOrNull { it.activityId !in slp.completedActivities }
        ?: MissionStep.EXPLORE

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
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            if (!uiState.seenDetailGuide && unlocked) {
                NuriCompanionBar(
                    message = tr("Pilih aktivitas mana saja atau ikuti urutan rekomendasi Nuri!"),
                    state = NuriState.TEACHING,
                    presentation = NuriPresentation.HINT_BUBBLE,
                    onDismiss = onDismissGuide,
                )
            }

            SectionCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .pointerInput(surahIndex, unlocked) {
                        var dy = 0f
                        detectVerticalDragGestures(
                            onDragStart = { dy = 0f },
                            onDragEnd = { if (unlocked && dy < -44.dp.toPx()) onStartMission() },
                        ) { change, drag ->
                            change.consume()
                            dy += drag
                        }
                    },
                onClick = if (unlocked) onStartMission else null,
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(92.dp)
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

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            text = surah.arabicName,
                            fontFamily = AmiriFont,
                            fontSize = 24.sp,
                            color = AmmaInk,
                        )
                        Text(
                            text = tr("{0} · {1} ayat", surah.translation, surah.totalVerses),
                            style = MaterialTheme.typography.bodyMedium,
                            color = AmmaInkSecondary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Surface(
                            shape = PillShape,
                            color = if (isDone) AmmaSuccessContainer else AmmaPrimaryContainer,
                        ) {
                            Text(
                                text = "$doneSteps/${MissionStep.entries.size} ${tr("aktivitas")}",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                                color = if (isDone) AmmaSuccessOnContainer else AmmaOnPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            )
                        }
                    }
                }
            }

            // Non-linear interactive activity hub (single-layer cards without outer box wrapper)
            Text(
                text = if (unlocked) tr("Pilih Aktivitas") else tr("Selesaikan surah sebelumnya"),
                style = MaterialTheme.typography.titleMedium,
                color = AmmaInk,
                modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
            )

            Column(
                modifier = Modifier.fillMaxWidth().revealMotion(surahIndex),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {

                    MissionStep.entries.forEach { step ->
                        val state = when {
                            !unlocked -> ActivityState.LOCKED
                            step.activityId in slp.masteredActivities -> ActivityState.MASTERED
                            step.activityId in slp.completedActivities -> ActivityState.COMPLETED
                            slp.lastPlayedActivity == step.activityId -> ActivityState.IN_PROGRESS
                            else -> ActivityState.UNLOCKED
                        }
                        val isRecommended = unlocked && !isDone && step == recommended
                        val bg = when {
                            state == ActivityState.MASTERED -> AmmaWarmContainer
                            state == ActivityState.COMPLETED -> AmmaSuccessContainer
                            isRecommended -> AmmaPrimaryContainer
                            unlocked -> AmmaSurface
                            else -> AmmaSurfaceSubtle
                        }
                        val border = when {
                            state == ActivityState.MASTERED -> AmmaSunshineDark
                            state == ActivityState.COMPLETED -> AmmaSuccess
                            isRecommended -> AmmaPrimary
                            else -> AmmaOutline
                        }
                        val badgeFg = when (state) {
                            ActivityState.MASTERED -> AmmaSunshineDark
                            ActivityState.COMPLETED -> AmmaSuccessOnContainer
                            ActivityState.LOCKED -> AmmaInkSecondary
                            else -> AmmaOnPrimaryContainer
                        }

                        SectionCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 56.dp)
                                .activePulse(isRecommended),
                            containerColor = bg,
                            borderColor = border,
                            shape = TileShape,
                            onClick = if (unlocked) ({ onOpenActivity(step) }) else null,
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(Color.White.copy(alpha = 0.85f)),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = missionStepIcon(step),
                                        contentDescription = null,
                                        tint = badgeFg,
                                        modifier = Modifier.size(20.dp),
                                    )
                                }

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${step.stepNumber}. ${step.label}",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                        color = if (unlocked) AmmaInk else AmmaInkSecondary,
                                    )
                                    val sub = when {
                                        isRecommended -> tr("Disarankan berikutnya")
                                        state == ActivityState.MASTERED -> tr("Dikuasai")
                                        state == ActivityState.COMPLETED -> tr("Selesai")
                                        state == ActivityState.IN_PROGRESS -> tr("Sedang dikerjakan")
                                        unlocked -> tr("Buka")
                                        else -> tr("Terkunci")
                                    }
                                    Text(
                                        text = sub,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = badgeFg,
                                    )
                                }

                                Icon(
                                    imageVector = when (state) {
                                        ActivityState.MASTERED -> AmmaIcons.Star
                                        ActivityState.COMPLETED -> AmmaIcons.Check
                                        ActivityState.LOCKED -> AmmaIcons.Lock
                                        else -> AmmaIcons.ChevronRight
                                    },
                                    contentDescription = null,
                                    tint = badgeFg,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                    }
                }

            if (isDone) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    QuickActionCard(AmmaIcons.BlankFill, tr("Rumpang"), onOpenCloze, Modifier.weight(1f))
                    QuickActionCard(AmmaIcons.Quiz, tr("Murajaah"), onOpenReview, Modifier.weight(1f))
                }
            }
        }

        // Thumb-zone sticky bottom action dock (max 2 actions)
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = AmmaSurface,
            shadowElevation = 4.dp,
            border = BorderStroke(1.dp, AmmaOutline),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                SecondaryButton(
                    label = tr("Baca"),
                    onClick = onOpenReader,
                    modifier = Modifier.weight(0.75f),
                    leadingIcon = AmmaIcons.BookOpen,
                )
                PrimaryButton(
                    label = if (isDone) tr("Ulangi Misi") else if (doneSteps > 0) tr("Lanjut") else tr("Mulai Misi"),
                    enabled = unlocked,
                    onClick = onStartMission,
                    modifier = Modifier.weight(1.25f),
                    leadingIcon = if (isDone) AmmaIcons.Refresh else if (!unlocked) AmmaIcons.Lock else AmmaIcons.Play,
                )
            }
        }
    }
}

@Composable
private fun QuickActionCard(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    SectionCard(modifier = modifier, containerColor = AmmaSkyBlueSoft, onClick = onClick) {
        Row(
            modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp).padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            Icon(icon, contentDescription = null, tint = AmmaOnPrimaryContainer, modifier = Modifier.size(18.dp))
            Spacer(Modifier.size(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                color = AmmaInk,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

internal fun missionStepIcon(step: MissionStep): ImageVector = when (step) {
    MissionStep.EXPLORE -> AmmaIcons.MapExplore
    MissionStep.LISTEN -> AmmaIcons.VolumeUp
    MissionStep.CLOZE -> AmmaIcons.BlankFill
    MissionStep.WRITE -> AmmaIcons.Pen
    MissionStep.SORT -> AmmaIcons.Repeat
    MissionStep.DRAW -> AmmaIcons.Brush
    MissionStep.QUIZ -> AmmaIcons.Quiz
}
