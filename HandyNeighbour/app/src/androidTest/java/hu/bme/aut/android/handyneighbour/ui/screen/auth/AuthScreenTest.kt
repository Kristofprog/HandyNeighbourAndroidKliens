package hu.bme.aut.android.handyneighbour.ui.screen.auth

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import hu.bme.aut.android.handyneighbour.HiltTestActivity
import hu.bme.aut.android.handyneighbour.ui.theme.HandyNeighbourTheme
import org.junit.Rule
import org.junit.Test

@HiltAndroidTest
class AuthScreenTest {

    @get:Rule(order = 0)
    val hiltRule = HiltAndroidRule(this)

    @get:Rule(order = 1)
    val composeTestRule = createAndroidComposeRule<HiltTestActivity>()

    @Test
    fun loginScreen_displaysLoginButton() {
        composeTestRule.setContent {
            HandyNeighbourTheme {
                AuthScreen(onSuccess = {})
            }
        }

        composeTestRule.onNodeWithText("Welcome Back").assertIsDisplayed()
        composeTestRule.onNodeWithTag("auth_tab_Login").assertIsDisplayed()
    }

    @Test
    fun switchingToRegister_changesTitleAndButton() {
        composeTestRule.setContent {
            HandyNeighbourTheme {
                AuthScreen(onSuccess = {})
            }
        }

        composeTestRule.onNodeWithTag("auth_tab_Register").performClick()

        composeTestRule.onNodeWithText("Create Account").assertIsDisplayed()
        composeTestRule.onNodeWithText("First Name").assertIsDisplayed()
    }
}
