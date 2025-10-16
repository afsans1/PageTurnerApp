package com.example.mobile_dev_project.ui.screens

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import org.junit.Rule
import org.junit.Test


class TableOfContentsScreenKtTest {
    @get: Rule
    val composeTestRule = createComposeRule()

    @Test
    fun chapterRowIsDisplayed() {
        composeTestRule.setContent {
            TableOfContentsScreen(onNavigate = {})  // composable under test
        }
        val chapters: List<String> = listOf("Chapter 1", "Chapter 2", "Chapter 3", "Chapter 4", "Chapter 5", "Chapter 6", "Chapter 7")
        chapters.forEachIndexed { index, chapter ->
            composeTestRule.onNodeWithTag("chapterRow$index")
                .assertExists().assertIsDisplayed()
            composeTestRule.onNodeWithTag("Chapter$index")
                .assertTextEquals(chapter);
        }
    }
    @Test
    fun buttonIsDisplayed() {
        composeTestRule.setContent {
            TableOfContentsScreen(onNavigate = {})
        }
//        Assert: Button is displayed
        val exitButton = composeTestRule.onNodeWithTag("exitButton")
        exitButton.assertIsDisplayed()

        // Act: Perform click on the Button
        exitButton.performClick()
    }



}