package com.hotaro.mascot.ui.screens

import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.RingtoneManager
import android.net.Uri
import android.provider.OpenableColumns
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.imePadding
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
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.AlarmAdd
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Snooze
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hotaro.mascot.data.AlarmEntity
import com.hotaro.mascot.domain.missions.MissionDifficulty
import com.hotaro.mascot.domain.missions.MissionType
import com.hotaro.mascot.ui.theme.AlarmWallpaperTheme
import com.hotaro.mascot.ui.theme.CoquetteCard
import com.hotaro.mascot.ui.theme.CoquettePalette
import com.hotaro.mascot.ui.theme.LaceDivider
import com.hotaro.mascot.ui.theme.LocalCoquettePalette
import com.hotaro.mascot.ui.theme.PinkToggleSwitch
import com.hotaro.mascot.ui.theme.PrimaryPinkButton
import com.hotaro.mascot.ui.theme.StitchTextStyles
import com.hotaro.mascot.ui.theme.TabularDigitsStyle
import com.hotaro.mascot.utils.AlarmUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Locale

private data class BuiltInRingtoneOption(
    val key: String,
    val titleTr: String,
    val isDangerTone: Boolean = false
)

private val BuiltInRingtones = listOf(
    BuiltInRingtoneOption("melody", "Tatlı Sabah Melodisi 🎵"),
    BuiltInRingtoneOption("classic", "Klasik Dijital Saat"),
    BuiltInRingtoneOption("bell", "Kristal Çan Sesi"),
    BuiltInRingtoneOption("siren", "Acil Durum Sireni 🚨", isDangerTone = true)
)

private val EditDayOrder = listOf("Pzt", "Sal", "Çar", "Per", "Cum", "Cts", "Paz")
private val TimePresets = listOf(6 to 30, 7 to 0, 7 to 30, 8 to 0, 9 to 0)

private data class MathOpOption(
    val key: String,
    val symbol: String,
    val labelTr: String
)

private val MathOperationOptions = listOf(
    MathOpOption("Addition", "+", "Toplama"),
    MathOpOption("Subtraction", "-", "Çıkarma"),
    MathOpOption("Multiplication", "×", "Çarpma"),
    MathOpOption("Division", "÷", "Bölme")
)

/**
 * Stitch 1-to-1 tam ekran Alarm Oluşturma ve Düzenleme Modalı (9 bölüm).
 */
