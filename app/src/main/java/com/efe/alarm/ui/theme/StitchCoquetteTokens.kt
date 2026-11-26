package com.efe.alarm.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/**
 * Sweet Pink & Ribbon Coquette light theme tokens (Google Stitch 1-to-1).
 */
object StitchLightTokens {
    val Background = Color(0xFFFFF5F8)
    val CardSurface = Color(0xFFFFFFFF)
    val SurfaceSecondary = Color(0xFFFFE8F0)
    val SurfaceTint = Color(0xFFFFF0F5)
    val BorderSubtle = Color(0xFFF8C4D8)
    val BorderActive = Color(0xFFEC4899)
    val ShadowPink = Color(0xFFFAD2E2)
    val TextPrimary = Color(0xFF4A152B)
    val TextSecondary = Color(0xFF8A4260)

    // Darkened from 0xFFB87A93 so 11-12.sp muted labels clear WCAG AA (4.5:1) on pink/white surfaces.
    val TextMuted = Color(0xFF8E5A70)
    val TextInverse = Color(0xFFFFFFFF)
    val Primary = Color(0xFFFF4D8D)
    val PrimaryDeep = Color(0xFFE63E7A)
    val PrimarySoft = Color(0xFFFF9EC0)
    val AccentCoral = Color(0xFFFF6B9E)
    val Success = Color(0xFF10B981)

    // Darkened from 0xFFF43F5E so small danger text clears WCAG AA (4.5:1) on white cards.
    val Danger = Color(0xFFC42B4C)
    val Warning = Color(0xFFF59E0B)
    val Overlay = Color(0x7A4A152B)
}

/**
 * Koyu Neon Pembe (Stitch db1bbc47) dark theme tokens.
 */
object StitchDarkNeonTokens {
    val Background = Color(0xFF13070E)
    val CardSurface = Color(0xFF210E19)
    val SurfaceSecondary = Color(0xFF2E1422)
    val SurfaceTint = Color(0xFF29111E)
    val BorderSubtle = Color(0xFF54233C)
    val BorderActive = Color(0xFFFF4D8D)
    val ShadowPink = Color(0xFF3D1328)
    val TextPrimary = Color(0xFFFFF1F6)
    val TextSecondary = Color(0xFFF4B6CF)
    val TextMuted = Color(0xFFA86B84)
    val TextInverse = Color(0xFFFFFFFF)
    val Primary = Color(0xFFFF4D8D)
    val PrimaryDeep = Color(0xFFE63E7A)
    val PrimarySoft = Color(0xFFFF9EC0)
    val AccentCoral = Color(0xFFFF6B9E)
    val Success = Color(0xFF10B981)
    val Danger = Color(0xFFF43F5E)
    val Warning = Color(0xFFF59E0B)
    val Overlay = Color(0xB3090306)
}

/**
 * AMOLED variant of the dark neon palette.
 *
 * True black canvas with an almost-black card surface. Because OLED cannot show shadows and
 * near-black surfaces are indistinguishable from the background, this palette is a *separate*
 * token set rather than a copy of [StitchDarkNeonTokens]: surface separation comes from a
 * slightly brighter border plus a rim light (see `CoquetteCard`), not from elevation.
 *
 * Contrast notes (measured against the card surface):
 * - `BorderSubtle` 1.71:1 -> a hairline is visible without turning into a grey outline.
 * - `TextMuted` 5.61:1, `PrimaryDeep` 6.46:1 on `SurfaceSecondary` -> both clear WCAG AA.
 * - `Overlay` is pure black at 70% so dimming never washes the screen to mauve.
 */
