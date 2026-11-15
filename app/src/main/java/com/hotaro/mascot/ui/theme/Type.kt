package com.hotaro.mascot.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.DeviceFontFamilyName
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.googlefonts.Font as GoogleFontEntry
import androidx.compose.ui.text.googlefonts.GoogleFont
import androidx.compose.ui.unit.sp

private val GoogleFontsProvider = GoogleFont.Provider(
    providerAuthority = "com.google.android.gms.fonts",
    providerPackage = "com.google.android.gms",
    certificates = emptyList()
)

private val PlusJakartaSansGoogleFont = GoogleFont("Plus Jakarta Sans")
private val SansSerifFallbackName = DeviceFontFamilyName("sans-serif")

/**
 * Plus Jakarta Sans font family backed by Google Fonts with a deterministic
 * system sans-serif fallback per weight so offline and Robolectric renders
 * never crash.
 */
val PlusJakartaSansFontFamily: FontFamily = FontFamily(
    GoogleFontEntry(
        googleFont = PlusJakartaSansGoogleFont,
        fontProvider = GoogleFontsProvider,
        weight = FontWeight.Normal
    ),
    Font(SansSerifFallbackName, weight = FontWeight.Normal),
    GoogleFontEntry(
        googleFont = PlusJakartaSansGoogleFont,
        fontProvider = GoogleFontsProvider,
        weight = FontWeight.Medium
    ),
    Font(SansSerifFallbackName, weight = FontWeight.Medium),
    GoogleFontEntry(
        googleFont = PlusJakartaSansGoogleFont,
        fontProvider = GoogleFontsProvider,
        weight = FontWeight.SemiBold
    ),
    Font(SansSerifFallbackName, weight = FontWeight.SemiBold),
    GoogleFontEntry(
        googleFont = PlusJakartaSansGoogleFont,
        fontProvider = GoogleFontsProvider,
        weight = FontWeight.Bold
    ),
    Font(SansSerifFallbackName, weight = FontWeight.Bold),
    GoogleFontEntry(
        googleFont = PlusJakartaSansGoogleFont,
        fontProvider = GoogleFontsProvider,
        weight = FontWeight.ExtraBold
    ),
    Font(SansSerifFallbackName, weight = FontWeight.ExtraBold)
)

/**
 * Base tabular-numerals style for jitter-free clocks, timers, and counters.
 */
val TabularDigitsStyle = TextStyle(
    fontFamily = PlusJakartaSansFontFamily,
    fontFeatureSettings = "tnum"
)

object StitchFontSizes {
    val ClockHero = 64.sp
    val ClockMedium = 44.sp
    val H1 = 25.sp
    val H2 = 18.sp
    val Body = 15.sp
    val Caption = 13.sp
}

object StitchTextStyles {
    val ClockHero = TabularDigitsStyle.copy(
        fontSize = StitchFontSizes.ClockHero,
        lineHeight = 70.sp,
        fontWeight = FontWeight.ExtraBold,
        letterSpacing = (-2).sp
    )
    val ClockMedium = TabularDigitsStyle.copy(
        fontSize = StitchFontSizes.ClockMedium,
        lineHeight = 50.sp,
        fontWeight = FontWeight.ExtraBold,
        letterSpacing = (-1.2).sp
    )
    val H1 = TextStyle(
        fontFamily = PlusJakartaSansFontFamily,
        fontSize = StitchFontSizes.H1,
        lineHeight = 31.sp,
        fontWeight = FontWeight.ExtraBold,
        letterSpacing = (-0.5).sp
    )
    val H2 = TextStyle(
        fontFamily = PlusJakartaSansFontFamily,
        fontSize = StitchFontSizes.H2,
        lineHeight = 24.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.2).sp
    )
    val Body = TextStyle(
        fontFamily = PlusJakartaSansFontFamily,
        fontSize = StitchFontSizes.Body,
        lineHeight = 22.sp,
        fontWeight = FontWeight.Medium
    )
    val BodyBold = TextStyle(
        fontFamily = PlusJakartaSansFontFamily,
        fontSize = StitchFontSizes.Body,
        lineHeight = 22.sp,
        fontWeight = FontWeight.Bold
    )
    val Caption = TextStyle(
        fontFamily = PlusJakartaSansFontFamily,
        fontSize = StitchFontSizes.Caption,
        lineHeight = 18.sp,
        fontWeight = FontWeight.SemiBold
    )
}

val Typography = Typography(
    displayLarge = StitchTextStyles.ClockHero,
    displayMedium = StitchTextStyles.ClockMedium,
    headlineLarge = StitchTextStyles.H1,
    headlineMedium = StitchTextStyles.H2,
    titleLarge = StitchTextStyles.H2,
    titleMedium = StitchTextStyles.BodyBold,
    bodyLarge = StitchTextStyles.Body,
    bodyMedium = TextStyle(
        fontFamily = PlusJakartaSansFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    labelLarge = StitchTextStyles.BodyBold,
    labelMedium = StitchTextStyles.Caption,
    labelSmall = TextStyle(
        fontFamily = PlusJakartaSansFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 11.sp,
        lineHeight = 14.sp
    )
)
