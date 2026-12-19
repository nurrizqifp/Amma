package id.amma.feature.profile

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.amma.R
import id.amma.core.designsystem.AmmaBackground
import id.amma.core.designsystem.AmmaBadge
import id.amma.core.designsystem.AmmaIconButton
import id.amma.core.designsystem.AmmaIcons
import id.amma.core.designsystem.AmmaInk
import id.amma.core.designsystem.AmmaInkSecondary
import id.amma.core.designsystem.AmmaMintDark
import id.amma.core.designsystem.AmmaOnPrimaryContainer
import id.amma.core.designsystem.AmmaOutline
import id.amma.core.designsystem.AmmaPrimary
import id.amma.core.designsystem.AmmaPrimaryContainer
import id.amma.core.designsystem.AmmaProgressBar
import id.amma.core.designsystem.AmmaSpacing
import id.amma.core.designsystem.AmmaSuccess
import id.amma.core.designsystem.AmmaSuccessContainer
import id.amma.core.designsystem.AmmaSurface
import id.amma.core.designsystem.AmmaSurfaceSubtle
import id.amma.core.designsystem.AmmaWarmAccent
import id.amma.core.designsystem.AppTopBar
import id.amma.core.designsystem.ArabText
import id.amma.core.designsystem.PillShape
import id.amma.core.designsystem.PrimaryButton
import id.amma.core.designsystem.SecondaryButton
import id.amma.core.designsystem.SectionCard
import id.amma.core.designsystem.TileShape
import id.amma.core.designsystem.pressScale
import id.amma.core.feedback.Cue
import id.amma.core.feedback.LocalFeedback
import id.amma.core.locale.AppLocale
import id.amma.core.locale.LocalLanguageChange
import id.amma.core.locale.tr
import id.amma.domain.model.AgeGroup
import id.amma.feature.collection.BadgeCollectionCard
import id.amma.feature.nuri.InteractiveNuriFigure
import id.amma.feature.nuri.NuriState
import id.amma.feature.onboarding.LearnerProfile
import id.amma.feature.onboarding.LocalLearnerProfile
import id.amma.feature.onboarding.NuriAvatar

private val costumeLabels = listOf("Syal jingga", "Pita mint", "Pita ungu")

@Composable
fun ProgressScreen(
    uiState: ProfileUiState,
    onOpenSettings: () -> Unit,
    onOpenSurah: (Int) -> Unit,
    onStartReview: () -> Unit,
    onOpenStudio: () -> Unit = {},
) {
    val personal = LocalLearnerProfile.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(AmmaPrimaryContainer.copy(alpha = 0.55f), AmmaBackground)))
    ) {
        AppTopBar(
            title = tr("Profil"),
            subtitle = "${uiState.completedCount}/37",
            trailing = {
                AmmaIconButton(
                    icon = AmmaIcons.Settings,
                    contentDescription = tr("Pengaturan"),
                    onClick = onOpenSettings,
                    containerColor = AmmaSurface,
                    iconTint = AmmaInk,
                    shadowHeight = 2.dp,
                    size = AmmaSpacing.minTouchTarget,
                )
            },
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = AmmaSpacing.screen, vertical = AmmaSpacing.sm),
            verticalArrangement = Arrangement.spacedBy(AmmaSpacing.md),
        ) {
            ProgressOverviewTab(
                uiState = uiState,
                personal = personal,
                onEditPreferences = onOpenSettings,
                onOpenStudio = onOpenStudio,
                onOpenSurah = onOpenSurah,
                onStartReview = onStartReview,
            )
        }
    }
}

