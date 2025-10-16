package com.example.mobile_dev_project.ui.screens

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.mobile_dev_project.MainActivity
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@HiltAndroidTest
@RunWith(AndroidJUnit4::class)
class TableOfContentsScreenKtTest {
    // Hilt rule for dependency injection
    @get:Rule(order = 0)
    val hiltRule = HiltAndroidRule(this)

    // Compose rule for UI testing
    @get:Rule(order = 1)
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Before
    fun setup() {
        // Inject Hilt dependencies
        hiltRule.inject()
    }


    @Test
    fun chapterRowIsDisplayed() {
        composeTestRule.setContent {
            TableOfContentsScreen(onNavigate = {})  // composable under test
        }
        val chapters: List<String> = listOf("Chapter 1", "Chapter 2", "Chapter 3", "Chapter 4", "Chapter 5", "Chapter 6", "Chapter 7")
        chapters.forEachIndexed { index, chapter ->
            //found the useUnmergedTree by the error kotlin gave me and used the example here:
            //https://developer.android.com/develop/ui/compose/accessibility/semantics
            composeTestRule.onNodeWithTag("chapterRow$index", useUnmergedTree = true)
                .assertExists().assertIsDisplayed()

            composeTestRule.onNodeWithTag("Chapter$index", useUnmergedTree = true)
                .assertTextEquals(chapter);

            val exitButton = composeTestRule.onNodeWithTag("goToButton$index",useUnmergedTree = true)
            exitButton.assertIsDisplayed()
            exitButton.performClick()
        }
    }
    @Test
    fun exitButtonIsDisplayed() {
        composeTestRule.setContent {
            TableOfContentsScreen(onNavigate = {})
        }
//        Assert: Button is displayed
        val exitButton = composeTestRule.onNodeWithTag("exitButton")
        exitButton.assertIsDisplayed()

        // Act: Perform click on the Button
        exitButton.performClick()

        composeTestRule
            .onNodeWithTag("SearchFooter")
            .assertIsDisplayed()


    }

    @Test
    fun homeButtonIsDisplayed() {
        composeTestRule.setContent {
            TableOfContentsScreen(onNavigate = {})
        }
//        Assert: Button is displayed
        val homeButton = composeTestRule.onNodeWithTag("homeButton")
        homeButton.assertIsDisplayed()

        // Act: Perform click on the Button
        homeButton.performClick()

        composeTestRule
            .onNodeWithText("Page Turner App")
            .assertIsDisplayed()
    }



}