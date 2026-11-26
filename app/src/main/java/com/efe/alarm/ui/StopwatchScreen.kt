package com.efe.alarm.ui

import android.content.Intent
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.efe.alarm.service.StopwatchManager
import com.efe.alarm.service.StopwatchService
import com.efe.alarm.ui.theme.LocalCoquettePalette
import com.efe.alarm.ui.theme.StitchTextStyles
import com.efe.alarm.ui.theme.TabularDigitsStyle

@Composable
fun StopwatchTabContent() {
    val context = LocalContext.current
    val palette = LocalCoquettePalette.current
    val elapsedMillis by StopwatchManager.elapsedMillis.collectAsState()
    val isRunning by StopwatchManager.isRunning.collectAsState()
    val laps by StopwatchManager.laps.collectAsState()

    val minutes = (elapsedMillis / 1000 / 60)
    val seconds = (elapsedMillis / 1000) % 60
    val centiseconds = (elapsedMillis % 1000) / 10

    val topText = if (minutes > 0) {
        String.format("%02d:%02d", minutes, seconds)
    } else {
        String.format("%02d", seconds)
    }
    val bottomText = String.format("%02d", centiseconds)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(bottom = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (laps.isEmpty()) {
            Spacer(modifier = Modifier.weight(1f))
        } else {
            Spacer(modifier = Modifier.height(12.dp))
        }

        // The Stopwatch Circle
        val circleSize = if (laps.isEmpty()) 280.dp else 210.dp
        Box(
            modifier = Modifier
                .size(circleSize)
                .padding(12.dp),
            contentAlignment = Alignment.Center
        ) {
            val outlineColor = palette.borderSubtle
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawArc(
                    color = outlineColor,
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = false,
                    style = Stroke(width = 8.dp.toPx(), cap = StrokeCap.Round)
                )
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = topText,
                    style = StitchTextStyles.ClockHero.copy(
                        fontSize = if (laps.isEmpty()) 76.sp else 56.sp,
                        fontWeight = FontWeight.Light,
                        lineHeight = if (laps.isEmpty()) 76.sp else 56.sp
                    ),
                    color = palette.textPrimary
                )
                Text(
                    text = bottomText,
                    style = StitchTextStyles.ClockMedium.copy(
                        fontSize = if (laps.isEmpty()) 44.sp else 32.sp,
                        fontWeight = FontWeight.Light,
                        lineHeight = if (laps.isEmpty()) 44.sp else 32.sp
                    ),
                    color = palette.textSecondary
                )
            }
        }

        if (laps.isEmpty()) {
            Spacer(modifier = Modifier.weight(1f))
        } else {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(vertical = 4.dp)
            ) {
                itemsIndexed(laps) { index, lapMillis ->
                    val lapNumber = laps.size - index
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = palette.cardSurface,
                        border = BorderStroke(1.dp, palette.borderSubtle),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Tur $lapNumber",
                                style = StitchTextStyles.BodyBold,
                                color = palette.textSecondary
                            )
                            Text(
                                text = formatLapTime(lapMillis),
                                style = TabularDigitsStyle.copy(
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = palette.textPrimary
                            )
                        }
                    }
                }
            }
        }

        // Controls
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 32.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Reset Button
            IconButton(
                onClick = {
                    val intent = Intent(context, StopwatchService::class.java)
                    intent.action = StopwatchService.ACTION_RESET
                    context.startService(intent)
                },
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(palette.surfaceSecondary)
            ) {
                Icon(
                    imageVector = Icons.Filled.Refresh,
                    contentDescription = "Sıfırla",
                    tint = palette.textSecondary,
                    modifier = Modifier.size(28.dp)
                )
            }

            // Play/Pause Button
            val playPauseColor by animateColorAsState(
                targetValue = if (isRunning) palette.surfaceSecondary else palette.primary,
                label = "stopwatch_play_pause_bg"
            )
            val playPauseIconColor by animateColorAsState(
                targetValue = if (isRunning) palette.primaryDeep else palette.textInverse,
                label = "stopwatch_play_pause_icon"
            )

            IconButton(
                onClick = {
                    val intent = Intent(context, StopwatchService::class.java)
                    intent.action = if (isRunning) StopwatchService.ACTION_PAUSE else StopwatchService.ACTION_START
                    if (!isRunning && android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                        context.startForegroundService(intent)
                    } else {
                        context.startService(intent)
                    }
                },
                modifier = Modifier
                    .width(120.dp)
                    .height(80.dp)
                    .clip(RoundedCornerShape(32.dp))
                    .background(playPauseColor)
            ) {
                Icon(
                    imageVector = if (isRunning) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                    contentDescription = if (isRunning) "Duraklat" else "Başlat",
                    tint = playPauseIconColor,
                    modifier = Modifier.size(36.dp)
                )
            }

            // Lap Button
            IconButton(
                onClick = {
                    val intent = Intent(context, StopwatchService::class.java)
                    intent.action = StopwatchService.ACTION_LAP
                    context.startService(intent)
                },
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(palette.surfaceSecondary)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Timer,
                    contentDescription = "Tur",
                    tint = palette.textSecondary,
                    modifier = Modifier.size(28.dp)
                )
            }
        }
    }
}

private fun formatLapTime(millis: Long): String {
    val mins = (millis / 1000) / 60
    val secs = (millis / 1000) % 60
    val centis = (millis % 1000) / 10
    return String.format("%02d:%02d.%02d", mins, secs, centis)
}
