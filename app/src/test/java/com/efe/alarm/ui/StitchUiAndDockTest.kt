package com.efe.alarm.ui

import android.app.Application
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToKey
import androidx.compose.ui.text.TextLayoutResult
import androidx.test.core.app.ApplicationProvider
import com.efe.alarm.StrictClockApplication
import com.efe.alarm.data.AlarmEntity
import com.efe.alarm.domain.missions.MissionDifficulty
import com.efe.alarm.domain.missions.MissionType
import com.efe.alarm.domain.missions.StroopColor
import com.efe.alarm.ui.screens.AlarmEditModal
import com.efe.alarm.ui.screens.AlarmRingingScreen
import com.efe.alarm.ui.screens.MissionsHubScreen
import com.efe.alarm.ui.screens.PermissionGateScreen
import com.efe.alarm.ui.screens.ProfileSettingsScreen
import com.efe.alarm.ui.screens.WakeUpCheckModal
import com.efe.alarm.ui.theme.AlarmWallpaperTheme
import com.efe.alarm.ui.theme.CoquetteDockBar
import com.efe.alarm.ui.theme.CoquettePalette
import com.efe.alarm.ui.theme.CoquetteTheme
import com.efe.alarm.ui.theme.CourtNightTokens
import com.efe.alarm.ui.theme.DockTab
import com.efe.alarm.ui.theme.LocalCoquettePalette
import com.efe.alarm.ui.theme.StitchAmoledTokens
import com.efe.alarm.ui.theme.StitchDarkNeonTokens
import com.efe.alarm.ui.theme.StitchLightTokens
import com.efe.alarm.ui.theme.ThemeManager
import com.efe.alarm.ui.theme.ThemePreset
import com.efe.alarm.ui.theme.bowSuffix
import com.efe.alarm.ui.theme.courtNightPalette
import com.efe.alarm.ui.theme.lightCoquettePalette
import com.efe.alarm.ui.theme.showsRibbons
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class StitchUiAndDockTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun coquetteDockBar_rendersExactlyFourTabsAndInvokesOnSelectTab() {
        val clickedTabs = mutableListOf<DockTab>()

        composeTestRule.setContent {
            CoquetteTheme {
                CoquetteDockBar(
                    selectedTab = DockTab.ALARMS,
                    onSelectTab = { clickedTabs.add(it) }
                )
            }
        }

        val tabMatcher = SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Tab)
        composeTestRule.onAllNodes(tabMatcher).assertCountEquals(4)

        val expectedTabs = listOf(
            DockTab.ALARMS to "Alarmlar",
            DockTab.MISSIONS to "Görevler",
            DockTab.STREAK to "Seri",
            DockTab.PROFILE to "Profil"
        )

        expectedTabs.forEach { (tab, label) ->
            val node = composeTestRule.onNode(tabMatcher and hasText(label))
            node.assertIsDisplayed()
            node.performClick()
            assertEquals(tab, clickedTabs.last())
        }

        assertEquals(
            listOf(DockTab.ALARMS, DockTab.MISSIONS, DockTab.STREAK, DockTab.PROFILE),
            clickedTabs
        )
    }

    @Test
    fun coquetteDockBar_liquidGlassPillDisplaysAndTracksSelectedTab() {
        composeTestRule.setContent {
            val currentTab = androidx.compose.runtime.remember {
                androidx.compose.runtime.mutableStateOf(DockTab.ALARMS)
            }
            CoquetteTheme(preset = ThemePreset.DARK_NEON) {
                CoquetteDockBar(
                    selectedTab = currentTab.value,
                    onSelectTab = { currentTab.value = it }
                )
            }
        }

        val tabMatcher = SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Tab)
        val selectedMatcher = SemanticsMatcher.expectValue(SemanticsProperties.Selected, true)

        composeTestRule.onNode(
            androidx.compose.ui.test.hasTestTag("liquid_glass_dock")
        ).assertIsDisplayed()

        composeTestRule.onNode(tabMatcher and hasText("Alarmlar") and selectedMatcher)
            .assertIsDisplayed()

        composeTestRule.onNode(tabMatcher and hasText("Seri")).performClick()
        composeTestRule.onNode(tabMatcher and hasText("Seri") and selectedMatcher)
            .assertIsDisplayed()
    }

    @Test
    fun missionsHubScreen_rendersStrictlySevenMissionsAndZeroQrOrCameraNodes() {
        val app = ApplicationProvider.getApplicationContext<Application>() as StrictClockApplication
        val viewModel = AlarmViewModel(
            application = app,
            repository = app.repository,
            scheduler = app.scheduler,
            prefsRepository = app.userPreferencesRepository
        )

        composeTestRule.setContent {
            CoquetteTheme {
                MissionsHubScreen(viewModel = viewModel)
            }
        }

        val expectedTitles = listOf(
            MissionType.MATH to "Matematik",
            MissionType.TYPING to "Yazı & Kod",
            MissionType.PATTERN to "Sıralı Dokunuş",
            MissionType.MEMORY to "Hafıza Matrisi",
            MissionType.STROOP to "Renk Çelişkisi",
            MissionType.SHAKE to "Enerji & Refleks",
            MissionType.COMBO to "Karışık Zincir"
        )
        assertEquals(7, MissionType.entries.size)

        composeTestRule
            .onAllNodesWithText("QR", substring = true, ignoreCase = true, useUnmergedTree = true)
            .assertCountEquals(0)
        composeTestRule
            .onAllNodesWithText("Kamera", substring = true, ignoreCase = true, useUnmergedTree = true)
            .assertCountEquals(0)

        expectedTitles.forEach { (mission, title) ->
            composeTestRule.onNode(hasScrollAction()).performScrollToKey(mission.storageKey)
            composeTestRule.onNodeWithText(title).assertIsDisplayed()
            composeTestRule
                .onAllNodesWithText("QR", substring = true, ignoreCase = true, useUnmergedTree = true)
                .assertCountEquals(0)
            composeTestRule
                .onAllNodesWithText("Kamera", substring = true, ignoreCase = true, useUnmergedTree = true)
                .assertCountEquals(0)
        }
    }

    @Test
    fun alarmEditModal_rendersSevenMissions_showsCustomPhraseOnlyForTyping_andSaves() {
        var savedAlarm: AlarmEntity? = null

        composeTestRule.setContent {
            CoquetteTheme {
                AlarmEditModal(
                    initialAlarm = AlarmEntity(
                        id = 0,
                        timeHour = 7,
                        timeMinute = 0,
                        challengeType = MissionType.MATH.storageKey
                    ),
                    onDismiss = {},
                    onSave = { savedAlarm = it }
                )
            }
        }

        val expectedMissionCards = listOf(
            "1. Matematik",
            "2. Yazı & Kod",
            "3. Sıralı Dokunuş",
            "4. Hafıza Matrisi",
            "5. Renk Çelişkisi",
            "6. Enerji & Refleks",
            "7. Karışık Zincir"
        )
        expectedMissionCards.forEach { label ->
            composeTestRule.onNodeWithText(label).performScrollTo().assertIsDisplayed()
        }

        composeTestRule
            .onAllNodesWithText("QR", substring = true, ignoreCase = true, useUnmergedTree = true)
            .assertCountEquals(0)
        composeTestRule
            .onAllNodesWithText("Kamera", substring = true, ignoreCase = true, useUnmergedTree = true)
            .assertCountEquals(0)

        composeTestRule
            .onAllNodesWithText("Sabah Niyeti & Doğrulama Cümlesi", substring = true)
            .assertCountEquals(0)

        composeTestRule.onNodeWithText("2. Yazı & Kod").performScrollTo().performClick()

        composeTestRule
            .onNodeWithText("Sabah Niyeti & Doğrulama Cümlesi", substring = true)
            .performScrollTo()
            .assertIsDisplayed()

        composeTestRule.onNodeWithText("Alarmı Kaydet 🎀").performClick()

        assertEquals(MissionType.TYPING.storageKey, savedAlarm?.challengeType)
    }

    @Test
    fun permissionGateScreen_rendersFourPermissionTitlesAndInvokesOnDismiss() {
        var dismissed = false

        composeTestRule.setContent {
            CoquetteTheme {
                PermissionGateScreen(onDismiss = { dismissed = true })
            }
        }

        val expectedTitles = listOf(
            "Bildirim İzni",
            "Tam Zamanlı Alarm İzni",
            "Kilit Ekranında Gösterme",
            "Pil Optimizasyonu Muafiyeti"
        )
        expectedTitles.forEach { title ->
            composeTestRule.onNodeWithText(title).performScrollTo().assertIsDisplayed()
        }

        composeTestRule
            .onNode(hasText("Daha Sonra Hatırlat") and hasText("Riskli"))
            .performScrollTo()
            .performClick()

        assertTrue(dismissed)
    }

    @Test
    fun wakeUpCheckModal_rendersPromptAndConfirmButtonAndInvokesOnConfirmAwake() {
        var confirmedAwake = false

        composeTestRule.setContent {
            CoquetteTheme {
                WakeUpCheckModal(
                    onConfirmAwake = { confirmedAwake = true },
                    onRestartMission = {},
                    onTimeoutExpired = {}
                )
            }
        }

        composeTestRule
            .onNodeWithText("Hâlâ Uyanık mısın? ✨")
            .performScrollTo()
            .assertIsDisplayed()

        composeTestRule
            .onNodeWithText("Evet, Tamamen Uyanığım! 🎀")
            .performScrollTo()
            .performClick()

        assertTrue(confirmedAwake)
    }

    @Test
    fun coquetteTheme_amoledDark_usesPureBlackBackgroundAndNearBlackCards() {
        var capturedPalette: CoquettePalette? = null

        composeTestRule.setContent {
            CoquetteTheme(preset = ThemePreset.AMOLED) {
                capturedPalette = LocalCoquettePalette.current
            }
        }
        composeTestRule.waitForIdle()

        val palette = requireNotNull(capturedPalette)
        assertTrue(palette.isDark)
        assertTrue(palette.isOled)
        assertEquals(Color.Black, palette.background)
        assertEquals(StitchAmoledTokens.CardSurface, palette.cardSurface)
        // AMOLED must not reuse the neon secondary surfaces: they read as grey slabs on black.
        assertEquals(StitchAmoledTokens.SurfaceSecondary, palette.surfaceSecondary)
        assertEquals(StitchAmoledTokens.Overlay, palette.overlay)
    }

    @Test
    fun amoledTokens_keepTextAndBordersLegibleOnTrueBlack() {
        val card = StitchAmoledTokens.CardSurface
        val secondary = StitchAmoledTokens.SurfaceSecondary

        val mutedOnCard = contrastRatio(StitchAmoledTokens.TextMuted, card)
        assertTrue(
            "AMOLED TextMuted on CardSurface contrast was $mutedOnCard",
            mutedOnCard >= WCAG_AA_MIN_CONTRAST
        )

        val mutedOnSecondary = contrastRatio(StitchAmoledTokens.TextMuted, secondary)
        assertTrue(
            "AMOLED TextMuted on SurfaceSecondary contrast was $mutedOnSecondary",
            mutedOnSecondary >= WCAG_AA_MIN_CONTRAST
        )

        val primaryDeepOnSecondary = contrastRatio(StitchAmoledTokens.PrimaryDeep, secondary)
        assertTrue(
            "AMOLED PrimaryDeep on SurfaceSecondary contrast was $primaryDeepOnSecondary",
            primaryDeepOnSecondary >= WCAG_AA_MIN_CONTRAST
        )

        // A hairline must still be perceivable against the near-black card.
        val borderOnCard = contrastRatio(StitchAmoledTokens.BorderSubtle, card)
        assertTrue(
            "AMOLED BorderSubtle on CardSurface contrast was $borderOnCard",
            borderOnCard >= 1.6
        )

        // ...but the card surface itself must stay almost black for OLED power saving.
        val cardOnCanvas = contrastRatio(card, StitchAmoledTokens.Background)
        assertTrue(
            "AMOLED CardSurface on Background contrast was $cardOnCanvas",
            cardOnCanvas <= 1.08
        )
    }

    @Test
    fun coquetteTheme_darkNeonWithoutAmoled_keepsNeonBackground() {
        var capturedPalette: CoquettePalette? = null

        composeTestRule.setContent {
            CoquetteTheme(preset = ThemePreset.DARK_NEON) {
                capturedPalette = LocalCoquettePalette.current
            }
        }
        composeTestRule.waitForIdle()

        val palette = requireNotNull(capturedPalette)
        assertFalse(palette.isOled)
        assertEquals(StitchDarkNeonTokens.Background, palette.background)
        assertEquals(StitchDarkNeonTokens.CardSurface, palette.cardSurface)
    }

    @Test
    fun themeManager_andAlarmViewModel_amoledToggleUpdatesStateCleanly() {
        val app = ApplicationProvider.getApplicationContext<Application>() as StrictClockApplication
        val viewModel = AlarmViewModel(
            application = app,
            repository = app.repository,
            scheduler = app.scheduler,
            prefsRepository = app.userPreferencesRepository
        )

        ThemeManager.setAmoledMode(false)

        viewModel.setAmoledMode(true)
        assertTrue(ThemeManager.isAmoled.value)
        assertTrue(viewModel.isAmoled.value)

        viewModel.setAmoledMode(false)
        assertFalse(ThemeManager.isAmoled.value)
        assertFalse(viewModel.isAmoled.value)
    }

    @Test
    fun profileSettings_amoledTile_togglesAmoledWithoutLeavingDarkNeon() {
        val app = ApplicationProvider.getApplicationContext<Application>() as StrictClockApplication
        val viewModel = AlarmViewModel(
            application = app,
            repository = app.repository,
            scheduler = app.scheduler,
            prefsRepository = app.userPreferencesRepository
        )

        ThemeManager.setAmoledMode(false)

        composeTestRule.setContent {
            CoquetteTheme {
                ProfileSettingsScreen(
                    viewModel = viewModel,
                    onOpenPermissionGate = {},
                    onOpenStopwatch = {},
                    onOpenTimer = {}
                )
            }
        }

        composeTestRule.onNodeWithText("AMOLED Siyah").performScrollTo().performClick()

        assertTrue(ThemeManager.isAmoled.value)
        assertTrue(viewModel.isAmoled.value)

        composeTestRule.onNodeWithText("Açık Pembe").performScrollTo().performClick()

        assertFalse(ThemeManager.isAmoled.value)
    }

    @Test
    fun alarmWallpaperTheme_declaresBackdropBrightness() {
        assertFalse(AlarmWallpaperTheme.CLASSIC_PINK.isDark)
        assertFalse(AlarmWallpaperTheme.SAKURA_DAWN.isDark)
        assertFalse(AlarmWallpaperTheme.COTTON_CLOUD.isDark)
        assertTrue(AlarmWallpaperTheme.NIGHT_CHERRY.isDark)
    }

    @Test
    fun alarmRingingScreen_lightWallpaperInsideDarkTheme_usesLightHeaderTokens() {
        // The ringing screen runs a 1s clock tick and an infinite pulse animation,
        // so freeze the test clock instead of auto-advancing it forever.
        composeTestRule.mainClock.autoAdvance = false

        val alarmLabel = "Sabah Alarmı"

        composeTestRule.setContent {
            CoquetteTheme(preset = ThemePreset.DARK_NEON) {
                AlarmRingingScreen(
                    alarm = AlarmEntity(
                        id = 1,
                        timeHour = 7,
                        timeMinute = 30,
                        challengeType = MissionType.MATH.storageKey,
                        label = alarmLabel,
                        wallpaperTheme = AlarmWallpaperTheme.CLASSIC_PINK.key
                    ),
                    activeChallengeType = MissionType.MATH,
                    difficulty = MissionDifficulty.EASY,
                    rounds = 1,
                    subMode = "default",
                    customPhrase = "",
                    mathOperations = "Addition",
                    lockedVolumePercent = 80,
                    snoozeRemaining = 0,
                    hasEmergencyPin = false,
                    onVerifyPin = { _, _ -> },
                    onSnooze = {},
                    onCompleteMission = {},
                    onVolumeBoost = {},
                    onOverdriveVolume = {}
                )
            }
        }
        composeTestRule.mainClock.advanceTimeByFrame()
        composeTestRule.mainClock.advanceTimeByFrame()

        val clockNode = composeTestRule.onNode(
            SemanticsMatcher("Text is a HH:mm clock time") { node ->
                node.config.contains(SemanticsProperties.Text) &&
                    node.config[SemanticsProperties.Text]
                        .any { it.text.matches(clockTimePattern) }
            },
            useUnmergedTree = true
        )
        clockNode.assertIsDisplayed()
        assertEquals(StitchLightTokens.TextPrimary, clockNode.textLayoutColor())

        composeTestRule
            .onNodeWithText(alarmLabel, substring = true, useUnmergedTree = true)
            .assertIsDisplayed()
    }

    @Test
    fun stroopColors_meetWcagAaContrastOnBothCardSurfaces() {
        StroopColor.entries.forEach { stroopColor ->
            val lightRatio = contrastRatio(
                Color(stroopColor.lightHexColor),
                StitchLightTokens.CardSurface
            )
            assertTrue(
                "${stroopColor.name} light contrast was $lightRatio",
                lightRatio >= WCAG_AA_MIN_CONTRAST
            )

            val darkRatio = contrastRatio(
                Color(stroopColor.darkHexColor),
                StitchDarkNeonTokens.CardSurface
            )
            assertTrue(
                "${stroopColor.name} dark contrast was $darkRatio",
                darkRatio >= WCAG_AA_MIN_CONTRAST
            )

            assertEquals(
                stroopColor.lightHexColor,
                stroopColor.colorHexForTheme(isDark = false)
            )
            assertEquals(
                stroopColor.darkHexColor,
                stroopColor.colorHexForTheme(isDark = true)
            )
        }
    }

    @Test
    fun lightAndDarkThemeTextTokens_meetWcagAaContrast() {
        val mutedOnBackground = contrastRatio(
            StitchLightTokens.TextMuted,
            StitchLightTokens.Background
        )
        assertTrue(
            "StitchLightTokens.TextMuted on Background contrast was $mutedOnBackground",
            mutedOnBackground >= WCAG_AA_MIN_CONTRAST
        )

        val dangerOnCardSurface = contrastRatio(
            StitchLightTokens.Danger,
            StitchLightTokens.CardSurface
        )
        assertTrue(
            "StitchLightTokens.Danger on CardSurface contrast was $dangerOnCardSurface",
            dangerOnCardSurface >= WCAG_AA_MIN_CONTRAST
        )
    }

    private fun SemanticsNodeInteraction.textLayoutColor(): Color {
        val node = fetchSemanticsNode()
        check(node.config.contains(SemanticsActions.GetTextLayoutResult)) {
            "Node exposes no TextLayoutResult action"
        }
        val action = node.config[SemanticsActions.GetTextLayoutResult]
        val results = mutableListOf<TextLayoutResult>()
        checkNotNull(action.action).invoke(results)
        return results.first().layoutInput.style.color
    }


    @Test
    fun coquetteTheme_courtNight_usesCourtTokensAndPlainDecoration() {
        var capturedPalette: CoquettePalette? = null

        composeTestRule.setContent {
            CoquetteTheme(preset = ThemePreset.COURT_NIGHT) {
                capturedPalette = LocalCoquettePalette.current
            }
        }
        composeTestRule.waitForIdle()

        val palette = requireNotNull(capturedPalette)
        assertTrue(palette.isDark)
        assertFalse(palette.isOled)
        assertEquals(CourtNightTokens.Background, palette.background)
        assertEquals(CourtNightTokens.CardSurface, palette.cardSurface)
        assertEquals(CourtNightTokens.Primary, palette.primary)
        // Court Night is the ornament-free theme: no bow glyph, no 🎀 suffix.
        assertFalse(palette.showsRibbons)
        assertEquals("", palette.bowSuffix)
        // The pink themes must keep their ribbons untouched.
        assertTrue(lightCoquettePalette().showsRibbons)
        assertEquals(" 🎀", lightCoquettePalette().bowSuffix)
    }

    @Test
    fun courtNightPalette_meetsContrastBudget() {
        val card = CourtNightTokens.CardSurface
        val secondary = CourtNightTokens.SurfaceSecondary

        val checks = listOf(
            "TextPrimary on CardSurface" to
                contrastRatio(CourtNightTokens.TextPrimary, card),
            "TextSecondary on CardSurface" to
                contrastRatio(CourtNightTokens.TextSecondary, card),
            "TextMuted on CardSurface" to
                contrastRatio(CourtNightTokens.TextMuted, card),
            "TextMuted on SurfaceSecondary" to
                contrastRatio(CourtNightTokens.TextMuted, secondary),
            "PrimaryDeep on CardSurface" to
                contrastRatio(CourtNightTokens.PrimaryDeep, card),
            "Ink text on Primary CTA" to
                contrastRatio(CourtNightTokens.TextInverse, CourtNightTokens.Primary),
            "Ink text on PrimaryDeep" to
                contrastRatio(CourtNightTokens.TextInverse, CourtNightTokens.PrimaryDeep)
        )

        checks.forEach { (label, ratio) ->
            assertTrue("$label contrast was $ratio (needs >= 4.5)", ratio >= 4.5)
        }
    }

    @Test
    fun themePreset_resolvesStoredPreferencesIncludingCourtNight() {
        assertEquals(ThemePreset.COURT_NIGHT, ThemePreset.fromStorage("court_night", false))
        assertEquals(ThemePreset.AMOLED, ThemePreset.fromStorage("dark_neon", true))
        assertEquals(ThemePreset.DARK_NEON, ThemePreset.fromStorage("dark_neon", false))
        assertEquals(ThemePreset.LIGHT_PINK, ThemePreset.fromStorage("light_pink", false))
        // Legacy values written by earlier builds keep working.
        assertEquals(ThemePreset.DARK_NEON, ThemePreset.fromStorage("Dark", false))
        assertEquals(ThemePreset.LIGHT_PINK, ThemePreset.fromStorage("Light", false))
        assertEquals(ThemePreset.LIGHT_PINK, ThemePreset.fromStorage("System", false, systemDark = false))
        assertEquals(ThemePreset.DARK_NEON, ThemePreset.fromStorage("System", false, systemDark = true))
        // AMOLED must never leak onto the court palette.
        assertEquals(ThemePreset.COURT_NIGHT, ThemePreset.fromStorage("court_night", true))
        assertEquals(ThemePreset.COURT_NIGHT.palette().background, courtNightPalette().background)
    }

    @Test
    fun profileSettings_courtNightTile_selectsCourtTheme() {
        val app = ApplicationProvider.getApplicationContext<Application>() as StrictClockApplication
        val viewModel = AlarmViewModel(
            application = app,
            repository = app.repository,
            scheduler = app.scheduler,
            prefsRepository = app.userPreferencesRepository
        )

        ThemeManager.setPreset(ThemePreset.LIGHT_PINK)

        composeTestRule.setContent {
            CoquetteTheme {
                ProfileSettingsScreen(
                    viewModel = viewModel,
                    onOpenPermissionGate = {},
                    onOpenStopwatch = {},
                    onOpenTimer = {}
                )
            }
        }

        composeTestRule.onNodeWithText("Kort Gecesi").performScrollTo().performClick()

        assertEquals("court_night", ThemeManager.themeMode.value)
        assertFalse(ThemeManager.isAmoled.value)
    }

    private fun contrastRatio(foreground: Color, background: Color): Double {
        val foregroundLuminance = relativeLuminance(foreground)
        val backgroundLuminance = relativeLuminance(background)
        val lighter = max(foregroundLuminance, backgroundLuminance)
        val darker = min(foregroundLuminance, backgroundLuminance)
        return (lighter + 0.05) / (darker + 0.05)
    }

    private fun relativeLuminance(color: Color): Double {
        fun channel(value: Float): Double {
            val normalized = value.toDouble()
            return if (normalized <= 0.03928) {
                normalized / 12.92
            } else {
                ((normalized + 0.055) / 1.055).pow(2.4)
            }
        }
        return 0.2126 * channel(color.red) +
            0.7152 * channel(color.green) +
            0.0722 * channel(color.blue)
    }

    private companion object {
        private val clockTimePattern = Regex("""^\d{1,2}:\d{2}$""")
        private const val WCAG_AA_MIN_CONTRAST = 4.5
    }
}
