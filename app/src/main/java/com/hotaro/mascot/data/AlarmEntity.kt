package com.hotaro.mascot.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "alarms")
data class AlarmEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val timeHour: Int,
    val timeMinute: Int,
    val daysOfWeek: String = "Daily",
    val isActive: Boolean = true,
    val challengeType: String = "MATH",
    val soundName: String = "Tatlı Sabah Melodisi",
    val soundUri: String = "melody",
    val vibrationEnabled: Boolean = true,
    val qrCodeData: String = "",
    val qrCodeName: String = "",
    val cameraObject: String = "",
    val mathOperations: String = "Addition,Subtraction",
    val mathDifficulty: String = "MEDIUM",
    // Stitch Coquette extensions (v6)
    val label: String = "Tatlı Sabah Uyanışı",
    val missionSubMode: String = "default",
    val difficulty: String = "MEDIUM",
    val rounds: Int = 3,
    val customPhrase: String = "",
    val progressiveVolume: Boolean = true,
    val volumeLockEnabled: Boolean = true,
    val wallpaperTheme: String = "classic_pink",
    val wallpaperUri: String = "",
    val snoozeLimit: Int = 1,
    val snoozeUsed: Int = 0,
    val wakeUpCheckEnabled: Boolean = true
)
