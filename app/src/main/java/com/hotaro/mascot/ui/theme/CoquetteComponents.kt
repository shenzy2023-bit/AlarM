package com.hotaro.mascot.ui.theme

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Alarm
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Primary Coquette surface card with 22.dp rounded corners, subtle pink lace border,
 * and rose-tinted shadow.
 */
@Composable
fun CoquetteCard(
    modifier: Modifier = Modifier,
    isActive: Boolean = false,
    cornerRadius: Dp = 22.dp,
    containerColor: Color = LocalCoquettePalette.current.cardSurface,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val palette = LocalCoquettePalette.current
    val shape = RoundedCornerShape(cornerRadius)
    val borderColor = if (isActive) palette.borderActive else palette.borderSubtle
    val borderWidth = if (isActive) 2.dp else 1.dp
    val shadowElevation = if (isActive) 10.dp else 6.dp

    val cardModifier = modifier
        .shadow(
            elevation = shadowElevation,
            shape = shape,
            ambientColor = palette.shadowPink,
            spotColor = palette.shadowPink
        )
        .clip(shape)
        .then(
            if (onClick != null) {
                Modifier
                    .defaultMinSize(minHeight = 48.dp)
                    .clickable(role = Role.Button, onClick = onClick)
            } else {
                Modifier
            }
        )

    Surface(
        modifier = cardModifier,
        shape = shape,
        color = containerColor,
        border = BorderStroke(borderWidth, borderColor)
    ) {
        Column(
            modifier = Modifier.padding(contentPadding),
            content = content
        )
    }
}

/**
 * Vector Coquette ribbon bow glyph so rendering is crisp across all Android font sets.
 */
@Composable
fun CoquetteBowGlyph(
    modifier: Modifier = Modifier,
    ribbonColor: Color = LocalCoquettePalette.current.primary,
    knotColor: Color = LocalCoquettePalette.current.primaryDeep
) {
    Canvas(modifier = modifier.size(18.dp)) {
        val w = size.width
        val h = size.height
        val cx = w / 2f
        val cy = h * 0.44f

        // Left ribbon loop
        val leftLoop = Path().apply {
            moveTo(cx, cy)
            cubicTo(w * 0.14f, h * 0.10f, w * 0.04f, h * 0.62f, cx, cy)
        }
        // Right ribbon loop
        val rightLoop = Path().apply {
            moveTo(cx, cy)
            cubicTo(w * 0.86f, h * 0.10f, w * 0.96f, h * 0.62f, cx, cy)
        }
        drawPath(leftLoop, color = ribbonColor)
        drawPath(rightLoop, color = ribbonColor)
        drawPath(leftLoop, color = knotColor, style = Stroke(width = 1.4f))
        drawPath(rightLoop, color = knotColor, style = Stroke(width = 1.4f))

        // Ribbon tails
        drawLine(
            color = ribbonColor,
            start = Offset(cx - 1.5f, cy + 1f),
            end = Offset(w * 0.24f, h * 0.88f),
            strokeWidth = 2.6f,
            cap = StrokeCap.Round
        )
        drawLine(
            color = ribbonColor,
            start = Offset(cx + 1.5f, cy + 1f),
            end = Offset(w * 0.76f, h * 0.88f),
            strokeWidth = 2.6f,
            cap = StrokeCap.Round
        )

        // Center bow knot
        drawCircle(
            color = knotColor,
            radius = w * 0.12f,
            center = Offset(cx, cy)
        )
    }
}

/**
 * Compact pill badge with a satin bow accent next to brand titles or status pills.
 */
