package com.efe.alarm.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

class UserPreferencesRepository(context: Context) {

    private val appContext = context.applicationContext
    private val dataStore = appContext.dataStore


    val themeModeFlow: Flow<String> = dataStore.data
        .map { preferences -> preferences[THEME_MODE_KEY] ?: "light_pink" }

    val isAmoledFlow: Flow<Boolean> = dataStore.data
        .map { preferences -> preferences[IS_AMOLED_KEY] ?: false }

    val defaultVolumeLockFlow: Flow<Boolean> = dataStore.data
        .map { preferences -> preferences[DEFAULT_VOLUME_LOCK_KEY] ?: true }

    val maxVolumePercentFlow: Flow<Int> = dataStore.data
        .map { preferences -> preferences[MAX_VOLUME_PERCENT_KEY] ?: 100 }

    val emergencyPinHashFlow: Flow<String> = dataStore.data
        .map { preferences -> preferences[EMERGENCY_PIN_HASH_KEY] ?: "" }

    val pinFailedAttemptsFlow: Flow<Int> = dataStore.data
        .map { preferences -> preferences[PIN_FAILED_ATTEMPTS_KEY] ?: 0 }

    val pinLockoutUntilMsFlow: Flow<Long> = dataStore.data
        .map { preferences -> preferences[PIN_LOCKOUT_UNTIL_MS_KEY] ?: 0L }

    val pendingWakeUpCheckAlarmIdFlow: Flow<Int> = dataStore.data
        .map { preferences -> preferences[PENDING_WAKEUP_CHECK_ALARM_ID_KEY] ?: -1 }

    val pendingSnoozeUntilMsFlow: Flow<Long> = dataStore.data
        .map { preferences -> preferences[PENDING_SNOOZE_UNTIL_MS_KEY] ?: 0L }

    val pendingSnoozeAlarmIdFlow: Flow<Int> = dataStore.data
        .map { preferences -> preferences[PENDING_SNOOZE_ALARM_ID_KEY] ?: -1 }

    val wakeUpStreakFlow: Flow<Int> = dataStore.data
        .map { preferences -> preferences[WAKE_UP_STREAK_KEY] ?: 0 }

    val lastStreakDateFlow: Flow<String> = dataStore.data
        .map { preferences -> preferences[LAST_STREAK_DATE_KEY] ?: "" }

    val wakeUpHistoryFlow: Flow<String> = dataStore.data
        .map { preferences -> preferences[WAKE_UP_HISTORY_KEY] ?: "" }

    val autoDeleteOneTimeFlow: Flow<Boolean> = dataStore.data
        .map { preferences -> preferences[AUTO_DELETE_ONE_TIME_KEY] ?: false }

    val useKeyboardTimeInputFlow: Flow<Boolean> = dataStore.data
        .map { preferences -> preferences[USE_KEYBOARD_TIME_INPUT_KEY] ?: false }

    val timerHourFlow: Flow<Int> = dataStore.data
        .map { preferences -> preferences[TIMER_HOUR_KEY] ?: 0 }

    val timerMinuteFlow: Flow<Int> = dataStore.data
        .map { preferences -> preferences[TIMER_MINUTE_KEY] ?: 15 }

    suspend fun saveThemeMode(mode: String) {
        dataStore.edit { it[THEME_MODE_KEY] = mode }
    }

    suspend fun saveIsAmoled(isAmoled: Boolean) {
        dataStore.edit { it[IS_AMOLED_KEY] = isAmoled }
    }

    suspend fun saveDefaultVolumeLock(enabled: Boolean) {
        dataStore.edit { it[DEFAULT_VOLUME_LOCK_KEY] = enabled }
    }

    suspend fun saveMaxVolumePercent(percent: Int) {
        dataStore.edit { it[MAX_VOLUME_PERCENT_KEY] = percent.coerceIn(30, 100) }
    }

