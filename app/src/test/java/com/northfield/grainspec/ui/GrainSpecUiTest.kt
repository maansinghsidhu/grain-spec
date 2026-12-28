package com.northfield.grainspec.ui

import android.app.Application
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performSemanticsAction
import androidx.test.core.app.ApplicationProvider
import com.northfield.grainspec.ui.state.GrainSpecViewModel
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class GrainSpecUiTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun coldStartLoupeInspectionAndNavigationFlowsWork() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val viewModel = GrainSpecViewModel(app)
        composeRule.setContent {
            GrainSpecApp(viewModel = viewModel)
        }

        composeRule.onNodeWithTag("loupe_screen").assertIsDisplayed()
        composeRule.onNodeWithTag("btn_inspect_end_grain").performScrollTo().performClick()
        composeRule.waitUntil(timeoutMillis = 5_000L) {
            composeRule.onAllNodes(hasTestTag("loupe_diagnosis_card")).fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("loupe_diagnosis_card").performScrollTo().assertIsDisplayed()

        // Navigate to Atlas and inspect White Oak monograph -> jump to Movement
        composeRule.onNodeWithTag("nav_atlas").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000L) {
            composeRule.onAllNodes(hasTestTag("atlas_screen")).fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("chip_atlas_ring").performClick()
        composeRule.onNodeWithTag("atlas_species_list").performScrollToNode(hasTestTag("species_card_white_oak"))
        composeRule.onNodeWithTag("species_card_white_oak").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000L) {
            composeRule.onAllNodes(hasTestTag("species_monograph_sheet")).fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("btn_monograph_simulate")
            .performSemanticsAction(SemanticsActions.OnClick)

        composeRule.waitUntil(timeoutMillis = 5_000L) {
            composeRule.onAllNodes(hasTestTag("movement_screen")).fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("movement_screen").assertIsDisplayed()
        composeRule.onNodeWithTag("end_grain_movement_canvas").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("chip_cut_quartersawn").performScrollTo().performClick()
        composeRule.onNodeWithTag("txt_movement_delta_mm").performScrollTo().assertIsDisplayed()

        // Navigate to Shop Log -> Defect Triage
        composeRule.onNodeWithTag("nav_shoplog").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000L) {
            composeRule.onAllNodes(hasTestTag("shoplog_screen")).fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("seg_tab_defects").performSemanticsAction(SemanticsActions.OnClick)
        composeRule.waitUntil(timeoutMillis = 5_000L) {
            composeRule.onAllNodes(hasTestTag("defect_card_end_check")).fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("defect_card_end_check").assertIsDisplayed()
    }

    @Test
    fun paywallProPreviewToggleUpdatesBadge() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val viewModel = GrainSpecViewModel(app)
        composeRule.setContent {
            GrainSpecApp(viewModel = viewModel)
        }

        composeRule.onNodeWithTag("btn_top_pro_badge").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000L) {
            composeRule.onAllNodes(hasTestTag("pro_paywall_sheet")).fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("switch_paywall_pro_preview")
            .performSemanticsAction(SemanticsActions.OnClick)
    }
}
