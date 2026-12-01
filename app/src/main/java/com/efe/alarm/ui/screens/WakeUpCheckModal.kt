package com.efe.alarm.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Loyalty
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.TaskAlt
import androidx.compose.material.icons.rounded.TipsAndUpdates
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.os.SystemClock
import com.efe.alarm.ui.theme.LaceDivider
import com.efe.alarm.ui.theme.LocalCoquettePalette
import com.efe.alarm.ui.theme.Motion
import com.efe.alarm.ui.theme.PrimaryPinkButton
import com.efe.alarm.ui.theme.StitchTextStyles
import com.efe.alarm.ui.theme.bowSuffix
import kotlinx.coroutines.delay
import kotlin.math.ceil

/**
 * Post-dismissal wake-up verification modal (Stitch reference d0e41627).
 * Counts down from 30 seconds and triggers emergency re-ring if unconfirmed.
 *
 * The countdown deadline is stored on the [SystemClock.elapsedRealtime] timeline and kept in
 * [rememberSaveable], so rotating the device resumes the same 30-second window instead of
 * restarting it.
 */
@Composable
fun WakeUpCheckModal(
    onConfirmAwake: () -> Unit,
    onRestartMission: () -> Unit,
    onTimeoutExpired: () -> Unit
) {
    BackHandler(enabled = true) {}

    val palette = LocalCoquettePalette.current
    val totalSeconds = 30
    var deadlineElapsedMs by rememberSaveable {
        mutableLongStateOf(SystemClock.elapsedRealtime() + totalSeconds * 1000L)
    }
    var secondsLeft by remember { mutableIntStateOf(totalSeconds) }
    var actionTriggered by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(deadlineElapsedMs) {
        while (true) {
            val remainingMs = deadlineElapsedMs - SystemClock.elapsedRealtime()
            if (remainingMs <= 0L) {
                secondsLeft = 0
                if (!actionTriggered) {
                    actionTriggered = true
                    onTimeoutExpired()
                }
                break
            }
            secondsLeft = ceil(remainingMs / 1000.0)
                .toInt()
                .coerceIn(0, totalSeconds)
            delay(250L)
        }
    }

    val isUrgent = secondsLeft <= 10
    val urgentAccent by animateColorAsState(
        targetValue = if (isUrgent) palette.danger else palette.primary,
        animationSpec = tween(250),
        label = "wakeCheckAccent"
    )
    val cardBorderColor by animateColorAsState(
        targetValue = if (isUrgent) palette.danger else palette.accentCoral,
        animationSpec = tween(250),
        label = "wakeCheckBorder"
    )
    val badgeBgColor by animateColorAsState(
        targetValue = if (isUrgent) palette.danger.copy(alpha = 0.13f) else palette.surfaceSecondary,
        animationSpec = tween(250),
        label = "wakeCheckBadgeBg"
    )
    val progressFraction by animateFloatAsState(
        targetValue = (secondsLeft.toFloat() / totalSeconds.toFloat()).coerceIn(0f, 1f),
        animationSpec = tween(350),
        label = "wakeCheckProgress"
    )

    // Entrance settle for the check card; never blocks the two action buttons.
    var entered by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { entered = true }
    val entrance by animateFloatAsState(
        targetValue = if (entered) 1f else 0f,
        animationSpec = tween(Motion.Emphasized, easing = Motion.Decelerate),
        label = "wakeCheckEntrance"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(palette.background, palette.surfaceTint, palette.background)
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 16.dp),
        contentAlignment = Alignment.Center
    ) {
        val cardShape = RoundedCornerShape(28.dp)
        Surface(
            modifier = Modifier
                .widthIn(max = 380.dp)
                .fillMaxWidth()
                .graphicsLayer {
                    alpha = entrance
                    val scale = 0.94f + 0.06f * entrance
                    scaleX = scale
                    scaleY = scale
                }
                .then(
                    if (palette.isOled) {
                        Modifier
                    } else {
                        Modifier.shadow(
                            elevation = 18.dp,
                            shape = cardShape,
                            ambientColor = palette.shadowPink,
                            spotColor = palette.shadowPink
                        )
                    }
                ),
            shape = cardShape,
            color = palette.cardSurface,
            border = BorderStroke(2.dp, cardBorderColor)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Sun badge with corner heart accent
                Box(
                    modifier = Modifier.size(66.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(badgeBgColor),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.LightMode,
                            contentDescription = null,
                            tint = urgentAccent,
                            modifier = Modifier.size(34.dp)
                        )
                    }
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .size(22.dp)
                            .clip(CircleShape)
                            .background(urgentAccent),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Favorite,
                            contentDescription = null,
                            tint = palette.textInverse,
                            modifier = Modifier.size(12.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Surface(
                    shape = RoundedCornerShape(9999.dp),
                    color = palette.surfaceSecondary,
                    border = BorderStroke(1.dp, palette.borderSubtle)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Loyalty,
                            contentDescription = null,
                            tint = palette.primaryDeep,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Alarm kapandıktan sonra uyanıklık kontrolü (30 sn)",
                            color = palette.textSecondary,
                            style = StitchTextStyles.Caption.copy(
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Hâlâ Uyanık mısın? ✨",
                    color = palette.textPrimary,
                    style = StitchTextStyles.H1,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Alarmı yeni kapattın. 30 sn içinde onayla: tekrar uykuya dalmadığını teyit etmek için aşağıdaki butona dokun. Süre biterse acil durum alarmı yeniden çalar.",
                    color = palette.textSecondary,
                    style = StitchTextStyles.Body,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(16.dp))
                LaceDivider()
                Spacer(modifier = Modifier.height(16.dp))

                // Live countdown panel
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = if (isUrgent) palette.danger.copy(alpha = 0.12f) else palette.surfaceTint,
                    border = BorderStroke(
                        1.dp,
                        if (isUrgent) palette.danger.copy(alpha = 0.45f) else palette.borderSubtle
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(9.dp)
                                        .clip(CircleShape)
                                        .background(urgentAccent)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "KALAN SÜRE",
                                    color = palette.textSecondary,
                                    style = StitchTextStyles.Caption.copy(
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                            }
                            Text(
                                text = if (isUrgent) "Acil Siren Uyarısı!" else "Doğrulama Bekleniyor",
                                color = if (isUrgent) palette.danger else palette.primaryDeep,
                                style = StitchTextStyles.Caption.copy(fontWeight = FontWeight.Bold),
                                // Urgency flips at the 10s mark; announce it politely instead of
                                // relying on the red accent color alone.
                                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
                            )
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Row(
                            modifier = Modifier.semantics(mergeDescendants = true) {
                                liveRegion = LiveRegionMode.Polite
                            },
                            verticalAlignment = Alignment.Bottom,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = secondsLeft.toString().padStart(2, '0'),
                                color = if (isUrgent) palette.danger else palette.textPrimary,
                                style = StitchTextStyles.ClockMedium
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "sn",
                                color = if (isUrgent) palette.danger else palette.textMuted,
                                style = StitchTextStyles.BodyBold,
                                modifier = Modifier.padding(bottom = 8.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(10.dp)
                                .clip(RoundedCornerShape(9999.dp))
                                .background(palette.surfaceSecondary)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(progressFraction)
                                    .fillMaxHeight()
                                    .clip(RoundedCornerShape(9999.dp))
                                    .background(urgentAccent)
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.NotificationsActive,
                                contentDescription = null,
                                tint = palette.danger,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = "Son 10 saniyede acil durum sireni devreye girer",
                                color = palette.textSecondary,
                                style = StitchTextStyles.Caption.copy(fontSize = 12.sp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Sleep inertia advisory card
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = palette.surfaceSecondary.copy(alpha = 0.65f),
                    border = BorderStroke(1.dp, palette.borderSubtle)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(palette.cardSurface),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.TipsAndUpdates,
                                contentDescription = null,
                                tint = palette.primaryDeep,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Uyku Ataletini Kır",
                                color = palette.textPrimary,
                                style = StitchTextStyles.Caption.copy(fontWeight = FontWeight.Bold)
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Uyanıştan sonra yapılan 30 saniyelik kısa teyit, beynin yeniden derin uykuya kaymasını engeller.",
                                color = palette.textSecondary,
                                style = StitchTextStyles.Caption.copy(fontSize = 12.sp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                PrimaryPinkButton(
                    text = "Evet, Tamamen Uyanığım!" + palette.bowSuffix,
                    leadingIcon = Icons.Rounded.TaskAlt,
                    onClick = {
                        if (!actionTriggered) {
                            actionTriggered = true
                            onConfirmAwake()
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable(role = Role.Button) {
                            if (!actionTriggered) {
                                actionTriggered = true
                                onRestartMission()
                            }
                        }
                        .padding(horizontal = 12.dp, vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = null,
                            tint = palette.textSecondary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Görevi Tekrar Başlat",
                            color = palette.textSecondary,
                            style = StitchTextStyles.BodyBold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = null,
                        tint = palette.textMuted,
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = "Güvenli Uyanış Modu Devrede",
                        color = palette.textMuted,
                        style = StitchTextStyles.Caption.copy(fontSize = 11.sp)
                    )
                }
            }
        }
    }
}