    suspend fun saveEmergencyPin(rawPin: String) {
        val trimmed = rawPin.trim()
        if (trimmed.isNotEmpty()) {
            require(trimmed.length >= MIN_PIN_LENGTH) {
                "PIN en az $MIN_PIN_LENGTH karakter olmalıdır."
            }
        }
        writePinHash(trimmed)
    }

    /**
     * Persists [trimmed] (already validated by [saveEmergencyPin]) and clears the lockout ladder.
     * Kept separate so legacy hash migration can upgrade short PINs that are still valid for
     * verification but would fail today's minimum-length rule.
     */
    private suspend fun writePinHash(trimmed: String) {
        val encoded = if (trimmed.isEmpty()) "" else hashPinSalted(trimmed)
        dataStore.edit {
            it[EMERGENCY_PIN_HASH_KEY] = encoded
            it[PIN_FAILED_ATTEMPTS_KEY] = 0
            it[PIN_LOCKOUT_LEVEL_KEY] = 0
            it[PIN_LOCKOUT_UNTIL_MS_KEY] = 0L
        }
    }

    suspend fun verifyEmergencyPin(rawPin: String, storedHash: String): Boolean {
        if (storedHash.isBlank() || rawPin.isBlank()) return false
        val trimmed = rawPin.trim()
        return withContext(Dispatchers.Default) {
            if (storedHash.contains(":")) {
                val parts = storedHash.split(":", limit = 2)
                if (parts.size != 2) return@withContext false
                val salt = hexToBytes(parts[0]) ?: return@withContext false
                val expected = hexToBytes(parts[1]) ?: return@withContext false
                val actual = pbkdf2(trimmed, salt)
                MessageDigest.isEqual(expected, actual)
            } else {
                // Backward compatibility for legacy unsalted SHA-256 values
                val legacyBytes = sha256Bytes(trimmed)
                val expectedBytes = hexToBytes(storedHash) ?: return@withContext false
                val matched = MessageDigest.isEqual(expectedBytes, legacyBytes)
                if (matched) {
                    writePinHash(trimmed)
                }
                matched
            }
        }
    }

    /**
     * Records one PIN verification attempt.
     *
     * Wrong guesses escalate instead of resetting to a flat 30 s penalty: every [PIN_MAX_ATTEMPTS]
     * failures raise the lockout level, and the wait grows 30 s → 5 min → 30 min → 1 h. Levels and
     * attempts live in DataStore so force-stopping the process does not reset the ladder.
     */
    suspend fun recordPinAttemptResult(success: Boolean, nowMs: Long = System.currentTimeMillis()) {
        dataStore.edit { prefs ->
            if (success) {
                prefs[PIN_FAILED_ATTEMPTS_KEY] = 0
                prefs[PIN_LOCKOUT_LEVEL_KEY] = 0
                prefs[PIN_LOCKOUT_UNTIL_MS_KEY] = 0L
                return@edit
            }
            val lockoutUntilMs = prefs[PIN_LOCKOUT_UNTIL_MS_KEY] ?: 0L
            // A locked-out device must not burn through attempts while the dialog is disabled.
            if (lockoutUntilMs > nowMs) return@edit
            val nextAttempts = (prefs[PIN_FAILED_ATTEMPTS_KEY] ?: 0) + 1
            if (nextAttempts < PIN_MAX_ATTEMPTS) {
                prefs[PIN_FAILED_ATTEMPTS_KEY] = nextAttempts
                prefs[PIN_LOCKOUT_UNTIL_MS_KEY] = 0L
            } else {
                val nextLevel = (prefs[PIN_LOCKOUT_LEVEL_KEY] ?: 0) + 1
                prefs[PIN_FAILED_ATTEMPTS_KEY] = 0
                prefs[PIN_LOCKOUT_LEVEL_KEY] = nextLevel
                prefs[PIN_LOCKOUT_UNTIL_MS_KEY] = nowMs + lockoutDurationMs(nextLevel)
            }
        }
    }

    suspend fun savePendingWakeUpCheck(alarmId: Int) {
        dataStore.edit { it[PENDING_WAKEUP_CHECK_ALARM_ID_KEY] = alarmId }
    }

