package com.efe.alarm.ui.theme

/**
 * The four selectable app themes.
 *
 * Storage stays exactly as it was before this enum existed — `theme_mode` (string) plus the
 * `is_amoled` boolean in DataStore — so there is no preference migration:
 *
 * - `light_pink`            -> [LIGHT_PINK]
 * - `dark_neon`             -> [DARK_NEON] (or [AMOLED] when `is_amoled == true`)
 * - `court_night`           -> [COURT_NIGHT]
 * - `Light` / `Dark` / `System` (legacy values) keep their previous meaning.
 *
 * Adding a fifth theme is one enum entry + one token object + one `palette()` branch.
 */
enum class ThemePreset(
    val storageKey: String,
    val isDark: Boolean,
    val isAmoled: Boolean = false
) {
    LIGHT_PINK(storageKey = "light_pink", isDark = false),
    DARK_NEON(storageKey = "dark_neon", isDark = true),
    AMOLED(storageKey = "dark_neon", isDark = true, isAmoled = true),
    COURT_NIGHT(storageKey = "court_night", isDark = true);

    /** Base (unanimated) palette for this preset. */
    fun palette(): CoquettePalette = when (this) {
        LIGHT_PINK -> lightCoquettePalette()
        DARK_NEON -> darkCoquettePalette()
        AMOLED -> amoledCoquettePalette()
        COURT_NIGHT -> courtNightPalette()
    }

    /** Turkish label used by the theme picker badge. */
    val titleTr: String
        get() = when (this) {
            LIGHT_PINK -> "Coquette Pembe"
            DARK_NEON -> "Koyu Neon"
            AMOLED -> "AMOLED Siyah"
            COURT_NIGHT -> "Kort Gecesi"
        }

    companion object {
        /**
         * Resolves the stored preferences into a preset. Unknown values fall back to light pink,
         * which is also the DataStore default.
         */
        fun fromStorage(
            mode: String?,
            isAmoled: Boolean,
            systemDark: Boolean = false
        ): ThemePreset = when (mode) {
            "court_night" -> COURT_NIGHT
            "dark_neon", "Dark" -> if (isAmoled) AMOLED else DARK_NEON
            "light_pink", "Light" -> LIGHT_PINK
            "System" -> if (systemDark) DARK_NEON else LIGHT_PINK
            else -> LIGHT_PINK
        }
    }
}
