package com.efe.alarm.ui.screens

import android.content.Context
import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Contrast
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.HourglassBottom
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.SportsBasketball
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import kotlinx.coroutines.delay
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.efe.alarm.service.AntiPowerOffService
import com.efe.alarm.ui.AlarmViewModel
import com.efe.alarm.ui.theme.CoquetteCard
import com.efe.alarm.ui.theme.CoquettePalette
import com.efe.alarm.ui.theme.DockMetrics
import com.efe.alarm.ui.theme.LaceDivider
import com.efe.alarm.ui.theme.LocalCoquettePalette
import com.efe.alarm.ui.theme.MiniBowBadge
import com.efe.alarm.ui.theme.PinkToggleSwitch
import com.efe.alarm.ui.theme.PrimaryPinkButton
import com.efe.alarm.ui.theme.RibbonBanner
import com.efe.alarm.ui.theme.StitchTextStyles
import com.efe.alarm.ui.theme.ThemePreset
import com.efe.alarm.ui.theme.amoledCoquettePalette
import com.efe.alarm.ui.theme.courtNightPalette
import com.efe.alarm.ui.theme.darkCoquettePalette
import com.efe.alarm.ui.theme.lightCoquettePalette
import com.efe.alarm.utils.PermissionHelper
import kotlin.math.roundToInt

/**
 * Profile & Settings screen for theme selection, volume lock defaults,
 * emergency PIN management, Android permission/accessibility shortcuts, and clock tools.
 */