    suspend fun savePendingSnooze(alarmId: Int, untilMs: Long) {
        dataStore.edit {
            it[PENDING_SNOOZE_ALARM_ID_KEY] = alarmId
            it[PENDING_SNOOZE_UNTIL_MS_KEY] = untilMs
        }
    }

    suspend fun clearPendingSnooze() {
        savePendingSnooze(-1, 0L)
    }

    suspend fun getWakeUpStreak(): Int = wakeUpStreakFlow.first()

    suspend fun saveWakeUpStreak(streak: Int) {
        dataStore.edit { it[WAKE_UP_STREAK_KEY] = streak }
    }

    suspend fun getLastStreakDate(): String = lastStreakDateFlow.first()

    suspend fun saveLastStreakDate(date: String) {
        dataStore.edit { it[LAST_STREAK_DATE_KEY] = date }
    }

    suspend fun getWakeUpHistory(): String = wakeUpHistoryFlow.first()

    suspend fun saveWakeUpHistory(history: String) {
        dataStore.edit { it[WAKE_UP_HISTORY_KEY] = history }
    }

    suspend fun getAutoDeleteOneTime(): Boolean = autoDeleteOneTimeFlow.first()

    suspend fun saveAutoDeleteOneTime(enabled: Boolean) {
        dataStore.edit { it[AUTO_DELETE_ONE_TIME_KEY] = enabled }
    }

    suspend fun saveTimerTime(hour: Int, minute: Int) {
        dataStore.edit {
            it[TIMER_HOUR_KEY] = hour
            it[TIMER_MINUTE_KEY] = minute
        }
    }

    suspend fun migrateLegacyStrictClockPrefsIfNeeded() {
        withContext(Dispatchers.IO) {
            val legacyPrefs = appContext.getSharedPreferences("strict_clock_prefs", Context.MODE_PRIVATE)
            dataStore.edit { prefs ->
                if (!prefs.contains(WAKE_UP_STREAK_KEY) && legacyPrefs.contains("wake_up_streak")) {
                    prefs[WAKE_UP_STREAK_KEY] = legacyPrefs.getInt("wake_up_streak", 0)
                }
                if (!prefs.contains(LAST_STREAK_DATE_KEY) && legacyPrefs.contains("last_streak_date")) {
                    prefs[LAST_STREAK_DATE_KEY] = legacyPrefs.getString("last_streak_date", "") ?: ""
                }
                if (!prefs.contains(WAKE_UP_HISTORY_KEY) && legacyPrefs.contains("wake_up_history")) {
                    val historySet = legacyPrefs.getStringSet("wake_up_history", emptySet()) ?: emptySet()
                    prefs[WAKE_UP_HISTORY_KEY] = historySet.joinToString("\n")
                }
                if (!prefs.contains(AUTO_DELETE_ONE_TIME_KEY) && legacyPrefs.contains("auto_delete_one_time")) {
                    prefs[AUTO_DELETE_ONE_TIME_KEY] = legacyPrefs.getBoolean("auto_delete_one_time", false)
                }
                if (!prefs.contains(USE_KEYBOARD_TIME_INPUT_KEY) && legacyPrefs.contains("use_keyboard_time_input")) {
                    prefs[USE_KEYBOARD_TIME_INPUT_KEY] = legacyPrefs.getBoolean("use_keyboard_time_input", false)
                }
                if (!prefs.contains(TIMER_HOUR_KEY) && legacyPrefs.contains("timer_hour")) {
                    prefs[TIMER_HOUR_KEY] = legacyPrefs.getInt("timer_hour", 0)
                }
                if (!prefs.contains(TIMER_MINUTE_KEY) && legacyPrefs.contains("timer_minute")) {
                    prefs[TIMER_MINUTE_KEY] = legacyPrefs.getInt("timer_minute", 15)
                }
            }
        }
    }

