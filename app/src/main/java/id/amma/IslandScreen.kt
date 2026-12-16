package id.amma

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun IslandScreen(appState: AmmaAppState) {
    var showNuriRoom by remember { mutableStateOf(false) }
    var petCount by remember { mutableIntStateOf(0) }
    val bounce = remember { Animatable(0f) }
    val haptic = LocalHapticFeedback.current

    LaunchedEffect(petCount) {
        if (petCount > 0) {
            bounce.animateTo(-14f, tween(130))
            bounce.animateTo(0f, spring())
        }
    }

    val nuriLines = listOf(
        "Hai, petualang! Ayo jelajahi Negeri Awan bersama.",
        "Terima kasih! Nuri senang belajar bersamamu.",
        "Satu ayat setiap hari sudah langkah yang hebat.",
        "Jangan lupa dengarkan murotal sebelum murajaah ya!",
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(WorldSkyColors[appState.viewedWorld], AmmaBackground)))
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // Segmented Switcher: Pulauku | Teman Nuri
        SectionCard(modifier = Modifier.fillMaxWidth(), shape = PillShape) {
            Row(modifier = Modifier.fillMaxWidth().padding(4.dp)) {
                val segments = listOf(false to "Pulauku", true to "Teman Nuri")
                segments.forEach { (isNuriTab, title) ->
                    val selected = showNuriRoom == isNuriTab
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clip(PillShape)
                            .clickable { showNuriRoom = isNuriTab },
                        shape = PillShape,
                        color = if (selected) AmmaPrimary else Color.Transparent,
                    ) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleSmall,
                            color = if (selected) Color.White else AmmaInkSecondary,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(vertical = 10.dp),
                        )
                    }
                }
            }
        }

        SectionCard(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = if (showNuriRoom) "Teman Belajar Nuri" else "Pulauku",
                        style = MaterialTheme.typography.titleLarge,
                        color = AmmaInk,
                    )
                    Surface(shape = PillShape, color = AmmaPrimaryContainer) {
                        Text(
                            text = "${appState.completedCount}/37 surah",
                            style = MaterialTheme.typography.labelMedium,
                            color = AmmaPrimary,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .widthIn(max = 320.dp)
                        .fillMaxWidth()
                        .aspectRatio(1f)
                        .clip(CardShape)
                        .background(WorldSkyColors[appState.viewedWorld]),
                    contentAlignment = Alignment.Center,
                ) {
                    if (showNuriRoom) {
                        val nuriArt = when {
                            appState.hasCrown -> R.drawable.royal
                            petCount > 0 -> R.drawable.happy
                            else -> R.drawable.rabbit
                        }
                        Image(
                            painter = painterResource(nuriArt),
                            contentDescription = "Nuri",
                            modifier = Modifier
                                .fillMaxSize()
                                .offset(y = bounce.value.dp)
                                .pointerInput(Unit) {
                                    detectDragGestures(onDragEnd = {
                                        petCount++
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    }) { ch, _ -> ch.consume() }
                                }
                                .clickable {
                                    petCount++
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                },
                            contentScale = ContentScale.Fit,
                        )
                    } else {
                        val islandArt = listOf(
                            R.drawable.base,
                            R.drawable.flowers,
                            R.drawable.fountain,
                            R.drawable.both,
                        )[appState.decorMask.coerceIn(0, 3)]

                        Image(
                            painter = painterResource(islandArt),
                            contentDescription = "Pulauku",
                            modifier = Modifier
                                .fillMaxSize()
                                .offset(y = bounce.value.dp),
                            contentScale = ContentScale.Crop,
                        )

                        Surface(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(bottom = 12.dp)
                                .clip(PillShape)
                                .clickable { showNuriRoom = true },
                            shape = PillShape,
                            color = AmmaSurface.copy(alpha = 0.94f),
                            border = BorderStroke(1.dp, AmmaOutline),
                        ) {
                            Text(
                                text = "Sapa Nuri →",
                                style = MaterialTheme.typography.labelMedium,
                                color = AmmaPrimary,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                            )
                        }
                    }
                }

                Text(
                    text = if (showNuriRoom) {
                        nuriLines[petCount % nuriLines.size]
                    } else {
                        "Ketuk dekorasi di bawah untuk menghias pulau belajarmu."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = AmmaInk,
                    textAlign = TextAlign.Center,
                )
            }
        }

        if (!showNuriRoom) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                DecorItemCard(
                    title = "Taman Bunga",
                    drawableRes = R.drawable.plant,
                    requiredSurahs = 1,
                    completedSurahs = appState.completedCount,
                    isEquipped = (appState.decorMask and 1) != 0,
                    onToggle = {
                        appState.toggleDecor(0)
                        petCount++
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    },
                    onLockedTap = {
                        appState.showMessage("Selesaikan 1 surah dulu untuk membuka Taman Bunga")
                    },
                    modifier = Modifier.weight(1f),
                )
                DecorItemCard(
                    title = "Air Mancur",
                    drawableRes = R.drawable.water,
                    requiredSurahs = 2,
                    completedSurahs = appState.completedCount,
                    isEquipped = (appState.decorMask and 2) != 0,
                    onToggle = {
                        appState.toggleDecor(1)
                        petCount++
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    },
                    onLockedTap = {
                        appState.showMessage("Selesaikan 2 surah dulu untuk membuka Air Mancur")
                    },
                    modifier = Modifier.weight(1f),
                )
            }
        } else {
            DecorItemCard(
                title = "Mahkota Kehormatan Nuri",
                drawableRes = R.drawable.crown,
                requiredSurahs = 1,
                completedSurahs = appState.completedCount,
                isEquipped = appState.hasCrown,
                onToggle = {
                    appState.toggleCrown()
                    petCount++
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                },
                onLockedTap = {
                    appState.showMessage("Selesaikan 1 surah dulu untuk membuka Mahkota Nuri")
                },
                modifier = Modifier.fillMaxWidth(),
            )
        }

        Spacer(Modifier.height(4.dp))
    }
}

