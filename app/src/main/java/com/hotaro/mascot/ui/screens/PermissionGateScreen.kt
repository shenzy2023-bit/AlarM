package com.hotaro.mascot.ui.screens

import android.Manifest
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.TipsAndUpdates
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.hotaro.mascot.ui.theme.CoquetteCard
import com.hotaro.mascot.ui.theme.CoquettePalette
import com.hotaro.mascot.ui.theme.LaceDivider
import com.hotaro.mascot.ui.theme.LocalCoquettePalette
import com.hotaro.mascot.ui.theme.PrimaryPinkButton
import com.hotaro.mascot.ui.theme.RibbonBanner
import com.hotaro.mascot.ui.theme.StitchTextStyles
import com.hotaro.mascot.ui.theme.TabularDigitsStyle
import com.hotaro.mascot.utils.PermissionHelper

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

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.overlay)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 16.dp),
        contentAlignment = Alignment.Center
    ) {
        CoquetteCard(
            modifier = Modifier.fillMaxWidth(),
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
                    text = if (status.allGranted) "Devam Et ✨" else "Tüm İzinleri Tek Seferde Ver 🎀",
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

@Composable
private fun ShieldHeaderMedallion(palette: CoquettePalette) {
    Box(modifier = Modifier.size(68.dp)) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(CircleShape)
                .background(palette.surfaceSecondary)
                .align(Alignment.Center),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.Shield,
                contentDescription = null,
                tint = palette.primaryDeep,
                modifier = Modifier.size(34.dp)
            )
        }
        Box(
            modifier = Modifier
                .size(26.dp)
                .clip(CircleShape)
                .background(palette.primary)
                .align(Alignment.BottomEnd),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.Favorite,
                contentDescription = null,
                tint = palette.textInverse,
                modifier = Modifier.size(14.dp)
            )
        }
    }
}

@Composable
private fun PermissionProgressCard(
    palette: CoquettePalette,
    grantedCount: Int
) {
    val progress = (grantedCount.coerceIn(0, 4)) / 4f
    val trackColor = palette.surfaceSecondary
    val activeColor = if (grantedCount == 4) palette.success else palette.primary

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = palette.surfaceTint,
        border = BorderStroke(1.dp, palette.borderSubtle)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier.size(48.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawArc(
                            color = trackColor,
                            startAngle = -90f,
                            sweepAngle = 360f,
                            useCenter = false,
                            style = Stroke(width = 5.dp.toPx(), cap = StrokeCap.Round)
                        )
                        drawArc(
                            color = activeColor,
                            startAngle = -90f,
                            sweepAngle = 360f * progress,
                            useCenter = false,
                            style = Stroke(width = 5.dp.toPx(), cap = StrokeCap.Round)
                        )
                    }
                    Text(
                        text = "$grantedCount/4",
                        color = activeColor,
                        style = TabularDigitsStyle.copy(
                            fontSize = 13.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    repeat(4) { idx ->
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(
                                    if (idx < grantedCount) palette.success else palette.borderSubtle
                                )
                        )
                    }
                }
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (grantedCount == 4) {
                        "Tam Koruma Etkin"
                    } else {
                        "Kritik Güvenlik Koruması"
                    },
                    color = if (grantedCount == 4) palette.success else palette.primaryDeep,
                    style = StitchTextStyles.Caption.copy(fontWeight = FontWeight.Bold)
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = if (grantedCount == 4) {
                        "Alarmların kilit ekranında gecikmesiz çalışmaya hazır."
                    } else {
                        "Eksik izinler tamamlanmadan görevli alarm kilidi garanti edilemez."
                    },
                    color = palette.textSecondary,
                    style = StitchTextStyles.Caption.copy(fontSize = 12.sp)
                )
            }
        }
    }
}

@Composable
private fun PermissionRowCard(
    palette: CoquettePalette,
    icon: ImageVector,
    title: String,
    description: String,
    isGranted: Boolean,
    actionLabel: String,
    isExternalAction: Boolean,
    onActionClick: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = palette.surfaceTint,
        border = BorderStroke(
            width = 1.dp,
            color = if (isGranted) palette.success.copy(alpha = 0.4f) else palette.borderSubtle
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(palette.surfaceSecondary),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = palette.primary,
                    modifier = Modifier.size(20.dp)
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    color = palette.textPrimary,
                    style = StitchTextStyles.BodyBold.copy(fontSize = 14.sp),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = description,
                    color = palette.textSecondary,
                    style = StitchTextStyles.Caption.copy(fontSize = 12.sp, lineHeight = 16.sp),
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (isGranted) {
                Surface(
                    shape = RoundedCornerShape(9999.dp),
                    color = palette.success.copy(alpha = 0.14f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = palette.success,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "VERİLDİ",
                            color = palette.success,
                            style = StitchTextStyles.Caption.copy(
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        )
                    }
                }
            } else {
                Surface(
                    modifier = Modifier
                        .defaultMinSize(minWidth = 76.dp, minHeight = 48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(role = Role.Button, onClick = onActionClick),
                    shape = RoundedCornerShape(12.dp),
                    color = palette.primary
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = actionLabel,
                            color = palette.textInverse,
                            style = StitchTextStyles.Caption.copy(
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        )
                        Icon(
                            imageVector = if (isExternalAction) {
                                Icons.AutoMirrored.Rounded.OpenInNew
                            } else {
                                Icons.AutoMirrored.Rounded.ArrowForward
                            },
                            contentDescription = null,
                            tint = palette.textInverse,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun OemTipBanner(
    palette: CoquettePalette,
    context: Context
) {
    val manufacturer = Build.MANUFACTURER.orEmpty()
    val brandHint = when {
        manufacturer.contains("xiaomi", ignoreCase = true) ||
            manufacturer.contains("redmi", ignoreCase = true) ||
            manufacturer.contains("poco", ignoreCase = true) -> "Xiaomi / Redmi"
        manufacturer.contains("samsung", ignoreCase = true) -> "Samsung"
        manufacturer.contains("huawei", ignoreCase = true) ||
            manufacturer.contains("honor", ignoreCase = true) -> "Huawei"
        else -> "Xiaomi, Samsung veya Huawei"
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(role = Role.Button) {
                runCatching { context.startActivity(PermissionHelper.appDetailsIntent(context)) }
            },
        shape = RoundedCornerShape(14.dp),
        color = palette.surfaceSecondary,
        border = BorderStroke(1.dp, palette.borderSubtle)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(26.dp)
                    .clip(CircleShape)
                    .background(palette.cardSurface),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.TipsAndUpdates,
                    contentDescription = null,
                    tint = palette.primary,
                    modifier = Modifier.size(15.dp)
                )
            }
            Text(
                text = "Cihaz İpucu: $brandHint kullanıyorsan uygulama ayarlarından \"Otomatik Başlatma\" (Autostart) iznini de açmayı unutma.",
                color = palette.textSecondary,
                style = StitchTextStyles.Caption.copy(fontSize = 12.sp)
            )
        }
    }
}
