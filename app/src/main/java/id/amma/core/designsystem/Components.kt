package id.amma.core.designsystem

import id.amma.core.locale.tr

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.amma.core.navigation.MainTab

private fun DrawScope.drawChunkyContainer(
    shape: Shape,
    containerColor: Color,
    borderColor: Color,
    shadowColor: Color,
    borderPx: Float,
    shadowPx: Float,
    pressPx: Float,
) {
    val faceSize = Size(size.width, (size.height - shadowPx).coerceAtLeast(0f))
    val radius = when (val outline = shape.createOutline(faceSize, layoutDirection, this)) {
        is Outline.Rounded -> outline.roundRect.topLeftCornerRadius.x
        is Outline.Generic -> 20.dp.toPx()
        is Outline.Rectangle -> 0f
    }.coerceAtMost(minOf(faceSize.width, faceSize.height) / 2f)

    // Solid bottom lip shadow
    if (shadowPx > 0.5f) {
        drawRoundRect(
            color = shadowColor,
            topLeft = Offset(0f, shadowPx),
            size = faceSize,
            cornerRadius = CornerRadius(radius, radius),
        )
    }
    // Tactile top face
    drawRoundRect(
        color = containerColor,
        topLeft = Offset(0f, pressPx),
        size = faceSize,
        cornerRadius = CornerRadius(radius, radius),
    )
    // Crisp border around face
    if (borderPx > 0.5f && faceSize.width > borderPx && faceSize.height > borderPx) {
        val half = borderPx / 2f
        val innerRadius = (radius - half).coerceAtLeast(0f)
        drawRoundRect(
            color = borderColor,
            topLeft = Offset(half, pressPx + half),
            size = Size(faceSize.width - borderPx, faceSize.height - borderPx),
            cornerRadius = CornerRadius(innerRadius, innerRadius),
            style = Stroke(width = borderPx),
        )
    }
}

