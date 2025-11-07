package com.example.mobile_dev_project.ui.screens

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
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import kotlinx.coroutines.flow.flowOf
import androidx.compose.runtime.collectAsState
import com.example.mobile_dev_project.data.ChapterRepository
import com.example.mobile_dev_project.data.*

/**
 * UI tests for HomeScreen following Android codelabs best practices:
 * - https://developer.android.com/codelabs/basic-android-kotlin-compose-test-viewmodel
 * - https://developer.android.com/codelabs/basic-android-kotlin-compose-coroutines-android-studio
 * 
 * Using MockK for mocking ViewModels
 */
class HomeScreenKtTest {
    // Navigation routes
    private val HOME = "home"
    private val SEARCH = "search"
    private val DOWNLOAD = "download_book"
    private val READING = "reading/{bookId}"

    @get:Rule
    val composeTestRule = createComposeRule()

    // Test data
    private val sampleBooks = listOf(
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

    // Mock ViewModels
    private lateinit var mockBookViewModel: BookViewModel
    private lateinit var mockDownloadViewModel: DownloadViewModel

    @Before
    fun setup() {
        // Create mocks before each test
        mockBookViewModel = createMockBookViewModel()
        mockDownloadViewModel = createMockDownloadViewModel()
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
     * Creates a mock DownloadViewModel with idle status
     */
    private fun createMockDownloadViewModel(): DownloadViewModel {
        val mockViewModel = mockk<DownloadViewModel>(relaxed = true)
        val downloadStatusFlow = MutableStateFlow<DownloadStatus>(DownloadStatus.Idle).asStateFlow()
        every { mockViewModel.downloadStatus } returns downloadStatusFlow
        return mockViewModel
    }

    /**
     * Sets up the HomeScreen composable for testing
     */
    private fun setHomeScreen() {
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

    /**
     * Test: App title and logo should be visible when HomeScreen is displayed
     */
    @Test
    fun homeScreen_appTitleAndLogo_areVisible() {
        setHomeScreen()

        // App title should be visible with correct text
        composeTestRule.onNodeWithTag("AppTitle")
            .assertExists()
            .assertIsDisplayed()
            .assertTextEquals("Page Turner App")

        // Logo image should be visible
        composeTestRule.onNodeWithTag("LogoImage")
            .assertExists()
            .assertIsDisplayed()
    }

    /**
     * Test: Bookshelf grid should be displayed
     */
    @Test
    fun homeScreen_bookshelfGrid_isDisplayed() {
        setHomeScreen()

        // Bookshelf grid should be visible
        composeTestRule.onNodeWithTag("BookshelfGrid")
            .assertExists()
            .assertIsDisplayed()
    }

    /**
     * Test: Book row should contain title, image, and last accessed text
     */
    @Test
    fun homeScreen_bookRow_containsTitleImageAndLastAccessedText() {
        setHomeScreen()

        // Book title should be visible
        composeTestRule.onNodeWithText("Moby Dick")
            .assertExists()
            .assertIsDisplayed()

        // Book cover image should be visible
        composeTestRule.onAllNodesWithContentDescription("Book Cover")
            .onFirst()
            .assertExists()
            .assertIsDisplayed()

        // Last accessed text should be visible
        composeTestRule.onAllNodesWithText("Last Accessed: N/A")
            .onFirst()
            .assertExists()
            .assertIsDisplayed()
    }

    /**
     * Test: Add book button should be visible and clickable
     */
    @Test
    fun homeScreen_addBookButton_isVisibleAndClickable() {
        setHomeScreen()

        // Add book button should be visible and clickable
        composeTestRule.onNodeWithTag("AddBookButton")
            .assertExists()
            .assertIsDisplayed()
            .performClick()
    }

    /**
     * Test: Clicking a book should navigate to ReadingScreen
     */
    @Test
    fun homeScreen_clickingBook_navigatesToReadingScreen() {
        // Mock the book lookup - return the test book when getBookById is called
        every { mockBookViewModel.getBookById(1) } returns flowOf(sampleBooks.first())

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
                composable(READING) { backStackEntry ->
                    val chapterId = backStackEntry.arguments?.getString("chapterId")?.toIntOrNull()
                    if (chapterId != null) {
                        // Mock chapter and repository for ReadingScreen
                        val mockChapter = Chapter(
                            chapterId = chapterId,
                            bookId = 1,
                            title = "Chapter 1",
                            order = 1,
                            url = "/test/chapter1.html"
                        )
                        val mockChapterRepository = mockk<ChapterRepository>(relaxed = true)
                        val chapterFile = java.io.File("/test/chapter1.html")
                        ReadingScreen(
                            chapterFile = chapterFile,
                            chapter = mockChapter,
                            chapterRepository = mockChapterRepository,
                            onNavigate = { navController.navigate(it) }
                        )
                    }
                }
            }
        }

        // User clicks on a book
        composeTestRule.onNodeWithText("Moby Dick")
            .performClick()

        // ReadingScreen should be displayed
        composeTestRule.onNodeWithTag("ReadingScreen")
            .assertExists()
            .assertIsDisplayed()
    }

    /**
     * Test: Clicking add book button should navigate to DownloadBookScreen
     */
    @Test
    fun homeScreen_clickingAddBookButton_navigatesToDownloadBookScreen() {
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

        // User clicks the add book button
        composeTestRule.onNodeWithTag("AddBookButton")
            .assertExists()
            .performClick()

        // DownloadBookScreen should be displayed (indicated by DownloadHeaderRow)
        composeTestRule.onNodeWithTag("DownloadHeaderRow")
            .assertExists()
            .assertIsDisplayed()
    }
}