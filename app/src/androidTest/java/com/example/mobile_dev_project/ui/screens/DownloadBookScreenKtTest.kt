package com.example.mobile_dev_project.ui.screens

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import com.example.mobile_dev_project.data.BookViewModel
import com.example.mobile_dev_project.ui.theme.MobileDevProjectTheme
import org.junit.Rule
import org.junit.Test
import org.junit.Before


class DownloadBookScreenKtTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    //Set up the content before running each test
    @Before
    fun setUP() {
        val mockViewModel = BookViewModel()
        composeTestRule.setContent {
            MobileDevProjectTheme {
                DownloadBookScreen(mockViewModel)  //Set the composable to be tested
            }
        }
    }

    @Test
    fun surfaceAndColumnExist() {
        composeTestRule.onNodeWithTag("DownloadSurface").assertExists().assertIsDisplayed()
        composeTestRule.onNodeWithTag("DownloadColumn").assertExists().assertIsDisplayed()
    }

    @Test
    fun headerSection() {
        composeTestRule.onNodeWithTag("DownloadHeaderRow").assertExists().assertIsDisplayed()

        val headerText =  composeTestRule.onNodeWithTag("DownloadHeaderText")
        headerText.assertExists().assertIsDisplayed()
        headerText.assertTextEquals("Page Turner App")

        composeTestRule.onNodeWithTag("DownloadHeaderImage").assertExists().assertIsDisplayed()
    }

    @Test
    fun bookUrlInput() {
        val urlText = composeTestRule.onNodeWithTag("UrlText")

        urlText.assertExists().assertIsDisplayed()
        urlText.assertTextEquals("Enter a url for a HTML-formatted book:")

        composeTestRule.onNodeWithTag("UrlTextField").assertExists().assertIsDisplayed()
    }

    @Test
    fun outputLog() {
        composeTestRule.onNodeWithTag("OutputLogSurface").assertExists().assertIsDisplayed()

        val outputText =  composeTestRule.onNodeWithTag("OutputLogText")
        outputText.assertExists().assertIsDisplayed()
        outputText.assertTextEquals("Output Log")
    }

}