@Composable
fun ProfileSettingsScreen(
    viewModel: AlarmViewModel,
    onOpenPermissionGate: () -> Unit,
    onOpenStopwatch: () -> Unit,
    onOpenTimer: () -> Unit
) {
    val palette = LocalCoquettePalette.current
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val themeMode by viewModel.themeMode.collectAsState()
    val isAmoled by viewModel.isAmoled.collectAsState()
    val defaultVolumeLock by viewModel.defaultVolumeLock.collectAsState()
    val maxVolumePercent by viewModel.maxVolumePercent.collectAsState()
    val emergencyPinHash by viewModel.emergencyPinHash.collectAsState()
    val pinFailedAttempts by viewModel.pinFailedAttempts.collectAsState()
    val pinLockoutUntilMs by viewModel.pinLockoutUntilMs.collectAsState()

    var permissionStatus by remember { mutableStateOf(PermissionHelper.checkStatus(context)) }
    var antiPowerOffEnabled by remember { mutableStateOf(isAntiPowerOffEnabled(context)) }
    var showPinSetupDialog by remember { mutableStateOf(false) }
    var isPinClearMode by remember { mutableStateOf(false) }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                permissionStatus = PermissionHelper.checkStatus(context)
                antiPowerOffEnabled = isAntiPowerOffEnabled(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val hasPinConfigured = emergencyPinHash.isNotBlank()
    val currentPreset = ThemePreset.fromStorage(themeMode, isAmoled)
    val lightPreview = remember { lightCoquettePalette() }
    val darkPreview = remember { darkCoquettePalette() }
    val amoledPreview = remember { amoledCoquettePalette() }
    val courtPreview = remember { courtNightPalette() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(start = 20.dp, end = 20.dp, top = 16.dp, bottom = DockMetrics.BottomContentPadding),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                RibbonBanner(
                    title = "Profil & Güvenlik",
                    leadingEmoji = "🧕"
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "Ayarlar",
                    color = palette.textPrimary,
                    style = StitchTextStyles.H1
                )
            }
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(palette.surfaceSecondary)
                    .border(1.5.dp, palette.borderSubtle, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "🧕",
                    fontSize = 26.sp
                )
            }
        }

        // 1. Coquette Theme Toggle Card
        CoquetteCard(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Tema Görünümü",
                    color = palette.textPrimary,
                    style = StitchTextStyles.H2
                )
                MiniBowBadge(
                    text = currentPreset.titleTr
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                ThemeTileRow {
                    ThemeChoiceTile(
                        title = "Açık Pembe",
                        icon = Icons.Rounded.LightMode,
                        selected = currentPreset == ThemePreset.LIGHT_PINK,
                        previewPalette = lightPreview,
                        onClick = { viewModel.setThemePreset(ThemePreset.LIGHT_PINK) },
                        modifier = Modifier.weight(1f)
                    )
                    ThemeChoiceTile(
                        title = "Koyu Neon",
                        icon = Icons.Rounded.DarkMode,
                        selected = currentPreset == ThemePreset.DARK_NEON,
                        previewPalette = darkPreview,
                        onClick = { viewModel.setThemePreset(ThemePreset.DARK_NEON) },
                        modifier = Modifier.weight(1f)
                    )
                }
                ThemeTileRow {
                    ThemeChoiceTile(
                        title = "AMOLED Siyah",
                        icon = Icons.Rounded.Contrast,
                        selected = currentPreset == ThemePreset.AMOLED,
                        previewPalette = amoledPreview,
                        onClick = { viewModel.setThemePreset(ThemePreset.AMOLED) },
                        modifier = Modifier.weight(1f)
                    )
                    ThemeChoiceTile(
                        title = "Kort Gecesi",
                        icon = Icons.Rounded.SportsBasketball,
                        selected = currentPreset == ThemePreset.COURT_NIGHT,
                        previewPalette = courtPreview,
                        onClick = { viewModel.setThemePreset(ThemePreset.COURT_NIGHT) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // 2. Volume Lock & Max Volume Slider Card
        CoquetteCard(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(palette.surfaceSecondary),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = null,
                        tint = palette.primaryDeep,
                        modifier = Modifier.size(19.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Varsayılan Ses Kilidi",
                        color = palette.textPrimary,
                        style = StitchTextStyles.BodyBold
                    )
                    Text(
                        text = "Yeni alarmlarda ses kısma engeli açık başlar.",
                        color = palette.textSecondary,
                        style = StitchTextStyles.Caption
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                PinkToggleSwitch(
                    checked = defaultVolumeLock,
                    onCheckedChange = { viewModel.saveDefaultVolumeLock(it) }
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
            LaceDivider()
            Spacer(modifier = Modifier.height(12.dp))

            var pendingSliderPercent by remember(maxVolumePercent) {
                mutableFloatStateOf(maxVolumePercent.toFloat())
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                        contentDescription = null,
                        tint = palette.primaryDeep,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Maksimum Alarm Sesi",
                        color = palette.textPrimary,
                        style = StitchTextStyles.BodyBold
                    )
                }
                Surface(
                    shape = RoundedCornerShape(9999.dp),
                    color = palette.surfaceSecondary,
                    border = BorderStroke(1.dp, palette.borderSubtle)
                ) {
                    Text(
                        text = "%${pendingSliderPercent.roundToInt()}",
                        color = palette.primaryDeep,
                        style = StitchTextStyles.Caption.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontFeatureSettings = "tnum"
                        ),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Slider(
                value = pendingSliderPercent,
                onValueChange = { pendingSliderPercent = it },
                onValueChangeFinished = {
                    viewModel.saveMaxVolumePercent(pendingSliderPercent.roundToInt())
                },
                valueRange = 30f..100f,
                colors = SliderDefaults.colors(
                    thumbColor = palette.primary,
                    activeTrackColor = palette.primary,
                    inactiveTrackColor = palette.surfaceSecondary
                ),
                modifier = Modifier.fillMaxWidth()
            )
        }

        // 3. Emergency PIN Card
        CoquetteCard(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(palette.surfaceSecondary),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Key,
                        contentDescription = null,
                        tint = palette.primaryDeep,
                        modifier = Modifier.size(19.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Acil Durum PIN Kodu",
                        color = palette.textPrimary,
                        style = StitchTextStyles.BodyBold
                    )
                    Text(
                        text = if (hasPinConfigured) {
                            "PIN aktif. Alarm ekranında acil kapatma izni sağlar."
                        } else {
                            "Henüz PIN tanımlanmadı."
                        },
                        color = palette.textSecondary,
                        style = StitchTextStyles.Caption
                    )
                }
                Surface(
                    shape = RoundedCornerShape(9999.dp),
                    color = if (hasPinConfigured) {
                        palette.success.copy(alpha = 0.14f)
                    } else {
                        palette.surfaceTint
                    },
                    border = BorderStroke(
                        1.dp,
                        if (hasPinConfigured) palette.success.copy(alpha = 0.45f) else palette.borderSubtle
                    )
                ) {
                    Text(
                        text = if (hasPinConfigured) "Aktif" else "Yok",
                        color = if (hasPinConfigured) palette.success else palette.textMuted,
                        style = StitchTextStyles.Caption.copy(
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                PrimaryPinkButton(
                    text = if (hasPinConfigured) "PIN Değiştir" else "PIN Ayarla",
                    onClick = {
                        isPinClearMode = false
                        showPinSetupDialog = true
                    },
                    modifier = Modifier.weight(1f)
                )
                if (hasPinConfigured) {
                    SecondaryOutlineActionButton(
                        text = "PIN Temizle",
                        onClick = {
                            isPinClearMode = true
                            showPinSetupDialog = true
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // 4. Android Permissions & AntiPowerOffService Card
        CoquetteCard(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Security,
                        contentDescription = null,
                        tint = palette.primaryDeep,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "İzinler Kapısı",
                        color = palette.textPrimary,
                        style = StitchTextStyles.H2
                    )
                }
                Surface(
                    shape = RoundedCornerShape(9999.dp),
                    color = if (permissionStatus.allGranted) {
                        palette.success.copy(alpha = 0.14f)
                    } else {
                        palette.danger.copy(alpha = 0.14f)
                    }
                ) {
                    Text(
                        text = "${permissionStatus.grantedCount} / 4 Hazır",
                        color = if (permissionStatus.allGranted) palette.success else palette.danger,
                        style = StitchTextStyles.Caption.copy(
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            fontFeatureSettings = "tnum"
                        ),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                PermissionStatusLine("Bildirim İzni", permissionStatus.notificationsGranted)
                PermissionStatusLine("Tam Zamanlı Alarm", permissionStatus.exactAlarmGranted)
                PermissionStatusLine("Tam Ekran Uyarı", permissionStatus.fullScreenIntentGranted)
                PermissionStatusLine("Pil Kısıtlamasız Çalışma", permissionStatus.batteryOptimizationIgnored)
            }

            Spacer(modifier = Modifier.height(12.dp))

            SecondaryOutlineActionButton(
                text = "İzinleri Kontrol Et",
                onClick = onOpenPermissionGate,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(14.dp))
            LaceDivider()
            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(palette.surfaceSecondary),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AccessibilityNew,
                        contentDescription = null,
                        tint = palette.primaryDeep,
                        modifier = Modifier.size(19.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Güç Menüsü Koruması",
                        color = palette.textPrimary,
                        style = StitchTextStyles.BodyBold
                    )
                    Text(
                        text = if (antiPowerOffEnabled) {
                            "AntiPowerOffService erişilebilirlik servisi etkin."
                        } else {
                            "Alarm çalarken kapatma menüsünü engellemek için aç."
                        },
                        color = palette.textSecondary,
                        style = StitchTextStyles.Caption
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            SecondaryOutlineActionButton(
                text = if (antiPowerOffEnabled) "Erişilebilirlik Ayarları (Etkin)" else "Erişilebilirlik Servisini Aç",
                onClick = {
                    val intent = Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS).apply {
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                    runCatching { context.startActivity(intent) }
                },
                modifier = Modifier.fillMaxWidth()
            )
        }

        // 5. Clock Utility Tools (Kronometre & Zamanlayıcı)
        CoquetteCard(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(16.dp)
        ) {
            Text(
                text = "Yardımcı Araçlar",
                color = palette.textPrimary,
                style = StitchTextStyles.H2
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                UtilityToolTile(
                    title = "Kronometre",
                    icon = Icons.Rounded.Timer,
                    onClick = onOpenStopwatch,
                    modifier = Modifier.weight(1f)
                )
                UtilityToolTile(
                    title = "Zamanlayıcı",
                    icon = Icons.Rounded.HourglassBottom,
                    onClick = onOpenTimer,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
    }

    if (showPinSetupDialog) {
        EmergencyPinSetupDialog(
            hasExistingPin = hasPinConfigured,
            isClearOnly = isPinClearMode,
            pinFailedAttempts = pinFailedAttempts,
            pinLockoutUntilMs = pinLockoutUntilMs,
            onVerifyCurrentPin = { current, onResult -> viewModel.verifyEmergencyPin(current, onResult) },
            onSave = { newPin ->
                viewModel.saveEmergencyPin(if (isPinClearMode) "" else newPin)
                showPinSetupDialog = false
            },
            onDismiss = { showPinSetupDialog = false }
        )
    }
}

/**
 * One row of the 2x2 theme grid. Kept as a helper so all four tiles share the exact same
 * spacing and weight behaviour the three-tile row used to have.
 */
@Composable
private fun ThemeTileRow(
    content: @Composable RowScope.() -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        content = content
    )
}

@Composable
private fun ThemeChoiceTile(
    title: String,
    icon: ImageVector,
    selected: Boolean,
    previewPalette: CoquettePalette,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalCoquettePalette.current
    val shape = RoundedCornerShape(16.dp)

    Surface(
        modifier = modifier
            .defaultMinSize(minHeight = 84.dp)
            .clip(shape)
            .clickable(role = Role.RadioButton, onClick = onClick),
        shape = shape,
        color = if (selected) palette.surfaceSecondary else palette.surfaceTint,
        border = BorderStroke(
            width = if (selected) 2.dp else 1.dp,
            color = if (selected) palette.borderActive else palette.borderSubtle
        )
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) palette.primaryDeep else palette.textMuted,
                modifier = Modifier.size(19.dp)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                ThemePreviewDot(color = previewPalette.background)
                ThemePreviewDot(color = previewPalette.cardSurface)
                ThemePreviewDot(color = previewPalette.primary)
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = title,
                color = if (selected) palette.textPrimary else palette.textSecondary,
                style = StitchTextStyles.Caption.copy(
                    fontSize = 11.sp,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold
                ),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Tiny palette swatch (background, card surface, primary) inside a [ThemeChoiceTile] so the
 * look of each theme is previewed before it is applied.
 */
@Composable
private fun ThemePreviewDot(color: Color) {
    val palette = LocalCoquettePalette.current
    Box(
        modifier = Modifier
            .size(9.dp)
            .clip(CircleShape)
            .background(color)
            .border(1.dp, palette.borderSubtle, CircleShape)
    )
}

@Composable
private fun PermissionStatusLine(label: String, granted: Boolean) {
    val palette = LocalCoquettePalette.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            color = palette.textSecondary,
            style = StitchTextStyles.Caption
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = if (granted) Icons.Rounded.CheckCircle else Icons.Rounded.ErrorOutline,
                contentDescription = null,
                tint = if (granted) palette.success else palette.danger,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = if (granted) "Açık" else "Eksik",
                color = if (granted) palette.success else palette.danger,
                style = StitchTextStyles.Caption.copy(fontWeight = FontWeight.Bold)
            )
        }
    }
}

@Composable
private fun SecondaryOutlineActionButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalCoquettePalette.current
    val shape = RoundedCornerShape(16.dp)
    Surface(
        modifier = modifier
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .clip(shape)
            .clickable(role = Role.Button, onClick = onClick),
        shape = shape,
        color = palette.surfaceTint,
        border = BorderStroke(1.dp, palette.borderSubtle)
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 13.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = text,
                color = palette.primaryDeep,
                style = StitchTextStyles.BodyBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun UtilityToolTile(
    title: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalCoquettePalette.current
    val shape = RoundedCornerShape(16.dp)

    Surface(
        modifier = modifier
            .defaultMinSize(minWidth = 48.dp, minHeight = 56.dp)
            .clip(shape)
            .clickable(role = Role.Button, onClick = onClick),
        shape = shape,
        color = palette.surfaceSecondary,
        border = BorderStroke(1.dp, palette.borderSubtle)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = palette.primaryDeep,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = title,
                color = palette.textPrimary,
                style = StitchTextStyles.BodyBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun EmergencyPinSetupDialog(
    hasExistingPin: Boolean,
    isClearOnly: Boolean,
    pinFailedAttempts: Int = 0,
    pinLockoutUntilMs: Long = 0L,
    onVerifyCurrentPin: (String, (Boolean) -> Unit) -> Unit,
    onSave: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val palette = LocalCoquettePalette.current
    var currentPin by remember { mutableStateOf("") }
    var pin by remember { mutableStateOf("") }
    var confirmPin by remember { mutableStateOf("") }
    var errorText by remember { mutableStateOf<String?>(null) }
    var isVerifying by remember { mutableStateOf(false) }
    var nowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }

    val failedAttempts = pinFailedAttempts
    val lockoutRemainingSec = ((pinLockoutUntilMs - nowMs + 999L) / 1000L).toInt().coerceAtLeast(0)
    val isLockedOut = hasExistingPin && lockoutRemainingSec > 0

    LaunchedEffect(pinLockoutUntilMs) {
        nowMs = System.currentTimeMillis()
        while (nowMs < pinLockoutUntilMs) {
            delay(500L)
            nowMs = System.currentTimeMillis()
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.cardSurface,
        shape = RoundedCornerShape(26.dp),
        title = {
            Text(
                text = if (isClearOnly) "PIN Kodunu Kaldır" else "Acil Durum PIN Kodu",
                color = palette.textPrimary,
                style = StitchTextStyles.H2
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = if (isClearOnly) {
                        "Kayıtlı acil durum PIN kodunu temizlemek için mevcut PIN kodunu doğrula."
                    } else {
                        "Acil durumlarda alarmı durdurabilmek için 6-8 haneli bir sayısal PIN belirle."
                    },
                    color = palette.textSecondary,
                    style = StitchTextStyles.Body
                )
                if (hasExistingPin) {
                    OutlinedTextField(
                        value = currentPin,
                        onValueChange = { next ->
                            if (next.length <= 8 && next.all { it.isDigit() }) {
                                currentPin = next
                                errorText = null
                            }
                        },
                        enabled = !isLockedOut && !isVerifying,
                        label = { Text("Mevcut PIN") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        isError = isLockedOut || (failedAttempts > 0 && errorText != null),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = palette.borderActive,
                            unfocusedBorderColor = palette.borderSubtle,
                            focusedTextColor = palette.textPrimary,
                            unfocusedTextColor = palette.textPrimary,
                            cursorColor = palette.primary
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                if (!isClearOnly) {
                    OutlinedTextField(
                        value = pin,
                        onValueChange = { next ->
                            if (next.length <= 6 && next.all { it.isDigit() }) {
                                pin = next
                                errorText = null
                            }
                        },
                        label = { Text("Yeni PIN (6-8 rakam)") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = palette.borderActive,
                            unfocusedBorderColor = palette.borderSubtle,
                            focusedTextColor = palette.textPrimary,
                            unfocusedTextColor = palette.textPrimary,
                            cursorColor = palette.primary
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = confirmPin,
                        onValueChange = { next ->
                            if (next.length <= 6 && next.all { it.isDigit() }) {
                                confirmPin = next
                                errorText = null
                            }
                        },
                        label = { Text("PIN Tekrar") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = palette.borderActive,
                            unfocusedBorderColor = palette.borderSubtle,
                            focusedTextColor = palette.textPrimary,
                            unfocusedTextColor = palette.textPrimary,
                            cursorColor = palette.primary
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                if (isLockedOut) {
                    Text(
                        text = "Çok fazla hatalı deneme. ${lockoutRemainingSec} sn sonra tekrar dene.",
                        color = palette.danger,
                        style = StitchTextStyles.Caption
                    )
                } else if (errorText != null) {
                    Text(
                        text = errorText.orEmpty(),
                        color = palette.danger,
                        style = StitchTextStyles.Caption
                    )
                } else if (hasExistingPin && failedAttempts > 0) {
                    Text(
                        text = "Hatalı deneme: ${failedAttempts}/5",
                        color = palette.danger,
                        style = StitchTextStyles.Caption
                    )
                }
            }
        },
        confirmButton = {
            Button(
                enabled = !isVerifying && !isLockedOut,
                onClick = {
                    when {
                        !isClearOnly && pin.length < 6 ->
                            errorText = "PIN kodu en az 6 rakam olmalı."
                        !isClearOnly && pin != confirmPin ->
                            errorText = "Girilen PIN kodları eşleşmiyor."
                        hasExistingPin -> {
                            isVerifying = true
                            onVerifyCurrentPin(currentPin) { matched ->
                                isVerifying = false
                                if (matched) {
                                    onSave(if (isClearOnly) "" else pin)
                                } else {
                                    errorText = "Mevcut PIN kodu hatalı veya deneme kilidi aktif."
                                }
                            }
                        }
                        isClearOnly -> onSave("")
                        else -> onSave(pin)
                    }
                },
                modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = palette.primary,
                    contentColor = palette.textInverse
                )
            ) {
                Text(if (isClearOnly) "PIN Kaldır" else "Kaydet", style = StitchTextStyles.BodyBold)
            }
        },
        dismissButton = {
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
    )
}

private fun isAntiPowerOffEnabled(context: Context): Boolean {
    return runCatching {
        val enabledServices = Settings.Secure.getString(
            context.contentResolver,
            Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
        ) ?: return false
        enabledServices.contains(AntiPowerOffService::class.java.name) ||
            enabledServices.contains(AntiPowerOffService::class.java.simpleName)
    }.getOrDefault(false)
}
