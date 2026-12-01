package com.efe.alarm.ui.screens

import android.content.Context
import android.media.RingtoneManager
import android.net.Uri
import android.provider.OpenableColumns
import android.provider.Settings
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.efe.alarm.ui.theme.AlarmWallpaperTheme
import com.efe.alarm.ui.theme.CoquetteCard
import com.efe.alarm.ui.theme.CoquettePalette
import com.efe.alarm.ui.theme.LaceDivider
import com.efe.alarm.ui.theme.PinkToggleSwitch
import com.efe.alarm.ui.theme.StitchTextStyles
import com.efe.alarm.ui.theme.TabularDigitsStyle
import com.efe.alarm.ui.theme.bowSuffix
import com.efe.alarm.ui.theme.LocalCoquettePalette
import com.efe.alarm.utils.MediaUtils
import java.util.Locale

internal data class BuiltInRingtoneOption(
    val key: String,
    val titleTr: String,
    val isDangerTone: Boolean = false
)

internal val BuiltInRingtones = listOf(
    BuiltInRingtoneOption("melody", "Tatlı Sabah Melodisi 🎵"),
    BuiltInRingtoneOption("classic", "Klasik Dijital Saat"),
    BuiltInRingtoneOption("bell", "Kristal Çan Sesi"),
    BuiltInRingtoneOption("siren", "Acil Durum Sireni 🚨", isDangerTone = true)
)

@Composable
internal fun SoundAndVolumeLockSectionCard(
    palette: CoquettePalette,
    soundUri: String,
    soundName: String,
    previewPlayingUri: String?,
    progressiveVolume: Boolean,
    volumeLockEnabled: Boolean,
    onSelectBuiltIn: (BuiltInRingtoneOption) -> Unit,
    onTogglePreview: (String) -> Unit,
    onPickCustomAudio: () -> Unit,
    onProgressiveChange: (Boolean) -> Unit,
    onVolumeLockChange: (Boolean) -> Unit
) {
    val isBuiltIn = BuiltInRingtones.any { it.key.equals(soundUri, ignoreCase = true) }

    CoquetteCard(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(18.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            SectionTitleRow(
                palette = palette,
                icon = Icons.AutoMirrored.Rounded.VolumeUp,
                title = "Zil Sesi & Güçlü Ses Kilidi"
            )
            Text(
                text = "%100 Güç",
                color = palette.primaryDeep,
                style = StitchTextStyles.Caption.copy(fontWeight = FontWeight.Bold)
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 48.dp)
                .clip(RoundedCornerShape(16.dp))
                .clickable(role = Role.Button, onClick = onPickCustomAudio),
            shape = RoundedCornerShape(16.dp),
            color = palette.surfaceSecondary,
            border = BorderStroke(1.dp, palette.borderSubtle)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.UploadFile,
                    contentDescription = null,
                    tint = palette.primaryDeep,
                    modifier = Modifier.size(19.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Özel Ses Yükle (.mp3, .wav)",
                    color = palette.primaryDeep,
                    style = StitchTextStyles.Caption.copy(fontWeight = FontWeight.Bold)
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            BuiltInRingtones.forEach { option ->
                val selected = soundUri.equals(option.key, ignoreCase = true)
                val isPlaying = previewPlayingUri == option.key
                RingtoneOptionRow(
                    palette = palette,
                    title = option.titleTr,
                    selected = selected,
                    isPlaying = isPlaying,
                    isDanger = option.isDangerTone,
                    onSelect = { onSelectBuiltIn(option) },
                    onTogglePreview = { onTogglePreview(option.key) }
                )
            }

            if (!isBuiltIn && soundUri.isNotBlank()) {
                RingtoneOptionRow(
                    palette = palette,
                    title = "Özel: $soundName",
                    selected = true,
                    isPlaying = previewPlayingUri == soundUri,
                    isDanger = false,
                    onSelect = {},
                    onTogglePreview = { onTogglePreview(soundUri) }
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))
        LaceDivider()
        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
                Text(
                    text = "Kademeli Ses Artışı",
                    color = palette.textPrimary,
                    style = StitchTextStyles.BodyBold
                )
                Text(
                    text = "İlk 30 saniye hafifçe yükselir",
                    color = palette.textMuted,
                    style = StitchTextStyles.Caption
                )
            }
            PinkToggleSwitch(
                checked = progressiveVolume,
                onCheckedChange = onProgressiveChange
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Sistem Ses Kilidi",
                        color = palette.textPrimary,
                        style = StitchTextStyles.BodyBold
                    )
                    Surface(
                        shape = RoundedCornerShape(9999.dp),
                        color = palette.surfaceSecondary
                    ) {
                        Text(
                            text = "Xiaomi / Android",
                            color = palette.primaryDeep,
                            style = StitchTextStyles.Caption.copy(
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                        )
                    }
                }
                Text(
                    text = "Sessiz modu ezer ve zorla tam ses çalar",
                    color = palette.textMuted,
                    style = StitchTextStyles.Caption
                )
            }
            PinkToggleSwitch(
                checked = volumeLockEnabled,
                onCheckedChange = onVolumeLockChange
            )
        }
    }
}

