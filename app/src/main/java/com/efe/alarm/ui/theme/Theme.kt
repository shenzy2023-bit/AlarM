package com.efe.alarm.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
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
import androidx.compose.runtime.remember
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

/**
 * Base palette for the requested mode. AMOLED keeps the dark neon accents but swaps the
 * background to true black and the cards to near-black.
 */
private fun coquetteTargetPalette(darkTheme: Boolean, isAmoled: Boolean): CoquettePalette = when {
    darkTheme && isAmoled -> amoledCoquettePalette()
    darkTheme -> darkCoquettePalette()
    else -> lightCoquettePalette()
}

/**
 * Animates every colour token of the palette so switches between Light Pink, Dark Neon and
 * AMOLED cross-fade as one coherent move instead of flashing text and borders.
 *
 * Only colours animate; [CoquettePalette.isDark] / [CoquettePalette.isOled] snap so layout
 * decisions (shadows, glass tint, rim light) flip instantly at the start of the transition.
 */
@Composable
private fun CoquettePalette.animated(enabled: Boolean): CoquettePalette {
    val spec: AnimationSpec<Color> = if (enabled) {
        tween(durationMillis = Motion.Emphasized, easing = Motion.Standard)
    } else {
        snap()
    }

    val background by animateColorAsState(background, spec, label = "bg")
    val cardSurface by animateColorAsState(cardSurface, spec, label = "card")
    val surfaceSecondary by animateColorAsState(surfaceSecondary, spec, label = "surface2")
    val surfaceTint by animateColorAsState(surfaceTint, spec, label = "surfaceTint")
    val borderSubtle by animateColorAsState(borderSubtle, spec, label = "border")
    val borderActive by animateColorAsState(borderActive, spec, label = "borderActive")
    val shadowPink by animateColorAsState(shadowPink, spec, label = "shadow")
    val textPrimary by animateColorAsState(textPrimary, spec, label = "textPrimary")
    val textSecondary by animateColorAsState(textSecondary, spec, label = "textSecondary")
    val textMuted by animateColorAsState(textMuted, spec, label = "textMuted")
    val textInverse by animateColorAsState(textInverse, spec, label = "textInverse")
    val primary by animateColorAsState(primary, spec, label = "primary")
    val primaryDeep by animateColorAsState(primaryDeep, spec, label = "primaryDeep")
    val primarySoft by animateColorAsState(primarySoft, spec, label = "primarySoft")
    val accentCoral by animateColorAsState(accentCoral, spec, label = "accent")
    val success by animateColorAsState(success, spec, label = "success")
    val danger by animateColorAsState(danger, spec, label = "danger")
    val warning by animateColorAsState(warning, spec, label = "warning")
    val overlay by animateColorAsState(overlay, spec, label = "overlay")

    return copy(
        background = background,
        cardSurface = cardSurface,
        surfaceSecondary = surfaceSecondary,
        surfaceTint = surfaceTint,
        borderSubtle = borderSubtle,
        borderActive = borderActive,
        shadowPink = shadowPink,
        textPrimary = textPrimary,
        textSecondary = textSecondary,
        textMuted = textMuted,
        textInverse = textInverse,
        primary = primary,
        primaryDeep = primaryDeep,
        primarySoft = primarySoft,
        accentCoral = accentCoral,
        success = success,
        danger = danger,
        warning = warning,
        overlay = overlay
    )
}

@Composable
fun CoquetteTheme(
    darkTheme: Boolean = false,
    isAmoled: Boolean = false,
    animateSurfaces: Boolean = true,
    content: @Composable () -> Unit
) {
    val view = LocalView.current
    val targetPalette = coquetteTargetPalette(darkTheme, isAmoled)
    val palette = targetPalette.animated(
        enabled = animateSurfaces && !view.isInEditMode
    )
    val motionEnabled = remember { areSystemAnimationsEnabled() }

    val colorScheme = palette.toMaterialColorScheme()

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

    CompositionLocalProvider(
        LocalCoquettePalette provides palette,
        LocalMotionEnabled provides motionEnabled
    ) {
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