    companion object {
        val THEME_MODE_KEY = stringPreferencesKey("theme_mode")
        val IS_AMOLED_KEY = booleanPreferencesKey("is_amoled")
        val DEFAULT_VOLUME_LOCK_KEY = booleanPreferencesKey("default_volume_lock")
        val MAX_VOLUME_PERCENT_KEY = intPreferencesKey("max_volume_percent")
        val EMERGENCY_PIN_HASH_KEY = stringPreferencesKey("emergency_pin_hash")
        val PIN_FAILED_ATTEMPTS_KEY = intPreferencesKey("pin_failed_attempts")
        val PIN_LOCKOUT_LEVEL_KEY = intPreferencesKey("pin_lockout_level")
        val PIN_LOCKOUT_UNTIL_MS_KEY = longPreferencesKey("pin_lockout_until_ms")
        val PENDING_WAKEUP_CHECK_ALARM_ID_KEY = intPreferencesKey("pending_wakeup_check_alarm_id")
        val PENDING_SNOOZE_UNTIL_MS_KEY = longPreferencesKey("pending_snooze_until_ms")
        val PENDING_SNOOZE_ALARM_ID_KEY = intPreferencesKey("pending_snooze_alarm_id")
        val WAKE_UP_STREAK_KEY = intPreferencesKey("wake_up_streak")
        val LAST_STREAK_DATE_KEY = stringPreferencesKey("last_streak_date")
        val WAKE_UP_HISTORY_KEY = stringPreferencesKey("wake_up_history")
        val AUTO_DELETE_ONE_TIME_KEY = booleanPreferencesKey("auto_delete_one_time")
        val USE_KEYBOARD_TIME_INPUT_KEY = booleanPreferencesKey("use_keyboard_time_input")
        val TIMER_HOUR_KEY = intPreferencesKey("timer_hour")
        val TIMER_MINUTE_KEY = intPreferencesKey("timer_minute")

        private const val PBKDF2_ITERATIONS = 100_000
        private const val PBKDF2_KEY_BITS = 256

        /** Digits/characters below this cannot be saved any more; existing PINs stay verifiable. */
        const val MIN_PIN_LENGTH = 6

        /** Wrong guesses allowed inside one lockout level. */
        const val PIN_MAX_ATTEMPTS = 5

        private val PIN_LOCKOUT_LADDER_MS = longArrayOf(
            30_000L,        // level 1: 30 s
            5 * 60_000L,    // level 2: 5 min
            30 * 60_000L,   // level 3: 30 min
            60 * 60_000L    // level 4+: 1 h
        )

        /** Wait applied after [level] consecutive exhausted attempt blocks. */
        fun lockoutDurationMs(level: Int): Long {
            if (level <= 0) return 0L
            val index = (level - 1).coerceAtMost(PIN_LOCKOUT_LADDER_MS.lastIndex)
            return PIN_LOCKOUT_LADDER_MS[index]
        }

        fun hashPinSalted(pin: String): String {
            val salt = ByteArray(16).also { SecureRandom().nextBytes(it) }
            val derived = pbkdf2(pin, salt)
            return "${bytesToHex(salt)}:${bytesToHex(derived)}"
        }

        private fun pbkdf2(pin: String, salt: ByteArray): ByteArray {
            val spec = PBEKeySpec(pin.toCharArray(), salt, PBKDF2_ITERATIONS, PBKDF2_KEY_BITS)
            return try {
                SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded
            } finally {
                spec.clearPassword()
            }
        }

        private fun sha256Bytes(input: String): ByteArray =
            MessageDigest.getInstance("SHA-256").digest(input.toByteArray(Charsets.UTF_8))

        private fun bytesToHex(bytes: ByteArray): String =
            bytes.joinToString("") { "%02x".format(it) }

        private fun hexToBytes(hex: String): ByteArray? {
            if (hex.length % 2 != 0) return null
            return runCatching {
                ByteArray(hex.length / 2) { i ->
                    hex.substring(i * 2, i * 2 + 2).toInt(16).toByte()
                }
            }.getOrNull()
        }
    }
}
