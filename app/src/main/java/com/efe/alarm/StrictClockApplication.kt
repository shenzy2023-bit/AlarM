package com.efe.alarm

import android.app.Application
import com.efe.alarm.data.AlarmRepository
import com.efe.alarm.data.AppDatabase
import com.efe.alarm.service.AlarmScheduler

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import com.efe.alarm.data.UserPreferencesRepository
import com.efe.alarm.ui.theme.ThemeManager

class StrictClockApplication : Application() {
    val database by lazy { AppDatabase.getDatabase(this) }
    val repository by lazy { AlarmRepository(database.alarmDao()) }
    val scheduler by lazy { AlarmScheduler(this) }
    val userPreferencesRepository by lazy { UserPreferencesRepository(this) }
    
    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.Main)

    override fun onCreate() {
        super.onCreate()
        ThemeManager.initialize(userPreferencesRepository, applicationScope)
    }
}