@Composable
fun SettingsScreen(
    uiState: ProfileUiState,
    onSelectAgeGroup: (AgeGroup) -> Unit,
    onSaveProfile: (String, Int, Int, Boolean) -> Unit,
    onToggleTranslation: () -> Unit,
    onSelectArabicSize: (Int) -> Unit,
    onReplayTutorial: () -> Unit,
    onBack: () -> Unit,
) {
    val personal = LocalLearnerProfile.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(AmmaPrimaryContainer.copy(alpha = 0.55f), AmmaBackground)))
    ) {
        AppTopBar(
            title = tr("Pengaturan"),
            onBack = onBack,
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = AmmaSpacing.screen, vertical = AmmaSpacing.sm),
            verticalArrangement = Arrangement.spacedBy(AmmaSpacing.md),
        ) {
            PreferencesTab(
                uiState = uiState,
                personal = personal,
                onSelectAgeGroup = onSelectAgeGroup,
                onSaveProfile = onSaveProfile,
                onToggleTranslation = onToggleTranslation,
                onSelectArabicSize = onSelectArabicSize,
                onReplayTutorial = onReplayTutorial,
            )
        }
    }
}

@Composable
private fun ProgressOverviewTab(
    uiState: ProfileUiState,
    personal: LearnerProfile,
    onEditPreferences: () -> Unit,
    onOpenStudio: () -> Unit,
    onOpenSurah: (Int) -> Unit,
    onStartReview: () -> Unit,
) {
    SectionCard(modifier = Modifier.fillMaxWidth(), onClick = onEditPreferences) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            InteractiveNuriFigure(
                state = NuriState.GREETING,
                size = 62.dp,
                contentDescription = tr("Nuri"),
            )
            Column(Modifier.weight(1f)) {
                Text(
                    text = tr("Halo, {0}!", personal.nickname.ifBlank { tr("Teman") }),
                    style = MaterialTheme.typography.titleLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = tr("Target harian: {0} misi", personal.dailyGoal),
                    color = AmmaInkSecondary,
                    style = MaterialTheme.typography.bodyMedium,
                )
                AmmaProgressBar(
                    progress = (uiState.todayCount.toFloat() / personal.dailyGoal).coerceIn(0f, 1f),
                    modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
                )
                Text(
                    text = "${uiState.todayCount}/${personal.dailyGoal}",
                    style = MaterialTheme.typography.labelSmall,
                    color = AmmaInkSecondary,
                )
            }
            Icon(AmmaIcons.ChevronRight, tr("Ubah profil"), tint = AmmaPrimary)
        }
    }

    SectionCard(modifier = Modifier.fillMaxWidth(), onClick = onOpenStudio) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Icon(AmmaIcons.Star, null, tint = AmmaPrimary, modifier = Modifier.size(28.dp))
            Text(tr("Studio Nuri"), style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
            Icon(AmmaIcons.ChevronRight, null, tint = AmmaPrimary)
        }
    }

    SectionCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(AmmaSpacing.lg),
            verticalArrangement = Arrangement.spacedBy(AmmaSpacing.md),
        ) {
            AmmaProgressBar(
                progress = uiState.completedCount / 37f,
                fillColor = AmmaSuccess,
                trackColor = AmmaSuccessContainer,
                borderColor = AmmaOutline,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                MetricBox(
                    icon = AmmaIcons.Flame,
                    iconTint = AmmaWarmAccent,
                    value = tr("{0}h", uiState.streakCount),
                    label = tr("Streak"),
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
                    label = tr("Hari ini"),
                    modifier = Modifier.weight(1f),
                )
            }

            Text(uiState.activeSurah.transliteration, style = MaterialTheme.typography.titleMedium)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                PrimaryButton(
                    label = uiState.activeSurah.transliteration,
                    leadingIcon = AmmaIcons.Play,
                    onClick = { onOpenSurah(uiState.activeSurahIndex) },
                    modifier = Modifier.weight(1f),
                    trailingIcon = AmmaIcons.ChevronRight,
                )
                if (uiState.completedCount > 0) {
                    SecondaryButton(
                        label = tr("Murajaah"),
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
}

@Composable
private fun PreferencesTab(
    uiState: ProfileUiState,
    personal: LearnerProfile,
    onSelectAgeGroup: (AgeGroup) -> Unit,
    onSaveProfile: (String, Int, Int, Boolean) -> Unit,
    onToggleTranslation: () -> Unit,
    onSelectArabicSize: (Int) -> Unit,
    onReplayTutorial: () -> Unit,
) {
    val sfx = LocalFeedback.current
    val changeLanguage = LocalLanguageChange.current
    val focusManager = LocalFocusManager.current
    var draftName by remember(personal.nickname) { mutableStateOf(personal.nickname) }
    var showSources by remember { mutableStateOf(false) }

    // 1. Profil Anak & Gaya Nuri
    SectionCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                NuriAvatar(
                    modifier = Modifier.size(72.dp),
                    style = personal.avatar,
                    pose = R.drawable.nuri_waving,
                    contentDescription = tr("Nuri"),
                )
                Column(Modifier.weight(1f)) {
                    Text(tr("Profil Anak"), style = MaterialTheme.typography.titleMedium, color = AmmaInk)
                    Text(
                        text = tr(costumeLabels[personal.avatar.coerceIn(0, costumeLabels.lastIndex)]),
                        style = MaterialTheme.typography.bodyMedium,
                        color = AmmaInkSecondary,
                    )
                }
            }

            OutlinedTextField(
                value = draftName,
                onValueChange = { draftName = it.take(24) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(
                    onDone = {
                        focusManager.clearFocus()
                        if (draftName.trim() != personal.nickname) {
                            onSaveProfile(draftName, personal.avatar, personal.dailyGoal, true)
                        }
                    },
                ),
                label = { Text(tr("Nama panggilan")) },
                modifier = Modifier.fillMaxWidth(),
            )

            if (draftName.trim() != personal.nickname) {
                PrimaryButton(
                    label = tr("Simpan"),
                    onClick = { onSaveProfile(draftName, personal.avatar, personal.dailyGoal, true) },
                    leadingIcon = AmmaIcons.Check,
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            Text(tr("Gaya Nuri"), style = MaterialTheme.typography.titleSmall, color = AmmaInk)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                costumeLabels.forEachIndexed { idx, label ->
                    val selected = personal.avatar == idx
                    SectionCard(
                        modifier = Modifier.weight(1f),
                        containerColor = if (selected) AmmaPrimaryContainer else AmmaSurfaceSubtle,
                        borderColor = if (selected) AmmaPrimary else AmmaOutline,
                        shape = TileShape,
                        onClick = {
                            sfx?.play(Cue.POP)
                            onSaveProfile(draftName, idx, personal.dailyGoal, false)
                        },
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp, horizontal = 4.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            NuriAvatar(
                                modifier = Modifier.size(56.dp),
                                style = idx,
                                pose = R.drawable.rabbit,
                                contentDescription = tr(label),
                            )
                            Text(
                                text = tr(label),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Bold,
                                ),
                                color = if (selected) AmmaOnPrimaryContainer else AmmaInkSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        }
    }

    // 2. Bahasa Aplikasi (direct 2x2 picker)
    SectionCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(tr("Bahasa Aplikasi"), style = MaterialTheme.typography.titleMedium, color = AmmaInk)
            AppLocale.languages.entries.toList().chunked(2).forEach { pair ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    pair.forEach { (code, name) ->
                        val selected = AppLocale.code == code
                        SectionCard(
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                            containerColor = if (selected) AmmaPrimaryContainer else AmmaSurface,
                            borderColor = if (selected) AmmaPrimary else AmmaOutline,
                            shape = TileShape,
                            onClick = {
                                sfx?.play(Cue.POP)
                                changeLanguage(code)
                            },
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    text = name,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = if (selected) AmmaOnPrimaryContainer else AmmaInk,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                if (selected) {
                                    Icon(AmmaIcons.Check, contentDescription = null, tint = AmmaSuccess, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // 3. Usia & Target Harian
    SectionCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(tr("Usia & Target"), style = MaterialTheme.typography.titleMedium, color = AmmaInk)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                AgeGroup.entries.forEach { group ->
                    val selected = uiState.ageGroup == group
                    SectionCard(
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                        containerColor = if (selected) AmmaPrimaryContainer else AmmaSurface,
                        borderColor = if (selected) AmmaPrimary else AmmaOutline,
                        shape = PillShape,
                        onClick = {
                            sfx?.play(Cue.POP)
                            onSelectAgeGroup(group)
                        },
                    ) {
                        Box(
                            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).padding(horizontal = 6.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = group.shortLabel,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (selected) AmmaOnPrimaryContainer else AmmaInkSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
            Text(
                text = uiState.ageGroup.tagline,
                style = MaterialTheme.typography.bodyMedium,
                color = AmmaInkSecondary,
            )

            Spacer(Modifier.height(2.dp))
            Text(tr("Target harian"), style = MaterialTheme.typography.titleSmall, color = AmmaInk)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                (1..3).forEach { goal ->
                    val selected = personal.dailyGoal == goal
                    SectionCard(
                        modifier = Modifier.weight(1f).heightIn(min = 52.dp),
                        containerColor = if (selected) AmmaPrimaryContainer else AmmaSurface,
                        borderColor = if (selected) AmmaPrimary else AmmaOutline,
                        shape = TileShape,
                        onClick = {
                            sfx?.play(Cue.POP)
                            onSaveProfile(draftName, personal.avatar, goal, false)
                        },
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp, vertical = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text(
                                text = tr("{0} misi", goal),
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                                color = if (selected) AmmaOnPrimaryContainer else AmmaInk,
                                maxLines = 1,
                            )
                            Text(
                                text = tr("{0} mnt", goal * 5),
                                style = MaterialTheme.typography.labelSmall,
                                color = AmmaInkSecondary,
                                maxLines = 1,
                            )
                        }
                    }
                }
            }
        }
    }

    // 4. Bacaan & Ayat
    SectionCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(tr("Bacaan & Ayat"), style = MaterialTheme.typography.titleMedium, color = AmmaInk)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .toggleable(value = uiState.showTranslation, role = Role.Switch, onValueChange = { onToggleTranslation() }),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(tr("Tampilkan terjemahan"), style = MaterialTheme.typography.bodyLarge, color = AmmaInk, modifier = Modifier.weight(1f))
                Switch(checked = uiState.showTranslation, onCheckedChange = null)
            }

            Text(tr("Ukuran huruf Arab"), style = MaterialTheme.typography.titleSmall, color = AmmaInk)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                listOf(26, 30, 36).forEach { sizeSp ->
                    val selected = uiState.arabicFontSizeSp == sizeSp
                    SectionCard(
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                        containerColor = if (selected) AmmaPrimaryContainer else AmmaSurface,
                        borderColor = if (selected) AmmaPrimary else AmmaOutline,
                        shape = PillShape,
                        onClick = {
                            sfx?.play(Cue.POP)
                            onSelectArabicSize(sizeSp)
                        },
                    ) {
                        Box(
                            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = "Aa $sizeSp",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                                color = if (selected) AmmaOnPrimaryContainer else AmmaInkSecondary,
                            )
                        }
                    }
                }
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = TileShape,
                color = AmmaSurfaceSubtle,
                border = BorderStroke(1.dp, AmmaOutline),
            ) {
                ArabText(
                    text = "بِسْمِ ٱللَّهِ",
                    fontSizeSp = uiState.arabicFontSizeSp,
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp, horizontal = 12.dp),
                )
            }
        }
    }

    // 5. Suara & Gerakan
    FeedbackCard()

    // 6. Tutorial & Sumber
    SectionCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            SecondaryButton(
                label = tr("Ulangi Tutorial"),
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
                    Text(tr("Sumber"), style = MaterialTheme.typography.titleSmall, color = AmmaInk)
                    AmmaBadge(
                        text = tr("Offline"),
                        containerColor = AmmaSuccessContainer,
                        contentColor = AmmaMintDark,
                        borderColor = AmmaSuccess,
                    )
                }
                Icon(
                    imageVector = AmmaIcons.ChevronDown,
                    contentDescription = tr("Lihat sumber"),
                    tint = AmmaInkSecondary,
                    modifier = Modifier.size(16.dp),
                )
            }
            AnimatedVisibility(visible = showSources) {
                Text(
                    text = tr("Murotal: Misyari Rasyid Alafasy (EveryAyah)\nTeks: Quran JSON 3.1.2 (Risan Bagja Pradana, CC BY-SA 4.0)\nTerjemahan: Kementerian Agama RI\nHuruf: Amiri Quran & Nunito (SIL OFL 1.1)"),
                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp, lineHeight = 18.sp),
                    color = AmmaInkSecondary,
                )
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
