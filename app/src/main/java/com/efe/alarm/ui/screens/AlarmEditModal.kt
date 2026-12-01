package com.efe.alarm.ui.screens

import android.content.Intent
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AlarmAdd
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.efe.alarm.data.AlarmEntity
import com.efe.alarm.domain.missions.MissionDifficulty
import com.efe.alarm.domain.missions.MissionType
import com.efe.alarm.ui.theme.AlarmWallpaperTheme
import com.efe.alarm.ui.theme.CoquettePalette
import com.efe.alarm.ui.theme.LaceDivider
import com.efe.alarm.ui.theme.LocalCoquettePalette
import com.efe.alarm.ui.theme.PrimaryPinkButton
import com.efe.alarm.ui.theme.StitchTextStyles
import com.efe.alarm.ui.theme.bowSuffix
import com.efe.alarm.utils.MediaUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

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

    val coroutineScope = rememberCoroutineScope()
    var mediaErrorMessage by remember { mutableStateOf<String?>(null) }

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
        val resolvedUri = resolvePreviewRingtoneUri(context, targetUriKey)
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
            coroutineScope.launch {
                val result = withContext(Dispatchers.IO) {
                    val copiedUri = MediaUtils.copyUriToInternalStorage(
                        context = context,
                        sourceUri = uri,
                        subDir = "ringtones",
                        allowedMimePrefix = "audio/"
                    )
                    val displayName = if (copiedUri != null) {
                        queryDisplayName(context, uri) ?: "Özel Zil Sesi"
                    } else {
                        null
                    }
                    copiedUri to displayName
                }
                val (copiedUri, displayName) = result
                if (copiedUri != null) {
                    mediaErrorMessage = null
                    soundUri = copiedUri.toString()
                    soundName = displayName ?: "Özel Zil Sesi"
                } else {
                    val errorMsg = "Zil sesi kopyalanamadı. Dosya 10 MB sınırını aşıyor veya desteklenmiyor."
                    mediaErrorMessage = errorMsg
                    Toast.makeText(context, errorMsg, Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    val wallpaperPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            coroutineScope.launch {
                val copiedUri = withContext(Dispatchers.IO) {
                    MediaUtils.copyUriToInternalStorage(
                        context = context,
                        sourceUri = uri,
                        subDir = "wallpapers",
                        allowedMimePrefix = "image/"
                    )
                }
                if (copiedUri != null) {
                    mediaErrorMessage = null
                    wallpaperUri = copiedUri.toString()
                } else {
                    val errorMsg = "Duvar kağıdı kopyalanamadı. Görsel 10 MB sınırını aşıyor veya desteklenmiyor."
                    mediaErrorMessage = errorMsg
                    Toast.makeText(context, errorMsg, Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    var wallpaperPreviewBitmap by remember { mutableStateOf<ImageBitmap?>(null) }
    LaunchedEffect(wallpaperUri) {
        wallpaperPreviewBitmap = if (wallpaperUri.isNotBlank()) {
            withContext(Dispatchers.IO) {
                runCatching {
                    // The editor only renders this as a small card preview; decoding at the
                    // full screen resolution cost ~8 MB per open (ARGB_8888 1080x1920).
                    MediaUtils.decodeSampledBitmapFromUri(
                        context = context,
                        uri = Uri.parse(wallpaperUri),
                        reqWidth = 540,
                        reqHeight = 960
                    )?.asImageBitmap()
                }.getOrNull()
            }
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

            mediaErrorMessage?.let { errorText ->
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                        .clickable { mediaErrorMessage = null },
                    shape = RoundedCornerShape(14.dp),
                    color = palette.surfaceSecondary,
                    border = BorderStroke(1.dp, palette.danger.copy(alpha = 0.5f))
                ) {
                    Text(
                        text = errorText,
                        color = palette.danger,
                        style = StitchTextStyles.Caption.copy(fontWeight = FontWeight.SemiBold),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                    )
                }
            }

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
                        isActive = initialAlarm.isActive,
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
                        text = if (isNewAlarm) "Yeni Alarm Kur" + palette.bowSuffix else "Alarmı Düzenle" + palette.bowSuffix,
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
                    text = "Alarmı Kaydet" + palette.bowSuffix,
                    onClick = onSaveClick,
                    modifier = Modifier.weight(2f)
                )
            }
        }
    }
}
