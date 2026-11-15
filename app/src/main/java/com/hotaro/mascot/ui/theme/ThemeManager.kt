package com.hotaro.mascot.ui.theme

import android.content.Context
import com.hotaro.mascot.data.UserPreferencesRepository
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

    fun setAmoled(value: Boolean) {
        _isAmoled.value = value
        scope?.launch { repository?.saveIsAmoled(value) }
    }

    fun setScheme(scheme: String) {
        _activeScheme.value = scheme
        scope?.launch { repository?.saveActiveScheme(scheme) }
    }

    fun setThemeMode(mode: String) {
        _themeMode.value = mode
        scope?.launch { repository?.saveThemeMode(mode) }
        if ((mode == "Light" || mode == "light_pink") && _isAmoled.value) {
            setAmoled(false)
        }
    }

    private val _aiStatus = MutableStateFlow("Hazır")
    val aiStatus: StateFlow<String> = _aiStatus.asStateFlow()

    /**
     * Retained as a clean no-op compatibility stub until Wave 3 removes legacy SettingsScreen.
     */
    fun checkAiStatus(@Suppress("UNUSED_PARAMETER") context: Context) {
        _aiStatus.value = "Hazır"
    }
}