@Composable
fun MiniBowBadge(
    modifier: Modifier = Modifier,
    text: String? = null,
    showBow: Boolean = true,
    containerColor: Color = LocalCoquettePalette.current.surfaceSecondary,
    contentColor: Color = LocalCoquettePalette.current.primaryDeep,
    borderColor: Color = LocalCoquettePalette.current.borderSubtle
) {
    val palette = LocalCoquettePalette.current
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(9999.dp),
        color = containerColor,
        border = BorderStroke(1.dp, borderColor)
    ) {
        Row(
            modifier = Modifier.padding(
                horizontal = if (text.isNullOrBlank()) 8.dp else 10.dp,
                vertical = 4.dp
            ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (showBow) {
                CoquetteBowGlyph(
                    modifier = Modifier.size(15.dp),
                    ribbonColor = palette.primary,
                    knotColor = palette.primaryDeep
                )
            }
            if (!text.isNullOrBlank()) {
                if (showBow) {
                    Spacer(modifier = Modifier.width(5.dp))
                }
                Text(
                    text = text,
                    color = contentColor,
                    style = StitchTextStyles.Caption.copy(
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

/**
 * Coquette satin ribbon pill for section headers and featured callouts.
 */
@Composable
fun RibbonBanner(
    title: String,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null,
    useBowGlyph: Boolean = leadingIcon == null,
    containerColor: Color = LocalCoquettePalette.current.surfaceSecondary,
    contentColor: Color = LocalCoquettePalette.current.textPrimary,
    borderColor: Color = LocalCoquettePalette.current.borderSubtle
) {
    val palette = LocalCoquettePalette.current
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(9999.dp),
        color = containerColor,
        border = BorderStroke(1.dp, borderColor)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (leadingIcon != null) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    tint = palette.primaryDeep,
                    modifier = Modifier.size(15.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
            } else if (useBowGlyph) {
                CoquetteBowGlyph(
                    modifier = Modifier.size(15.dp),
                    ribbonColor = palette.primary,
                    knotColor = palette.primaryDeep
                )
                Spacer(modifier = Modifier.width(6.dp))
            }
            Text(
                text = title,
                color = contentColor,
                style = StitchTextStyles.Caption.copy(
                    fontWeight = FontWeight.Bold
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Delicate horizontal dashed lace divider in BorderSubtle.
 */
@Composable
fun LaceDivider(
    modifier: Modifier = Modifier,
    color: Color = LocalCoquettePalette.current.borderSubtle,
    strokeWidth: Dp = 1.dp
) {
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(4.dp)
    ) {
        val strokePx = strokeWidth.toPx()
        val y = size.height / 2f
        drawLine(
            color = color,
            start = Offset(0f, y),
            end = Offset(size.width, y),
            strokeWidth = strokePx,
            cap = StrokeCap.Round,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
        )
    }
}

/**
 * Smooth animated 52x30.dp Coquette pill switch wrapped inside a >=48.dp touch target.
 */
@Composable
fun PinkToggleSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    val palette = LocalCoquettePalette.current
    val interactionSource = remember { MutableInteractionSource() }

    val uncheckedTrack = if (palette.isDark) palette.surfaceSecondary else Color(0xFFFAD2E2)
    val trackColor by animateColorAsState(
        targetValue = when {
            !enabled -> palette.surfaceTint
            checked -> palette.primary
            else -> uncheckedTrack
        },
        label = "pinkSwitchTrack"
    )
    val borderColor by animateColorAsState(
        targetValue = if (checked && enabled) palette.primary else palette.borderSubtle,
        label = "pinkSwitchBorder"
    )
    val thumbOffset by animateDpAsState(
        targetValue = if (checked) 25.dp else 3.dp,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "pinkSwitchThumbOffset"
    )

    Box(
        modifier = modifier
            .defaultMinSize(minWidth = 52.dp, minHeight = 48.dp)
            .toggleable(
                value = checked,
                enabled = enabled,
                role = Role.Switch,
                interactionSource = interactionSource,
                indication = null,
                onValueChange = onCheckedChange
            ),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(width = 52.dp, height = 30.dp)
                .clip(RoundedCornerShape(9999.dp))
                .background(trackColor)
                .border(1.dp, borderColor, RoundedCornerShape(9999.dp)),
            contentAlignment = Alignment.CenterStart
        ) {
            Box(
                modifier = Modifier
                    .offset(x = thumbOffset)
                    .size(24.dp)
                    .shadow(2.dp, CircleShape, ambientColor = palette.shadowPink, spotColor = palette.shadowPink)
                    .clip(CircleShape)
                    .background(Color.White)
            )
        }
    }
}

/**
 * Primary vibrant pink gradient CTA button (Rounded 16.dp, minHeight 52.dp).
 */
@Composable
fun PrimaryPinkButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    leadingIcon: ImageVector? = null
) {
    val palette = LocalCoquettePalette.current
    val shape = RoundedCornerShape(16.dp)
    val brush = if (enabled) {
        Brush.horizontalGradient(listOf(palette.primary, palette.primaryDeep))
    } else {
        Brush.horizontalGradient(
            listOf(
                palette.primarySoft.copy(alpha = 0.55f),
                palette.primarySoft.copy(alpha = 0.55f)
            )
        )
    }

    Box(
        modifier = modifier
            .defaultMinSize(minWidth = 48.dp, minHeight = 52.dp)
            .then(
                if (enabled) {
                    Modifier.shadow(
                        elevation = 8.dp,
                        shape = shape,
                        ambientColor = palette.primary.copy(alpha = 0.35f),
                        spotColor = palette.primary.copy(alpha = 0.35f)
                    )
                } else {
                    Modifier
                }
            )
            .clip(shape)
            .background(brush)
            .clickable(
                enabled = enabled,
                role = Role.Button,
                onClick = onClick
            )
            .padding(horizontal = 20.dp, vertical = 14.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (leadingIcon != null) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    tint = palette.textInverse,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
            }
            Text(
                text = text,
                color = palette.textInverse,
                style = StitchTextStyles.BodyBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Volume-lock indicator pill displaying lock icon and "Ses: %XXX Kilitli".
 */
@Composable
fun VolumeLockBadge(
    volumePercent: Int = 100,
    modifier: Modifier = Modifier,
    label: String = "Ses: %$volumePercent Kilitli"
) {
    val palette = LocalCoquettePalette.current
    val isOverdrive = volumePercent > 100
    val containerColor = if (isOverdrive) {
        palette.danger.copy(alpha = if (palette.isDark) 0.22f else 0.12f)
    } else {
        palette.surfaceSecondary
    }
    val borderColor = if (isOverdrive) palette.danger.copy(alpha = 0.45f) else palette.borderSubtle
    val contentColor = if (isOverdrive) palette.danger else palette.primaryDeep

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(9999.dp),
        color = containerColor,
        border = BorderStroke(1.dp, borderColor)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.Lock,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(14.dp)
            )
            Spacer(modifier = Modifier.width(5.dp))
            Text(
                text = label,
                color = contentColor,
                style = StitchTextStyles.Caption.copy(
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    fontFeatureSettings = "tnum"
                ),
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * 1-to-1 Stitch 4-tab bottom navigation dock:
 * Alarmlar, Görevler, Seri, Profil/Ayarlar.
 */
@Composable
fun CoquetteDockBar(
    selectedTab: DockTab,
    onSelectTab: (DockTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalCoquettePalette.current

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = palette.cardSurface.copy(alpha = 0.96f),
        shadowElevation = 8.dp
    ) {
        Column(modifier = Modifier.navigationBarsPadding()) {
            HorizontalDivider(
                thickness = 1.dp,
                color = palette.borderSubtle
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                DockTab.entries.forEach { tab ->
                    val isSelected = tab == selectedTab
                    val itemShape = RoundedCornerShape(16.dp)
                    val icon = dockTabIcon(tab, isSelected)
                    val contentColor = if (isSelected) {
                        palette.primaryDeep
                    } else {
                        palette.textMuted
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minWidth = 48.dp, minHeight = 52.dp)
                            .clip(itemShape)
                            .then(
                                if (isSelected) {
                                    Modifier
                                        .background(palette.surfaceSecondary)
                                        .border(1.dp, palette.borderActive, itemShape)
                                } else {
                                    Modifier
                                }
                            )
                            .selectable(
                                selected = isSelected,
                                role = Role.Tab,
                                onClick = { onSelectTab(tab) }
                            )
                            .padding(horizontal = 4.dp, vertical = 6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = tab.label,
                                tint = contentColor,
                                modifier = Modifier.size(21.dp)
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = tab.label,
                                color = if (isSelected) palette.textPrimary else palette.textMuted,
                                style = StitchTextStyles.Caption.copy(
                                    fontSize = 11.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold
                                ),
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun dockTabIcon(tab: DockTab, selected: Boolean): ImageVector = when (tab) {
    DockTab.ALARMS -> if (selected) Icons.Rounded.Alarm else Icons.Outlined.Alarm
    DockTab.MISSIONS -> if (selected) Icons.Rounded.AutoAwesome else Icons.Outlined.AutoAwesome
    DockTab.STREAK -> if (selected) Icons.Rounded.LocalFireDepartment else Icons.Outlined.LocalFireDepartment
    DockTab.PROFILE -> if (selected) Icons.Rounded.Person else Icons.Outlined.Person
}
