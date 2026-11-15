package com.hotaro.mascot.ui.screens

import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockReset
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Snooze
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hotaro.mascot.data.AlarmEntity
import com.hotaro.mascot.domain.missions.MissionDifficulty
import com.hotaro.mascot.domain.missions.MissionType
import com.hotaro.mascot.ui.missions.MissionRunnerScreen
import com.hotaro.mascot.ui.theme.AlarmWallpaperTheme
import com.hotaro.mascot.ui.theme.CoquetteCard
import com.hotaro.mascot.ui.theme.LaceDivider
import com.hotaro.mascot.ui.theme.LocalCoquettePalette
import com.hotaro.mascot.ui.theme.MiniBowBadge
import com.hotaro.mascot.ui.theme.PrimaryPinkButton
import com.hotaro.mascot.ui.theme.StitchTextStyles
import com.hotaro.mascot.ui.theme.VolumeLockBadge
import kotlinx.coroutines.delay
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
    onVerifyPin: (String) -> Boolean,
    onSnooze: () -> Unit,
    onCompleteMission: () -> Unit,
    onVolumeBoost: () -> Unit,
    onOverdriveVolume: () -> Unit
) {
    // Prevent Android back button from bypassing a ringing alarm.
    BackHandler(enabled = true) {}

    var showMissionActive by remember { mutableStateOf(false) }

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
            com.hotaro.mascot.utils.MediaUtils.loadSampledImageBitmap(context, raw)
        } else {
            null
        }
    }
    val isDarkBackdrop = wallpaperTheme == AlarmWallpaperTheme.NIGHT_CHERRY ||
        customWallpaperBitmap != null ||
        palette.isDark

    val headerPrimaryText = if (isDarkBackdrop) Color(0xFFFFF1F6) else palette.textPrimary
    val headerSecondaryText = if (isDarkBackdrop) Color(0xFFF4B6CF) else palette.textSecondary
    val mutedLinkText = if (isDarkBackdrop) Color(0xFFD89BB4) else palette.textMuted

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
    val alarmLabel = alarm?.label?.takeIf { it.isNotBlank() } ?: "Tatlı Sabah Uyanışı 🌸"

    var showEmergencyPinDialog by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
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
                    .background(Color(0x8A2A0817))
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
                secondaryTextColor = headerSecondaryText
            )

            Spacer(modifier = Modifier.height(16.dp))

            VolumeControlRow(
                lockedVolumePercent = lockedVolumePercent,
                vibrationEnabled = alarm?.vibrationEnabled ?: true,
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
                text = "Görevi Başlat 🎀",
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
            onVerifyPin = onVerifyPin,
            onVerified = {
                showEmergencyPinDialog = false
                onCompleteMission()
            },
            onDismiss = { showEmergencyPinDialog = false }
        )
    }
}

