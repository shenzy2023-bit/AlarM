package com.efe.alarm.ui.theme

import com.efe.alarm.data.UserPreferencesRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Single bridge between DataStore and the Compose theme.
 *
 * Storage format is unchanged (`theme_mode` string + `is_amoled` boolean), so [ThemePreset] can add
 * themes without a preference migration.
 */
object ThemeManager {
    private var repository: UserPreferencesRepository? = null
    private var scope: CoroutineScope? = null

    fun initialize(repo: UserPreferencesRepository, coroutineScope: CoroutineScope) {
        repository = repo
        scope = coroutineScope
        coroutineScope.launch {
            repo.themeModeFlow.collect { _themeMode.value = it }
        }
        coroutineScope.launch {
            repo.isAmoledFlow.collect { _isAmoled.value = it }
        }
    }

    private val _isAmoled = MutableStateFlow(false)
    val isAmoled: StateFlow<Boolean> = _isAmoled.asStateFlow()

    private val _themeMode = MutableStateFlow("light_pink")
    val themeMode: StateFlow<String> = _themeMode.asStateFlow()

    fun setAmoledMode(enabled: Boolean) {
        _isAmoled.value = enabled
        scope?.launch { repository?.saveIsAmoled(enabled) }
    }

    /** Backwards-compatible alias kept for existing call sites. */
    fun setAmoled(value: Boolean) = setAmoledMode(value)

    fun setThemeMode(mode: String) {
        _themeMode.value = mode
        scope?.launch { repository?.saveThemeMode(mode) }
        // AMOLED is a dark-neon-only layer; any other palette must clear it.
        if (mode != "dark_neon" && _isAmoled.value) {
            setAmoledMode(false)
        }
    }

    /**
     * Applies one of the four presets.
     *
     * AMOLED is only valid on top of Dark Neon, so selecting any other preset clears the flag;
     * selecting AMOLED writes `dark_neon` + `is_amoled = true`.
     */
    fun setPreset(preset: ThemePreset) {
        when (preset) {
            ThemePreset.AMOLED -> {
                setThemeMode("dark_neon")
                setAmoledMode(true)
            }
            ThemePreset.LIGHT_PINK -> {
                setThemeMode("light_pink")
                setAmoledMode(false)
            }
            ThemePreset.DARK_NEON -> {
                setThemeMode("dark_neon")
                setAmoledMode(false)
            }
            ThemePreset.COURT_NIGHT -> {
                setThemeMode("court_night")
                setAmoledMode(false)
            }
        }
    }
}
