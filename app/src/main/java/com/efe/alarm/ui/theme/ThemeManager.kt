package com.efe.alarm.ui.theme

import com.efe.alarm.data.UserPreferencesRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

object ThemeManager {
    private var repository: UserPreferencesRepository? = null
    private var scope: CoroutineScope? = null

    fun initialize(repo: UserPreferencesRepository, coroutineScope: CoroutineScope) {
        repository = repo
        scope = coroutineScope
        coroutineScope.launch {
            repo.activeSchemeFlow.collect { _activeScheme.value = it }
        }
        coroutineScope.launch {
            repo.themeModeFlow.collect { _themeMode.value = it }
        }
        coroutineScope.launch {
            repo.isAmoledFlow.collect { _isAmoled.value = it }
        }
    }

    private val _isAmoled = MutableStateFlow(false)
    val isAmoled: StateFlow<Boolean> = _isAmoled.asStateFlow()

    private val _activeScheme = MutableStateFlow("Dynamic")
    val activeScheme: StateFlow<String> = _activeScheme.asStateFlow()

    private val _themeMode = MutableStateFlow("light_pink")
    val themeMode: StateFlow<String> = _themeMode.asStateFlow()

    fun setAmoledMode(enabled: Boolean) {
        _isAmoled.value = enabled
        scope?.launch { repository?.saveIsAmoled(enabled) }
    }

    /** Backwards-compatible alias kept for existing call sites. */
    fun setAmoled(value: Boolean) = setAmoledMode(value)

    fun setScheme(scheme: String) {
        _activeScheme.value = scheme
        scope?.launch { repository?.saveActiveScheme(scheme) }
    }

    fun setThemeMode(mode: String) {
        _themeMode.value = mode
        scope?.launch { repository?.saveThemeMode(mode) }
        // AMOLED is a dark-only layer; switching to a light palette must clear it.
        if ((mode == "Light" || mode == "light_pink") && _isAmoled.value) {
            setAmoledMode(false)
        }
    }
}
