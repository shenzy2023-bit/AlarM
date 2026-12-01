package com.efe.alarm.data

import android.content.Context
import androidx.room.Room
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.sqlite.db.SupportSQLiteOpenHelper
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.core.app.ApplicationProvider
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class AlarmMigrationAndDaoTest {

    private lateinit var context: Context
    private val dbName = "test_strict_clock_v5_v6.db"

    @Before
    fun setup() {
        context = ApplicationProvider.getApplicationContext()
        context.deleteDatabase(dbName)
    }

    @After
    fun teardown() {
        context.deleteDatabase(dbName)
    }

    @Test
    fun migrate5To6_preservesAlarmsAndRemapsLegacyQrAndCameraChallenges() = runBlocking {
        // Arrange: create a raw v5 SQLite database with legacy rows
        val factory = FrameworkSQLiteOpenHelperFactory()
        val helper = factory.create(
            SupportSQLiteOpenHelper.Configuration.builder(context)
                .name(dbName)
                .callback(object : SupportSQLiteOpenHelper.Callback(5) {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        db.execSQL(
                            """
                            CREATE TABLE IF NOT EXISTS `alarms` (
                                `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                                `timeHour` INTEGER NOT NULL,
                                `timeMinute` INTEGER NOT NULL,
                                `daysOfWeek` TEXT NOT NULL,
                                `isActive` INTEGER NOT NULL,
                                `challengeType` TEXT NOT NULL,
                                `soundName` TEXT NOT NULL,
                                `soundUri` TEXT NOT NULL,
                                `vibrationEnabled` INTEGER NOT NULL,
                                `qrCodeData` TEXT NOT NULL,
                                `qrCodeName` TEXT NOT NULL,
                                `cameraObject` TEXT NOT NULL,
                                `mathOperations` TEXT NOT NULL,
                                `mathDifficulty` TEXT NOT NULL
                            )
                            """.trimIndent()
                        )
                        db.execSQL(
                            """
                            INSERT INTO alarms (timeHour, timeMinute, daysOfWeek, isActive, challengeType, soundName, soundUri, vibrationEnabled, qrCodeData, qrCodeName, cameraObject, mathOperations, mathDifficulty)
                            VALUES (7, 0, 'Mon-Fri', 1, 'QR_CODE', 'Default', '', 1, 'secret', 'Bath', '', 'Addition', 'Medium'),
                                   (8, 30, 'Daily', 1, 'CAMERA', 'Default', '', 1, '', '', 'Cup', 'Addition', 'Hard'),
                                   (9, 15, 'Never', 0, 'MATH', 'Bell', '', 1, '', '', '', 'Addition,Multiplication', 'Easy')
                            """.trimIndent()
                        )
                    }

                    override fun onUpgrade(db: SupportSQLiteDatabase, oldVersion: Int, newVersion: Int) {}
                })
                .build()
        )
        helper.writableDatabase.close()

        // Act: open Room v6 with MIGRATION_5_6
        val roomDb = Room.databaseBuilder(context, AppDatabase::class.java, dbName)
            .addMigrations(AppDatabase.MIGRATION_4_5, AppDatabase.MIGRATION_5_6)
            .allowMainThreadQueries()
            .build()

        val alarms = roomDb.alarmDao().getAllAlarms().first()
        roomDb.close()

        // Assert: all 3 rows preserved, legacy QR/Camera mapped into 7 allowed Stitch missions
        assertEquals(3, alarms.size)
        val qrMigrated = alarms.first { it.timeHour == 7 }
        assertEquals("MATH", qrMigrated.challengeType)
        assertEquals("Tatlı Sabah Uyanışı", qrMigrated.label)
        assertEquals(3, qrMigrated.rounds)
        assertTrue(qrMigrated.progressiveVolume)
        assertTrue(qrMigrated.volumeLockEnabled)
        assertTrue(qrMigrated.wakeUpCheckEnabled)

        val camMigrated = alarms.first { it.timeHour == 8 }
        assertEquals("MATH", camMigrated.challengeType)

        val mathPreserved = alarms.first { it.timeHour == 9 }
        assertEquals("MATH", mathPreserved.challengeType)
        assertEquals("Addition,Multiplication", mathPreserved.mathOperations)
    }

    @Test
    fun userPreferences_pbkdf2PinAndPendingSnoozeIdWork() = runBlocking {
        val prefs = UserPreferencesRepository(context)
        prefs.saveEmergencyPin("482915")
        val storedHash = prefs.emergencyPinHashFlow.first()
        assertTrue(storedHash.contains(":"))
        assertTrue(prefs.verifyEmergencyPin("482915", storedHash))
        assertTrue(!prefs.verifyEmergencyPin("000000", storedHash))

        // 5-character PINs are rejected by the strengthened policy.
        val rejected = runCatching { prefs.saveEmergencyPin("12345") }.isFailure
        assertTrue("Expected a 5-character PIN to be rejected by saveEmergencyPin", rejected)
        assertTrue(prefs.verifyEmergencyPin("482915", prefs.emergencyPinHashFlow.first()))

        val now = 1_700_000_000_000L
        repeat(5) {
            prefs.recordPinAttemptResult(success = false, nowMs = now)
        }
        assertEquals(now + 30_000L, prefs.pinLockoutUntilMsFlow.first())

        // While the lockout is active, further attempts neither extend it nor consume the ladder.
        prefs.recordPinAttemptResult(success = false, nowMs = now + 1_000L)
        assertEquals(now + 30_000L, prefs.pinLockoutUntilMsFlow.first())

        // The second exhausted block escalates to 5 minutes instead of staying flat at 30 seconds.
        val afterFirstLockout = now + 30_001L
        repeat(5) {
            prefs.recordPinAttemptResult(success = false, nowMs = afterFirstLockout)
        }
        assertEquals(afterFirstLockout + 5 * 60_000L, prefs.pinLockoutUntilMsFlow.first())
        assertEquals(0, prefs.pinFailedAttemptsFlow.first())

        prefs.recordPinAttemptResult(success = true, nowMs = afterFirstLockout + 6 * 60_000L)
        assertEquals(0L, prefs.pinLockoutUntilMsFlow.first())

        prefs.savePendingSnooze(alarmId = 77, untilMs = now + 300_000L)
        assertEquals(77, prefs.pendingSnoozeAlarmIdFlow.first())
        assertEquals(now + 300_000L, prefs.pendingSnoozeUntilMsFlow.first())

        prefs.saveEmergencyPin("")
        prefs.savePendingSnooze(-1, 0L)
    }

    @Test
    fun lockoutLadder_escalatesAndSaturates() {
        assertEquals(0L, UserPreferencesRepository.lockoutDurationMs(0))
        assertEquals(30_000L, UserPreferencesRepository.lockoutDurationMs(1))
        assertEquals(5 * 60_000L, UserPreferencesRepository.lockoutDurationMs(2))
        assertEquals(30 * 60_000L, UserPreferencesRepository.lockoutDurationMs(3))
        assertEquals(60 * 60_000L, UserPreferencesRepository.lockoutDurationMs(4))
        // Level 5 and beyond stay at the one-hour ceiling.
        assertEquals(60 * 60_000L, UserPreferencesRepository.lockoutDurationMs(9))
    }

    @Test
    fun insertAndLoadStitchAlarm_roundTripsAllFields() = runBlocking {
        val db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        val repo = AlarmRepository(db.alarmDao())

        val newId = repo.insert(
            AlarmEntity(
                timeHour = 6,
                timeMinute = 45,
                daysOfWeek = "Pzt, Sal, Çar, Per, Cum",
                label = "Hafta İçi Sabah Rutini 🌸",
                isActive = true,
                challengeType = "COMBO",
                missionSubMode = "default",
                difficulty = "HARD",
                rounds = 5,
                customPhrase = "Bugün enerjik ve odaklanmış hissediyorum",
                soundName = "Kristal Çan",
                soundUri = "bell",
                vibrationEnabled = true,
                progressiveVolume = false,
                volumeLockEnabled = true,
                wallpaperTheme = "sakura_dawn",
                wallpaperUri = "",
                snoozeLimit = 2,
                snoozeUsed = 1,
                wakeUpCheckEnabled = true,
                mathOperations = "Addition,Subtraction,Multiplication",
                mathDifficulty = "HARD"
            )
        ).toInt()

        val loaded = repo.getAlarmById(newId)
        db.close()

        assertNotNull(loaded)
        assertEquals("COMBO", loaded!!.challengeType)
        assertEquals("Hafta İçi Sabah Rutini 🌸", loaded.label)
        assertEquals(5, loaded.rounds)
        assertEquals(2, loaded.snoozeLimit)
        assertEquals(1, loaded.snoozeUsed)
        assertEquals("sakura_dawn", loaded.wallpaperTheme)
        assertEquals("Bugün enerjik ve odaklanmış hissediyorum", loaded.customPhrase)
    }
}
