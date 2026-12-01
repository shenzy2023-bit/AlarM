package com.efe.alarm.ui.theme

/**
 * Decorative language attached to a palette.
 *
 * The layout, geometry and copy of every screen stay identical across themes; only colours and the
 * presence of the coquette ribbon ornaments change. Themes that carry the Sweet Pink identity keep
 * [RIBBON]; the court-themed palettes switch every bow (vector glyph and `🎀` suffix) off.
 */
enum class ThemeDecoration {
    /** Satin bows, ribbon pills and `🎀` suffixes are rendered. */
    RIBBON,

    /** Ornament-free: no bow glyph, no `🎀` suffix. Everything else is unchanged. */
    PLAIN
}

/** `true` when the active palette renders coquette ribbon ornaments. */
val CoquettePalette.showsRibbons: Boolean
    get() = decoration == ThemeDecoration.RIBBON

/**
 * Trailing `" 🎀"` for button and section labels, or an empty string on ornament-free themes.
 *
 * Kept as a plain property (not a composable) so it can be used inside string templates and
 * non-composable label lists without changing any call-site structure.
 */
val CoquettePalette.bowSuffix: String
    get() = if (showsRibbons) " 🎀" else ""
