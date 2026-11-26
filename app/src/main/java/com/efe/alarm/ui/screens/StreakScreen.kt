package com.efe.alarm.ui.screens

import android.content.Context
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import com.efe.alarm.StrictClockApplication
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.efe.alarm.ui.theme.CoquetteCard
import com.efe.alarm.ui.theme.DockMetrics
import com.efe.alarm.ui.theme.LaceDivider
import com.efe.alarm.ui.theme.LocalCoquettePalette
import com.efe.alarm.ui.theme.MiniBowBadge
import com.efe.alarm.ui.theme.RibbonBanner
import com.efe.alarm.ui.theme.StitchTextStyles
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private data class HeatmapDay(
    val dateKey: String,
    val dayLabel: String,
    val isToday: Boolean,
    val spokenDate: String,
    /** 0 = Monday ... 6 = Sunday, used to align the heatmap under weekday headers. */
    val weekdayIndex: Int = 0
)

private data class StreakAnalytics(
    val effectiveStreak: Int,
    val avgTimeString: String,
    val totalWakes: Int,
    val bestDayStr: String,
    val activeDateKeys: Set<String>,
    val trendPoints: List<Float>
)

/**
 * Coquette wake-up streak & 30-day discipline analytics screen.
 */
@Composable
fun StreakScreen(streakCount: Int) {
    val palette = LocalCoquettePalette.current
    val context = LocalContext.current

    val analytics by produceState(
        initialValue = StreakAnalytics(
            effectiveStreak = streakCount,
            avgTimeString = "--:--",
            totalWakes = 0,
            bestDayStr = "--",
            activeDateKeys = emptySet(),
            trendPoints = emptyList()
        ),
        key1 = streakCount,
        key2 = context
    ) {
        value = withContext(Dispatchers.IO) {
            loadStreakAnalytics(context, streakCount)
        }
    }

    val last30Days = remember {
        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val dayNumberFormat = SimpleDateFormat("d", Locale.getDefault())
        val spokenDateFormat = SimpleDateFormat("d MMMM yyyy", Locale.forLanguageTag("tr-TR"))
        val cal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -29) }
        (0 until 30).map { index ->
            val day = HeatmapDay(
                dateKey = dateFormat.format(cal.time),
                dayLabel = dayNumberFormat.format(cal.time),
                isToday = index == 29,
                spokenDate = spokenDateFormat.format(cal.time),
                weekdayIndex = (cal.get(Calendar.DAY_OF_WEEK) + 5) % 7
            )
            cal.add(Calendar.DAY_OF_YEAR, 1)
            day
        }
    }

    // Subtle breathing highlight on today's heatmap cell so the current day reads as "live".
    val heatmapBreath = rememberInfiniteTransition(label = "heatmapTodayBreath")
    val todayBorderAlpha by heatmapBreath.animateFloat(
        initialValue = 0.55f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "heatmapTodayBorderAlpha"
    )

    val activeLast30Count = remember(analytics.activeDateKeys, last30Days) {
        last30Days.count { analytics.activeDateKeys.contains(it.dateKey) }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(start = 20.dp, end = 20.dp, top = 16.dp, bottom = DockMetrics.BottomContentPadding),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            RibbonBanner(
                title = "Uyanış Serisi",
                leadingIcon = Icons.Rounded.LocalFireDepartment
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "Sabah Disiplinin",
                color = palette.textPrimary,
                style = StitchTextStyles.H1
            )
        }

        // Hero Streak Card
        CoquetteCard(
            modifier = Modifier.fillMaxWidth(),
            isActive = true,
            contentPadding = PaddingValues(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                MiniBowBadge(
                    text = if (analytics.effectiveStreak > 0) "Aktif Seri" else "Yeni Başlangıç"
                )
                Surface(
                    shape = RoundedCornerShape(9999.dp),
                    color = palette.surfaceTint,
                    border = BorderStroke(1.dp, palette.borderSubtle)
                ) {
                    Text(
                        text = "$activeLast30Count / 30 Gün",
                        color = palette.textSecondary,
                        style = StitchTextStyles.Caption.copy(
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            fontFeatureSettings = "tnum"
                        ),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "🔥 ${analytics.effectiveStreak} Gün Seri",
                color = palette.textPrimary,
                style = StitchTextStyles.ClockMedium.copy(fontSize = 36.sp),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = if (analytics.effectiveStreak > 0) {
                    "Güne zamanında başladığın her sabah serini bir adım daha uzatıyor."
                } else {
                    "İlk görevli alarmını tamamladığında uyanış serin burada birikmeye başlar."
                },
                color = palette.textSecondary,
                style = StitchTextStyles.Body
            )
        }

        // 3 Stats Cards
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            StreakStatCard(
                modifier = Modifier.weight(1f),
                icon = Icons.Rounded.Schedule,
                title = "Ortalama Uyanış",
                value = analytics.avgTimeString
            )
            StreakStatCard(
                modifier = Modifier.weight(1f),
                icon = Icons.Rounded.WbSunny,
                title = "Toplam Başarılı Sabah",
                value = analytics.totalWakes.toString()
            )
            StreakStatCard(
                modifier = Modifier.weight(1f),
                icon = Icons.Rounded.EmojiEvents,
                title = "En İyi Gün",
                value = analytics.bestDayStr
            )
        }

        // 30-day Pink Heatmap Grid
        CoquetteCard(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.CalendarMonth,
                        contentDescription = null,
                        tint = palette.primaryDeep,
                        modifier = Modifier.size(19.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Son 30 Gün",
                        color = palette.textPrimary,
                        style = StitchTextStyles.H2
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    HeatmapLegendDot(color = palette.primary, label = "Uyandı")
                    HeatmapLegendDot(color = palette.surfaceSecondary, label = "Boş")
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            LaceDivider()
            Spacer(modifier = Modifier.height(12.dp))

            // Weekday header row so the 30 cells read as a calendar instead of a number soup.
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf("Pzt", "Sal", "Çar", "Per", "Cum", "Cts", "Paz").forEach { label ->
                    Text(
                        text = label,
                        color = palette.textMuted,
                        style = StitchTextStyles.Caption.copy(
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            val leadingBlanks = last30Days.firstOrNull()?.weekdayIndex ?: 0
            val calendarCells: List<HeatmapDay?> =
                List(leadingBlanks) { null } + last30Days

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                calendarCells.chunked(7).forEach { weekSlice ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        weekSlice.forEach { day ->
                            if (day == null) {
                                Spacer(
                                    modifier = Modifier
                                        .weight(1f)
                                        .aspectRatio(1f)
                                )
                            } else {
                                val completed = analytics.activeDateKeys.contains(day.dateKey)
                                val cellColor by animateColorAsState(
                                    targetValue = if (completed) {
                                        palette.primary
                                    } else {
                                        palette.surfaceSecondary
                                    },
                                    animationSpec = tween(durationMillis = 320),
                                    label = "heatmapCell_${day.dateKey}"
                                )
                                val borderColor = when {
                                    day.isToday -> palette.borderActive.copy(alpha = todayBorderAlpha)
                                    completed -> palette.primaryDeep
                                    else -> palette.borderSubtle
                                }
                                val textColor by animateColorAsState(
                                    targetValue = if (completed) {
                                        palette.textInverse
                                    } else {
                                        palette.textMuted
                                    },
                                    animationSpec = tween(durationMillis = 320),
                                    label = "heatmapText_${day.dateKey}"
                                )
                                val cellDescription =
                                    "${day.spokenDate}: ${if (completed) "uyandın" else "kayıt yok"}"

                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .aspectRatio(1f)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(cellColor)
                                        .border(
                                            width = if (day.isToday) 2.dp else 1.dp,
                                            color = borderColor,
                                            shape = RoundedCornerShape(10.dp)
                                        )
                                        .semantics { contentDescription = cellDescription },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = day.dayLabel,
                                        color = textColor,
                                        style = StitchTextStyles.Caption.copy(
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            fontFeatureSettings = "tnum"
                                        ),
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                        repeat((7 - weekSlice.size).coerceAtLeast(0)) {
                            Spacer(
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1f)
                            )
                        }
                    }
                }
            }
        }

        // Trend Chart Card
        CoquetteCard(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.TrendingUp,
                        contentDescription = null,
                        tint = palette.primaryDeep,
                        modifier = Modifier.size(19.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Uyanış Saati Trendi",
                        color = palette.textPrimary,
                        style = StitchTextStyles.H2
                    )
                }
                Text(
                    text = "Son 10 kayıt",
                    color = palette.textMuted,
                    style = StitchTextStyles.Caption.copy(fontSize = 12.sp)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
            LaceDivider()
            Spacer(modifier = Modifier.height(12.dp))

            if (analytics.trendPoints.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(150.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(palette.surfaceTint),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Trend grafiği için henüz uyanış kaydı yok.",
                        color = palette.textSecondary,
                        style = StitchTextStyles.Body,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(170.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.padding(end = 8.dp),
                        verticalArrangement = Arrangement.SpaceBetween,
                        horizontalAlignment = Alignment.End
                    ) {
                        Text("04:00", color = palette.textMuted, style = StitchTextStyles.Caption.copy(fontSize = 10.sp, fontFeatureSettings = "tnum"))
                        Spacer(modifier = Modifier.weight(1f))
                        Text("08:00", color = palette.textMuted, style = StitchTextStyles.Caption.copy(fontSize = 10.sp, fontFeatureSettings = "tnum"))
                        Spacer(modifier = Modifier.weight(1f))
                        Text("12:00", color = palette.textMuted, style = StitchTextStyles.Caption.copy(fontSize = 10.sp, fontFeatureSettings = "tnum"))
                    }

                    WakeUpTrendCanvas(
                        points = analytics.trendPoints,
                        modifier = Modifier
                            .weight(1f)
                            .height(156.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
    }
}

@Composable
private fun StreakStatCard(
    modifier: Modifier = Modifier,
    icon: ImageVector,
    title: String,
    value: String
) {
    val palette = LocalCoquettePalette.current

    CoquetteCard(
        modifier = modifier,
        cornerRadius = 18.dp,
        contentPadding = PaddingValues(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(palette.surfaceSecondary),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = palette.primaryDeep,
                modifier = Modifier.size(17.dp)
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = value,
            color = palette.textPrimary,
            style = StitchTextStyles.H2.copy(
                fontSize = 16.sp,
                fontFeatureSettings = "tnum"
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = title,
            color = palette.textSecondary,
            style = StitchTextStyles.Caption.copy(fontSize = 11.sp, lineHeight = 14.sp),
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun HeatmapLegendDot(color: androidx.compose.ui.graphics.Color, label: String) {
    val palette = LocalCoquettePalette.current
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(color)
                .border(1.dp, palette.borderSubtle, RoundedCornerShape(3.dp))
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = label,
            color = palette.textMuted,
            style = StitchTextStyles.Caption.copy(fontSize = 11.sp)
        )
    }
}

@Composable
private fun WakeUpTrendCanvas(
    points: List<Float>,
    modifier: Modifier = Modifier
) {
    val palette = LocalCoquettePalette.current
    val lineColor = palette.primary
    val nodeBorder = palette.cardSurface
    val gridColor = palette.borderSubtle
    val fillTop = palette.primary.copy(alpha = 0.25f)
    val fillBottom = palette.primary.copy(alpha = 0.0f)

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val topPad = 12f
        val bottomPad = 12f
        val usableH = (h - topPad - bottomPad).coerceAtLeast(1f)

        for (i in 0..4) {
            val y = topPad + usableH * (i / 4f)
            drawLine(
                color = gridColor,
                start = Offset(0f, y),
                end = Offset(w, y),
                strokeWidth = 2f
            )
        }

        if (points.size == 1) {
            val cx = w / 2f
            val cy = topPad + usableH * (1f - points[0])
            drawCircle(color = lineColor, radius = 12f, center = Offset(cx, cy))
            drawCircle(color = nodeBorder, radius = 6f, center = Offset(cx, cy))
            return@Canvas
        }

        val stepX = w / (points.size - 1)
        val linePath = Path()
        val areaPath = Path()

        points.forEachIndexed { index, value ->
            val x = index * stepX
            val y = topPad + usableH * (1f - value)
            if (index == 0) {
                linePath.moveTo(x, y)
                areaPath.moveTo(x, h - bottomPad)
                areaPath.lineTo(x, y)
            } else {
                linePath.lineTo(x, y)
                areaPath.lineTo(x, y)
            }
        }
        areaPath.lineTo((points.size - 1) * stepX, h - bottomPad)
        areaPath.close()

        drawPath(
            path = areaPath,
            brush = Brush.verticalGradient(listOf(fillTop, fillBottom))
        )
        drawPath(
            path = linePath,
            color = lineColor,
            style = Stroke(width = 6f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )

        points.forEachIndexed { index, value ->
            val x = index * stepX
            val y = topPad + usableH * (1f - value)
            drawCircle(color = lineColor, radius = 10f, center = Offset(x, y))
            drawCircle(color = nodeBorder, radius = 5f, center = Offset(x, y))
        }
    }
}

private suspend fun loadStreakAnalytics(context: Context, fallbackStreak: Int): StreakAnalytics {
    // Always use the application-scoped repository: constructing another UserPreferencesRepository
    // over the same DataStore file would create a second, conflicting DataStore instance.
    val prefsRepo = (context.applicationContext as? StrictClockApplication)?.userPreferencesRepository
        ?: return StreakAnalytics(
            effectiveStreak = fallbackStreak,
            avgTimeString = "--:--",
            totalWakes = 0,
            bestDayStr = "--",
            activeDateKeys = emptySet(),
            trendPoints = emptyList()
        )
    prefsRepo.migrateLegacyStrictClockPrefsIfNeeded()
    val storedStreak = prefsRepo.getWakeUpStreak()
    val effectiveStreak = if (fallbackStreak > 0) fallbackStreak else storedStreak
    val historySet = prefsRepo.getWakeUpHistory()
        .split("\n")
        .filter { it.isNotBlank() }
        .toSet()

    val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    val dateTimeFormat = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())

    val parsedDates = historySet.mapNotNull {
        runCatching { dateTimeFormat.parse(it) }.getOrNull()
    }.sorted()

    val activeDateKeys = parsedDates.map { dateFormat.format(it) }.toSet()

    if (parsedDates.isEmpty()) {
        return StreakAnalytics(
            effectiveStreak = effectiveStreak,
            avgTimeString = "--:--",
            totalWakes = 0,
            bestDayStr = "--",
            activeDateKeys = activeDateKeys,
            trendPoints = emptyList()
        )
    }

    var totalMinutes = 0
    val dayCounts = mutableMapOf<Int, Int>()

    parsedDates.forEach { date ->
        val cal = Calendar.getInstance().apply { time = date }
        totalMinutes += cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE)
        val dayOfWeek = cal.get(Calendar.DAY_OF_WEEK)
        dayCounts[dayOfWeek] = dayCounts.getOrDefault(dayOfWeek, 0) + 1
    }

    val avgMins = totalMinutes / parsedDates.size
    val avgHour = avgMins / 60
    val avgMin = avgMins % 60
    val avgTimeString = String.format(Locale.getDefault(), "%02d:%02d", avgHour, avgMin)

    val bestDayInt = dayCounts.maxByOrNull { it.value }?.key ?: Calendar.MONDAY
    val bestDayStr = when (bestDayInt) {
        Calendar.MONDAY -> "Pazartesi"
        Calendar.TUESDAY -> "Salı"
        Calendar.WEDNESDAY -> "Çarşamba"
        Calendar.THURSDAY -> "Perşembe"
        Calendar.FRIDAY -> "Cuma"
        Calendar.SATURDAY -> "Cumartesi"
        Calendar.SUNDAY -> "Pazar"
        else -> "--"
    }

    val trendPoints = parsedDates.takeLast(10).map { date ->
        val cal = Calendar.getInstance().apply { time = date }
        val hour = cal.get(Calendar.HOUR_OF_DAY) + cal.get(Calendar.MINUTE) / 60f
        1f - ((hour - 4f) / 8f).coerceIn(0f, 1f)
    }

    return StreakAnalytics(
        effectiveStreak = effectiveStreak,
        avgTimeString = avgTimeString,
        totalWakes = parsedDates.size,
        bestDayStr = bestDayStr,
        activeDateKeys = activeDateKeys,
        trendPoints = trendPoints
    )
}
