package com.hotaro.mascot.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

class UserPreferencesRepository(context: Context) {

    private val dataStore = context.dataStore

    val activeSchemeFlow: Flow<String> = dataStore.data
        .map { preferences -> preferences[ACTIVE_SCHEME_KEY] ?: "StitchCoquette" }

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

    suspend fun saveActiveScheme(scheme: String) {
        dataStore.edit { it[ACTIVE_SCHEME_KEY] = scheme }
    }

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
        val encoded = if (trimmed.isEmpty()) {
            ""
        } else {
            require(trimmed.length >= 4) { "PIN en az 4 karakter olmalıdır." }
            hashPinSalted(trimmed)
        }
        dataStore.edit {
            it[EMERGENCY_PIN_HASH_KEY] = encoded
            it[PIN_FAILED_ATTEMPTS_KEY] = 0
            it[PIN_LOCKOUT_UNTIL_MS_KEY] = 0L
        }
    }

    fun verifyEmergencyPin(rawPin: String, storedHash: String): Boolean {
        if (storedHash.isBlank() || rawPin.isBlank()) return false
        val trimmed = rawPin.trim()
        return if (storedHash.contains(":")) {
            val parts = storedHash.split(":", limit = 2)
            if (parts.size != 2) return false
            val salt = hexToBytes(parts[0]) ?: return false
            val expected = hexToBytes(parts[1]) ?: return false
            val actual = pbkdf2(trimmed, salt)
            MessageDigest.isEqual(expected, actual)
        } else {
            // Backward compatibility for legacy unsalted SHA-256 values
            val legacyBytes = sha256Bytes(trimmed)
            val expectedBytes = hexToBytes(storedHash) ?: return false
            MessageDigest.isEqual(expectedBytes, legacyBytes)
        }
    }

    suspend fun recordPinAttemptResult(success: Boolean, nowMs: Long = System.currentTimeMillis()) {
        dataStore.edit { prefs ->
            if (success) {
                prefs[PIN_FAILED_ATTEMPTS_KEY] = 0
                prefs[PIN_LOCKOUT_UNTIL_MS_KEY] = 0L
            } else {
                val nextAttempts = (prefs[PIN_FAILED_ATTEMPTS_KEY] ?: 0) + 1
                prefs[PIN_FAILED_ATTEMPTS_KEY] = nextAttempts
                if (nextAttempts >= 5) {
                    prefs[PIN_LOCKOUT_UNTIL_MS_KEY] = nowMs + 30_000L
                }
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

    companion object {
        val ACTIVE_SCHEME_KEY = stringPreferencesKey("active_scheme")
        val THEME_MODE_KEY = stringPreferencesKey("theme_mode")
        val IS_AMOLED_KEY = booleanPreferencesKey("is_amoled")
        val DEFAULT_VOLUME_LOCK_KEY = booleanPreferencesKey("default_volume_lock")
        val MAX_VOLUME_PERCENT_KEY = intPreferencesKey("max_volume_percent")
        val EMERGENCY_PIN_HASH_KEY = stringPreferencesKey("emergency_pin_hash")
        val PIN_FAILED_ATTEMPTS_KEY = intPreferencesKey("pin_failed_attempts")
        val PIN_LOCKOUT_UNTIL_MS_KEY = longPreferencesKey("pin_lockout_until_ms")
        val PENDING_WAKEUP_CHECK_ALARM_ID_KEY = intPreferencesKey("pending_wakeup_check_alarm_id")
        val PENDING_SNOOZE_UNTIL_MS_KEY = longPreferencesKey("pending_snooze_until_ms")
        val PENDING_SNOOZE_ALARM_ID_KEY = intPreferencesKey("pending_snooze_alarm_id")

        private const val PBKDF2_ITERATIONS = 100_000
        private const val PBKDF2_KEY_BITS = 256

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
