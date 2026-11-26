package com.efe.alarm.ui.missions

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import com.efe.alarm.ui.theme.LaceDivider
import com.efe.alarm.ui.theme.LocalCoquettePalette
import com.efe.alarm.ui.theme.StitchTextStyles
import com.efe.alarm.ui.theme.VolumeLockBadge

/**
 * Tracks consecutive mistakes across rounds; triggers overdrive volume after 3 mistakes in a row.
 */
@Stable
class ConsecutiveMistakeState(
    private val threshold: Int = 3
) {
    var consecutiveCount by mutableIntStateOf(0)
        private set

    fun recordSuccess() {
        consecutiveCount = 0
    }

    fun recordMistake(
        onVolumeBoost: (() -> Unit)? = null,
        onOverdriveVolume: () -> Unit
    ) {
        onVolumeBoost?.invoke()
        val next = consecutiveCount + 1
        if (next >= threshold) {
            consecutiveCount = 0
            onOverdriveVolume()
        } else {
            consecutiveCount = next
        }
    }
}

@Composable
fun rememberConsecutiveMistakeState(threshold: Int = 3): ConsecutiveMistakeState {
    return remember(threshold) { ConsecutiveMistakeState(threshold) }
}

/**
 * Shared haptic vocabulary for mission interactions.
 *
 * Missions are solved half-asleep on a lock screen, so feedback must not rely on vision alone:
 * [tick] confirms ordinary keypad/tile taps, [mistake] is the heavier "you got it wrong" pulse that
 * pairs with [MissionFeedbackKind.ERROR] banners.
 */
@Stable
class MissionHaptics internal constructor(private val hapticFeedback: HapticFeedback) {

    /** Light confirmation tick for keypad digits, tiles and mode tabs. */
    fun tick() {
        hapticFeedback.performHapticFeedback(HapticFeedbackType.TextHandleMove)
    }

    /** Heavier pulse for a rejected answer or an invalid submission. */
    fun mistake() {
        hapticFeedback.performHapticFeedback(HapticFeedbackType.LongPress)
    }
}

@Composable
fun rememberMissionHaptics(): MissionHaptics {
    val hapticFeedback = LocalHapticFeedback.current
    return remember(hapticFeedback) { MissionHaptics(hapticFeedback) }
}

/**
 * True while the host lifecycle is at least RESUMED.
 *
 * Mission loops (energy decay, inactivity countdown) and sensor listeners must be paused whenever
 * the mission is not actually in front of the user, otherwise they burn CPU/battery in background.
 */
@Composable
fun rememberIsResumed(): Boolean {
    val lifecycleOwner = LocalLifecycleOwner.current
    val lifecycleState by lifecycleOwner.lifecycle.currentStateFlow.collectAsState()
    return lifecycleState.isAtLeast(Lifecycle.State.RESUMED)
}

enum class MissionFeedbackKind {
    ERROR,
    SUCCESS,
    INFO
}

/**
 * Shared top bar for all mission screens. Enforces back lock when [isTestMode] is false.
 */
