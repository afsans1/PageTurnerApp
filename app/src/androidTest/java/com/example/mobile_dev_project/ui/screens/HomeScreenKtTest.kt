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

        // This is assuming The first book is Moby Dick
        composeTestRule.onNodeWithText("Frankenstein")
            .assertExists()
            .assertIsDisplayed()

        composeTestRule.onNodeWithContentDescription("Book Cover")
            .assertExists()
            .assertIsDisplayed()

        composeTestRule.onNodeWithText("Last Accessed: N/A")
            .assertExists()
            .assertIsDisplayed()
    }
}