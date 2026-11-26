package com.efe.alarm.ui.screens

import android.content.Context
import android.os.Build
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.TipsAndUpdates
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.efe.alarm.ui.theme.CoquettePalette
import com.efe.alarm.ui.theme.Motion
import com.efe.alarm.ui.theme.StitchTextStyles
import com.efe.alarm.ui.theme.TabularDigitsStyle
import com.efe.alarm.utils.PermissionHelper

@Composable
internal fun ShieldHeaderMedallion(palette: CoquettePalette) {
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
internal fun PermissionProgressCard(
    palette: CoquettePalette,
    grantedCount: Int
) {
    val progress = (grantedCount.coerceIn(0, 4)) / 4f
    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(durationMillis = 700, easing = Motion.Decelerate),
        label = "gateProgressArc"
    )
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
                            sweepAngle = 360f * animatedProgress,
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
internal fun PermissionRowCard(
    palette: CoquettePalette,
    icon: ImageVector,
    title: String,
    description: String,
    isGranted: Boolean,
    actionLabel: String,
    isExternalAction: Boolean,
    onActionClick: () -> Unit
) {
    val rowBorderColor by animateColorAsState(
        targetValue = if (isGranted) {
            palette.success.copy(alpha = 0.4f)
        } else {
            palette.borderSubtle
        },
        animationSpec = tween(Motion.Base),
        label = "permissionRowBorder"
    )

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = palette.surfaceTint,
        border = BorderStroke(width = 1.dp, color = rowBorderColor)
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
internal fun OemTipBanner(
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