@Composable
fun AlarmEditModal(
    initialAlarm: AlarmEntity,
    onDismiss: () -> Unit,
    onSave: (AlarmEntity) -> Unit
) {
    val palette = LocalCoquettePalette.current
    val context = LocalContext.current

    BackHandler(onBack = onDismiss)

    var hour by remember(initialAlarm.id) { mutableIntStateOf(initialAlarm.timeHour.coerceIn(0, 23)) }
    var minute by remember(initialAlarm.id) { mutableIntStateOf(initialAlarm.timeMinute.coerceIn(0, 59)) }
    var label by remember(initialAlarm.id) {
        mutableStateOf(initialAlarm.label.ifBlank { "Tatlı Sabah Uyanışı 🌸" })
    }
    var selectedDays by remember(initialAlarm.id) {
        mutableStateOf(parseDaysToTurkishSet(initialAlarm.daysOfWeek))
    }
    var soundUri by remember(initialAlarm.id) {
        mutableStateOf(initialAlarm.soundUri.ifBlank { "melody" })
    }
    var soundName by remember(initialAlarm.id) {
        mutableStateOf(initialAlarm.soundName.ifBlank { "Tatlı Sabah Melodisi" })
    }
    var progressiveVolume by remember(initialAlarm.id) { mutableStateOf(initialAlarm.progressiveVolume) }
    var volumeLockEnabled by remember(initialAlarm.id) { mutableStateOf(initialAlarm.volumeLockEnabled) }
    var wallpaperTheme by remember(initialAlarm.id) {
        mutableStateOf(AlarmWallpaperTheme.fromKey(initialAlarm.wallpaperTheme))
    }
    var wallpaperUri by remember(initialAlarm.id) { mutableStateOf(initialAlarm.wallpaperUri) }
    var selectedMission by remember(initialAlarm.id) {
        mutableStateOf(MissionType.fromStorageKey(initialAlarm.challengeType))
    }
    var customPhrase by remember(initialAlarm.id) { mutableStateOf(initialAlarm.customPhrase) }
    var selectedMathOps by remember(initialAlarm.id) {
        mutableStateOf(parseMathOperationsSet(initialAlarm.mathOperations))
    }
    var selectedDifficulty by remember(initialAlarm.id) {
        mutableStateOf(MissionDifficulty.fromStorageKey(initialAlarm.difficulty))
    }
    var rounds by remember(initialAlarm.id) { mutableIntStateOf(initialAlarm.rounds.coerceIn(1, 5)) }
    var snoozeLimit by remember(initialAlarm.id) { mutableIntStateOf(initialAlarm.snoozeLimit.coerceIn(0, 2)) }
    var wakeUpCheckEnabled by remember(initialAlarm.id) { mutableStateOf(initialAlarm.wakeUpCheckEnabled) }

    var previewPlayingUri by remember { mutableStateOf<String?>(null) }
    val mediaPlayerHolder = remember { mutableStateOf<MediaPlayer?>(null) }

    fun stopAudioPreview() {
        runCatching {
            mediaPlayerHolder.value?.let { mp ->
                if (mp.isPlaying) mp.stop()
                mp.release()
            }
        }
        mediaPlayerHolder.value = null
        previewPlayingUri = null
    }

    fun toggleAudioPreview(targetUriKey: String) {
        if (previewPlayingUri == targetUriKey) {
            stopAudioPreview()
            return
        }
        stopAudioPreview()
        val resolvedUri = resolvePreviewRingtoneUri(targetUriKey)
        runCatching {
            val player = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ALARM)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                setDataSource(context, resolvedUri)
                setOnCompletionListener {
                    runCatching { it.release() }
                    if (mediaPlayerHolder.value === it) {
                        mediaPlayerHolder.value = null
                        previewPlayingUri = null
                    }
                }
                setOnErrorListener { mp, _, _ ->
                    runCatching { mp.release() }
                    if (mediaPlayerHolder.value === mp) {
                        mediaPlayerHolder.value = null
                        previewPlayingUri = null
                    }
                    true
                }
                prepare()
                start()
            }
            mediaPlayerHolder.value = player
            previewPlayingUri = targetUriKey
        }.onFailure {
            previewPlayingUri = null
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            stopAudioPreview()
        }
    }

    val audioPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: Exception) {
                // Bazı sağlayıcılar kalıcı izin desteklemez; geçici okuma izniyle devam edilir.
            }
            soundUri = uri.toString()
            soundName = queryDisplayName(context, uri) ?: "Özel Zil Sesi"
        }
    }

    val wallpaperPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: Exception) {
                // Bazı galeri sağlayıcıları kalıcı URI iznini kısıtlayabilir.
            }
            wallpaperUri = uri.toString()
        }
    }

    var wallpaperPreviewBitmap by remember { mutableStateOf<ImageBitmap?>(null) }
    LaunchedEffect(wallpaperUri) {
        wallpaperPreviewBitmap = if (wallpaperUri.isNotBlank()) {
            com.hotaro.mascot.utils.MediaUtils.loadSampledImageBitmap(context, wallpaperUri)
        } else {
            null
        }
    }

    val isNewAlarm = initialAlarm.id == 0

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = palette.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
        ) {
            ModalTopBar(
                palette = palette,
                isNewAlarm = isNewAlarm,
                onDismiss = {
                    stopAudioPreview()
                    onDismiss()
                }
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // 1. Saat & Dakika Stepper + Hızlı Presetler
                TimePickerSectionCard(
                    palette = palette,
                    hour = hour,
                    minute = minute,
                    onHourChange = { hour = it },
                    onMinuteChange = { minute = it }
                )

                // 2. Alarm Etiketi
                AlarmLabelSectionCard(
                    palette = palette,
                    label = label,
                    onLabelChange = { label = it }
                )

                // 3. Tekrarlama Günleri
                RepeatDaysSectionCard(
                    palette = palette,
                    selectedDays = selectedDays,
                    onSelectedDaysChange = { selectedDays = it }
                )

                // 4. Zil Sesi & Güçlü Ses Kilidi
                SoundAndVolumeLockSectionCard(
                    palette = palette,
                    soundUri = soundUri,
                    soundName = soundName,
                    previewPlayingUri = previewPlayingUri,
                    progressiveVolume = progressiveVolume,
                    volumeLockEnabled = volumeLockEnabled,
                    onSelectBuiltIn = { option ->
                        soundUri = option.key
                        soundName = option.titleTr.replace(" 🎵", "").replace(" 🚨", "")
                    },
                    onTogglePreview = { key -> toggleAudioPreview(key) },
                    onPickCustomAudio = { audioPickerLauncher.launch(arrayOf("audio/*")) },
                    onProgressiveChange = { progressiveVolume = it },
                    onVolumeLockChange = { volumeLockEnabled = it }
                )

                // 5. Alarm Ekranı Teması (One UI Tarzı Canlı Önizleme)
                WallpaperThemeSectionCard(
                    palette = palette,
                    hour = hour,
                    minute = minute,
                    label = label,
                    selectedTheme = wallpaperTheme,
                    wallpaperUri = wallpaperUri,
                    previewBitmap = wallpaperPreviewBitmap,
                    onSelectTheme = { wallpaperTheme = it },
                    onPickPhoto = { wallpaperPickerLauncher.launch(arrayOf("image/*")) },
                    onClearPhoto = { wallpaperUri = "" }
                )

                // 6. Sabah Görevi Türü (Yalnızca 7 MissionType)
                MissionTypeSectionCard(
                    palette = palette,
                    selectedMission = selectedMission,
                    customPhrase = customPhrase,
                    selectedMathOps = selectedMathOps,
                    onSelectMission = { selectedMission = it },
                    onCustomPhraseChange = { customPhrase = it },
                    onToggleMathOp = { opKey ->
                        val next = selectedMathOps.toMutableSet()
                        if (next.contains(opKey)) {
                            if (next.size > 1) next.remove(opKey)
                        } else {
                            next.add(opKey)
                        }
                        selectedMathOps = next
                    }
                )

                // 7. Zorluk Seviyesi & Tur Sayısı
                DifficultyAndRoundsSectionCard(
                    palette = palette,
                    selectedDifficulty = selectedDifficulty,
                    rounds = rounds,
                    onSelectDifficulty = { selectedDifficulty = it },
                    onSelectRounds = { rounds = it }
                )

                // 8. Erteleme İzni
                SnoozeLimitSectionCard(
                    palette = palette,
                    snoozeLimit = snoozeLimit,
                    onSelectSnoozeLimit = { snoozeLimit = it }
                )

                // 9. 3 Dk Sonra Uyanıklık Kontrolü
                WakeUpCheckSectionCard(
                    palette = palette,
                    enabled = wakeUpCheckEnabled,
                    onEnabledChange = { wakeUpCheckEnabled = it }
                )

                Spacer(modifier = Modifier.height(6.dp))
            }

            ModalBottomActionBar(
                palette = palette,
                onDismiss = {
                    stopAudioPreview()
                    onDismiss()
                },
                onSaveClick = {
                    stopAudioPreview()
                    val formattedDays = serializeTurkishDays(selectedDays)
                    val opsStr = MathOperationOptions
                        .filter { selectedMathOps.contains(it.key) }
                        .joinToString(",") { it.key }
                        .ifBlank { "Addition,Subtraction" }
                    val updated = initialAlarm.copy(
                        timeHour = hour,
                        timeMinute = minute,
                        daysOfWeek = formattedDays,
                        label = label.trim().ifEmpty { "Sabah Alarmı" },
                        isActive = true,
                        challengeType = selectedMission.storageKey,
                        difficulty = selectedDifficulty.storageKey,
                        mathDifficulty = selectedDifficulty.storageKey,
                        mathOperations = opsStr,
                        rounds = rounds.coerceIn(1, 5),
                        customPhrase = customPhrase.trim(),
                        soundName = soundName.trim().ifEmpty { "Tatlı Sabah Melodisi" },
                        soundUri = soundUri.ifBlank { "melody" },
                        progressiveVolume = progressiveVolume,
                        volumeLockEnabled = volumeLockEnabled,
                        wallpaperTheme = wallpaperTheme.key,
                        wallpaperUri = wallpaperUri,
                        snoozeLimit = snoozeLimit.coerceIn(0, 2),
                        wakeUpCheckEnabled = wakeUpCheckEnabled
                    )
                    onSave(updated)
                }
            )
        }
    }
}

