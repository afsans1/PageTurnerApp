package com.example.mobile_dev_project.ui.screens

import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.mobile_dev_project.data.Book
import com.example.mobile_dev_project.data.BookViewModel
import com.example.mobile_dev_project.data.DownloadViewModel
import com.example.mobile_dev_project.ui.theme.MobileDevProjectTheme
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.junit.Before
import org.junit.Rule
import org.junit.Test

/**
 * UI tests for TableOfContentsScreen
 */
class TableOfContentsScreenKtTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    // Mock ViewModels
    private lateinit var mockBookViewModel: BookViewModel
    private lateinit var mockDownloadViewModel: DownloadViewModel

    // Test data
    private val sampleBooks = emptyList<Book>()

    @Before
    fun setup() {
        // Create mocks before each test
        mockBookViewModel = createMockBookViewModel()
        mockDownloadViewModel = mockk<DownloadViewModel>(relaxed = true)
    }

    /**
     * Creates a mock BookViewModel with test data
     */
    private fun createMockBookViewModel(): BookViewModel {
        val mockViewModel = mockk<BookViewModel>(relaxed = true)
        
        val booksFlow = MutableStateFlow(sampleBooks).asStateFlow()
        every { mockViewModel.allBooks } returns booksFlow
        
        return mockViewModel
    }

    /**
     * Sets up the TableOfContentsScreen composable for testing
     */
    private fun setTableOfContentsScreen() {
        composeTestRule.setContent {
            MobileDevProjectTheme {
                TableOfContentsScreen(onNavigate = {})
            }
        }
    }

    /**
     * Test: Chapter rows should be displayed with correct content
     */
    @Test
    fun tableOfContentsScreen_chapterRows_areDisplayed() {
        // Given: TableOfContentsScreen is set up
        setTableOfContentsScreen()

        // Then: All chapter rows should be displayed
        val chapters: List<String> = listOf("Chapter 1", "Chapter 2", "Chapter 3", "Chapter 4", "Chapter 5", "Chapter 6", "Chapter 7")
        chapters.forEachIndexed { index, chapter ->
            // Found the useUnmergedTree by the error kotlin gave me and used the example here:
            // https://developer.android.com/develop/ui/compose/accessibility/semantics
            composeTestRule.onNodeWithTag("chapterRow$index", useUnmergedTree = true)
                .assertExists()
                .assertIsDisplayed()

            composeTestRule.onNodeWithTag("Chapter$index", useUnmergedTree = true)
                .assertExists()
                .assertTextEquals(chapter)

            // And: Go to button should be visible and clickable
            val goToButton = composeTestRule.onNodeWithTag("goToButton$index", useUnmergedTree = true)
            goToButton.assertExists()
            goToButton.assertIsDisplayed()
            goToButton.performClick()
        }
    }

    /**
     * Test: Clicking exit button should navigate to SearchScreen
     */
    @Test
    fun tableOfContentsScreen_exitButton_navigatesToSearchScreen() {
        // Given: TableOfContentsScreen is set up with navigation
        composeTestRule.setContent {
            MobileDevProjectTheme {
                val navController = rememberNavController()
                NavHost(navController, startDestination = "table_of_contents") {
                    composable("table_of_contents") {
                        TableOfContentsScreen(onNavigate = { route -> navController.navigate(route) })
                    }
                    composable("search") {
                        SearchScreen(onNavigate = {})
                    }
                }
            }
        }

        // When: User clicks the exit button
        composeTestRule.onNodeWithTag("exitButton")
            .assertExists()
            .assertIsDisplayed()
            .performClick()

        // Then: SearchScreen should be displayed (indicated by SearchFooter)
        composeTestRule.onNodeWithTag("SearchFooter")
            .assertExists()
            .assertIsDisplayed()
    }

    /**
     * Test: Clicking home button should navigate to HomeScreen
     */
    @Test
    fun tableOfContentsScreen_homeButton_navigatesToHomeScreen() {
        // Given: TableOfContentsScreen is set up with navigation
        composeTestRule.setContent {
            MobileDevProjectTheme {
                val navController = rememberNavController()
                NavHost(navController, startDestination = "table_of_contents") {
                    composable("table_of_contents") {
                        TableOfContentsScreen(onNavigate = { route -> navController.navigate(route) })
                    }
                    composable("home") {
                        HomeScreen(
                            onNavigate = {},
                            widthSizeClass = WindowWidthSizeClass.Compact,
                            downloadViewModel = null,
                            viewModel = mockBookViewModel
                        )
                    }
                }
            }
        }

        // When: User clicks the home button
        composeTestRule.onNodeWithTag("homeButton")
            .assertExists()
            .assertIsDisplayed()
            .performClick()

        // Then: HomeScreen should be displayed (indicated by app title)
        composeTestRule.onNodeWithText("Page Turner App")
            .assertExists()
            .assertIsDisplayed()
    }
}