@Composable
fun MissionChromeTopBar(
    title: String,
    currentRound: Int,
    totalRounds: Int,
    isTestMode: Boolean,
    lockedVolumePercent: Int,
    onExitTest: () -> Unit,
    modifier: Modifier = Modifier,
    stepLabelOverride: String? = null
) {
    val palette = LocalCoquettePalette.current
    BackHandler(enabled = !isTestMode) {
        // Locked during real alarm dismissal.
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = palette.cardSurface,
        shadowElevation = 4.dp,
        border = BorderStroke(1.dp, palette.borderSubtle)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (isTestMode) {
                Surface(
                    modifier = Modifier
                        .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable(role = Role.Button, onClick = onExitTest),
                    shape = RoundedCornerShape(14.dp),
                    color = palette.surfaceSecondary,
                    border = BorderStroke(1.dp, palette.borderSubtle)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Geri",
                            tint = palette.primaryDeep,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Kapat",
                            color = palette.textPrimary,
                            style = StitchTextStyles.Caption.copy(fontWeight = FontWeight.Bold),
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            } else {
                Surface(
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                    shape = RoundedCornerShape(14.dp),
                    color = palette.danger.copy(alpha = if (palette.isDark) 0.22f else 0.10f),
                    border = BorderStroke(1.dp, palette.danger.copy(alpha = 0.35f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = "Kilitli",
                            tint = palette.danger,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "KİLİTLİ",
                            color = palette.danger,
                            style = StitchTextStyles.Caption.copy(
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold
                            ),
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = title,
                    color = palette.textPrimary,
                    style = StitchTextStyles.BodyBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                val safeTotal = totalRounds.coerceAtLeast(1)
                val safeCurrent = currentRound.coerceIn(1, safeTotal)
                Text(
                    text = stepLabelOverride ?: "Adım $safeCurrent/$safeTotal",
                    color = palette.primaryDeep,
                    style = StitchTextStyles.Caption.copy(
                        fontFeatureSettings = "tnum",
                        fontWeight = FontWeight.Bold
                    ),
                    maxLines = 1,
                    softWrap = false
                )
            }

            VolumeLockBadge(volumePercent = lockedVolumePercent)
        }
    }
}

/**
 * Segmented Coquette sub-mode pill selector with >=48.dp touch targets.
 */
@Composable
fun <T> MissionSubModeTabs(
    items: List<Pair<T, String>>,
    selected: T,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    val palette = LocalCoquettePalette.current
    val haptics = rememberMissionHaptics()
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = palette.surfaceTint,
        border = BorderStroke(1.dp, palette.borderSubtle)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            items.forEach { (value, label) ->
                val isSelected = value == selected
                val shape = RoundedCornerShape(14.dp)
                val bg = if (isSelected) palette.cardSurface else Color.Transparent
                val border = if (isSelected) palette.borderActive else Color.Transparent
                val textColor = if (isSelected) palette.primaryDeep else palette.textSecondary

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                        .clip(shape)
                        .background(bg)
                        .then(
                            if (isSelected) {
                                Modifier.border(1.5.dp, border, shape)
                            } else {
                                Modifier
                            }
                        )
                        .selectable(
                            selected = isSelected,
                            enabled = enabled,
                            role = Role.Tab,
                            onClick = {
                                haptics.tick()
                                onSelect(value)
                            }
                        )
                        .padding(horizontal = 6.dp, vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label,
                        color = textColor,
                        style = StitchTextStyles.Caption.copy(
                            fontSize = 12.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

/**
 * Inline status/error/success banner for mission feedback.
 */
@Composable
fun MissionFeedbackBanner(
    message: String?,
    kind: MissionFeedbackKind = MissionFeedbackKind.ERROR,
    modifier: Modifier = Modifier
) {
    val palette = LocalCoquettePalette.current
    AnimatedVisibility(
        visible = !message.isNullOrBlank(),
        enter = fadeIn(),
        exit = fadeOut(),
        modifier = modifier
    ) {
        if (!message.isNullOrBlank()) {
            val accent = when (kind) {
                MissionFeedbackKind.ERROR -> palette.danger
                MissionFeedbackKind.SUCCESS -> palette.success
                MissionFeedbackKind.INFO -> palette.primary
            }
            val icon = when (kind) {
                MissionFeedbackKind.ERROR -> Icons.Rounded.ErrorOutline
                MissionFeedbackKind.SUCCESS -> Icons.Rounded.CheckCircle
                MissionFeedbackKind.INFO -> Icons.Rounded.Info
            }
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics { liveRegion = LiveRegionMode.Polite },
                shape = RoundedCornerShape(16.dp),
                color = accent.copy(alpha = if (palette.isDark) 0.22f else 0.11f),
                border = BorderStroke(1.dp, accent.copy(alpha = 0.45f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = message,
                        color = if (kind == MissionFeedbackKind.ERROR) palette.danger else palette.textPrimary,
                        style = StitchTextStyles.Caption.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }
        }
    }
}

/**
 * Standard scaffold for mission screens. When [showChrome] is false (embedded in Combo mode),
 * renders only the scrollable stage content without duplicating the top bar or system padding.
 */
@Composable
fun MissionShellScaffold(
    title: String,
    currentRound: Int,
    totalRounds: Int,
    isTestMode: Boolean,
    lockedVolumePercent: Int,
    onExitTest: () -> Unit,
    showChrome: Boolean = true,
    scrollable: Boolean = true,
    content: @Composable ColumnScope.() -> Unit
) {
    val palette = LocalCoquettePalette.current
    if (!showChrome) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            content = content
        )
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
    ) {
        MissionChromeTopBar(
            title = title,
            currentRound = currentRound,
            totalRounds = totalRounds,
            isTestMode = isTestMode,
            lockedVolumePercent = lockedVolumePercent,
            onExitTest = onExitTest
        )
        LaceDivider(modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp))
        val bodyModifier = if (scrollable) {
            Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp)
        } else {
            Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp)
        }
        Column(
            modifier = bodyModifier,
            verticalArrangement = Arrangement.spacedBy(14.dp),
            content = content
        )
    }
}