@Composable
private fun ModalTopBar(
    palette: CoquettePalette,
    isNewAlarm: Boolean,
    onDismiss: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(palette.cardSurface)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.weight(1f).padding(end = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(palette.surfaceSecondary),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isNewAlarm) Icons.Rounded.AlarmAdd else Icons.Rounded.Edit,
                        contentDescription = null,
                        tint = palette.primaryDeep,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Column {
                    Text(
                        text = if (isNewAlarm) "Yeni Alarm Kur 🎀" else "Alarmı Düzenle 🎀",
                        color = palette.textPrimary,
                        style = StitchTextStyles.H2.copy(fontWeight = FontWeight.ExtraBold),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Sabah görevini ve uyanma düzenini ayarla",
                        color = palette.textMuted,
                        style = StitchTextStyles.Caption.copy(fontSize = 12.sp),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Surface(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .clickable(role = Role.Button, onClick = onDismiss),
                shape = RoundedCornerShape(14.dp),
                color = palette.surfaceTint,
                border = BorderStroke(1.dp, palette.borderSubtle)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Kapat",
                        tint = palette.textSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
        LaceDivider()
    }
}

@Composable
private fun TimePickerSectionCard(
    palette: CoquettePalette,
    hour: Int,
    minute: Int,
    onHourChange: (Int) -> Unit,
    onMinuteChange: (Int) -> Unit
) {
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
                icon = Icons.Rounded.Schedule,
                title = "Uyanış Saati"
            )
            Surface(
                shape = RoundedCornerShape(9999.dp),
                color = palette.surfaceSecondary,
                border = BorderStroke(1.dp, palette.borderSubtle)
            ) {
                Text(
                    text = when (hour) {
                        in 5..11 -> "Sabah Vakti ☀️"
                        in 12..16 -> "Öğle Vakti 🌤️"
                        in 17..21 -> "Akşam Vakti 🌇"
                        else -> "Gece Vakti 🌙"
                    },
                    color = palette.primaryDeep,
                    style = StitchTextStyles.Caption.copy(
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            TimeStepperColumn(
                palette = palette,
                valueText = String.format(Locale.getDefault(), "%02d", hour),
                unitLabel = "SAAT",
                onIncrement = { onHourChange((hour + 1) % 24) },
                onDecrement = { onHourChange((hour + 23) % 24) }
            )

            Text(
                text = ":",
                color = palette.primary,
                style = TabularDigitsStyle.copy(
                    fontSize = 40.sp,
                    fontWeight = FontWeight.ExtraBold
                ),
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 16.dp)
            )

            TimeStepperColumn(
                palette = palette,
                valueText = String.format(Locale.getDefault(), "%02d", minute),
                unitLabel = "DAKİKA",
                onIncrement = { onMinuteChange((minute + 1) % 60) },
                onDecrement = { onMinuteChange((minute + 59) % 60) }
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            TimePresets.forEach { (presetH, presetM) ->
                val isSelected = hour == presetH && minute == presetM
                val presetText = String.format(Locale.getDefault(), "%02d:%02d", presetH, presetM)
                Surface(
                    modifier = Modifier
                        .defaultMinSize(minWidth = 58.dp, minHeight = 48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable(role = Role.Button) {
                            onHourChange(presetH)
                            onMinuteChange(presetM)
                        },
                    shape = RoundedCornerShape(14.dp),
                    color = if (isSelected) palette.primary else palette.surfaceTint,
                    border = BorderStroke(
                        width = 1.dp,
                        color = if (isSelected) palette.primaryDeep else palette.borderSubtle
                    )
                ) {
                    Box(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = presetText,
                            color = if (isSelected) palette.textInverse else palette.textSecondary,
                            style = TabularDigitsStyle.copy(
                                fontSize = 13.sp,
                                fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.SemiBold
                            )
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TimeStepperColumn(
    palette: CoquettePalette,
    valueText: String,
    unitLabel: String,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Surface(
            modifier = Modifier
                .size(width = 72.dp, height = 48.dp)
                .clip(RoundedCornerShape(16.dp))
                .clickable(role = Role.Button, onClick = onIncrement),
            shape = RoundedCornerShape(16.dp),
            color = palette.surfaceTint,
            border = BorderStroke(1.dp, palette.borderSubtle)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Rounded.KeyboardArrowUp,
                    contentDescription = "$unitLabel artır",
                    tint = palette.primaryDeep,
                    modifier = Modifier.size(26.dp)
                )
            }
        }

        Box(
            modifier = Modifier
                .size(width = 86.dp, height = 82.dp)
                .clip(RoundedCornerShape(22.dp))
                .background(palette.surfaceSecondary)
                .border(1.5.dp, palette.borderSubtle, RoundedCornerShape(22.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = valueText,
                color = palette.textPrimary,
                style = TabularDigitsStyle.copy(
                    fontSize = 38.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            )
        }

        Surface(
            modifier = Modifier
                .size(width = 72.dp, height = 48.dp)
                .clip(RoundedCornerShape(16.dp))
                .clickable(role = Role.Button, onClick = onDecrement),
            shape = RoundedCornerShape(16.dp),
            color = palette.surfaceTint,
            border = BorderStroke(1.dp, palette.borderSubtle)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Rounded.KeyboardArrowDown,
                    contentDescription = "$unitLabel azalt",
                    tint = palette.primaryDeep,
                    modifier = Modifier.size(26.dp)
                )
            }
        }

        Text(
            text = unitLabel,
            color = palette.textMuted,
            style = StitchTextStyles.Caption.copy(
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.8.sp
            )
        )
    }
}

@Composable
private fun AlarmLabelSectionCard(
    palette: CoquettePalette,
    label: String,
    onLabelChange: (String) -> Unit
) {
    CoquetteCard(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(18.dp)
    ) {
        SectionTitleRow(
            palette = palette,
            icon = Icons.Rounded.Bookmark,
            title = "Alarm Etiketi"
        )
        Spacer(modifier = Modifier.height(10.dp))
        OutlinedTextField(
            value = label,
            onValueChange = onLabelChange,
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            placeholder = {
                Text(
                    text = "Örn. Sabah Rutini 🌸",
                    color = palette.textMuted,
                    style = StitchTextStyles.Body
                )
            },
            trailingIcon = {
                Text(text = "🎀", fontSize = 16.sp)
            },
            textStyle = StitchTextStyles.Body.copy(
                color = palette.textPrimary,
                fontWeight = FontWeight.SemiBold
            ),
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = palette.surfaceTint,
                unfocusedContainerColor = palette.surfaceTint,
                focusedBorderColor = palette.borderActive,
                unfocusedBorderColor = palette.borderSubtle,
                cursorColor = palette.primary
            )
        )
    }
}

@Composable
private fun RepeatDaysSectionCard(
    palette: CoquettePalette,
    selectedDays: Set<String>,
    onSelectedDaysChange: (Set<String>) -> Unit
) {
    val weekdays = setOf("Pzt", "Sal", "Çar", "Per", "Cum")
    val weekend = setOf("Cts", "Paz")
    val allDays = EditDayOrder.toSet()

    CoquetteCard(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(18.dp)
    ) {
        SectionTitleRow(
            palette = palette,
            icon = Icons.Rounded.CalendarToday,
            title = "Tekrarlama Günleri"
        )
        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val presets = listOf(
                "Hafta İçi" to weekdays,
                "Hafta Sonu" to weekend,
                "Her Gün" to allDays,
                "Tek Seferlik" to emptySet()
            )
            presets.forEach { (title, targetSet) ->
                val isSelected = selectedDays == targetSet
                Surface(
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(role = Role.Button) { onSelectedDaysChange(targetSet) },
                    shape = RoundedCornerShape(12.dp),
                    color = if (isSelected) palette.primary else palette.surfaceSecondary,
                    border = BorderStroke(
                        1.dp,
                        if (isSelected) palette.primaryDeep else palette.borderSubtle
                    )
                ) {
                    Box(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = title,
                            color = if (isSelected) palette.textInverse else palette.primaryDeep,
                            style = StitchTextStyles.Caption.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            EditDayOrder.forEach { day ->
                val active = selectedDays.contains(day)
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 52.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .clickable(role = Role.Checkbox) {
                            val next = selectedDays.toMutableSet()
                            if (active) next.remove(day) else next.add(day)
                            onSelectedDaysChange(next)
                        },
                    shape = RoundedCornerShape(16.dp),
                    color = if (active) palette.primary else palette.surfaceTint,
                    border = BorderStroke(
                        1.dp,
                        if (active) palette.primaryDeep else palette.borderSubtle
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = day,
                            color = if (active) palette.textInverse else palette.textSecondary,
                            style = StitchTextStyles.Caption.copy(
                                fontSize = 12.sp,
                                fontWeight = if (active) FontWeight.ExtraBold else FontWeight.SemiBold
                            )
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(if (active) Color.White else Color.Transparent)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SoundAndVolumeLockSectionCard(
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
private fun WallpaperThemeSectionCard(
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
                    text = label.ifBlank { "Tatlı Sabah Uyanışı 🎀" },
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

@Composable
private fun MissionTypeSectionCard(
    palette: CoquettePalette,
    selectedMission: MissionType,
    customPhrase: String,
    selectedMathOps: Set<String>,
    onSelectMission: (MissionType) -> Unit,
    onCustomPhraseChange: (String) -> Unit,
    onToggleMathOp: (String) -> Unit
) {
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
                icon = Icons.Rounded.Psychology,
                title = "Sabah Görevi Türü"
            )
            Surface(
                shape = RoundedCornerShape(9999.dp),
                color = palette.surfaceSecondary
            ) {
                Text(
                    text = "Kilitli Uyanış",
                    color = palette.primaryDeep,
                    style = StitchTextStyles.Caption.copy(
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            MissionType.entries.forEachIndexed { index, mission ->
                val isSelected = mission == selectedMission
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 56.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .clickable(role = Role.RadioButton) { onSelectMission(mission) },
                    shape = RoundedCornerShape(16.dp),
                    color = if (isSelected) palette.surfaceSecondary else palette.surfaceTint,
                    border = BorderStroke(
                        width = if (isSelected) 1.5.dp else 1.dp,
                        color = if (isSelected) palette.borderActive else palette.borderSubtle
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.weight(1f).padding(end = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (isSelected) palette.primary else palette.cardSurface),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = editMissionIcon(mission),
                                    contentDescription = null,
                                    tint = if (isSelected) palette.textInverse else palette.textSecondary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = "${index + 1}. ${mission.displayTitleTr}",
                                    color = palette.textPrimary,
                                    style = StitchTextStyles.Body.copy(
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold
                                    )
                                )
                                Text(
                                    text = mission.subtitleTr,
                                    color = if (isSelected) palette.primaryDeep else palette.textMuted,
                                    style = StitchTextStyles.Caption.copy(fontSize = 12.sp),
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Icon(
                            imageVector = if (isSelected) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                            contentDescription = null,
                            tint = if (isSelected) palette.primary else palette.textMuted,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }
        }

        if (selectedMission == MissionType.TYPING) {
            Spacer(modifier = Modifier.height(12.dp))
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = palette.surfaceTint,
                border = BorderStroke(1.dp, palette.borderSubtle)
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "🌸 Sabah Niyeti & Doğrulama Cümlesi",
                        color = palette.textSecondary,
                        style = StitchTextStyles.Caption.copy(fontWeight = FontWeight.Bold)
                    )
                    OutlinedTextField(
                        value = customPhrase,
                        onValueChange = onCustomPhraseChange,
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = {
                            Text(
                                text = "Bugün harika şeyler başaracağım!",
                                color = palette.textMuted,
                                style = StitchTextStyles.Caption
                            )
                        },
                        textStyle = StitchTextStyles.Caption.copy(
                            color = palette.textPrimary,
                            fontWeight = FontWeight.SemiBold
                        ),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = palette.cardSurface,
                            unfocusedContainerColor = palette.cardSurface,
                            focusedBorderColor = palette.borderActive,
                            unfocusedBorderColor = palette.borderSubtle,
                            cursorColor = palette.primary
                        )
                    )
                }
            }
        }

        if (selectedMission == MissionType.MATH) {
            Spacer(modifier = Modifier.height(12.dp))
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = palette.surfaceTint,
                border = BorderStroke(1.dp, palette.borderSubtle)
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Matematik İşlemleri (En az 1 işlem seç)",
                        color = palette.textSecondary,
                        style = StitchTextStyles.Caption.copy(fontWeight = FontWeight.Bold)
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        MathOperationOptions.forEach { op ->
                            val isSelected = selectedMathOps.contains(op.key)
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .defaultMinSize(minHeight = 48.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable(role = Role.Checkbox) { onToggleMathOp(op.key) },
                                shape = RoundedCornerShape(12.dp),
                                color = if (isSelected) palette.primary else palette.cardSurface,
                                border = BorderStroke(
                                    1.dp,
                                    if (isSelected) palette.primaryDeep else palette.borderSubtle
                                )
                            ) {
                                Column(
                                    modifier = Modifier.padding(vertical = 6.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Text(
                                        text = op.symbol,
                                        color = if (isSelected) palette.textInverse else palette.textPrimary,
                                        style = StitchTextStyles.H2.copy(fontWeight = FontWeight.ExtraBold)
                                    )
                                    Text(
                                        text = op.labelTr,
                                        color = if (isSelected) palette.textInverse else palette.textMuted,
                                        style = StitchTextStyles.Caption.copy(fontSize = 10.sp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DifficultyAndRoundsSectionCard(
    palette: CoquettePalette,
    selectedDifficulty: MissionDifficulty,
    rounds: Int,
    onSelectDifficulty: (MissionDifficulty) -> Unit,
    onSelectRounds: (Int) -> Unit
) {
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
                icon = Icons.Rounded.Speed,
                title = "Zorluk Seviyesi"
            )
            Text(
                text = "${selectedDifficulty.displayTr} Zorluk",
                color = palette.primaryDeep,
                style = StitchTextStyles.Caption.copy(fontWeight = FontWeight.Bold)
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val options = listOf(
                MissionDifficulty.EASY to "Kolay",
                MissionDifficulty.MEDIUM to "Orta 🎀",
                MissionDifficulty.HARD to "Zor 🔥"
            )
            options.forEach { (difficulty, text) ->
                val isSelected = selectedDifficulty == difficulty
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable(role = Role.RadioButton) { onSelectDifficulty(difficulty) },
                    shape = RoundedCornerShape(14.dp),
                    color = if (isSelected) palette.primary else palette.surfaceTint,
                    border = BorderStroke(
                        1.dp,
                        if (isSelected) palette.primaryDeep else palette.borderSubtle
                    )
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = text,
                            color = if (isSelected) palette.textInverse else palette.textSecondary,
                            style = StitchTextStyles.Caption.copy(
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold
                            )
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Tur / Soru Sayısı",
                color = palette.textPrimary,
                style = StitchTextStyles.BodyBold
            )
            Text(
                text = "$rounds Tur Tamamlama",
                color = palette.textMuted,
                style = TabularDigitsStyle.copy(fontSize = 12.sp, fontWeight = FontWeight.Bold)
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            (1..5).forEach { count ->
                val isSelected = rounds == count
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(role = Role.RadioButton) { onSelectRounds(count) },
                    shape = RoundedCornerShape(12.dp),
                    color = if (isSelected) palette.primary else palette.surfaceTint,
                    border = BorderStroke(
                        1.dp,
                        if (isSelected) palette.primaryDeep else palette.borderSubtle
                    )
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "$count Tur",
                            color = if (isSelected) palette.textInverse else palette.textSecondary,
                            style = TabularDigitsStyle.copy(
                                fontSize = 12.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold
                            )
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SnoozeLimitSectionCard(
    palette: CoquettePalette,
    snoozeLimit: Int,
    onSelectSnoozeLimit: (Int) -> Unit
) {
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
                icon = Icons.Rounded.Snooze,
                title = "Erteleme İzni"
            )
            Surface(
                shape = RoundedCornerShape(9999.dp),
                color = palette.surfaceSecondary
            ) {
                Text(
                    text = "Disiplin Modu",
                    color = palette.primaryDeep,
                    style = StitchTextStyles.Caption.copy(
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val options = listOf(
                0 to "Kapalı (0)",
                1 to "1 Kez (5 dk)",
                2 to "2 Kez (10 dk)"
            )
            options.forEach { (limitValue, labelText) ->
                val isSelected = snoozeLimit == limitValue
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable(role = Role.RadioButton) { onSelectSnoozeLimit(limitValue) },
                    shape = RoundedCornerShape(14.dp),
                    color = if (isSelected) palette.primary else palette.surfaceTint,
                    border = BorderStroke(
                        1.dp,
                        if (isSelected) palette.primaryDeep else palette.borderSubtle
                    )
                ) {
                    Box(
                        modifier = Modifier.padding(horizontal = 6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = labelText,
                            color = if (isSelected) palette.textInverse else palette.textSecondary,
                            style = StitchTextStyles.Caption.copy(
                                fontSize = 12.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Erteleme hakkın bittiğinde görev tamamlanana kadar alarm susmaz.",
            color = palette.textMuted,
            style = StitchTextStyles.Caption
        )
    }
}

@Composable
private fun WakeUpCheckSectionCard(
    palette: CoquettePalette,
    enabled: Boolean,
    onEnabledChange: (Boolean) -> Unit
) {
    CoquetteCard(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(18.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                SectionTitleRow(
                    palette = palette,
                    icon = Icons.Rounded.VerifiedUser,
                    title = "3 Dk Sonra Uyanıklık Kontrolü"
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Alarm kapandıktan 3 dakika sonra uyanık olduğunu doğrulamanı ister.",
                    color = palette.textMuted,
                    style = StitchTextStyles.Caption
                )
            }
            PinkToggleSwitch(
                checked = enabled,
                onCheckedChange = onEnabledChange
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            color = palette.surfaceTint,
            border = BorderStroke(1.dp, palette.borderSubtle)
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(text = "🛡️", fontSize = 16.sp)
                Text(
                    text = "Geri uyuma riskini azaltır. Yanıt vermezsen alarm yeniden başlar.",
                    color = palette.textSecondary,
                    style = StitchTextStyles.Caption
                )
            }
        }
    }
}

@Composable
private fun ModalBottomActionBar(
    palette: CoquettePalette,
    onDismiss: () -> Unit,
    onSaveClick: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = palette.cardSurface,
        shadowElevation = 10.dp
    ) {
        Column {
            LaceDivider()
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 52.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .clickable(role = Role.Button, onClick = onDismiss),
                    shape = RoundedCornerShape(16.dp),
                    color = palette.surfaceTint,
                    border = BorderStroke(1.dp, palette.borderSubtle)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "İptal",
                            color = palette.textSecondary,
                            style = StitchTextStyles.BodyBold
                        )
                    }
                }

                PrimaryPinkButton(
                    text = "Alarmı Kaydet 🎀",
                    onClick = onSaveClick,
                    modifier = Modifier.weight(2f)
                )
            }
        }
    }
}

@Composable
private fun SectionTitleRow(
    palette: CoquettePalette,
    icon: ImageVector,
    title: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = palette.primary,
            modifier = Modifier.size(20.dp)
        )
        Text(
            text = title,
            color = palette.textPrimary,
            style = StitchTextStyles.BodyBold
        )
    }
}

private fun editMissionIcon(mission: MissionType): ImageVector = when (mission) {
    MissionType.MATH -> Icons.Rounded.Calculate
    MissionType.TYPING -> Icons.Rounded.EditNote
    MissionType.PATTERN -> Icons.Rounded.TouchApp
    MissionType.MEMORY -> Icons.Rounded.GridView
    MissionType.STROOP -> Icons.Rounded.Palette
    MissionType.SHAKE -> Icons.Rounded.Vibration
    MissionType.COMBO -> Icons.Rounded.AutoAwesome
}

private fun parseDaysToTurkishSet(daysOfWeek: String): Set<String> {
    val normalized = daysOfWeek.trim()
    if (AlarmUtils.isOneTime(normalized)) return emptySet()
    if (normalized.equals("Daily", ignoreCase = true) ||
        normalized.equals("Her Gün", ignoreCase = true)
    ) {
        return EditDayOrder.toSet()
    }
    if (normalized.equals("Mon-Fri", ignoreCase = true) ||
        normalized.equals("Hafta İçi", ignoreCase = true)
    ) {
        return setOf("Pzt", "Sal", "Çar", "Per", "Cum")
    }
    if (normalized.equals("Sat-Sun", ignoreCase = true) ||
        normalized.equals("Hafta Sonu", ignoreCase = true)
    ) {
        return setOf("Cts", "Paz")
    }
    val map = mapOf(
        "pzt" to "Pzt", "mon" to "Pzt",
        "sal" to "Sal", "tue" to "Sal",
        "çar" to "Çar", "wed" to "Çar",
        "per" to "Per", "thu" to "Per",
        "cum" to "Cum", "fri" to "Cum",
        "cts" to "Cts", "sat" to "Cts",
        "paz" to "Paz", "sun" to "Paz"
    )
    return normalized
        .split(",")
        .mapNotNull { map[it.trim().lowercase()] }
        .toSet()
}

private fun serializeTurkishDays(selected: Set<String>): String {
    if (selected.isEmpty()) return "Tek Seferlik"
    if (selected.size == 7) return "Her Gün"
    if (selected == setOf("Pzt", "Sal", "Çar", "Per", "Cum")) return "Hafta İçi"
    if (selected == setOf("Cts", "Paz")) return "Hafta Sonu"
    return EditDayOrder.filter { selected.contains(it) }.joinToString(",")
}

private fun parseMathOperationsSet(raw: String): Set<String> {
    val result = mutableSetOf<String>()
    raw.split(",").forEach { token ->
        when (token.trim().lowercase()) {
            "+", "add", "addition" -> result.add("Addition")
            "-", "sub", "subtract", "subtraction" -> result.add("Subtraction")
            "*", "×", "x", "mul", "multiply", "multiplication" -> result.add("Multiplication")
            "/", "÷", "div", "divide", "division" -> result.add("Division")
        }
    }
    return result.ifEmpty { setOf("Addition", "Subtraction") }
}

private fun resolvePreviewRingtoneUri(keyOrUri: String): Uri {
    val fallback = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
        ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE)
        ?: Settings.System.DEFAULT_ALARM_ALERT_URI

    return when (keyOrUri.lowercase()) {
        "", "default", "melody" -> fallback
        "classic" -> RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM) ?: fallback
        "bell" -> RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION) ?: fallback
        "siren" -> RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE) ?: fallback
        else -> {
            if (com.hotaro.mascot.utils.MediaUtils.isSafeLocalContentUri(keyOrUri)) {
                runCatching { Uri.parse(keyOrUri) }.getOrDefault(fallback)
            } else {
                fallback
            }
        }
    }
}

private fun queryDisplayName(context: Context, uri: Uri): String? {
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