@Composable
fun AmmaChunkyButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    containerColor: Color = AmmaPrimary,
    contentColor: Color = Color.White,
    borderColor: Color = AmmaPrimaryDark,
    shadowColor: Color = AmmaPrimaryDark,
    shape: Shape = ButtonShape,
    shadowHeight: Dp = AmmaSpacing.shadowMd,
    borderWidth: Dp = AmmaSpacing.border,
    minHeight: Dp = 50.dp,
    leadingIcon: ImageVector? = null,
    trailingIcon: ImageVector? = null,
    showLabel: Boolean = true,
    contentPadding: PaddingValues = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val reduceMotion = rememberReduceMotion()
    val sfx = id.amma.core.feedback.LocalFeedback.current
    val haptic = LocalHapticFeedback.current

    val pressOffset by animateDpAsState(
        targetValue = if (pressed && enabled && !reduceMotion) (shadowHeight - 1.dp).coerceAtLeast(0.dp) else 0.dp,
        animationSpec = tween(durationMillis = if (reduceMotion) 0 else 90, easing = EaseOutStrong),
        label = "chunkyBtnPress",
    )

    val activeBg = if (enabled) containerColor else AmmaOutline
    val activeFg = if (enabled) contentColor else AmmaInkMuted
    val activeBorder = if (enabled) borderColor else AmmaShadowNeutral
    val activeShadow = if (enabled) shadowColor else AmmaShadowNeutral

    Row(
        modifier = modifier
            .heightIn(min = minHeight + shadowHeight)
            .semantics { contentDescription = label }
            .drawBehind {
                drawChunkyContainer(
                    shape = shape,
                    containerColor = activeBg,
                    borderColor = activeBorder,
                    shadowColor = activeShadow,
                    borderPx = borderWidth.toPx(),
                    shadowPx = shadowHeight.toPx(),
                    pressPx = pressOffset.toPx(),
                )
            }
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                role = Role.Button,
                onClick = {
                    sfx?.play(id.amma.core.feedback.Cue.CLICK)
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onClick()
                },
            )
            .padding(bottom = shadowHeight)
            .graphicsLayer { translationY = pressOffset.toPx() }
            .padding(contentPadding),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        val actionIcon = leadingIcon ?: trailingIcon ?: when {
                label in listOf(tr("Kembali"), tr("Ke Peta")) -> AmmaIcons.ArrowBack
                label in listOf(tr("Ulangi"), tr("Ulangi Tutorial"), tr("Reset Pencarian")) -> AmmaIcons.Refresh
                label in listOf(tr("Lewati"), tr("Tutup")) -> AmmaIcons.Close
                label in listOf(tr("Selesai"), tr("Paham!")) -> AmmaIcons.Check
                else -> AmmaIcons.ChevronRight
            }
        val useTrailingLayout = trailingIcon != null && leadingIcon == null && showLabel && label.isNotBlank()
        if (useTrailingLayout) {
            Text(
                text = label,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                color = activeFg,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.width(8.dp))
            Icon(
                imageVector = actionIcon,
                contentDescription = null,
                tint = activeFg,
                modifier = Modifier.size(22.dp).graphicsLayer { if (id.amma.core.locale.AppLocale.code == "ar" && actionIcon in listOf(AmmaIcons.ArrowBack, AmmaIcons.ChevronRight)) scaleX = -1f },
            )
        } else {
            Icon(
                imageVector = actionIcon,
                contentDescription = null,
                tint = activeFg,
                modifier = Modifier.size(if (showLabel && label.isNotBlank()) 22.dp else 28.dp).graphicsLayer { if (id.amma.core.locale.AppLocale.code == "ar" && actionIcon in listOf(AmmaIcons.ArrowBack, AmmaIcons.ChevronRight)) scaleX = -1f },
            )
            if (showLabel && label.isNotBlank()) {
                Spacer(Modifier.width(8.dp))
                Text(
                    text = label,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                    color = activeFg,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

    }
}

@Composable
fun AmmaIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    size: Dp = AmmaSpacing.minTouchTarget,
    containerColor: Color = AmmaSurface,
    iconTint: Color = AmmaInk,
    borderColor: Color = AmmaOutline,
    shadowColor: Color = AmmaShadowNeutral,
    shape: Shape = CircleShape,
    shadowHeight: Dp = AmmaSpacing.shadowSm,
    iconSize: Dp = 20.dp,
    playClickSfx: Boolean = true,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val reduceMotion = rememberReduceMotion()
    val sfx = id.amma.core.feedback.LocalFeedback.current
    val haptic = LocalHapticFeedback.current
    val pressOffset by animateDpAsState(
        targetValue = if (pressed && enabled && !reduceMotion) (shadowHeight - 1.dp).coerceAtLeast(0.dp) else 0.dp,
        animationSpec = tween(durationMillis = if (reduceMotion) 0 else 90, easing = EaseOutStrong),
        label = "chunkyIconBtnPress",
    )

    Box(
        modifier = modifier
            .size(width = size, height = size + shadowHeight)
            .semantics { this.contentDescription = contentDescription }
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                role = Role.Button,
                onClick = {
                    if (playClickSfx) sfx?.play(id.amma.core.feedback.Cue.CLICK)
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onClick()
                },
            ),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = shadowHeight)
                .clip(shape)
                .background(shadowColor),
        )
        Box(
            modifier = Modifier
                .size(size)
                .offset(y = pressOffset)
                .clip(shape)
                .background(containerColor)
                .border(AmmaSpacing.border, borderColor, shape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = iconTint,
                modifier = Modifier.size(iconSize).graphicsLayer { if (id.amma.core.locale.AppLocale.code == "ar" && icon in listOf(AmmaIcons.ArrowBack, AmmaIcons.ChevronRight)) scaleX = -1f },
            )
        }
    }
}

@Composable
fun AmmaChunkyCard(
    modifier: Modifier = Modifier,
    containerColor: Color = AmmaSurface,
    borderColor: Color = AmmaOutline,
    shadowColor: Color = AmmaShadowNeutral,
    shape: Shape = CardShape,
    borderWidth: Dp = AmmaSpacing.border,
    shadowHeight: Dp = AmmaSpacing.shadowMd,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val reduceMotion = rememberReduceMotion()
    val sfx = id.amma.core.feedback.LocalFeedback.current
    val haptic = LocalHapticFeedback.current
    val pressOffset by animateDpAsState(
        targetValue = if (onClick != null && pressed && !reduceMotion) (shadowHeight - 1.dp).coerceAtLeast(0.dp) else 0.dp,
        animationSpec = tween(durationMillis = if (reduceMotion) 0 else 95, easing = EaseOutStrong),
        label = "chunkyCardPress",
    )

    val face by animateColorAsState(containerColor, tween(if (reduceMotion) 0 else 180), label = "cardFace")
    val edge by animateColorAsState(borderColor, tween(if (reduceMotion) 0 else 180), label = "cardEdge")
    val shadow by animateColorAsState(shadowColor, tween(if (reduceMotion) 0 else 180), label = "cardShadow")

    val clickModifier = if (onClick != null) {
        Modifier.clickable(
            interactionSource = interactionSource,
            indication = null,
            role = Role.Button,
            onClick = {
                sfx?.play(id.amma.core.feedback.Cue.CLICK)
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onClick()
            },
        )
    } else {
        Modifier
    }

    Column(
        modifier = modifier
            .then(clickModifier)
            .drawBehind {
                drawChunkyContainer(
                    shape = shape,
                    containerColor = face,
                    borderColor = edge,
                    shadowColor = shadow,
                    borderPx = borderWidth.toPx(),
                    shadowPx = shadowHeight.toPx(),
                    pressPx = pressOffset.toPx(),
                )
            }
            .padding(bottom = shadowHeight)
            .graphicsLayer { translationY = pressOffset.toPx() }
            .clip(shape),
        content = content,
    )
}

