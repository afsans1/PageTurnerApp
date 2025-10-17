package com.example.mobile_dev_project.ui.screens

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import com.example.mobile_dev_project.ui.theme.MobileDevProjectTheme
import org.junit.Rule
import org.junit.Test

class HomeScreenKtTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private fun setHomeScreen() {
        composeTestRule.setContent {
            MobileDevProjectTheme {
                HomeScreen(
                    onNavigate = {},
                    widthSizeClass = WindowWidthSizeClass.Compact
                )
            }
        }
    }

    @Test
    fun appTitleAndLogo_areVisible() {
        setHomeScreen()

        composeTestRule.onNodeWithTag("AppTitle")
            .assertExists()
            .assertIsDisplayed()
            .assertTextEquals("Page Turner App")

        composeTestRule.onNodeWithTag("LogoImage")
            .assertExists()
            .assertIsDisplayed()
    }

    @Test
    fun bookshelfGrid_isDisplayed() {
        setHomeScreen()
        composeTestRule.onNodeWithTag("BookshelfGrid")
            .assertExists()
            .assertIsDisplayed()
    }

    @Test
    fun bookRow_containsTitleImageAndLastAccessedText(){
        setHomeScreen()

        composeTestRule.onNodeWithText("Moby Dick")
            .assertExists()
            .assertIsDisplayed()

        composeTestRule.onAllNodesWithContentDescription("Book Cover")
            .onFirst()
            .assertExists()
            .assertIsDisplayed()

        composeTestRule.onAllNodesWithText("Last Accessed: N/A")
            .onFirst()
            .assertExists()
            .assertIsDisplayed()
    }

    @Test
    fun addBookButton_isVisibleAndClickable() {
        setHomeScreen()

        composeTestRule.onNodeWithTag("AddBookButton")
            .assertExists()
            .assertIsDisplayed()
            .performClick()
    }
}