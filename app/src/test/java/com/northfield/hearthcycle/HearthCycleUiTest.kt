package com.northfield.hearthcycle

import android.app.Application
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.test.core.app.ApplicationProvider
import com.northfield.hearthcycle.ui.screens.HearthCycleAppRoot
import com.northfield.hearthcycle.ui.theme.HearthCycleTheme
import com.northfield.hearthcycle.ui.viewmodel.HearthCycleViewModel
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class HearthCycleUiTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun almanacAndSystemsAndBinderNavigationWorks() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val viewModel = HearthCycleViewModel(app)

        composeRule.setContent {
            val state = viewModel.uiState.collectAsStateWithLifecycle().value
            HearthCycleTheme {
                HearthCycleAppRoot(
                    state = state,
                    viewModel = viewModel,
                    activity = null,
                )
            }
        }

        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("canvas_seasonal_wheel").fetchSemanticsNodes().isNotEmpty()
        }

        composeRule.onNodeWithTag("canvas_seasonal_wheel").assertIsDisplayed()
        composeRule.onNodeWithTag("btn_season_spring").performClick()
        composeRule.onNodeWithTag("list_almanac").performScrollToNode(hasText("Replace HVAC Air Filter"))
        composeRule.onNodeWithText("Replace HVAC Air Filter").assertIsDisplayed()

        composeRule.onNodeWithTag("tab_systems").performClick()
        composeRule.waitUntil(timeoutMillis = 3_000) {
            composeRule.onAllNodesWithTag("list_systems").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("list_systems").performScrollToNode(hasTestTag("sys_card_sys-hvac-furnace"))
        composeRule.onNodeWithTag("sys_card_sys-hvac-furnace").assertIsDisplayed()

        composeRule.onNodeWithTag("tab_binder").performClick()
        composeRule.waitUntil(timeoutMillis = 3_000) {
            composeRule.onAllNodesWithTag("input_binder_search").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("input_binder_search").performTextInput("Rheem")
        composeRule.onNodeWithTag("list_binder").performScrollToNode(hasText("Rheem 50-Gal Gas Water Heater"))
        composeRule.onNodeWithText("Rheem 50-Gal Gas Water Heater").assertIsDisplayed()
    }
}
