package com.example.mobile_dev_project.ui.screens

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import org.junit.Rule
import org.junit.Test


class ReadingScreenKtTest {
    @get: Rule
    val composeTestRule = createComposeRule()

    @Test
    fun greeting_isDisplayed() {
        composeTestRule.setContent {
            ReadingScreen()  // composable under test
        }
        composeTestRule.onNodeWithTag("greetingText")
            .assertExists().assertIsDisplayed()
            .assertTextEquals("Greetings from CRD");

        // Assert: Button is displayed
        val okButton = composeTestRule.onNodeWithTag("okButton")
        okButton.assertIsDisplayed()

        // Act: Perform click on the Button
        okButton.performClick()
    }

}