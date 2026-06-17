package com.example.smaplenavigation3.modules.auth

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import com.github.takahirom.roborazzi.*
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode


@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class AuthChoiceScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun authChoiceScreen_screenshot() {
        composeTestRule.setContent {
            AuthChoiceScreen(
                onSignInClicked = {},
                onRegisterClicked = {}
            )
        }

        // Capture screenshot and save it under app/screenshots
        composeTestRule.onRoot().captureRoboImage()
    }

    @Test
    fun authChoiceScreen_rendersCorrectText() {
        composeTestRule.setContent {
            AuthChoiceScreen(
                onSignInClicked = {},
                onRegisterClicked = {}
            )
        }

        // Assert that the title is displayed
        composeTestRule.onNodeWithText("Авторизація").assertIsDisplayed()

        // Assert that the subtitle is displayed
        composeTestRule.onNodeWithText("Оберіть дію").assertIsDisplayed()

        // Assert that the buttons are displayed
        composeTestRule.onNodeWithText("Увійти").assertIsDisplayed()
        composeTestRule.onNodeWithText("Зареєструватись").assertIsDisplayed()
    }

    @Test
    fun authChoiceScreen_signInClicked_triggersCallback() {
        var signInClicked = false
        composeTestRule.setContent {
            AuthChoiceScreen(
                onSignInClicked = { signInClicked = true },
                onRegisterClicked = {}
            )
        }

        // Act
        composeTestRule.onNodeWithText("Увійти").performClick()

        // Assert
        assert(signInClicked)
    }

    @Test
    fun authChoiceScreen_registerClicked_triggersCallback() {
        var registerClicked = false
        composeTestRule.setContent {
            AuthChoiceScreen(
                onSignInClicked = {},
                onRegisterClicked = { registerClicked = true }
            )
        }

        // Act
        composeTestRule.onNodeWithText("Зареєструватись").performClick()

        // Assert
        assert(registerClicked)
    }
}
