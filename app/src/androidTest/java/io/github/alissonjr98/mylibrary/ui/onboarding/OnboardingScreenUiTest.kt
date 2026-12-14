package io.github.alissonjr98.mylibrary.ui.onboarding

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import io.github.alissonjr98.mylibrary.ui.theme.MyLibraryTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class OnboardingScreenUiTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun navigatesThroughAllThreePagesAndFinishes() {
        var finished = false
        composeRule.setContent {
            MyLibraryTheme {
                OnboardingScreen(onFinish = { finished = true })
            }
        }

        composeRule.onNodeWithText("1 / 3").assertIsDisplayed()
        composeRule.onNodeWithText("Próximo").performClick()
        composeRule.onNodeWithText("2 / 3").assertIsDisplayed()
        composeRule.onNodeWithText("Próximo").performClick()
        composeRule.onNodeWithText("3 / 3").assertIsDisplayed()
        composeRule.onNodeWithText("Começar").performClick()
        assertTrue(finished)
    }
}