@Composable
fun AmmaTooltipCard(
    modifier: Modifier = Modifier,
    borderColor: Color = AmmaSkyBlue,
    shadowColor: Color = AmmaSkyBlueDark,
    content: @Composable ColumnScope.() -> Unit,
) {
    AmmaChunkyCard(
        modifier = modifier,
        containerColor = Color.White,
        borderColor = borderColor,
        shadowColor = shadowColor,
        shape = AmmaShapes.Large,
        borderWidth = AmmaSpacing.border,
        shadowHeight = AmmaSpacing.shadowLg,
        onClick = null,
        content = content,
    )
}

@Composable
fun AmmaBadge(
    text: String,
    modifier: Modifier = Modifier,
    containerColor: Color = AmmaLavenderSoft,
    contentColor: Color = AmmaInk,
    borderColor: Color = AmmaLavender,
    icon: ImageVector? = null,
) {
    Row(
        modifier = modifier
            .clip(PillShape)
            .background(containerColor)
            .border(1.5.dp, borderColor, PillShape)
            .padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(13.dp),
            )
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
            color = contentColor,
            maxLines = 1,
        )
    }
}

@Composable
fun AmmaStatChip(
    icon: ImageVector,
    value: String,
    iconTint: Color,
    contentDescription: String,
    modifier: Modifier = Modifier,
    containerColor: Color = AmmaSurface,
    borderColor: Color = AmmaOutline,
    shadowColor: Color = AmmaShadowNeutral,
    onClick: (() -> Unit)? = null,
) {
    val clickableMod = if (onClick != null) Modifier.pressScale(onClick = onClick) else Modifier
    Row(
        modifier = modifier
            .semantics { this.contentDescription = contentDescription }
            .heightIn(min = AmmaSpacing.minTouchTarget)
            .then(clickableMod)
            .drawBehind {
                drawChunkyContainer(
                    shape = PillShape,
                    containerColor = containerColor,
                    borderColor = borderColor,
                    shadowColor = shadowColor,
                    borderPx = AmmaSpacing.border.toPx(),
                    shadowPx = AmmaSpacing.shadowSm.toPx(),
                    pressPx = 0f,
                )
            }
            .padding(bottom = AmmaSpacing.shadowSm)
            .padding(horizontal = 12.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(17.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
            color = AmmaInk,
            maxLines = 1,
        )
    }
}

@Composable
fun AmmaProgressBar(
    progress: Float,
    modifier: Modifier = Modifier,
    fillColor: Color = AmmaSuccess,
    trackColor: Color = AmmaCloudWhite,
    borderColor: Color = AmmaOutline,
    height: Dp = 14.dp,
) {
    val reduceMotion = rememberReduceMotion()
    val clamped = progress.coerceIn(0f, 1f)
    val animatedProgress by animateFloatAsState(
        targetValue = clamped,
        animationSpec = tween(durationMillis = if (reduceMotion) 0 else 280, easing = EaseOutStrong),
        label = "chunkyProgressFill",
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(PillShape)
            .background(trackColor)
            .border(1.5.dp, borderColor, PillShape)
            .padding(2.dp),
    ) {
        if (animatedProgress > 0.01f) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(animatedProgress.coerceAtLeast(0.05f))
                    .fillMaxHeight()
                    .clip(PillShape)
                    .background(fillColor),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height((height - 4.dp) * 0.36f)
                        .padding(horizontal = 6.dp)
                        .clip(PillShape)
                        .background(Color.White.copy(alpha = 0.30f)),
                )
            }
        }
    }
}

