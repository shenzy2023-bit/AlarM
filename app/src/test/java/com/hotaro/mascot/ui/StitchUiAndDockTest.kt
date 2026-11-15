package com.hotaro.mascot.ui

import android.app.Application
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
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
import androidx.test.core.app.ApplicationProvider
import com.hotaro.mascot.StrictClockApplication
import com.hotaro.mascot.data.AlarmEntity
import com.hotaro.mascot.domain.missions.MissionType
import com.hotaro.mascot.ui.screens.AlarmEditModal
import com.hotaro.mascot.ui.screens.MissionsHubScreen
import com.hotaro.mascot.ui.screens.PermissionGateScreen
import com.hotaro.mascot.ui.screens.WakeUpCheckModal
import com.hotaro.mascot.ui.theme.CoquetteDockBar
import com.hotaro.mascot.ui.theme.CoquetteTheme
import com.hotaro.mascot.ui.theme.DockTab
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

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
            DockTab.PROFILE to "Profil/Ayarlar"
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
}
