package com.northfield.saponilab

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w411dp-h891dp-xxhdpi")
class SaponiRootRobolectricTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun coldStartRendersSoapFormulationAndRadarCanvasWithoutLoginWall() {
        composeRule.onNodeWithText("SaponiLab").assertIsDisplayed()
        composeRule.onNodeWithTag("metric_primary_lye").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("formulation_radar_canvas").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun switchingToCandleModeUpdatesWaxAndFragranceMetrics() {
        composeRule.onNodeWithTag("mode_candle").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("metric_net_wax").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("metric_fragrance_oil").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun savingBatchAndUnlockingDebugProPreviewWorksOffline() {
        composeRule.onNodeWithTag("btn_save_batch").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("nav_cure_cogs").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("cogs_unit_cost").performScrollTo().assertIsDisplayed()

        composeRule.onNodeWithTag("nav_settings").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("switch_debug_pro_preview").performScrollTo().performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithText("Atelier Pro Unlocked").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("Atelier Pro Unlocked").performScrollTo().assertIsDisplayed()

        composeRule.onNodeWithTag("nav_library").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("btn_scan_sds").performScrollTo().performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("txt_ai_parse_result").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("txt_ai_parse_result").performScrollTo().assertIsDisplayed()
    }
}
