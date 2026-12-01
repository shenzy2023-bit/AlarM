package com.efe.alarm.ui.theme

import android.os.SystemClock
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.MutatorMutex
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.AbsoluteAlignment
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Alarm
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Checklist
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.SnackbarData
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameNanos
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.hazeChild
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.roundToInt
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

    // OLED cannot render shadows and near-black surfaces are nearly identical to the canvas,
    // so the card is separated by a top-lit rim border instead of elevation.
    val borderStroke = if (palette.isOled) {
        BorderStroke(
            width = borderWidth,
            brush = Brush.verticalGradient(
                0f to Color.White.copy(alpha = 0.20f),
                0.18f to borderColor,
                1f to borderColor.copy(alpha = 0.60f)
            )
        )
    } else {
        BorderStroke(borderWidth, borderColor)
    }

    val cardModifier = modifier
        .then(
            if (palette.isOled) {
                Modifier
            } else {
                Modifier.shadow(
                    elevation = shadowElevation,
                    shape = shape,
                    ambientColor = palette.shadowPink,
                    spotColor = palette.shadowPink
                )
            }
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
        border = borderStroke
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
    knotColor: Color = LocalCoquettePalette.current.primaryDeep,
    glyphSize: Dp = 18.dp
) {
    Canvas(modifier = modifier.size(glyphSize)) {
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
    // The coquette bow is the one ornament the Court Night palette removes; the pill itself stays.
    val renderBow = showBow && palette.showsRibbons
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
            if (renderBow) {
                CoquetteBowGlyph(
                    modifier = Modifier.size(15.dp),
                    ribbonColor = palette.primary,
                    knotColor = palette.primaryDeep
                )
            }
            if (!text.isNullOrBlank()) {
                if (renderBow) {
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
    leadingEmoji: String? = null,
    useBowGlyph: Boolean = leadingIcon == null && leadingEmoji == null,
    containerColor: Color = LocalCoquettePalette.current.surfaceSecondary,
    contentColor: Color = LocalCoquettePalette.current.textPrimary,
    borderColor: Color = LocalCoquettePalette.current.borderSubtle
) {
    val palette = LocalCoquettePalette.current
    val renderBow = useBowGlyph && palette.showsRibbons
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
            if (leadingEmoji != null) {
                Text(
                    text = leadingEmoji,
                    fontSize = 15.sp
                )
                Spacer(modifier = Modifier.width(6.dp))
            } else if (leadingIcon != null) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    tint = palette.primaryDeep,
                    modifier = Modifier.size(15.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
            } else if (renderBow) {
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
 *
 * Pressing the pill gives a subtle squeeze, and every successful toggle fires a light
 * [HapticFeedbackType.TextHandleMove] tick so the state change is felt, not just seen.
 */
@Composable
fun PinkToggleSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    val palette = LocalCoquettePalette.current
    val haptics = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val pressScale by animateFloatAsState(
        targetValue = if (isPressed && enabled) 0.94f else 1f,
        label = "pinkSwitchPressScale"
    )

    val uncheckedTrack = if (palette.isDark) palette.surfaceSecondary else palette.shadowPink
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
                onValueChange = { next ->
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onCheckedChange(next)
                }
            ),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(width = 52.dp, height = 30.dp)
                .graphicsLayer {
                    scaleX = pressScale
                    scaleY = pressScale
                }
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
                    .background(palette.cardSurface)
            )
        }
    }
}

/**
 * Primary vibrant pink gradient CTA button (Rounded 16.dp, minHeight 52.dp).
 *
 * Pressing squeezes the pill to 97% and releases a light [HapticFeedbackType.TextHandleMove] tick
 * on click, giving the CTA the same tactile weight as the dock and toggle controls.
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
    val haptics = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val pressScale by animateFloatAsState(
        targetValue = if (isPressed && enabled) 0.97f else 1f,
        label = "primaryPinkButtonScale"
    )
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
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
            }
            .then(
                if (enabled && !palette.isOled) {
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
                interactionSource = interactionSource,
                indication = LocalIndication.current,
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onClick()
                }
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
 * SimpMusic / Kyant-style 3-layer Liquid Glass floating 4-tab bottom dock:
 * 1) Translucent Haze-blurred glass capsule,
 * 2) Frosted liquid blob selection indicator with velocity squash/stretch & press bulge ([DampedDragAnimation]),
 * 3) Crisp icons + labels on top with drag-to-switch & tap-to-switch support.
 */
