package hu.bme.aut.android.handyneighbour.ui.common

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import hu.bme.aut.android.handyneighbour.ui.theme.HandyNeighbourTheme
import org.junit.Rule
import org.junit.Test

class SmartLocationWrapperTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun rationaleScreen_displaysCorrectTexts() {
        composeTestRule.setContent {
            HandyNeighbourTheme {
                RationaleScreen(
                    onGrantClick = {},
                    onDenyClick = {},
                    onOpenSettingsClick = {}
                )
            }
        }

        composeTestRule.onNodeWithText("Location Required").assertIsDisplayed()
        composeTestRule.onNodeWithText("Allow Access").assertIsDisplayed()
        composeTestRule.onNodeWithText("Continue without Location").assertIsDisplayed()
    }

    @Test
    fun rationaleScreen_grantButtonClick_callsCallback() {
        var grantClicked = false
        composeTestRule.setContent {
            HandyNeighbourTheme {
                RationaleScreen(
                    onGrantClick = { grantClicked = true },
                    onDenyClick = {},
                    onOpenSettingsClick = {}
                )
            }
        }

        composeTestRule.onNodeWithText("Allow Access").performClick()

        assert(grantClicked)
    }
}