@Composable
private fun TopVolumeLockBanner() {
    val palette = LocalCoquettePalette.current
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(9999.dp),
        color = palette.surfaceSecondary.copy(alpha = 0.96f),
        border = BorderStroke(1.dp, palette.borderSubtle),
        shadowElevation = 4.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(palette.primary),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = null,
                        tint = palette.textInverse,
                        modifier = Modifier.size(16.dp)
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "🔒 Ses ve Geri Tuşları Kilitli! Alarm görevi bekliyor.",
                    color = palette.textSecondary,
                    style = StitchTextStyles.Caption,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Surface(
                shape = RoundedCornerShape(9999.dp),
                color = palette.cardSurface,
                border = BorderStroke(1.dp, palette.borderSubtle)
            ) {
                Text(
                    text = "ZORUNLU",
                    color = palette.primaryDeep,
                    style = StitchTextStyles.Caption.copy(
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }
    }
}

@Composable
private fun RingingStatusHeader(
    timeText: String,
    alarmLabel: String,
    dateText: String,
    primaryTextColor: Color,
    secondaryTextColor: Color
) {
    val palette = LocalCoquettePalette.current
    val pulseTransition = rememberInfiniteTransition(label = "ringingPulse")
    val pulseAlpha by pulseTransition.animateFloat(
        initialValue = 0.55f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(750),
            repeatMode = RepeatMode.Reverse
        ),
        label = "ringingPulseAlpha"
    )

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            shape = RoundedCornerShape(9999.dp),
            color = palette.surfaceSecondary.copy(alpha = 0.95f),
            border = BorderStroke(1.dp, palette.borderActive.copy(alpha = 0.6f))
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.NotificationsActive,
                    contentDescription = null,
                    tint = palette.primaryDeep,
                    modifier = Modifier
                        .size(17.dp)
                        .alpha(pulseAlpha)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "ALARM ÇALIYOR",
                    color = palette.primaryDeep,
                    style = StitchTextStyles.Caption.copy(fontWeight = FontWeight.ExtraBold)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .alpha(pulseAlpha)
                        .clip(CircleShape)
                        .background(palette.danger)
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = timeText,
            color = primaryTextColor,
            style = StitchTextStyles.ClockHero,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = "$alarmLabel • $dateText",
            color = secondaryTextColor,
            style = StitchTextStyles.Body,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun VolumeControlRow(
    lockedVolumePercent: Int,
    vibrationEnabled: Boolean,
    onVolumeBoost: () -> Unit,
    onOverdriveVolume: () -> Unit
) {
    val palette = LocalCoquettePalette.current

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .defaultMinSize(minHeight = 48.dp)
                    .clip(RoundedCornerShape(9999.dp))
                    .clickable(role = Role.Button, onClick = onOverdriveVolume),
                contentAlignment = Alignment.Center
            ) {
                VolumeLockBadge(volumePercent = lockedVolumePercent)
            }

            Surface(
                modifier = Modifier
                    .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                    .clip(RoundedCornerShape(9999.dp))
                    .clickable(role = Role.Button, onClick = onVolumeBoost),
                shape = RoundedCornerShape(9999.dp),
                color = palette.cardSurface,
                border = BorderStroke(1.dp, palette.borderSubtle),
                shadowElevation = 2.dp
            ) {
                Box(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "+%5 Artış Test",
                        color = palette.primaryDeep,
                        style = StitchTextStyles.Caption.copy(fontWeight = FontWeight.Bold),
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }

        if (vibrationEnabled) {
            Surface(
                shape = RoundedCornerShape(9999.dp),
                color = palette.surfaceTint.copy(alpha = 0.92f),
                border = BorderStroke(1.dp, palette.borderSubtle)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Vibration,
                        contentDescription = null,
                        tint = palette.textSecondary,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Yoğun Titreşim Açık",
                        color = palette.textSecondary,
                        style = StitchTextStyles.Caption.copy(fontSize = 12.sp)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MissionSummaryCard(
    missionType: MissionType,
    difficulty: MissionDifficulty,
    rounds: Int,
    wallpaperTitle: String,
    wakeUpCheckEnabled: Boolean
) {
    val palette = LocalCoquettePalette.current

    CoquetteCard(
        modifier = Modifier.fillMaxWidth(),
        isActive = true,
        contentPadding = PaddingValues(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(palette.surfaceSecondary),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Verified,
                        contentDescription = null,
                        tint = palette.primaryDeep,
                        modifier = Modifier.size(17.dp)
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Kilitli Sabah Görevi",
                    color = palette.textPrimary,
                    style = StitchTextStyles.H2,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            MiniBowBadge(text = "Zorunlu")
        }

        Spacer(modifier = Modifier.height(12.dp))

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            color = palette.surfaceTint,
            border = BorderStroke(1.dp, palette.borderSubtle)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(palette.primary),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = missionTypeIcon(missionType),
                            contentDescription = null,
                            tint = palette.textInverse,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = missionType.displayTitleTr,
                            color = palette.textPrimary,
                            style = StitchTextStyles.H2,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = missionType.subtitleTr,
                            color = palette.textSecondary,
                            style = StitchTextStyles.Caption,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                LaceDivider()
                Spacer(modifier = Modifier.height(10.dp))

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    SummaryChip(
                        text = "${difficulty.displayTr} Zorluk",
                        textColor = palette.primaryDeep
                    )
                    SummaryChip(
                        text = "$rounds Tur Çözüm",
                        textColor = palette.textSecondary
                    )
                    SummaryChip(
                        text = wallpaperTitle,
                        textColor = palette.textSecondary
                    )
                    if (wakeUpCheckEnabled) {
                        SummaryChip(
                            text = "Uyanıklık Kontrolü",
                            textColor = palette.success,
                            leadingIcon = Icons.Rounded.Security
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            color = palette.surfaceSecondary
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.Info,
                    contentDescription = null,
                    tint = palette.primary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "$rounds adımı doğru tamamlamadan alarm susturulamaz veya ses kısılamaz.",
                    color = palette.textSecondary,
                    style = StitchTextStyles.Caption
                )
            }
        }
    }
}

@Composable
private fun SummaryChip(
    text: String,
    textColor: Color,
    leadingIcon: ImageVector? = null
) {
    val palette = LocalCoquettePalette.current
    Surface(
        shape = RoundedCornerShape(9999.dp),
        color = palette.cardSurface,
        border = BorderStroke(1.dp, palette.borderSubtle)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (leadingIcon != null) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    tint = textColor,
                    modifier = Modifier.size(13.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
            }
            Text(
                text = text,
                color = textColor,
                style = StitchTextStyles.Caption.copy(
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                ),
                maxLines = 1,
                softWrap = false
            )
        }
    }
}

@Composable
private fun SnoozeActionButton(
    snoozeRemaining: Int,
    onClick: () -> Unit
) {
    val palette = LocalCoquettePalette.current
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 48.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(role = Role.Button, onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = palette.cardSurface,
        border = BorderStroke(1.dp, palette.borderSubtle),
        shadowElevation = 2.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.Snooze,
                contentDescription = null,
                tint = palette.primaryDeep,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Ertele (Son $snoozeRemaining Hak • 5 Dakika)",
                color = palette.textSecondary,
                style = StitchTextStyles.BodyBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun LockedSnoozeBadge() {
    val palette = LocalCoquettePalette.current
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = palette.surfaceTint.copy(alpha = 0.88f),
        border = BorderStroke(1.dp, palette.borderSubtle)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 13.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.Lock,
                contentDescription = null,
                tint = palette.textMuted,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "Erteleme hakkı kalmadı",
                color = palette.textMuted,
                style = StitchTextStyles.Caption
            )
        }
    }
}

@Composable
private fun EmergencyPinDialog(
    hasEmergencyPin: Boolean,
    onVerifyPin: (String) -> Boolean,
    onVerified: () -> Unit,
    onDismiss: () -> Unit
) {
    val palette = LocalCoquettePalette.current
    var pinInput by remember { mutableStateOf("") }
    var isInvalidPin by remember { mutableStateOf(false) }
    var failedAttempts by remember { mutableIntStateOf(0) }
    var lockoutRemainingSec by remember { mutableIntStateOf(0) }

    val borderColor by animateColorAsState(
        targetValue = if (isInvalidPin || lockoutRemainingSec > 0) palette.danger else palette.borderActive,
        label = "pinBorder"
    )

    LaunchedEffect(lockoutRemainingSec) {
        if (lockoutRemainingSec > 0) {
            kotlinx.coroutines.delay(1_000L)
            lockoutRemainingSec -= 1
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.cardSurface,
        shape = RoundedCornerShape(26.dp),
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.LockReset,
                    contentDescription = null,
                    tint = palette.primaryDeep,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Acil Kapatma İzni",
                    color = palette.textPrimary,
                    style = StitchTextStyles.H2
                )
            }
        },
        text = {
            if (!hasEmergencyPin) {
                Text(
                    text = "Acil durum PIN kodu henüz ayarlanmamış. Bu özelliği kullanmak için Profil/Ayarlar sekmesinden bir PIN kodu belirleyebilirsin.",
                    color = palette.textSecondary,
                    style = StitchTextStyles.Body
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Alarmı görev çözmeden durdurmak için belirlediğin acil durum PIN kodunu gir.",
                        color = palette.textSecondary,
                        style = StitchTextStyles.Body
                    )
                    OutlinedTextField(
                        value = pinInput,
                        onValueChange = { next ->
                            if (next.length <= 8 && next.all { it.isDigit() }) {
                                pinInput = next
                                isInvalidPin = false
                            }
                        },
                        enabled = lockoutRemainingSec == 0,
                        label = { Text("PIN Kodu") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        isError = isInvalidPin || lockoutRemainingSec > 0,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = borderColor,
                            unfocusedBorderColor = palette.borderSubtle,
                            focusedTextColor = palette.textPrimary,
                            unfocusedTextColor = palette.textPrimary,
                            cursorColor = palette.primary
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (lockoutRemainingSec > 0) {
                        Text(
                            text = "Çok fazla hatalı deneme. ${lockoutRemainingSec} sn sonra tekrar dene.",
                            color = palette.danger,
                            style = StitchTextStyles.Caption
                        )
                    } else if (isInvalidPin) {
                        Text(
                            text = "PIN kodu hatalı (${failedAttempts}/5). Lütfen tekrar dene.",
                            color = palette.danger,
                            style = StitchTextStyles.Caption
                        )
                    }
                }
            }
        },
        confirmButton = {
            if (hasEmergencyPin) {
                Button(
                    enabled = lockoutRemainingSec == 0 && pinInput.isNotBlank(),
                    onClick = {
                        if (onVerifyPin(pinInput)) {
                            failedAttempts = 0
                            onVerified()
                        } else {
                            failedAttempts += 1
                            isInvalidPin = true
                            pinInput = ""
                            if (failedAttempts >= 5) {
                                lockoutRemainingSec = 30
                                failedAttempts = 0
                            }
                        }
                    },
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = palette.primary,
                        contentColor = palette.textInverse
                    )
                ) {
                    Text("Alarmı Kapat", style = StitchTextStyles.BodyBold)
                }
            } else {
                Button(
                    onClick = onDismiss,
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = palette.primary,
                        contentColor = palette.textInverse
                    )
                ) {
                    Text("Tamam", style = StitchTextStyles.BodyBold)
                }
            }
        },
        dismissButton = {
            if (hasEmergencyPin) {
                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                ) {
                    Text(
                        text = "Vazgeç",
                        color = palette.textSecondary,
                        style = StitchTextStyles.BodyBold
                    )
                }
            }
        }
    )
}

internal fun missionTypeIcon(type: MissionType): ImageVector = when (type) {
    MissionType.MATH -> Icons.Rounded.Calculate
    MissionType.TYPING -> Icons.Rounded.Keyboard
    MissionType.PATTERN -> Icons.Rounded.TouchApp
    MissionType.MEMORY -> Icons.Rounded.GridView
    MissionType.STROOP -> Icons.Rounded.Palette
    MissionType.SHAKE -> Icons.Rounded.Bolt
    MissionType.COMBO -> Icons.Rounded.Layers
}