@Composable
fun CoquetteDockBar(
    selectedTab: DockTab,
    onSelectTab: (DockTab) -> Unit,
    modifier: Modifier = Modifier,
    hazeState: HazeState? = null
) {
    val palette = LocalCoquettePalette.current
    val haptics = LocalHapticFeedback.current
    val dockShape = CircleShape
    val tabs = DockTab.entries
    val tabsCount = tabs.size.coerceAtLeast(1)
    val selectedIndex = tabs.indexOf(selectedTab).coerceAtLeast(0)
    val density = LocalDensity.current
    val isLtr by rememberUpdatedState(LocalLayoutDirection.current == LayoutDirection.Ltr)
    val animationScope = rememberCoroutineScope()
    val latestOnSelectTab by rememberUpdatedState(onSelectTab)

    val barHeight = 64.dp
    val barInset = 6.dp
    val blobHeight = 54.dp

    var currentIndex by remember { mutableIntStateOf(selectedIndex) }
    val draggedFlag = remember { booleanArrayOf(false) }
    val dragPosition = remember { floatArrayOf(selectedIndex.toFloat()) }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .widthIn(max = 420.dp)
                .fillMaxWidth()
                .height(barHeight)
                .testTag("liquid_glass_dock")
        ) {
            val tabWidth = ((maxWidth - barInset * 2) / tabsCount).coerceAtLeast(48.dp)
            val tabWidthPx = with(density) { tabWidth.toPx() }
            val currentTabWidthPx by rememberUpdatedState(tabWidthPx)

            val dampedDrag = remember(animationScope, tabsCount) {
                DampedDragAnimation(
                    animationScope = animationScope,
                    initialValue = selectedIndex.toFloat(),
                    valueRange = 0f..(tabsCount - 1).toFloat(),
                    visibilityThreshold = 0.001f,
                    initialScale = 1f,
                    pressedScale = 68f / 54f,
                    onDragStarted = {
                        draggedFlag[0] = false
                        dragPosition[0] = value
                    },
                    onDragStopped = {
                        if (draggedFlag[0]) {
                            val target = dragPosition[0].roundToInt().coerceIn(0, tabsCount - 1)
                            currentIndex = target
                            animateToValue(target.toFloat())
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            latestOnSelectTab(tabs[target])
                        }
                        draggedFlag[0] = false
                    },
                    onDrag = { _, dragAmount ->
                        if (dragAmount.x != 0f) draggedFlag[0] = true
                        val nextPos = (dragPosition[0] + dragAmount.x / currentTabWidthPx * if (isLtr) 1f else -1f)
                            .coerceIn(0f, (tabsCount - 1).toFloat())
                        dragPosition[0] = nextPos
                        updateValue(nextPos)
                    }
                )
            }

            LaunchedEffect(selectedIndex) {
                if (currentIndex != selectedIndex) {
                    currentIndex = selectedIndex
                    dragPosition[0] = selectedIndex.toFloat()
                    dampedDrag.animateToValue(selectedIndex.toFloat())
                }
            }

            val capsuleHazeModifier = if (hazeState != null) {
                Modifier.hazeChild(
                    state = hazeState,
                    shape = dockShape,
                    style = HazeStyle(
                        tint = when {
                            palette.isOled -> Color.Black.copy(alpha = 0.78f)
                            palette.isDark -> palette.cardSurface.copy(alpha = 0.42f)
                            else -> palette.cardSurface.copy(alpha = 0.52f)
                        },
                        blurRadius = if (palette.isOled) 18.dp else 24.dp,
                        noiseFactor = if (palette.isOled) 0.02f else 0.04f
                    )
                )
            } else {
                Modifier.background(
                    brush = Brush.verticalGradient(
                        colors = when {
                            palette.isOled -> listOf(
                                Color.Black.copy(alpha = 0.88f),
                                Color(0xFF0E0609).copy(alpha = 0.82f)
                            )
                            palette.isDark -> listOf(
                                palette.cardSurface.copy(alpha = 0.72f),
                                palette.surfaceSecondary.copy(alpha = 0.60f)
                            )
                            else -> listOf(
                                palette.cardSurface.copy(alpha = 0.78f),
                                palette.surfaceSecondary.copy(alpha = 0.64f)
                            )
                        }
                    ),
                    shape = dockShape
                )
            }

            // Layer 1: Translucent Liquid Glass Capsule (no extra outer background)
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .then(
                        if (palette.isOled) {
                            Modifier
                        } else {
                            Modifier.shadow(
                                elevation = 14.dp,
                                shape = dockShape,
                                ambientColor = palette.primary.copy(alpha = 0.28f),
                                spotColor = palette.primaryDeep.copy(alpha = 0.28f)
                            )
                        }
                    )
                    .then(capsuleHazeModifier)
                    .border(
                        width = 1.dp,
                        brush = Brush.verticalGradient(
                            colors = when {
                                palette.isOled -> listOf(
                                    Color.White.copy(alpha = 0.14f),
                                    Color.White.copy(alpha = 0.03f)
                                )
                                palette.isDark -> listOf(
                                    Color.White.copy(alpha = 0.28f),
                                    Color.White.copy(alpha = 0.06f)
                                )
                                else -> listOf(
                                    Color.White.copy(alpha = 0.92f),
                                    palette.borderSubtle.copy(alpha = 0.45f)
                                )
                            }
                        ),
                        shape = dockShape
                    )
            )

            // Layer 2: Frosted Liquid Blob selection indicator (slides + squashes/stretches + bulges on press)
            Box(
                modifier = Modifier
                    .align(AbsoluteAlignment.CenterLeft)
                    .graphicsLayer {
                        val pos = if (isLtr) dampedDrag.value else (tabsCount - 1) - dampedDrag.value
                        translationX = pos * tabWidthPx + barInset.toPx()
                        val velocity = (dampedDrag.velocity / 10f)
                        val sx = (dampedDrag.scaleX / (1f - (velocity * 0.75f).coerceIn(-0.2f, 0.2f)))
                        val sy = (dampedDrag.scaleY * (1f - (velocity * 0.25f).coerceIn(-0.2f, 0.2f)))
                        scaleX = sx
                        scaleY = sy
                    }
                    .width(tabWidth)
                    .height(blobHeight)
                    .then(
                        if (palette.isOled) {
                            Modifier
                        } else {
                            Modifier.shadow(
                                elevation = 6.dp,
                                shape = dockShape,
                                ambientColor = palette.primary.copy(alpha = 0.35f),
                                spotColor = palette.primaryDeep.copy(alpha = 0.35f)
                            )
                        }
                    )
                    .clip(dockShape)
                    .background(
                        brush = Brush.verticalGradient(
                            colors = when {
                                palette.isOled -> listOf(
                                    palette.primary.copy(alpha = 0.30f),
                                    palette.primaryDeep.copy(alpha = 0.20f)
                                )
                                palette.isDark -> listOf(
                                    palette.primary.copy(alpha = 0.42f),
                                    palette.primaryDeep.copy(alpha = 0.28f)
                                )
                                else -> listOf(
                                    Color.White.copy(alpha = 0.74f),
                                    palette.primary.copy(alpha = 0.24f)
                                )
                            }
                        ),
                        shape = dockShape
                    )
                    .border(
                        width = 1.dp,
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color.White.copy(
                                    alpha = when {
                                        palette.isOled -> 0.20f
                                        palette.isDark -> 0.44f
                                        else -> 0.96f
                                    }
                                ),
                                palette.primary.copy(alpha = 0.28f)
                            )
                        ),
                        shape = dockShape
                    )
            )

            // Layer 3: Crisp icons + labels on top, carrying the liquid drag gesture
            Row(
                modifier = Modifier
                    .matchParentSize()
                    .padding(horizontal = barInset)
                    .then(dampedDrag.modifier),
                verticalAlignment = Alignment.CenterVertically
            ) {
                tabs.forEachIndexed { position, tab ->
                    val isSelected = tab == selectedTab
                    val icon = dockTabIcon(tab, isSelected)
                    val activeContentColor = if (palette.isDark) Color.White else palette.primaryDeep
                    val inactiveContentColor = palette.textPrimary.copy(alpha = 0.74f)
                    val iconTint by animateColorAsState(
                        targetValue = if (isSelected) activeContentColor else inactiveContentColor,
                        label = "dockIconTint_${tab.name}"
                    )
                    val labelColor by animateColorAsState(
                        targetValue = if (isSelected) activeContentColor else inactiveContentColor,
                        label = "dockLabelColor_${tab.name}"
                    )
                    // Icons lift and grow into the blob while the label stays anchored, so the
                    // selected tab reads as "picked up" instead of merely tinted.
                    val iconScale by animateFloatAsState(
                        targetValue = if (isSelected) 1.12f else 1f,
                        animationSpec = Motion.press(),
                        label = "dockIconScale_${tab.name}"
                    )
                    val iconLift by animateDpAsState(
                        targetValue = if (isSelected) (-1.5).dp else 0.dp,
                        animationSpec = Motion.settle(),
                        label = "dockIconLift_${tab.name}"
                    )

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .defaultMinSize(minWidth = 48.dp)
                            .clip(dockShape)
                            .semantics { selected = isSelected }
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                role = Role.Tab,
                                onClick = {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    latestOnSelectTab(tab)
                                }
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
                                tint = iconTint,
                                modifier = Modifier
                                    .size(21.dp)
                                    .graphicsLayer {
                                        scaleX = iconScale
                                        scaleY = iconScale
                                        translationY = iconLift.toPx()
                                    }
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = tab.label,
                                color = labelColor,
                                style = StitchTextStyles.Caption.copy(
                                    fontSize = 11.sp,
                                    fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.SemiBold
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

/**
 * Spring-damped 1-D drag animation ported from SimpMusic / Kyant's LiquidGlassTabBar:
 * tracks continuous [value] across tabs, drag [velocity] (for squash/stretch),
 * and [scaleX]/[scaleY] springs for press bulge.
 */
private class DampedDragAnimation(
    private val animationScope: CoroutineScope,
    initialValue: Float,
    private val valueRange: ClosedRange<Float>,
    visibilityThreshold: Float,
    private val initialScale: Float,
    private val pressedScale: Float,
    private val onDragStarted: DampedDragAnimation.(position: Offset) -> Unit,
    private val onDragStopped: DampedDragAnimation.() -> Unit,
    private val onDrag: DampedDragAnimation.(size: IntSize, dragAmount: Offset) -> Unit
) {
    private val valueAnimationSpec = spring(1f, 1000f, visibilityThreshold)
    private val velocityAnimationSpec = spring(0.5f, 300f, visibilityThreshold * 10f)
    private val scaleXAnimationSpec = spring(0.6f, 250f, 0.001f)
    private val scaleYAnimationSpec = spring(0.7f, 250f, 0.001f)

    private val valueAnimation = Animatable(initialValue, visibilityThreshold)
    private val velocityAnimation = Animatable(0f, 5f)
    private val scaleXAnimation = Animatable(initialScale, 0.001f)
    private val scaleYAnimation = Animatable(initialScale, 0.001f)

    private val mutatorMutex = MutatorMutex()
    private val velocityTracker = VelocityTracker()
    private var releaseJob: Job? = null

    val value: Float get() = valueAnimation.value
    val scaleX: Float get() = scaleXAnimation.value
    val scaleY: Float get() = scaleYAnimation.value
    val velocity: Float get() = velocityAnimation.value

    val modifier: Modifier = Modifier.pointerInput(Unit) {
        detectHorizontalDragGestures(
            onDragStart = { offset ->
                onDragStarted(offset)
                press()
            },
            onDragEnd = {
                onDragStopped()
                release()
            },
            onDragCancel = {
                onDragStopped()
                release()
            },
            onHorizontalDrag = { change, dragAmount ->
                change.consume()
                onDrag(size, Offset(dragAmount, 0f))
            }
        )
    }

    fun press() {
        releaseJob?.cancel()
        releaseJob = null
        velocityTracker.resetTracking()
        animationScope.launch {
            launch { scaleXAnimation.animateTo(pressedScale, scaleXAnimationSpec) }
            launch { scaleYAnimation.animateTo(pressedScale, scaleYAnimationSpec) }
        }
    }

    fun release() {
        releaseJob?.cancel()
        releaseJob = animationScope.launch {
            withFrameNanos {}
            if (value != valueAnimation.targetValue) {
                val threshold = (valueRange.endInclusive - valueRange.start) * 0.025f
                snapshotFlow { valueAnimation.value }
                    .filter { abs(it - valueAnimation.targetValue) < threshold }
                    .first()
            }
            launch { scaleXAnimation.animateTo(initialScale, scaleXAnimationSpec) }
            launch { scaleYAnimation.animateTo(initialScale, scaleYAnimationSpec) }
        }
    }

    fun updateValue(newValue: Float) {
        val target = newValue.coerceIn(valueRange.start, valueRange.endInclusive)
        animationScope.launch {
            valueAnimation.animateTo(target, valueAnimationSpec) { updateVelocity() }
        }
    }

    fun animateToValue(newValue: Float) {
        animationScope.launch {
            mutatorMutex.mutate {
                press()
                val target = newValue.coerceIn(valueRange.start, valueRange.endInclusive)
                coroutineScope {
                    launch { valueAnimation.animateTo(target, valueAnimationSpec) }
                    if (velocity != 0f) {
                        launch { velocityAnimation.animateTo(0f, velocityAnimationSpec) }
                    }
                }
                release()
            }
        }
    }

    private fun updateVelocity() {
        velocityTracker.addPosition(SystemClock.uptimeMillis(), Offset(value, 0f))
        val span = (valueRange.endInclusive - valueRange.start).coerceAtLeast(1f)
        val targetVelocity = velocityTracker.calculateVelocity().x / span
        animationScope.launch { velocityAnimation.animateTo(targetVelocity, velocityAnimationSpec) }
    }
}

private fun dockTabIcon(tab: DockTab, selected: Boolean): ImageVector = when (tab) {
    DockTab.ALARMS -> if (selected) Icons.Rounded.Alarm else Icons.Outlined.Alarm
    DockTab.MISSIONS -> if (selected) Icons.Rounded.Checklist else Icons.Outlined.Checklist
    DockTab.STREAK -> if (selected) Icons.Rounded.LocalFireDepartment else Icons.Outlined.LocalFireDepartment
    DockTab.PROFILE -> if (selected) Icons.Rounded.Person else Icons.Outlined.Person
}

/**
 * Coquette-styled snackbar.
 *
 * Material's default snackbar uses `inverseSurface`, which lands as a bright white slab on the
 * dark and AMOLED palettes. This version stays inside the theme (tinted card + hairline border +
 * rim light on OLED) while keeping the standard action button semantics.
 */
@Composable
fun CoquetteSnackbar(
    data: SnackbarData,
    modifier: Modifier = Modifier,
    palette: CoquettePalette = LocalCoquettePalette.current
) {
    val shape = RoundedCornerShape(18.dp)
    val actionLabel = data.visuals.actionLabel

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (palette.isOled) {
                    Modifier
                } else {
                    Modifier.shadow(
                        elevation = 10.dp,
                        shape = shape,
                        ambientColor = palette.shadowPink,
                        spotColor = palette.shadowPink
                    )
                }
            ),
        shape = shape,
        color = palette.surfaceTint,
        border = BorderStroke(
            width = 1.dp,
            brush = if (palette.isOled) {
                Brush.verticalGradient(
                    0f to Color.White.copy(alpha = 0.18f),
                    0.2f to palette.borderSubtle,
                    1f to palette.borderSubtle.copy(alpha = 0.6f)
                )
            } else {
                Brush.verticalGradient(
                    listOf(palette.borderSubtle, palette.borderSubtle)
                )
            }
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = data.visuals.message,
                color = palette.textPrimary,
                style = StitchTextStyles.Caption.copy(fontWeight = FontWeight.Medium),
                modifier = Modifier.weight(1f)
            )
            if (!actionLabel.isNullOrBlank()) {
                Text(
                    text = actionLabel,
                    color = palette.primaryDeep,
                    style = StitchTextStyles.Caption.copy(fontWeight = FontWeight.ExtraBold),
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(role = Role.Button) { data.performAction() }
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }
        }
    }
}
