package com.example.mobile_dev_project.ui.screens

import androidx.compose.material3.Text
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.mobile_dev_project.data.BookViewModel
import com.example.mobile_dev_project.ui.theme.MobileDevProjectTheme
import org.junit.Rule
import org.junit.Test

class HomeScreenKtTest {
    private val HOME = "home"
    private val SEARCH = "search"
    private val DOWNLOAD = "download_book"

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

    @Test
    fun clickingBookNavigatesToSearchScreen() {
        composeTestRule.setContent {
            val navController = rememberNavController()

            NavHost(
                navController = navController,
                startDestination = HOME
            ) {
                composable(HOME) {
                    HomeScreen(
                        onNavigate = { route -> navController.navigate(route) },
                        widthSizeClass = WindowWidthSizeClass.Compact
                    )
                }
                composable(SEARCH) {
                    SearchScreen(onNavigate = {})
                }
            }
        }

        composeTestRule.onNodeWithText("Moby Dick")
            .performClick()

        composeTestRule.onNodeWithTag("SearchFooter")
            .assertExists()
            .assertIsDisplayed()
    }

    @Test
    fun clickingAddBookNavigatesToDownloadBookScreen() {
        composeTestRule.setContent {
            val navController = rememberNavController()
            val mockViewModel = BookViewModel()

            NavHost(
                navController = navController,
                startDestination = HOME
            ) {
                composable(HOME) {
                    HomeScreen(
                        onNavigate = { route -> navController.navigate(route) },
                        widthSizeClass = WindowWidthSizeClass.Compact
                    )
                }
                composable(DOWNLOAD) {
                    DownloadBookScreen(
                        mockViewModel,
                        onNavigate = {},
                        downloadViewModel = TODO()
                    )
                }
            }
        }

        composeTestRule.onNodeWithTag("AddBookButton")
            .assertExists()
            .performClick()

        composeTestRule.onNodeWithTag("DownloadHeaderRow")
            .assertExists()
            .assertIsDisplayed()
    }
}