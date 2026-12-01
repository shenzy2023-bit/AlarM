package com.efe.alarm.ui.screens

import android.app.Activity
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.LockReset
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import com.efe.alarm.BuildConfig
import com.efe.alarm.data.AlarmEntity
import com.efe.alarm.domain.missions.MissionDifficulty
import com.efe.alarm.domain.missions.MissionType
import com.efe.alarm.service.AlarmService
import com.efe.alarm.ui.missions.MissionRunnerScreen
import com.efe.alarm.ui.theme.AlarmWallpaperTheme
import com.efe.alarm.ui.theme.CoquetteBowGlyph
import com.efe.alarm.ui.theme.LocalCoquettePalette
import com.efe.alarm.ui.theme.Motion
import com.efe.alarm.ui.theme.PrimaryPinkButton
import com.efe.alarm.ui.theme.StitchDarkNeonTokens
import com.efe.alarm.ui.theme.StitchLightTokens
import com.efe.alarm.ui.theme.StitchTextStyles
import com.efe.alarm.ui.theme.bowSuffix
import com.efe.alarm.ui.theme.showsRibbons
import com.efe.alarm.utils.MediaUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Full-screen Stitch Coquette alarm ringing screen (reference d0bcc06e).
 * Locks hardware back navigation until the assigned wake-up mission is completed
 * or an emergency PIN bypass is verified.
 */
