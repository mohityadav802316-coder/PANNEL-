package com.example

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.example.data.DemoFeatureOption
import com.example.data.GameOption
import com.example.ui.screens.FeatureSelectionScreen
import com.example.ui.theme.VglPanelTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w412dp-h915dp-xxhdpi")
class FeatureSelectionUiTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun displaysAllFiveCardsSingleSelectsAndGuardsNext() {
        var selected: DemoFeatureOption? by mutableStateOf(null)
        var backClicked = false
        var nextClicked = false

        composeRule.setContent {
            VglPanelTheme {
                FeatureSelectionScreen(
                    selectedGame = GameOption.FREE_FIRE_INDIA,
                    selectedFeature = selected,
                    onSelectFeature = { selected = it },
                    onBack = { backClicked = true },
                    onNext = { nextClicked = true },
                )
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithText("SELECT MODULE").assertIsDisplayed()
        composeRule.onNodeWithText("STEP 02 / 02").assertIsDisplayed()
        composeRule.onNodeWithText("FREE FIRE INDIA").assertIsDisplayed()

        // Verify all 5 numbered cards render
        composeRule.onNodeWithTag("feature_card_auto_aim").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("feature_card_headshot_effect").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("feature_card_esp_visual").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("feature_card_floating_panel").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("feature_card_performance_mode").performScrollTo().assertIsDisplayed()

        // NEXT must be disabled until a feature is chosen
        composeRule.onNodeWithTag("feature_select_next_button").assertIsNotEnabled()

        // Select Auto Aim -> NEXT becomes enabled
        composeRule.onNodeWithTag("feature_card_auto_aim").performScrollTo().performClick()
        composeRule.waitForIdle()
        assertEquals(DemoFeatureOption.AUTO_AIM, selected)
        composeRule.onNodeWithTag("feature_select_next_button").assertIsEnabled()

        // Select Headshot Effect -> replaces previous single selection
        composeRule.onNodeWithTag("feature_card_headshot_effect").performScrollTo().performClick()
        composeRule.waitForIdle()
        assertEquals(DemoFeatureOption.HEADSHOT_EFFECT, selected)

        // Click NEXT and BACK
        composeRule.onNodeWithTag("feature_select_next_button").performClick()
        assertTrue(nextClicked)

        composeRule.onNodeWithTag("feature_select_back_button").performClick()
        assertTrue(backClicked)
    }
}