@Composable
private fun RingtoneOptionRow(
    palette: CoquettePalette,
    title: String,
    selected: Boolean,
    isPlaying: Boolean,
    isDanger: Boolean,
    onSelect: () -> Unit,
    onTogglePreview: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 52.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(role = Role.RadioButton, onClick = onSelect),
        shape = RoundedCornerShape(16.dp),
        color = if (selected) palette.surfaceSecondary else palette.surfaceTint,
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) palette.borderActive else palette.borderSubtle
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.weight(1f).padding(end = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = if (selected) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                    contentDescription = null,
                    tint = if (selected) palette.primary else palette.textMuted,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = title,
                    color = if (isDanger) palette.danger else palette.textPrimary,
                    style = StitchTextStyles.Body.copy(
                        fontWeight = if (selected || isDanger) FontWeight.Bold else FontWeight.Medium
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Surface(
                modifier = Modifier
                    .defaultMinSize(minHeight = 48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(role = Role.Button, onClick = onTogglePreview),
                shape = RoundedCornerShape(12.dp),
                color = palette.cardSurface,
                border = BorderStroke(
                    1.dp,
                    if (isPlaying) palette.primary else palette.borderSubtle
                )
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                        contentDescription = if (isPlaying) "Durdur" else "Dinle",
                        tint = if (isDanger) palette.danger else palette.primaryDeep,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = if (isPlaying) "Durdur" else "Dinle",
                        color = if (isDanger) palette.danger else palette.primaryDeep,
                        style = StitchTextStyles.Caption.copy(
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
            }
        }
    }
}

@Composable
internal fun WallpaperThemeSectionCard(
    palette: CoquettePalette,
    hour: Int,
    minute: Int,
    label: String,
    selectedTheme: AlarmWallpaperTheme,
    wallpaperUri: String,
    previewBitmap: ImageBitmap?,
    onSelectTheme: (AlarmWallpaperTheme) -> Unit,
    onPickPhoto: () -> Unit,
    onClearPhoto: () -> Unit
) {
    val isDarkPreview = selectedTheme == AlarmWallpaperTheme.NIGHT_CHERRY || previewBitmap != null
    val previewTextColor = if (isDarkPreview) Color.White else palette.textPrimary
    val previewSubColor = if (isDarkPreview) Color.White.copy(alpha = 0.85f) else palette.textSecondary

    CoquetteCard(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(18.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            SectionTitleRow(
                palette = palette,
                icon = Icons.Rounded.Wallpaper,
                title = "Alarm Ekranı Teması"
            )
            Text(
                text = "One UI Tarzı",
                color = palette.primaryDeep,
                style = StitchTextStyles.Caption.copy(fontWeight = FontWeight.Bold)
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(148.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(
                    Brush.linearGradient(
                        listOf(selectedTheme.startColor, selectedTheme.endColor)
                    )
                )
                .border(1.dp, palette.borderSubtle, RoundedCornerShape(20.dp)),
            contentAlignment = Alignment.Center
        ) {
            if (previewBitmap != null) {
                Image(
                    bitmap = previewBitmap,
                    contentDescription = "Seçilen alarm duvar kağıdı",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0x664A152B))
                )
            }

            Surface(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(10.dp),
                shape = RoundedCornerShape(9999.dp),
                color = palette.cardSurface.copy(alpha = 0.88f)
            ) {
                Text(
                    text = "Canlı Önizleme",
                    color = palette.textSecondary,
                    style = StitchTextStyles.Caption.copy(
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                )
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.padding(horizontal = 16.dp)
            ) {
                Text(
                    text = String.format(Locale.getDefault(), "%02d:%02d", hour, minute),
                    color = previewTextColor,
                    style = TabularDigitsStyle.copy(
                        fontSize = 38.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                )
                Text(
                    text = label.ifBlank { "Tatlı Sabah Uyanışı" + LocalCoquettePalette.current.bowSuffix },
                    color = previewSubColor,
                    style = StitchTextStyles.Caption.copy(fontWeight = FontWeight.Bold),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        val themes = AlarmWallpaperTheme.entries
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            themes.chunked(2).forEach { rowThemes ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    rowThemes.forEach { theme ->
                        val isSelected = theme == selectedTheme && wallpaperUri.isBlank()
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 48.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .clickable(role = Role.RadioButton) {
                                    onClearPhoto()
                                    onSelectTheme(theme)
                                },
                            shape = RoundedCornerShape(16.dp),
                            color = if (isSelected) palette.surfaceSecondary else palette.surfaceTint,
                            border = BorderStroke(
                                width = if (isSelected) 1.5.dp else 1.dp,
                                color = if (isSelected) palette.borderActive else palette.borderSubtle
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(22.dp)
                                        .clip(CircleShape)
                                        .background(
                                            Brush.linearGradient(
                                                listOf(theme.startColor, theme.accentColor)
                                            )
                                        )
                                        .border(1.dp, palette.borderSubtle, CircleShape)
                                )
                                Text(
                                    text = theme.titleTr,
                                    color = palette.textPrimary,
                                    style = StitchTextStyles.Caption.copy(
                                        fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.SemiBold
                                    ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                modifier = Modifier
                    .weight(1f)
                    .defaultMinSize(minHeight = 48.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .clickable(role = Role.Button, onClick = onPickPhoto),
                shape = RoundedCornerShape(16.dp),
                color = palette.surfaceTint,
                border = BorderStroke(1.dp, palette.borderSubtle)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AddPhotoAlternate,
                        contentDescription = null,
                        tint = palette.primaryDeep,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Galeriden Fotoğraf Seç 📸",
                        color = palette.textSecondary,
                        style = StitchTextStyles.Caption.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }

            if (wallpaperUri.isNotBlank()) {
                Surface(
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .clickable(role = Role.Button, onClick = onClearPhoto),
                    shape = RoundedCornerShape(16.dp),
                    color = palette.surfaceSecondary,
                    border = BorderStroke(1.dp, palette.danger.copy(alpha = 0.4f))
                ) {
                    Box(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Temizle",
                            color = palette.danger,
                            style = StitchTextStyles.Caption.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                }
            }
        }
    }
}

internal fun resolvePreviewRingtoneUri(context: Context, keyOrUri: String): Uri {
    val fallback = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
        ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE)
        ?: Settings.System.DEFAULT_ALARM_ALERT_URI

    return when (keyOrUri.lowercase()) {
        "", "default", "melody" -> fallback
        "classic" -> RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM) ?: fallback
        "bell" -> RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION) ?: fallback
        "siren" -> RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE) ?: fallback
        else -> {
            if (MediaUtils.isSafeAppMediaUri(context, keyOrUri)) {
                runCatching { Uri.parse(keyOrUri) }.getOrDefault(fallback)
            } else {
                fallback
            }
        }
    }
}

internal fun queryDisplayName(context: Context, uri: Uri): String? {
    return runCatching {
        context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
            ?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (idx >= 0) cursor.getString(idx) else null
                } else {
                    null
                }
            }
    }.getOrNull()
}
