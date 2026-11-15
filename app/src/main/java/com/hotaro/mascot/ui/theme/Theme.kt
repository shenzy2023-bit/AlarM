package com.hotaro.mascot.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private fun CoquettePalette.toMaterialColorScheme(): ColorScheme {
    return if (isDark) {
        darkColorScheme(
            primary = primary,
            onPrimary = textInverse,
            primaryContainer = surfaceSecondary,
            onPrimaryContainer = textPrimary,
            secondary = accentCoral,
            onSecondary = textInverse,
            secondaryContainer = surfaceTint,
            onSecondaryContainer = textSecondary,
            tertiary = primarySoft,
            onTertiary = textPrimary,
            tertiaryContainer = surfaceSecondary,
            onTertiaryContainer = textPrimary,
            error = danger,
            onError = textInverse,
            errorContainer = danger.copy(alpha = 0.22f),
            onErrorContainer = textPrimary,
            background = background,
            onBackground = textPrimary,
            surface = cardSurface,
            onSurface = textPrimary,
            surfaceVariant = surfaceSecondary,
            onSurfaceVariant = textSecondary,
            outline = borderSubtle,
            outlineVariant = borderActive,
            scrim = overlay,
            surfaceTint = primary
        )
    } else {
        lightColorScheme(
            primary = primary,
            onPrimary = textInverse,
            primaryContainer = surfaceSecondary,
            onPrimaryContainer = textPrimary,
            secondary = accentCoral,
            onSecondary = textInverse,
            secondaryContainer = surfaceTint,
            onSecondaryContainer = textSecondary,
            tertiary = primarySoft,
            onTertiary = textPrimary,
            tertiaryContainer = surfaceSecondary,
            onTertiaryContainer = textPrimary,
            error = danger,
            onError = textInverse,
            errorContainer = danger.copy(alpha = 0.14f),
            onErrorContainer = danger,
            background = background,
            onBackground = textPrimary,
            surface = cardSurface,
            onSurface = textPrimary,
            surfaceVariant = surfaceSecondary,
            onSurfaceVariant = textSecondary,
            outline = borderSubtle,
            outlineVariant = borderActive,
            scrim = overlay,
            surfaceTint = primary
        )
    }
}

@Composable
fun CoquetteTheme(
    darkTheme: Boolean = false,
    isAmoled: Boolean = false,
    content: @Composable () -> Unit
) {
    val basePalette = if (darkTheme) darkCoquettePalette() else lightCoquettePalette()
    val palette = if (darkTheme && isAmoled) {
        basePalette.copy(
            background = Color.Black,
            cardSurface = Color(0xFF0E050A)
        )
    } else {
        basePalette
    }

    val colorScheme = palette.toMaterialColorScheme()

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val activity = view.context as? Activity ?: return@SideEffect
            val window = activity.window
            window.statusBarColor = android.graphics.Color.TRANSPARENT
            window.navigationBarColor = android.graphics.Color.TRANSPARENT
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                window.navigationBarDividerColor = android.graphics.Color.TRANSPARENT
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                window.isNavigationBarContrastEnforced = false
            }
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = !darkTheme
                isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }

    CompositionLocalProvider(LocalCoquettePalette provides palette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}

/**
 * Compatibility wrapper preserving existing StrictClockTheme call sites while
 * migrating all screens onto LocalCoquettePalette and Stitch Coquette colors.
 */
@Composable
fun StrictClockTheme(
    content: @Composable () -> Unit
) {
    val isAmoled by ThemeManager.isAmoled.collectAsState()
    val themeMode by ThemeManager.themeMode.collectAsState()
    val isSystemDark = isSystemInDarkTheme()

    val useDarkTheme = when (themeMode) {
        "dark_neon", "Dark" -> true
        "light_pink", "Light" -> false
        "System" -> isSystemDark
        else -> false
    }

    CoquetteTheme(
        darkTheme = useDarkTheme,
        isAmoled = isAmoled,
        content = content
    )
}
