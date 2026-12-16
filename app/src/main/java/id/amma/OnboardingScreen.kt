package id.amma

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

@Composable
fun OnboardingScreen(appState: AmmaAppState) {
    var step by remember { mutableIntStateOf(0) }
    var selectedAge by remember { mutableStateOf(appState.ageGroup) }
    val reduceMotion = rememberReduceMotion()

    val floatY = if (!reduceMotion) {
        val transition = rememberInfiniteTransition(label = "nuriOnboard")
        transition.animateFloat(
            initialValue = -5f,
            targetValue = 5f,
            animationSpec = infiniteRepeatable(
                animation = tween(1400, easing = EaseOutStrong),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "nuriFloatY",
        ).value
    } else {
        0f
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(WorldSkyColors[0], AmmaBackground))),
    ) {
        // Minimal Step Dots Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            for (dot in 0..2) {
                val active = dot == step
                Box(
                    modifier = Modifier
                        .padding(horizontal = 4.dp)
                        .size(width = if (active) 28.dp else 10.dp, height = 8.dp)
                        .clip(PillShape)
                        .background(if (active) AmmaPrimary else AmmaOutline),
                )
            }
        }

        AnimatedContent(
            targetState = step,
            modifier = Modifier.weight(1f).fillMaxWidth(),
            transitionSpec = {
                (fadeIn(tween(200, easing = EaseOutStrong)) +
                    scaleIn(initialScale = 0.97f, animationSpec = tween(200, easing = EaseOutStrong)))
                    .togetherWith(fadeOut(tween(140, easing = EaseOutStrong)))
            },
            label = "onboardStep",
        ) { currentStep ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                when (currentStep) {
                    0 -> {
                        Surface(
                            modifier = Modifier.size(144.dp).graphicsLayer { translationY = floatY },
                            shape = CircleShape,
                            color = AmmaSurface.copy(alpha = 0.92f),
                            border = BorderStroke(2.dp, AmmaPrimary.copy(alpha = 0.25f)),
                        ) {
                            Image(
                                painter = painterResource(R.drawable.nuri),
                                contentDescription = "Nuri",
                                modifier = Modifier.fillMaxSize().padding(14.dp),
                            )
                        }

                        Spacer(Modifier.height(18.dp))

                        Text(
                            text = "Halo! Aku Nuri",
                            style = MaterialTheme.typography.headlineMedium,
                            color = AmmaInk,
                            textAlign = TextAlign.Center,
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "Yuk main dan kenali 37 surah Juz Amma sambil dengar murotal — tanpa internet.",
                            style = MaterialTheme.typography.bodyLarge,
                            color = AmmaInkSecondary,
                            textAlign = TextAlign.Center,
                        )

                        Spacer(Modifier.height(22.dp))

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            SurahIconMedallion(surahIndex = 0, modifier = Modifier.size(68.dp), borderWidth = 2.dp, borderColor = AmmaSuccess)
                            SurahIconMedallion(surahIndex = 2, modifier = Modifier.size(76.dp), borderWidth = 2.dp, borderColor = AmmaPrimary)
                            SurahIconMedallion(surahIndex = 18, modifier = Modifier.size(68.dp), borderWidth = 2.dp, borderColor = AmmaWarmAccent)
                        }
                    }

                    1 -> {
                        Surface(
                            modifier = Modifier.size(96.dp),
                            shape = CircleShape,
                            color = AmmaSurface,
                            border = BorderStroke(1.5.dp, AmmaPrimary.copy(alpha = 0.25f)),
                        ) {
                            Image(
                                painter = painterResource(R.drawable.happy),
                                contentDescription = "Nuri senang",
                                modifier = Modifier.fillMaxSize().clip(CircleShape),
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = "Berapa usiamu?",
                            style = MaterialTheme.typography.headlineMedium,
                            color = AmmaInk,
                            textAlign = TextAlign.Center,
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "Nuri sesuaikan ukuran tombol dan tantangannya ya.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = AmmaInkSecondary,
                            textAlign = TextAlign.Center,
                        )
                        Spacer(Modifier.height(18.dp))

                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            AgeGroup.entries.forEach { group ->
                                val selected = selectedAge == group
                                SectionCard(
                                    modifier = Modifier.fillMaxWidth().heightIn(min = 72.dp),
                                    containerColor = if (selected) AmmaPrimaryContainer else AmmaSurface,
                                    borderColor = if (selected) AmmaPrimary else AmmaOutline,
                                    onClick = { selectedAge = group },
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = group.rangeLabel,
                                                style = MaterialTheme.typography.titleMedium,
                                                color = if (selected) AmmaOnPrimaryContainer else AmmaInk,
                                            )
                                            Text(
                                                text = group.tagline,
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = if (selected) AmmaPrimary else AmmaInkSecondary,
                                            )
                                        }
                                        if (selected) {
                                            Surface(shape = CircleShape, color = AmmaPrimary, modifier = Modifier.size(28.dp)) {
                                                Box(contentAlignment = Alignment.Center) {
                                                    Icon(
                                                        imageVector = AmmaIcons.Check,
                                                        contentDescription = "Dipilih",
                                                        tint = Color.White,
                                                        modifier = Modifier.size(16.dp),
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    else -> {
                        Surface(
                            modifier = Modifier.size(96.dp),
                            shape = CircleShape,
                            color = AmmaSurface.copy(alpha = 0.92f),
                            border = BorderStroke(1.5.dp, AmmaPrimary.copy(alpha = 0.25f)),
                        ) {
                            Image(
                                painter = painterResource(R.drawable.nuri),
                                contentDescription = "Nuri",
                                modifier = Modifier.fillMaxSize().padding(10.dp),
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = "Cukup 2 Menu Utama!",
                            style = MaterialTheme.typography.headlineMedium,
                            color = AmmaInk,
                            textAlign = TextAlign.Center,
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "Setelah ini Nuri pandu langsung di dalam aplikasi ya.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = AmmaInkSecondary,
                            textAlign = TextAlign.Center,
                        )
                        Spacer(Modifier.height(18.dp))

                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            OnboardingFeatureCard(
                                icon = AmmaIcons.MapExplore,
                                iconBg = AmmaPrimaryContainer,
                                iconTint = AmmaPrimary,
                                title = "Jelajah",
                                description = "Ikuti peta 9 Negeri, selesaikan misi seru, dan buka surah baru.",
                            )
                            OnboardingFeatureCard(
                                icon = AmmaIcons.BookOpen,
                                iconBg = AmmaSuccessContainer,
                                iconTint = AmmaSuccess,
                                title = "Mushaf",
                                description = "Baca 37 surah, dengar murotal, dan main Lengkapi Ayat Rumpang.",
                            )
                        }
                    }
                }
            }
        }

        // Max 2 buttons at bottom
        Surface(modifier = Modifier.fillMaxWidth(), color = AmmaSurface, shadowElevation = 4.dp) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                if (step > 0) {
                    SecondaryButton(
                        label = "Kembali",
                        onClick = { step-- },
                        modifier = Modifier.weight(0.8f),
                    )
                }
                PrimaryButton(
                    label = when (step) {
                        0 -> "Lanjut"
                        1 -> "Pilih Usia Ini"
                        else -> "Yuk Mulai!"
                    },
                    onClick = {
                        if (step < 2) {
                            step++
                        } else {
                            appState.completeOnboarding(selectedAge)
                        }
                    },
                    modifier = Modifier.weight(1.2f),
                    trailingIcon = if (step < 2) AmmaIcons.ChevronRight else AmmaIcons.Play,
                )
            }
        }
    }
}

@Composable
private fun OnboardingFeatureCard(
    icon: ImageVector,
    iconBg: Color,
    iconTint: Color,
    title: String,
    description: String,
) {
    SectionCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Surface(shape = TileShape, color = iconBg, modifier = Modifier.size(48.dp)) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(24.dp))
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(text = title, style = MaterialTheme.typography.titleMedium, color = AmmaInk)
                Text(text = description, style = MaterialTheme.typography.bodyMedium, color = AmmaInkSecondary)
            }
        }
    }
}
