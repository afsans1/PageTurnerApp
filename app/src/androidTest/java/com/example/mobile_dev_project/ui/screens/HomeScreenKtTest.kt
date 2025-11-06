package com.example.mobile_dev_project.ui.screens

import androidx.compose.material3.Text
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.mobile_dev_project.data.Book
import com.example.mobile_dev_project.data.BookViewModel
import com.example.mobile_dev_project.data.DownloadStatus
import com.example.mobile_dev_project.data.DownloadViewModel
import com.example.mobile_dev_project.ui.theme.MobileDevProjectTheme
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.junit.Rule
import org.junit.Test
import org.mockito.Mockito
import org.mockito.kotlin.mock

/*
Using mockito for mocking the view model
Code found from: 
 - https://jossypaul.medium.com/writing-unit-tests-for-viewmodel-7dd55793d04c
 - https://marco-cattaneo.medium.com/unit-testing-with-mockito-on-kotlin-android-project-with-architecture-components-2059eb637912
*/

class HomeScreenKtTest {
    private val HOME = "home"
    private val SEARCH = "search"
    private val DOWNLOAD = "download_book"

    @get:Rule
    val composeTestRule = createComposeRule()

    private fun createMockBookViewModel(): BookViewModel {
        val mockViewModel = mock<BookViewModel>()
        
        // Create sample books for testing
        val sampleBooks = listOf(
            Book(
                id = 1,
                title = "Moby Dick",
                author = "Herman Melville",
                url = "https://example.com/book1",
                coverUrl = "/path/to/cover1.jpg",
                localDirectoryPath = "/path/to/book1",
                dateCreated = "2024-01-01",
                lastAccessed = "N/A"
            )
        )
        
        val booksFlow = MutableStateFlow(sampleBooks).asStateFlow()
        Mockito.`when`(mockViewModel.allBooks).thenReturn(booksFlow)
        
        return mockViewModel
    }

    private fun createMockDownloadViewModel(): DownloadViewModel {
        val mockViewModel = mock<DownloadViewModel>()
        val downloadStatusFlow = MutableStateFlow<DownloadStatus>(DownloadStatus.Idle).asStateFlow()
        Mockito.`when`(mockViewModel.downloadStatus).thenReturn(downloadStatusFlow)
        return mockViewModel
    }

    private fun setHomeScreen() {
        val mockBookViewModel = createMockBookViewModel()
        val mockDownloadViewModel = createMockDownloadViewModel()
        
        composeTestRule.setContent {
            MobileDevProjectTheme {
                HomeScreen(
                    onNavigate = {},
                    downloadViewModel = mockDownloadViewModel,
                    viewModel = mockBookViewModel,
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
        val mockBookViewModel = createMockBookViewModel()
        val mockDownloadViewModel = createMockDownloadViewModel()
        
        composeTestRule.setContent {
            val navController = rememberNavController()

            NavHost(
                navController = navController,
                startDestination = HOME
            ) {
                composable(HOME) {
                    HomeScreen(
                        onNavigate = { route -> navController.navigate(route) },
                        downloadViewModel = mockDownloadViewModel,
                        viewModel = mockBookViewModel,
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
        val mockBookViewModel = createMockBookViewModel()
        val mockDownloadViewModel = createMockDownloadViewModel()
        
        composeTestRule.setContent {
            val navController = rememberNavController()

            NavHost(
                navController = navController,
                startDestination = HOME
            ) {
                composable(HOME) {
                    HomeScreen(
                        onNavigate = { route -> navController.navigate(route) },
                        downloadViewModel = mockDownloadViewModel,
                        viewModel = mockBookViewModel,
                        widthSizeClass = WindowWidthSizeClass.Compact
                    )
                }
                composable(DOWNLOAD) {
                    DownloadBookScreen(
                        bookViewModel = mockBookViewModel,
                        onNavigate = {},
                        downloadViewModel = mockDownloadViewModel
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