@Composable
fun AlarmRingingScreen(
    alarm: AlarmEntity?,
    activeChallengeType: MissionType,
    difficulty: MissionDifficulty,
    rounds: Int,
    subMode: String,
    customPhrase: String,
    mathOperations: String,
    lockedVolumePercent: Int,
    snoozeRemaining: Int,
    hasEmergencyPin: Boolean,
    onVerifyPin: (String, (Boolean) -> Unit) -> Unit,
    onSnooze: () -> Unit,
    onCompleteMission: () -> Unit,
    onVolumeBoost: () -> Unit,
    onOverdriveVolume: () -> Unit,
    pinLockoutUntilMs: Long = 0L,
    pinFailedAttempts: Int = 0,
    isPreview: Boolean = AlarmService.isPreview
) {
    // Prevent Android back button from bypassing a ringing alarm.
    BackHandler(enabled = true) {}

    var showMissionActive by rememberSaveable { mutableStateOf(false) }

    if (showMissionActive) {
        MissionRunnerScreen(
            missionType = activeChallengeType,
            difficulty = difficulty,
            rounds = rounds,
            subMode = subMode,
            customPhrase = customPhrase,
            mathOperations = mathOperations,
            isTestMode = false,
            lockedVolumePercent = lockedVolumePercent,
            onVolumeBoost = onVolumeBoost,
            onOverdriveVolume = onOverdriveVolume,
            onCompleted = onCompleteMission
        )
        return
    }

    val palette = LocalCoquettePalette.current
    val context = LocalContext.current
    val wallpaperTheme = remember(alarm?.wallpaperTheme) {
        AlarmWallpaperTheme.fromKey(alarm?.wallpaperTheme)
    }
    var customWallpaperBitmap by remember { mutableStateOf<ImageBitmap?>(null) }
    LaunchedEffect(alarm?.wallpaperUri) {
        val raw = alarm?.wallpaperUri.orEmpty()
        customWallpaperBitmap = if (raw.isNotBlank()) {
            withContext(Dispatchers.IO) {
                runCatching {
                    MediaUtils.decodeSampledBitmapFromUri(
                        context = context,
                        uri = Uri.parse(raw)
                    )?.asImageBitmap()
                }.getOrNull()
            }
        } else {
            null
        }
    }
    val isDarkBackdrop = wallpaperTheme.isDark || customWallpaperBitmap != null

    val headerPrimaryText = if (isDarkBackdrop) {
        StitchDarkNeonTokens.TextPrimary
    } else {
        StitchLightTokens.TextPrimary
    }
    val headerSecondaryText = if (isDarkBackdrop) {
        StitchDarkNeonTokens.TextSecondary
    } else {
        StitchLightTokens.TextSecondary
    }
    val mutedLinkText = if (isDarkBackdrop) {
        StitchDarkNeonTokens.TextMuted
    } else {
        StitchLightTokens.TextMuted
    }

    // Keep the system status/navigation bar icons readable against the ringing backdrop.
    val view = LocalView.current
    DisposableEffect(isDarkBackdrop, palette.isDark) {
        val window = (view.context as? Activity)?.window
        val insetsController = window?.let { WindowCompat.getInsetsController(it, view) }
        if (!view.isInEditMode && insetsController != null) {
            insetsController.isAppearanceLightStatusBars = !isDarkBackdrop
            insetsController.isAppearanceLightNavigationBars = !isDarkBackdrop
        }
        onDispose {
            if (!view.isInEditMode && insetsController != null) {
                insetsController.isAppearanceLightStatusBars = !palette.isDark
                insetsController.isAppearanceLightNavigationBars = !palette.isDark
            }
        }
    }

    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            nowMillis = System.currentTimeMillis()
            delay(1000L)
        }
    }

    val turkishLocale = remember { Locale.forLanguageTag("tr-TR") }
    val timeText = remember(nowMillis) {
        SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(nowMillis))
    }
    val dateText = remember(nowMillis) {
        SimpleDateFormat("EEEE, d MMMM", turkishLocale).format(Date(nowMillis))
            .replaceFirstChar { if (it.isLowerCase()) it.titlecase(turkishLocale) else it.toString() }
    }
    val alarmLabel = alarm?.label?.takeIf { it.isNotBlank() }
        ?: AlarmService.currentAlarmLabel.takeIf { it.isNotBlank() }
        ?: "Tatlı Sabah Uyanışı 🌸"

    var showEmergencyPinDialog by remember { mutableStateOf(false) }

    // Entrance only: a 400ms settle that never delays the dismiss path (taps are handled by the
    // already-composed children, and the animation only touches the graphics layer).
    var entered by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { entered = true }
    val entrance by androidx.compose.animation.core.animateFloatAsState(
        targetValue = if (entered) 1f else 0f,
        animationSpec = androidx.compose.animation.core.tween(
            durationMillis = Motion.Slow,
            easing = Motion.Decelerate
        ),
        label = "ringingEntrance"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .graphicsLayer {
                alpha = entrance
                val scale = 1.04f - 0.04f * entrance
                scaleX = scale
                scaleY = scale
            }
            .background(
                Brush.verticalGradient(
                    listOf(wallpaperTheme.startColor, wallpaperTheme.endColor)
                )
            )
    ) {
        val loadedWallpaper = customWallpaperBitmap
        if (loadedWallpaper != null) {
            Image(
                bitmap = loadedWallpaper,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color(0xA613070E),
                                Color(0x8A2A0817),
                                Color(0xB313070E)
                            )
                        )
                    )
            )
        } else if (palette.showsRibbons) {
            // Soft coquette watermark keeping the gradient wallpaper from feeling empty.
            // Drawn before the scrolling Column so it always sits behind the content.
            CoquetteBowGlyph(
                modifier = Modifier.align(Alignment.Center),
                ribbonColor = wallpaperTheme.accentColor.copy(alpha = 0.10f),
                knotColor = wallpaperTheme.accentColor.copy(alpha = 0.14f),
                glyphSize = 240.dp
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            TopVolumeLockBanner()

            Spacer(modifier = Modifier.height(14.dp))

            RingingStatusHeader(
                timeText = timeText,
                alarmLabel = alarmLabel,
                dateText = dateText,
                primaryTextColor = headerPrimaryText,
                secondaryTextColor = headerSecondaryText,
                isDarkBackdrop = isDarkBackdrop
            )

            Spacer(modifier = Modifier.height(16.dp))

            VolumeControlRow(
                lockedVolumePercent = lockedVolumePercent,
                vibrationEnabled = alarm?.vibrationEnabled ?: true,
                showDebugVolumeControls = BuildConfig.DEBUG || isPreview,
                onVolumeBoost = onVolumeBoost,
                onOverdriveVolume = onOverdriveVolume
            )

            Spacer(modifier = Modifier.height(14.dp))

            MissionSummaryCard(
                missionType = activeChallengeType,
                difficulty = difficulty,
                rounds = rounds,
                wallpaperTitle = wallpaperTheme.titleTr,
                wakeUpCheckEnabled = alarm?.wakeUpCheckEnabled ?: true
            )

            Spacer(modifier = Modifier.height(18.dp))

            PrimaryPinkButton(
                text = "Görevi Başlat" + palette.bowSuffix,
                leadingIcon = Icons.Rounded.PlayCircle,
                onClick = { showMissionActive = true },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(10.dp))

            if (snoozeRemaining > 0) {
                SnoozeActionButton(
                    snoozeRemaining = snoozeRemaining,
                    onClick = onSnooze
                )
            } else {
                LockedSnoozeBadge()
            }

            Spacer(modifier = Modifier.height(6.dp))

            Box(
                modifier = Modifier
                    .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                    .clip(RoundedCornerShape(9999.dp))
                    .clickable(role = Role.Button) { showEmergencyPinDialog = true }
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.LockReset,
                        contentDescription = null,
                        tint = mutedLinkText,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Acil Kapatma İzni (PIN Kodu İle)",
                        color = mutedLinkText,
                        style = StitchTextStyles.Caption,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }

    if (showEmergencyPinDialog) {
        EmergencyPinDialog(
            hasEmergencyPin = hasEmergencyPin,
            pinLockoutUntilMs = pinLockoutUntilMs,
            pinFailedAttempts = pinFailedAttempts,
            onVerifyPin = onVerifyPin,
            onVerified = {
                showEmergencyPinDialog = false
                onCompleteMission()
            },
            onDismiss = { showEmergencyPinDialog = false }
        )
    }
}