@Composable
fun AmmaLevelNode(
    surahIndex: Int,
    diameter: Dp,
    isDone: Boolean,
    isActive: Boolean,
    isUnlocked: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    medallionModifier: Modifier = Modifier,
) {
    val ringColor = when {
        isActive -> AmmaPrimary
        isDone -> AmmaSuccess
        else -> AmmaOutline
    }
    val lipColor = when {
        isActive -> AmmaPrimaryDark
        isDone -> AmmaSuccessDark
        else -> AmmaShadowNeutral
    }
    val badgeColor = when {
        isDone -> AmmaSuccess
        isActive -> AmmaPrimary
        else -> AmmaSlateBlue
    }
    val lipHeight = 5.dp

    Box(
        modifier = modifier
            .size(width = diameter, height = diameter + lipHeight)
            .pressScale(onClick = onClick),
        contentAlignment = Alignment.TopCenter,
    ) {
        Box(
            modifier = Modifier
                .size(diameter)
                .offset(y = lipHeight)
                .clip(CircleShape)
                .background(lipColor),
        )
        SurahIconMedallion(
            surahIndex = surahIndex,
            modifier = medallionModifier.size(diameter),
            shape = CircleShape,
            borderWidth = if (isActive) 3.dp else 2.dp,
            borderColor = ringColor,
            alpha = if (isUnlocked) 1f else 0.52f,
        )
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .offset(x = 2.dp, y = (-2).dp)
                .size(24.dp)
                .clip(CircleShape)
                .background(badgeColor)
                .border(2.dp, Color.White, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = when {
                    isDone -> AmmaIcons.Check
                    isActive -> AmmaIcons.Play
                    else -> AmmaIcons.Lock
                },
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(12.dp),
            )
        }
    }
}

@Composable
fun AmmaBottomNavigation(
    selectedTab: MainTab,
    onSelectTab: (MainTab) -> Unit,
    modifier: Modifier = Modifier,
    tabModifier: (MainTab) -> Modifier = { Modifier },
) {
    val reduceMotion = rememberReduceMotion()
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(Color.White),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.5.dp)
                .background(AmmaOutline),
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = AmmaSpacing.sm, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(AmmaSpacing.xs),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            MainTab.entries.forEach { tab ->
                val isSelected = selectedTab == tab
                val icon = when (tab) {
                    MainTab.MAP -> AmmaIcons.MapExplore
                    MainTab.MUSHAF -> AmmaIcons.BookOpen
                    MainTab.ISLAND -> AmmaIcons.IslandPark
                    MainTab.PROFILE -> AmmaIcons.Person
                }
                // Selection state swaps instantly (no cross-fade/spring) so the previously selected tab never flickers.
                val iconScale = 1f
                val pillBg = if (isSelected) AmmaPrimaryContainer else Color.Transparent
                val fg = if (isSelected) AmmaOnPrimaryContainer else AmmaInkSecondary
                val tabLabel = tab.label

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 56.dp)
                        .then(tabModifier(tab))
                        .semantics {
                            contentDescription = tabLabel
                            selected = isSelected
                        }
                        .pressScale { onSelectTab(tab) }
                        .padding(vertical = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .width(56.dp)
                            .height(32.dp)
                            .clip(PillShape)
                            .background(pillBg),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = fg,
                            modifier = Modifier.size(22.dp).scale(iconScale),
                        )
                    }
                    Text(
                        text = tabLabel,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Bold,
                        ),
                        color = fg,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
fun PrimaryButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    containerColor: Color = AmmaPrimary,
    leadingIcon: ImageVector? = null,
    trailingIcon: ImageVector? = null,
) {
    val darker = if (containerColor == AmmaSuccess) AmmaSuccessDark else AmmaPrimaryDark
    AmmaChunkyButton(
        label = label,
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        containerColor = containerColor,
        contentColor = Color.White,
        borderColor = darker,
        shadowColor = darker,
        leadingIcon = leadingIcon,
        trailingIcon = trailingIcon,
    )
}

