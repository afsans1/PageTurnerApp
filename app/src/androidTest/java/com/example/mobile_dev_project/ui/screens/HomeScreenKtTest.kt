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

/**
 * UI tests for HomeScreen following Android codelabs best practices:
 * - https://developer.android.com/codelabs/basic-android-kotlin-compose-test-viewmodel
 * - https://developer.android.com/codelabs/basic-android-kotlin-compose-coroutines-android-studio
 * 
 * Using MockK for mocking ViewModels - designed for Kotlin and can mock final classes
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
     * Following patterns from Android codelabs
     */
    private fun createMockBookViewModel(): BookViewModel {
        val mockViewModel = mockk<BookViewModel>(relaxed = true)
        
        val booksFlow = MutableStateFlow(sampleBooks).asStateFlow()
        every { mockViewModel.allBooks } returns booksFlow
        
        return mockViewModel
    }

    /**
     * Creates a mock DownloadViewModel with idle status
     * Following patterns from Android codelabs
     */
    private fun createMockDownloadViewModel(): DownloadViewModel {
        val mockViewModel = mockk<DownloadViewModel>(relaxed = true)
        val downloadStatusFlow = MutableStateFlow<DownloadStatus>(DownloadStatus.Idle).asStateFlow()
        every { mockViewModel.downloadStatus } returns downloadStatusFlow
        return mockViewModel
    }

    /**
     * Sets up the HomeScreen composable for testing
     * Following the setup pattern from Android codelabs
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
     * Following naming convention: component_action_result
     */
    @Test
    fun homeScreen_appTitleAndLogo_areVisible() {
        // Given: HomeScreen is set up
        setHomeScreen()

        // Then: App title should be visible with correct text
        composeTestRule.onNodeWithTag("AppTitle")
            .assertExists()
            .assertIsDisplayed()
            .assertTextEquals("Page Turner App")

        // And: Logo image should be visible
        composeTestRule.onNodeWithTag("LogoImage")
            .assertExists()
            .assertIsDisplayed()
    }

    /**
     * Test: Bookshelf grid should be displayed
     * Following patterns from Android codelabs
     */
    @Test
    fun homeScreen_bookshelfGrid_isDisplayed() {
        // Given: HomeScreen is set up
        setHomeScreen()

        // Then: Bookshelf grid should be visible
        composeTestRule.onNodeWithTag("BookshelfGrid")
            .assertExists()
            .assertIsDisplayed()
    }

    /**
     * Test: Book row should contain title, image, and last accessed text
     * Following patterns from Android codelabs
     */
    @Test
    fun homeScreen_bookRow_containsTitleImageAndLastAccessedText() {
        // Given: HomeScreen is set up with test books
        setHomeScreen()

        // Then: Book title should be visible
        composeTestRule.onNodeWithText("Moby Dick")
            .assertExists()
            .assertIsDisplayed()

        // And: Book cover image should be visible
        composeTestRule.onAllNodesWithContentDescription("Book Cover")
            .onFirst()
            .assertExists()
            .assertIsDisplayed()

        // And: Last accessed text should be visible
        composeTestRule.onAllNodesWithText("Last Accessed: N/A")
            .onFirst()
            .assertExists()
            .assertIsDisplayed()
    }

    /**
     * Test: Add book button should be visible and clickable
     * Following patterns from Android codelabs
     */
    @Test
    fun homeScreen_addBookButton_isVisibleAndClickable() {
        // Given: HomeScreen is set up
        setHomeScreen()

        // Then: Add book button should be visible and clickable
        composeTestRule.onNodeWithTag("AddBookButton")
            .assertExists()
            .assertIsDisplayed()
            .performClick()
    }

    /**
     * Test: Clicking a book should navigate to ReadingScreen
     * Following navigation testing patterns from Android codelabs
     */
    @Test
    fun homeScreen_clickingBook_navigatesToReadingScreen() {
        // Given: Mock the book lookup - return the test book when getBookById is called
        every { mockBookViewModel.getBookById(1) } returns flowOf(sampleBooks.first())
        
        // And: HomeScreen is set up with navigation
        composeTestRule.setContent {
            val navController = rememberNavController()
            val context = androidx.compose.ui.platform.LocalContext.current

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
                    val bookId = backStackEntry.arguments?.getString("bookId")?.toIntOrNull()
                    if (bookId != null) {
                        val bookState = mockBookViewModel.getBookById(bookId).collectAsState(initial = null)
                        val book = bookState.value
                        if (book != null) {
                            val safeTitle = book.title.replace(" ", "")
                            val bookDir = java.io.File(
                                context.getExternalFilesDir("Download"),
                                "DownloadedFiles/$safeTitle"
                            )
                            ReadingScreen(bookDir = bookDir, onNavigate = { navController.navigate(it) })
                        }
                    }
                }
            }
        }

        // When: User clicks on a book
        composeTestRule.onNodeWithText("Moby Dick")
            .performClick()

        // Then: ReadingScreen should be displayed
        composeTestRule.onNodeWithTag("ReadingScreen")
            .assertExists()
            .assertIsDisplayed()
    }

    /**
     * Test: Clicking add book button should navigate to DownloadBookScreen
     * Following navigation testing patterns from Android codelabs
     */
    @Test
    fun homeScreen_clickingAddBookButton_navigatesToDownloadBookScreen() {
        // Given: HomeScreen is set up with navigation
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

        // When: User clicks the add book button
        composeTestRule.onNodeWithTag("AddBookButton")
            .assertExists()
            .performClick()

        // Then: DownloadBookScreen should be displayed (indicated by DownloadHeaderRow)
        composeTestRule.onNodeWithTag("DownloadHeaderRow")
            .assertExists()
            .assertIsDisplayed()
    }
}