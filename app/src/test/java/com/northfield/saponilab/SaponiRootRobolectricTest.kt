package com.northfield.saponilab

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class SaponiRootRobolectricTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun coldStartRendersSoapFormulationAndRadarCanvasWithoutLoginWall() {
        composeRule.onNodeWithText("SaponiLab").assertIsDisplayed()
        composeRule.onNodeWithTag("formulation_radar_canvas").assertIsDisplayed()
        composeRule.onNodeWithTag("metric_primary_lye").assertIsDisplayed()
    }

    @Test
    fun switchingToCandleModeUpdatesWaxAndFragranceMetrics() {
        composeRule.onNodeWithTag("mode_candle").performClick()
        composeRule.onNodeWithTag("metric_net_wax").assertIsDisplayed()
        composeRule.onNodeWithTag("metric_fragrance_oil").assertIsDisplayed()
    }

    @Test
    fun savingBatchAndUnlockingDebugProPreviewWorksOffline() {
        composeRule.onNodeWithTag("btn_save_batch").performClick()
        composeRule.onNodeWithTag("nav_cure_cogs").performClick()
        composeRule.onNodeWithTag("cogs_unit_cost").assertIsDisplayed()

        composeRule.onNodeWithTag("nav_settings").performClick()
        composeRule.onNodeWithTag("switch_debug_pro_preview").performClick()
        composeRule.onNodeWithText("Atelier Pro Unlocked").assertIsDisplayed()

        composeRule.onNodeWithTag("nav_library").performClick()
        composeRule.onNodeWithTag("btn_scan_sds").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("txt_ai_parse_result").assertIsDisplayed()
    }
}