@Composable
fun SecondaryButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    leadingIcon: ImageVector? = null,
    containerColor: Color = AmmaSurface,
    contentColor: Color = AmmaInk,
    borderColor: Color = AmmaOutline,
) {
    AmmaChunkyButton(
        label = label,
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        containerColor = containerColor,
        contentColor = contentColor,
        borderColor = borderColor,
        shadowColor = AmmaShadowNeutral,
        minHeight = 48.dp,
        shadowHeight = AmmaSpacing.shadowSm,
        leadingIcon = leadingIcon,
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
    )
}

@Composable
fun SectionCard(
    modifier: Modifier = Modifier,
    containerColor: Color = AmmaSurface,
    borderColor: Color = AmmaOutline,
    shape: Shape = CardShape,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val shadow = when {
        borderColor == AmmaPrimary || borderColor == AmmaLavender -> AmmaPrimaryDark
        borderColor == AmmaSuccess -> AmmaSuccessDark
        borderColor == AmmaError -> AmmaErrorDark
        borderColor == AmmaSkyBlue || borderColor == AmmaSkyBlueDark -> AmmaSkyBlueDark
        borderColor == AmmaSunshine || borderColor == AmmaSunshineDark -> AmmaSunshineDark
        borderColor == AmmaPeach || borderColor == AmmaPeachDark -> AmmaPeachDark
        else -> AmmaShadowNeutral
    }
    AmmaChunkyCard(
        modifier = modifier,
        containerColor = containerColor,
        borderColor = borderColor,
        shadowColor = shadow,
        shape = shape,
        borderWidth = AmmaSpacing.border,
        shadowHeight = AmmaSpacing.shadowMd,
        onClick = onClick,
        content = content,
    )
}

@Composable
fun StatPill(
    icon: ImageVector,
    value: String,
    iconTint: Color,
    containerColor: Color = AmmaSurface,
    contentDescription: String,
    onClick: (() -> Unit)? = null,
) {
    AmmaStatChip(
        icon = icon,
        value = value,
        iconTint = iconTint,
        contentDescription = contentDescription,
        containerColor = containerColor,
        onClick = onClick,
    )
}

@Composable
fun ArabText(
    text: String,
    modifier: Modifier = Modifier,
    fontSizeSp: Int = 30,
    color: Color = AmmaInk,
    textAlign: TextAlign = TextAlign.Center,
) {
    Text(
        text = text,
        modifier = modifier.fillMaxWidth().padding(vertical = 2.dp),
        fontFamily = AmiriFont,
        fontSize = fontSizeSp.sp,
        lineHeight = (fontSizeSp * 2.55f).sp,
        color = color,
        textAlign = textAlign,
        style = TextStyle(
            textDirection = TextDirection.Rtl,
            platformStyle = PlatformTextStyle(includeFontPadding = false),
            lineHeightStyle = LineHeightStyle(
                alignment = LineHeightStyle.Alignment.Center,
                trim = LineHeightStyle.Trim.None,
            ),
        ),
    )
}

@Composable
fun AppTopBar(
    title: String,
    subtitle: String? = null,
    onBack: (() -> Unit)? = null,
    onClose: (() -> Unit)? = null,
    trailing: (@Composable RowScope.() -> Unit)? = null,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .padding(horizontal = AmmaSpacing.lg, vertical = AmmaSpacing.xs),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (onBack != null) {
            AmmaIconButton(
                icon = AmmaIcons.ArrowBack,
                contentDescription = tr("Kembali"),
                onClick = onBack,
                containerColor = AmmaSurface,
                iconTint = AmmaInk,
                shadowHeight = 2.dp,
                size = AmmaSpacing.minTouchTarget,
            )
            Spacer(Modifier.width(10.dp))
        }

        Column(
            modifier = Modifier.weight(1f),
            horizontalAlignment = Alignment.Start,
        ) {
            Text(
                text = title,
                style = if (onBack == null) MaterialTheme.typography.headlineSmall else MaterialTheme.typography.titleLarge,
                color = AmmaInk,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = AmmaInkSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        if (trailing != null) {
            Spacer(Modifier.width(AmmaSpacing.xs))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(AmmaSpacing.xs),
                content = trailing,
            )
        }
        if (onClose != null) {
            Spacer(Modifier.width(AmmaSpacing.xs))
            AmmaIconButton(
                icon = AmmaIcons.Close,
                contentDescription = tr("Tutup misi"),
                onClick = onClose,
                containerColor = AmmaSurface,
                iconTint = AmmaInkSecondary,
                shadowHeight = 2.dp,
                size = AmmaSpacing.minTouchTarget,
            )
        }
    }
}