object StitchAmoledTokens {
    val Background = Color(0xFF000000)
    val CardSurface = Color(0xFF080405)
    val SurfaceSecondary = Color(0xFF170B12)
    val SurfaceTint = Color(0xFF140A10)
    val BorderSubtle = Color(0xFF5A2440)
    val BorderActive = Color(0xFFFF4D8D)
    val ShadowPink = Color(0xFF000000)
    val TextPrimary = Color(0xFFFFF1F6)
    val TextSecondary = Color(0xFFF4B6CF)
    val TextMuted = Color(0xFFB0758E)
    val TextInverse = Color(0xFFFFFFFF)
    val Primary = Color(0xFFFF4D8D)
    val PrimaryDeep = Color(0xFFFF5C97)
    val PrimarySoft = Color(0xFFFF9EC0)
    val AccentCoral = Color(0xFFFF6B9E)
    val Success = Color(0xFF10B981)
    val Danger = Color(0xFFF43F5E)
    val Warning = Color(0xFFF59E0B)
    val Overlay = Color(0xB3000000)
}

@Immutable
data class CoquettePalette(
    val isDark: Boolean,
    val background: Color,
    val cardSurface: Color,
    val surfaceSecondary: Color,
    val surfaceTint: Color,
    val borderSubtle: Color,
    val borderActive: Color,
    val shadowPink: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color,
    val textInverse: Color,
    val primary: Color,
    val primaryDeep: Color,
    val primarySoft: Color,
    val accentCoral: Color,
    val success: Color,
    val danger: Color,
    val warning: Color,
    val overlay: Color,
    /** True for the AMOLED palette: no drop shadows, rim-light borders, black glass. */
    val isOled: Boolean = false
)

fun lightCoquettePalette(): CoquettePalette = CoquettePalette(
    isDark = false,
    background = StitchLightTokens.Background,
    cardSurface = StitchLightTokens.CardSurface,
    surfaceSecondary = StitchLightTokens.SurfaceSecondary,
    surfaceTint = StitchLightTokens.SurfaceTint,
    borderSubtle = StitchLightTokens.BorderSubtle,
    borderActive = StitchLightTokens.BorderActive,
    shadowPink = StitchLightTokens.ShadowPink,
    textPrimary = StitchLightTokens.TextPrimary,
    textSecondary = StitchLightTokens.TextSecondary,
    textMuted = StitchLightTokens.TextMuted,
    textInverse = StitchLightTokens.TextInverse,
    primary = StitchLightTokens.Primary,
    primaryDeep = StitchLightTokens.PrimaryDeep,
    primarySoft = StitchLightTokens.PrimarySoft,
    accentCoral = StitchLightTokens.AccentCoral,
    success = StitchLightTokens.Success,
    danger = StitchLightTokens.Danger,
    warning = StitchLightTokens.Warning,
    overlay = StitchLightTokens.Overlay
)

fun darkCoquettePalette(): CoquettePalette = CoquettePalette(
    isDark = true,
    background = StitchDarkNeonTokens.Background,
    cardSurface = StitchDarkNeonTokens.CardSurface,
    surfaceSecondary = StitchDarkNeonTokens.SurfaceSecondary,
    surfaceTint = StitchDarkNeonTokens.SurfaceTint,
    borderSubtle = StitchDarkNeonTokens.BorderSubtle,
    borderActive = StitchDarkNeonTokens.BorderActive,
    shadowPink = StitchDarkNeonTokens.ShadowPink,
    textPrimary = StitchDarkNeonTokens.TextPrimary,
    textSecondary = StitchDarkNeonTokens.TextSecondary,
    textMuted = StitchDarkNeonTokens.TextMuted,
    textInverse = StitchDarkNeonTokens.TextInverse,
    primary = StitchDarkNeonTokens.Primary,
    primaryDeep = StitchDarkNeonTokens.PrimaryDeep,
    primarySoft = StitchDarkNeonTokens.PrimarySoft,
    accentCoral = StitchDarkNeonTokens.AccentCoral,
    success = StitchDarkNeonTokens.Success,
    danger = StitchDarkNeonTokens.Danger,
    warning = StitchDarkNeonTokens.Warning,
    overlay = StitchDarkNeonTokens.Overlay
)

