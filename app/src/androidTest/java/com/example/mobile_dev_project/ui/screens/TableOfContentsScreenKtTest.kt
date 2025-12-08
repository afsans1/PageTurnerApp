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
import com.example.mobile_dev_project.data.Chapter
import com.example.mobile_dev_project.data.DownloadViewModel
import com.example.mobile_dev_project.data.SearchViewModel
import com.example.mobile_dev_project.ui.theme.MobileDevProjectTheme
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flowOf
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
    private val sampleChapters = listOf(
        Chapter(chapterId = 1, bookId = 1, title = "Chapter 1", order = 1, url = "/test/chapter1.html"),
        Chapter(chapterId = 2, bookId = 1, title = "Chapter 2", order = 2, url = "/test/chapter2.html"),
        Chapter(chapterId = 3, bookId = 1, title = "Chapter 3", order = 3, url = "/test/chapter3.html"),
        Chapter(chapterId = 4, bookId = 1, title = "Chapter 4", order = 4, url = "/test/chapter4.html"),
        Chapter(chapterId = 5, bookId = 1, title = "Chapter 5", order = 5, url = "/test/chapter5.html"),
        Chapter(chapterId = 6, bookId = 1, title = "Chapter 6", order = 6, url = "/test/chapter6.html"),
        Chapter(chapterId = 7, bookId = 1, title = "Chapter 7", order = 7, url = "/test/chapter7.html")
    )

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
        
        // Mock getChaptersForBook to return test chapters
        every { mockViewModel.getChaptersForBook(1) } returns flowOf(sampleChapters)
        
        return mockViewModel
    }

    /**
     * Sets up the TableOfContentsScreen composable for testing
     */
    private fun setTableOfContentsScreen() {
        composeTestRule.setContent {
            MobileDevProjectTheme {
                TableOfContentsScreen(
                    bookId = 1,
                    viewModel = mockBookViewModel,
                    onNavigate = {}
                )
            }
        }
    }

    /**
     * Test: Chapter rows should be displayed with correct content
     */
    @Test
    fun tableOfContentsScreen_chapterRows_areDisplayed() {
        setTableOfContentsScreen()

        // All chapter rows should be displayed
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

            // Go to button should be visible and clickable
            val goToButton = composeTestRule.onNodeWithTag("goToButton$index", useUnmergedTree = true)
            goToButton.assertExists()
            goToButton.assertIsDisplayed()
            goToButton.performClick()
        }
    }

    /**
     * Test: Clicking exit button should navigate to SearchScreen
     */
    private val dummyChapter = Chapter(
        chapterId = 1,
        bookId = 1,
        title = "Test Chapter",
        order = 1,
        url = ""
    )

    private val dummyChapters = listOf(dummyChapter)

    private val mockSearchViewModel = mockk<SearchViewModel>(relaxed = true)
    @Test
    fun tableOfContentsScreen_exitButton_navigatesToSearchScreen() {
        composeTestRule.setContent {
            MobileDevProjectTheme {
                val navController = rememberNavController()
                NavHost(navController, startDestination = "table_of_contents") {
                    composable("table_of_contents") {
                        TableOfContentsScreen(
                            bookId = 1,
                            viewModel = mockBookViewModel,
                            onNavigate = { route -> navController.navigate(route) }
                        )
                    }
                    composable("search") {
                        SearchScreen(
                            chapter = dummyChapter,
                            chapters = dummyChapters,
                            searchViewModel = mockSearchViewModel,
                            onNavigate = {})
                    }
                }
            }
        }

        // User clicks the exit button
        composeTestRule.onNodeWithTag("exitButton")
            .assertExists()
            .assertIsDisplayed()
            .performClick()

        // SearchScreen should be displayed (indicated by SearchFooter)
        composeTestRule.onNodeWithTag("SearchFooter")
            .assertExists()
            .assertIsDisplayed()
    }

    /**
     * Test: Clicking home button should navigate to HomeScreen
     */
    @Test
    fun tableOfContentsScreen_homeButton_navigatesToHomeScreen() {
        // TableOfContentsScreen is set up with navigation
        composeTestRule.setContent {
            MobileDevProjectTheme {
                val navController = rememberNavController()
                NavHost(navController, startDestination = "table_of_contents") {
                    composable("table_of_contents") {
                        TableOfContentsScreen(
                            bookId = 1,
                            viewModel = mockBookViewModel,
                            onNavigate = { route -> navController.navigate(route) }
                        )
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

        // User clicks the home button
        composeTestRule.onNodeWithTag("homeButton")
            .assertExists()
            .assertIsDisplayed()
            .performClick()

        // HomeScreen should be displayed (indicated by app title)
        composeTestRule.onNodeWithText("Page Turner App")
            .assertExists()
            .assertIsDisplayed()
    }
}