@Composable
fun MissionSessionTopBar(
    title: String,
    subtitle: String,
    currentStep: Int,
    totalSteps: Int,
    standaloneReview: Boolean,
    onBack: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (standaloneReview) {
        AppTopBar(
            title = title,
            subtitle = subtitle,
            onBack = onBack,
        )
        return
    }
    val reduceMotion = rememberReduceMotion()
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .padding(horizontal = AmmaSpacing.lg, vertical = AmmaSpacing.xs),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        AmmaIconButton(
            icon = AmmaIcons.Close,
            contentDescription = tr("Tutup"),
            onClick = onClose,
            containerColor = AmmaSurface,
            iconTint = AmmaInkSecondary,
            shadowHeight = 2.dp,
            size = AmmaSpacing.minTouchTarget,
        )
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = "$title · $subtitle",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                color = AmmaInk,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                for (step in 1..totalSteps) {
                    val targetColor = when {
                        step < currentStep -> AmmaSuccess
                        step == currentStep -> AmmaPrimary
                        else -> AmmaOutline
                    }
                    val color by animateColorAsState(
                        targetValue = targetColor,
                        animationSpec = tween(if (reduceMotion) 0 else 240, easing = EaseOutStrong),
                        label = "missionBarColor$step",
                    )
                    val elevation by animateFloatAsState(
                        targetValue = if (step == currentStep && !reduceMotion) 1f else 0.78f,
                        animationSpec = tween(if (reduceMotion) 0 else 220, easing = EaseOutStrong),
                        label = "missionBarHeight$step",
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(8.dp)
                            .graphicsLayer { scaleY = elevation }
                            .clip(PillShape)
                            .background(color),
                    )
                }
            }
        }
        AmmaBadge(
            text = "$currentStep/$totalSteps",
            containerColor = AmmaPrimaryContainer,
            contentColor = AmmaOnPrimaryContainer,
            borderColor = AmmaLavender,
        )
    }
}

@Composable
fun StepProgressHeader(
    currentStep: Int,
    totalSteps: Int,
    stepLabel: String,
    modifier: Modifier = Modifier,
) {
    val reduceMotion = rememberReduceMotion()
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = AmmaSpacing.screen, vertical = AmmaSpacing.xs),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(AmmaSpacing.sm),
    ) {
        Row(
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            for (step in 1..totalSteps) {
                val targetColor = when {
                    step < currentStep -> AmmaSuccess
                    step == currentStep -> AmmaPrimary
                    else -> AmmaOutline
                }
                val color by animateColorAsState(
                    targetValue = targetColor,
                    animationSpec = tween(if (reduceMotion) 0 else 240, easing = EaseOutStrong),
                    label = "stepColor$step",
                )
                val elevation by animateFloatAsState(
                    targetValue = if (step == currentStep && !reduceMotion) 1f else 0.72f,
                    animationSpec = tween(if (reduceMotion) 0 else 220, easing = EaseOutStrong),
                    label = "stepHeight$step",
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(10.dp)
                        .graphicsLayer { scaleY = elevation }
                        .clip(PillShape)
                        .background(color),
                )
            }
        }
        AmmaBadge(
            text = stepLabel,
            containerColor = AmmaPrimaryContainer,
            contentColor = AmmaOnPrimaryContainer,
            borderColor = AmmaLavender,
        )
    }
}

@Composable
fun InlineFeedbackBanner(
    message: String,
    isSuccess: Boolean,
    modifier: Modifier = Modifier,
    topPadding: Dp = 0.dp,
) {
    val bg = if (isSuccess) AmmaSuccessContainer else AmmaWarmContainer
    val border = if (isSuccess) AmmaSuccess else AmmaSunshineDark
    val fg = if (isSuccess) AmmaSuccessOnContainer else AmmaInk
    AmmaChunkyCard(
        modifier = modifier.fillMaxWidth().padding(top = topPadding).revealMotion(message),
        containerColor = bg,
        borderColor = border,
        shadowColor = border,
        shape = TileShape,
        shadowHeight = AmmaSpacing.shadowSm,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = AmmaSpacing.md, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Icon(
                imageVector = if (isSuccess) AmmaIcons.Check else AmmaIcons.Info,
                contentDescription = null,
                tint = fg,
                modifier = Modifier.size(19.dp),
            )
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                color = fg,
            )
        }
    }
}
