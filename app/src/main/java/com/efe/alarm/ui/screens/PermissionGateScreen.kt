package com.efe.alarm.ui.screens

import android.Manifest
import android.content.Intent
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.efe.alarm.ui.theme.CoquetteCard
import com.efe.alarm.ui.theme.LaceDivider
import com.efe.alarm.ui.theme.LocalCoquettePalette
import com.efe.alarm.ui.theme.Motion
import com.efe.alarm.ui.theme.PrimaryPinkButton
import com.efe.alarm.ui.theme.RibbonBanner
import com.efe.alarm.ui.theme.StitchTextStyles
import com.efe.alarm.ui.theme.bowSuffix
import com.efe.alarm.utils.PermissionHelper

/**
 * Stitch 1-to-1 Android İzinler Kapısı (PermissionGate).
 */
@Composable
fun PermissionGateScreen(onDismiss: () -> Unit) {
    val palette = LocalCoquettePalette.current
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    BackHandler(onBack = onDismiss)

    var status by remember { mutableStateOf(PermissionHelper.checkStatus(context)) }
    var notificationPromptDeniedOnce by remember { mutableStateOf(false) }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                status = PermissionHelper.checkStatus(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (!granted) {
            notificationPromptDeniedOnce = true
        }
        status = PermissionHelper.checkStatus(context)
    }

    val settingsIntentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) {
        status = PermissionHelper.checkStatus(context)
    }

    fun launchSettingsSafely(primary: Intent) {
        runCatching {
            settingsIntentLauncher.launch(primary)
        }.onFailure {
            runCatching {
                settingsIntentLauncher.launch(PermissionHelper.appDetailsIntent(context))
            }
        }
    }

    fun requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !notificationPromptDeniedOnce) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            launchSettingsSafely(PermissionHelper.notificationSettingsIntent(context))
        }
    }

    fun grantNextMissingOrFinish() {
        val current = PermissionHelper.checkStatus(context)
        status = current
        when {
            !current.notificationsGranted -> requestNotificationPermission()
            !current.exactAlarmGranted -> launchSettingsSafely(PermissionHelper.exactAlarmSettingsIntent(context))
            !current.fullScreenIntentGranted -> launchSettingsSafely(PermissionHelper.fullScreenIntentSettingsIntent(context))
            !current.batteryOptimizationIgnored -> launchSettingsSafely(PermissionHelper.batteryOptimizationIntent(context))
            else -> onDismiss()
        }
    }

    // The gate replaces the whole window, so it must paint its own backdrop. A flat scrim over
    // an empty window used to read as a washed-out mauve sheet.
    var revealed by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { revealed = true }
    val cardProgress by animateFloatAsState(
        targetValue = if (revealed) 1f else 0f,
        animationSpec = tween(Motion.Emphasized, easing = Motion.Decelerate),
        label = "gateCardEntrance"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        palette.background,
                        palette.surfaceTint,
                        palette.background
                    )
                )
            )
    ) {
        // Soft pink halo behind the sheet so the backdrop has depth without stealing focus.
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            palette.primary.copy(alpha = 0.14f),
                            Color.Transparent
                        )
                    )
                )
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 16.dp),
            contentAlignment = Alignment.Center
        ) {
        CoquetteCard(
            modifier = Modifier
                .fillMaxWidth()
                .graphicsLayer {
                    alpha = cardProgress
                    val s = 0.96f + 0.04f * cardProgress
                    scaleX = s
                    scaleY = s
                    translationY = (1f - cardProgress) * 28f
                },
            cornerRadius = 28.dp,
            contentPadding = PaddingValues(18.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ShieldHeaderMedallion(palette = palette)

                RibbonBanner(title = "SİSTEM İZİNLERİ • ZORUNLU KORUMA")

                Text(
                    text = if (status.allGranted) {
                        "Tüm İzinler Hazır ✨"
                    } else {
                        "Alarm İzinleri Eksik ⚠️"
                    },
                    color = palette.textPrimary,
                    style = StitchTextStyles.H1.copy(fontSize = 23.sp),
                    textAlign = TextAlign.Center
                )

                Text(
                    text = "AlarM'ın sabah seni güvenle uyandırabilmesi, kilit ekranında tam ekran çalabilmesi ve arka planda kapanmaması için bu izinlere ihtiyacı var.",
                    color = palette.textSecondary,
                    style = StitchTextStyles.Body.copy(fontSize = 14.sp),
                    textAlign = TextAlign.Center
                )

                LaceDivider()

                PermissionProgressCard(
                    palette = palette,
                    grantedCount = status.grantedCount
                )

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PermissionRowCard(
                        palette = palette,
                        icon = Icons.Rounded.NotificationsActive,
                        title = "Bildirim İzni",
                        description = "Sabah alarmının çalması ve kilit ekranı bildirimlerinin görünmesi için gereklidir.",
                        isGranted = status.notificationsGranted,
                        actionLabel = "İzin Ver",
                        isExternalAction = false,
                        onActionClick = { requestNotificationPermission() }
                    )

                    PermissionRowCard(
                        palette = palette,
                        icon = Icons.Rounded.Alarm,
                        title = "Tam Zamanlı Alarm İzni",
                        description = "Saniyesi saniyesine gecikmesiz uyandırma için Android uyku modunu aşar.",
                        isGranted = status.exactAlarmGranted,
                        actionLabel = "İzin Ver",
                        isExternalAction = false,
                        onActionClick = {
                            launchSettingsSafely(PermissionHelper.exactAlarmSettingsIntent(context))
                        }
                    )

                    PermissionRowCard(
                        palette = palette,
                        icon = Icons.Rounded.LockOpen,
                        title = "Kilit Ekranında Gösterme",
                        description = "Telefon kilitliyken bile görevli uyanış ekranını doğrudan öne getirir.",
                        isGranted = status.fullScreenIntentGranted,
                        actionLabel = "İzin Ver",
                        isExternalAction = false,
                        onActionClick = {
                            launchSettingsSafely(PermissionHelper.fullScreenIntentSettingsIntent(context))
                        }
                    )

                    PermissionRowCard(
                        palette = palette,
                        icon = Icons.Rounded.BatteryChargingFull,
                        title = "Pil Optimizasyonu Muafiyeti",
                        description = "Xiaomi, Samsung ve Huawei pil yöneticilerinin alarmı gece kapatmasını önler.",
                        isGranted = status.batteryOptimizationIgnored,
                        actionLabel = "Ayarları Aç",
                        isExternalAction = true,
                        onActionClick = {
                            launchSettingsSafely(PermissionHelper.batteryOptimizationIntent(context))
                        }
                    )
                }

                OemTipBanner(
                    palette = palette,
                    context = context
                )

                PrimaryPinkButton(
                    text = if (status.allGranted) "Devam Et ✨" else "Tüm İzinleri Tek Seferde Ver" + palette.bowSuffix,
                    leadingIcon = Icons.Rounded.Verified,
                    onClick = { grantNextMissingOrFinish() },
                    modifier = Modifier.fillMaxWidth()
                )

                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable(role = Role.Button, onClick = onDismiss),
                    shape = RoundedCornerShape(14.dp),
                    color = palette.cardSurface
                ) {
                    Row(
                        modifier = Modifier.padding(vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "Daha Sonra Hatırlat",
                            color = palette.textSecondary,
                            style = StitchTextStyles.Caption.copy(fontWeight = FontWeight.Bold)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Surface(
                            shape = RoundedCornerShape(9999.dp),
                            color = palette.danger.copy(alpha = 0.14f)
                        ) {
                            Text(
                                text = "Riskli",
                                color = palette.danger,
                                style = StitchTextStyles.Caption.copy(
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                            )
                        }
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = null,
                        tint = palette.textMuted,
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = "GÜVENLİ UYANIŞ PROTOKOLÜ",
                        color = palette.textMuted,
                        style = StitchTextStyles.Caption.copy(
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.1.sp
                        )
                    )
                }
            }
        }
        }
    }
}
