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

/**
 * UI tests for DownloadBookScreen following Android codelabs best practices:
 * - https://developer.android.com/codelabs/basic-android-kotlin-compose-test-viewmodel
 * - https://developer.android.com/codelabs/basic-android-kotlin-compose-coroutines-android-studio
 * 
 * Using MockK for mocking ViewModels
 */
class DownloadBookScreenKtTest {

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
     * Sets up the DownloadBookScreen composable for testing
     */
    private fun setDownloadBookScreen() {
        composeTestRule.setContent {
            MobileDevProjectTheme {
                val navController = rememberNavController()
                NavHost(navController, startDestination = "download_book") {
                    composable("download_book") {
                        DownloadBookScreen(
                            bookViewModel = mockBookViewModel,
                            onNavigate = { route -> navController.navigate(route) },
                            downloadViewModel = mockDownloadViewModel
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
    }

    /**
     * Test: Download surface, column, and exit button should be displayed
     */
    @Test
    fun downloadBookScreen_surfaceColumnExit_areDisplayed() {
        // Given: DownloadBookScreen is set up
        setDownloadBookScreen()

        // Then: Download surface should be visible
        composeTestRule.onNodeWithTag("DownloadSurface")
            .assertExists()
            .assertIsDisplayed()
        
        // And: Download column should be visible
        composeTestRule.onNodeWithTag("DownloadColumn")
            .assertExists()
            .assertIsDisplayed()

        // And: Exit button should be visible
        composeTestRule.onNodeWithTag("exitButton")
            .assertExists()
            .assertIsDisplayed()
    }

    /**
     * Test: Header section should be displayed with correct content
     */
    @Test
    fun downloadBookScreen_headerSection_isDisplayed() {
        // Given: DownloadBookScreen is set up
        setDownloadBookScreen()

        // Then: Header row should be visible
        composeTestRule.onNodeWithTag("DownloadHeaderRow")
            .assertExists()
            .assertIsDisplayed()

        // And: Header text should be visible with correct text
        val headerText = composeTestRule.onNodeWithTag("DownloadHeaderText")
        headerText.assertExists()
        headerText.assertIsDisplayed()
        headerText.assertTextEquals("Page Turner App")

        // And: Header image should be visible
        composeTestRule.onNodeWithTag("DownloadHeaderImage")
            .assertExists()
            .assertIsDisplayed()
    }

    /**
     * Test: Book URL input should be displayed
     */
    @Test
    fun downloadBookScreen_bookUrlInput_isDisplayed() {
        // Given: DownloadBookScreen is set up
        setDownloadBookScreen()

        // Then: URL instruction text should be visible
        val urlText = composeTestRule.onNodeWithText("Enter a url for a HTML-formatted book:")
        urlText.assertExists()
        urlText.assertIsDisplayed()
        urlText.assertTextEquals("Enter a url for a HTML-formatted book:")

        // And: URL text field should be visible
        composeTestRule.onNodeWithTag("UrlTextField")
            .assertExists()
            .assertIsDisplayed()
    }

    /**
     * Test: Output log should be displayed
     */
    @Test
    fun downloadBookScreen_outputLog_isDisplayed() {
        // Given: DownloadBookScreen is set up
        setDownloadBookScreen()

        // Then: Output log surface should be visible
        composeTestRule.onNodeWithTag("OutputLogSurface")
            .assertExists()
            .assertIsDisplayed()

        // And: Output log text should be visible
        val outputText = composeTestRule.onNodeWithText("Output Log")
        outputText.assertExists()
        outputText.assertIsDisplayed()
        outputText.assertTextEquals("Output Log")
    }

    /**
     * Test: Clicking exit button should navigate to HomeScreen
     */
    @Test
    fun downloadBookScreen_exitButtonPressed_navigatesToHomePage() {
        // Given: DownloadBookScreen is set up
        setDownloadBookScreen()

        // When: User clicks the exit button
        composeTestRule.onNodeWithTag("exitButton")
            .assertExists()
            .assertIsDisplayed()
            .performClick()

        // Then: HomeScreen should be displayed (indicated by "Add Book" button)
        composeTestRule.onNodeWithText("Add Book")
            .assertExists()
            .assertIsDisplayed()
    }
}