@Composable
private fun DecorItemCard(
    title: String,
    drawableRes: Int,
    requiredSurahs: Int,
    completedSurahs: Int,
    isEquipped: Boolean,
    onToggle: () -> Unit,
    onLockedTap: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val unlocked = completedSurahs >= requiredSurahs
    SectionCard(
        modifier = modifier,
        containerColor = when {
            !unlocked -> AmmaSurfaceSubtle
            isEquipped -> AmmaSuccessContainer.copy(alpha = 0.7f)
            else -> AmmaSurface
        },
        borderColor = when {
            !unlocked -> AmmaOutline
            isEquipped -> AmmaSuccess
            else -> AmmaPrimary.copy(alpha = 0.3f)
        },
        onClick = { if (unlocked) onToggle() else onLockedTap() },
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Image(
                painter = painterResource(drawableRes),
                contentDescription = title,
                modifier = Modifier
                    .size(72.dp)
                    .clip(TileShape)
                    .alpha(if (unlocked) 1f else 0.45f),
                contentScale = ContentScale.Crop,
            )

            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = AmmaInk,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
            )

            Surface(
                shape = PillShape,
                color = when {
                    !unlocked -> AmmaOutline.copy(alpha = 0.6f)
                    isEquipped -> AmmaSuccess
                    else -> AmmaPrimaryContainer
                },
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Icon(
                        imageVector = when {
                            !unlocked -> AmmaIcons.Lock
                            isEquipped -> AmmaIcons.Check
                            else -> AmmaIcons.Sparkle
                        },
                        contentDescription = null,
                        tint = when {
                            !unlocked -> AmmaInkSecondary
                            isEquipped -> Color.White
                            else -> AmmaPrimary
                        },
                        modifier = Modifier.size(13.dp),
                    )
                    Text(
                        text = when {
                            !unlocked -> "Butuh $requiredSurahs surah"
                            isEquipped -> "Terpasang"
                            else -> "Pasang"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = when {
                            !unlocked -> AmmaInkSecondary
                            isEquipped -> Color.White
                            else -> AmmaPrimary
                        },
                    )
                }
            }
        }
    }
}