/**
 * AMOLED variant of the dark neon palette: a true-black background with a near-black card
 * surface so the neon pink accents carry the composition on OLED panels.
 *
 * Kept here (instead of inline in [CoquetteTheme]) so settings previews and the theme itself
 * can never drift apart.
 */
fun amoledCoquettePalette(): CoquettePalette = CoquettePalette(
    isDark = true,
    background = StitchAmoledTokens.Background,
    cardSurface = StitchAmoledTokens.CardSurface,
    surfaceSecondary = StitchAmoledTokens.SurfaceSecondary,
    surfaceTint = StitchAmoledTokens.SurfaceTint,
    borderSubtle = StitchAmoledTokens.BorderSubtle,
    borderActive = StitchAmoledTokens.BorderActive,
    shadowPink = StitchAmoledTokens.ShadowPink,
    textPrimary = StitchAmoledTokens.TextPrimary,
    textSecondary = StitchAmoledTokens.TextSecondary,
    textMuted = StitchAmoledTokens.TextMuted,
    textInverse = StitchAmoledTokens.TextInverse,
    primary = StitchAmoledTokens.Primary,
    primaryDeep = StitchAmoledTokens.PrimaryDeep,
    primarySoft = StitchAmoledTokens.PrimarySoft,
    accentCoral = StitchAmoledTokens.AccentCoral,
    success = StitchAmoledTokens.Success,
    danger = StitchAmoledTokens.Danger,
    warning = StitchAmoledTokens.Warning,
    overlay = StitchAmoledTokens.Overlay,
    isOled = true
)

val LocalCoquettePalette = staticCompositionLocalOf { lightCoquettePalette() }

/**
 * Shared geometry for the floating liquid-glass dock.
 *
 * Screens that scroll behind the dock must reserve [BottomContentPadding]; overlays anchored above
 * it use [DockHeight]. Keeping both here prevents the four tabs from silently drifting apart.
 */
object DockMetrics {
    /** Bottom content padding reserved by dock-hosted screens so the last card stays reachable. */
    val BottomContentPadding = 112.dp

    /** Visual height of the dock capsule, used to offset snackbars and other bottom overlays. */
    val DockHeight = 86.dp
}

/**
 * Strict 4-tab bottom navigation destinations matching Stitch specification.
 */
enum class DockTab(val route: String, val label: String) {
    ALARMS("alarms", "Alarmlar"),
    MISSIONS("missions", "Görevler"),
    STREAK("streak", "Seri"),
    PROFILE("profile", "Profil")
}

/**
 * 4 Stitch alarm ringing / preview wallpaper gradients.
 */
enum class AlarmWallpaperTheme(
    val key: String,
    val titleTr: String,
    val startColor: Color,
    val endColor: Color,
    val accentColor: Color,
    val isDark: Boolean
) {
    CLASSIC_PINK(
        key = "classic_pink",
        titleTr = "Klasik Pembe",
        startColor = Color(0xFFFFF5F8),
        endColor = Color(0xFFFFE8F0),
        accentColor = Color(0xFFFF4D8D),
        isDark = false
    ),
    SAKURA_DAWN(
        key = "sakura_dawn",
        titleTr = "Sakura Şafağı",
        startColor = Color(0xFFFFF0F5),
        endColor = Color(0xFFFFD6E7),
        accentColor = Color(0xFFEC4899),
        isDark = false
    ),
    COTTON_CLOUD(
        key = "cotton_cloud",
        titleTr = "Pamuk Bulut",
        startColor = Color(0xFFFFF9FB),
        endColor = Color(0xFFFFEEF4),
        accentColor = Color(0xFFFF6B9E),
        isDark = false
    ),
    NIGHT_CHERRY(
        key = "night_cherry",
        titleTr = "Gece Kirazı",
        startColor = Color(0xFF13070E),
        endColor = Color(0xFF2E1422),
        accentColor = Color(0xFFFF4D8D),
        isDark = true
    );

    companion object {
        fun fromKey(key: String?): AlarmWallpaperTheme =
            entries.find { it.key == key } ?: CLASSIC_PINK
    }
}
