package com.example.mobile_dev_project.ui.screens

import android.util.Log
import androidx.compose.foundation.layout.Box
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsDisplayed
import androidx.navigation.NavType
import androidx.navigation.navArgument
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.mobile_dev_project.data.Book
import com.example.mobile_dev_project.data.BookViewModel
import com.example.mobile_dev_project.data.Chapter
import com.example.mobile_dev_project.data.SearchViewModel
import com.example.mobile_dev_project.ui.theme.MobileDevProjectTheme
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.junit.Before
import org.junit.Rule
import org.junit.Test

/**
 * UI tests for SearchScreen
 */
class SearchScreenKtTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    // Mock ViewModel
    private lateinit var mockBookViewModel: BookViewModel

    @Before
    fun setup() {
        // Create mock BookViewModel
        mockBookViewModel = mockk<BookViewModel>(relaxed = true)
        val booksFlow = MutableStateFlow<List<Book>>(emptyList()).asStateFlow()
        every { mockBookViewModel.allBooks } returns booksFlow
    }

    /**
     * Sets up the SearchScreen composable for testing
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
    private fun setSearchScreen() {
        composeTestRule.setContent {
            MobileDevProjectTheme {
                SearchScreen(
                    chapter = dummyChapter,
                    chapters = dummyChapters,
                    searchViewModel = mockSearchViewModel,
                    onNavigate = { }
                )
            }
        }
    }

    /**
     * Test: SearchScreen components should be displayed
     */
    @Test
    fun searchScreen_components_areDisplayed() {
        setSearchScreen()

        // Search surface should be visible
        composeTestRule.onNodeWithTag("SearchSurface")
            .assertExists()
            .assertIsDisplayed()

        // Search column should be visible
        composeTestRule.onNodeWithTag("SearchColumn")
            .assertExists()
            .assertIsDisplayed()

        // Search main content should be visible
        composeTestRule.onNodeWithTag("SearchMainContent")
            .assertExists()
            .assertIsDisplayed()

        // Search footer should be visible
        composeTestRule.onNodeWithTag("SearchFooter")
            .assertExists()
            .assertIsDisplayed()
    }

    /**
     * Test: Custom text field should be displayed
     */
    @Test
    fun searchScreen_customTextField_isDisplayed() {
        setSearchScreen()

        // Custom text field should be visible
        composeTestRule.onNodeWithTag("search_input")
            .assertExists()
            .assertIsDisplayed()
    }

    /**
     * Test: SearchScreen header should be displayed with all icons
     */
    @Test
    fun searchScreen_headerWithIcons_isDisplayed() {
        setSearchScreen()

        // Header row should be visible
        composeTestRule.onNodeWithTag("SearchHeaderRow")
            .assertExists()
            .assertIsDisplayed()

        // Search icon should be visible
        val searchIcon = composeTestRule.onNodeWithContentDescription("magnifying glass search icon")
        searchIcon.assertExists()
        searchIcon.assertIsDisplayed()

        // Fullscreen icon should be visible
        val fullscreenIcon = composeTestRule.onNodeWithContentDescription("fullscreen icon")
        fullscreenIcon.assertExists()
        fullscreenIcon.assertIsDisplayed()

        // Hamburger menu icon should be visible
        val hamburgerMenuIcon = composeTestRule.onNodeWithContentDescription("hamburger menu icon")
        hamburgerMenuIcon.assertExists()
        hamburgerMenuIcon.assertIsDisplayed()
    }

    /**
     * Test: Clicking hamburger menu icon should navigate to TableOfContentsScreen
     */
    @Test
    fun searchScreen_hamburgerMenuIcon_navigatesToTableOfContents() {
        composeTestRule.setContent {
            MobileDevProjectTheme {
                val navController = rememberNavController()
                NavHost(navController, startDestination = "search") {
                    composable("search") {
                        SearchScreen(
                            chapter = dummyChapter,
                            chapters = dummyChapters,
                            searchViewModel = mockSearchViewModel,
                            onNavigate = { route -> navController.navigate(route) })
                    }
                    composable("table_of_contents/{bookId}") { backStackEntry ->
                        val bookId = backStackEntry.arguments?.getString("bookId")?.toIntOrNull() ?: 1
                        TableOfContentsScreen(
                            bookId = bookId,
                            viewModel = mockBookViewModel,
                            onNavigate = {}
                        )
                    }
                }
            }
        }

        // User clicks the hamburger menu icon
        composeTestRule.onNodeWithContentDescription("hamburger menu icon")
            .assertExists()
            .assertIsDisplayed()
            .performClick()

        // TableOfContentsScreen should be displayed (indicated by home icon)
        composeTestRule.onNodeWithContentDescription("home icon")
            .assertExists()
            .assertIsDisplayed()
    }

    /**
     * Test: Clicking fullscreen icon should navigate to ReadingScreen
     */
    @Test
    fun searchScreen_fullscreenIcon_navigatesToReadingScreen() {
        composeTestRule.setContent {
            MobileDevProjectTheme {
                val navController = rememberNavController()
                NavHost(navController, startDestination = "search") {
                    composable("search") {
                        SearchScreen(
                            chapter = dummyChapter,
                            chapters = dummyChapters,
                            searchViewModel = mockSearchViewModel,onNavigate = { route -> navController.navigate(route) })
                    }
                    composable("reading/{bookId}") { backStackEntry ->
                        // Simple fake ReadingScreen for testing navigation
                        // In actual implementation, this would need a bookDir parameter
                        androidx.compose.material3.Text(
                            text = "ReadingScreen",
                            modifier = androidx.compose.ui.Modifier.testTag("ReadingScreenTag")
                        )
                    }
                }
            }
        }

        // User clicks the fullscreen icon
        composeTestRule.onNodeWithContentDescription("fullscreen icon")
            .assertExists()
            .assertIsDisplayed()
            .performClick()

        // ReadingScreen should be displayed
        composeTestRule.onNodeWithTag("ReadingScreenTag")
            .assertExists()
            .assertIsDisplayed()
    }

    @Test
    fun searchScreen_searchResults_Displayed() {
        // Setup view model to have one search result
        val fakeResults = listOf(
            com.example.mobile_dev_project.data.SearchResult(
                chapterId = 1,
                snippet = "test snippet",
                matchIndex = 0
            )
        )

        every { mockSearchViewModel.searchResults } returns
                MutableStateFlow(fakeResults).asStateFlow()

        setSearchScreen()

        // Input text and perform click on search icon
        composeTestRule.onNodeWithTag("search_input")
            .assertExists()
            .performTextInput("test")

        composeTestRule.onNodeWithContentDescription("search icon")
            .assertExists()
            .performClick()

        // Verify the search results are displayed
        composeTestRule.onNodeWithTag("search_results")
            .assertExists()
            .assertIsDisplayed()
    }

    @Test
    fun searchScreen_navigateToReadingScreen(){
        val fakeResults = listOf(
            com.example.mobile_dev_project.data.SearchResult(
                chapterId = 1,
                snippet = "This is a test snippet",
                matchIndex = 0
            )
        )

        every { mockSearchViewModel.searchResults } returns
                MutableStateFlow(fakeResults).asStateFlow()

        // Setup content with navhost to reading screen
        composeTestRule.setContent {
            MobileDevProjectTheme {
                val navController = rememberNavController()

                NavHost(
                    navController = navController,
                    startDestination = "search"
                ) {
                    composable("search") {
                        SearchScreen(
                            chapter = dummyChapter,
                            chapters = dummyChapters,
                            searchViewModel = mockSearchViewModel,
                            onNavigate = { route ->
                                navController.navigate(route) }
                        )
                    }

                    composable(route="reading_search/{chapterId}/{matchIndex}", ) {
                        Box(modifier = Modifier.testTag("ReadingScreen"))
                    }
                }
            }
        }

        // Test that search result appears and click on it
        composeTestRule.onNodeWithText("This is a test snippet", substring = true)
            .assertExists()
            .assertIsDisplayed()

        composeTestRule.onNodeWithText("This is a test snippet", substring = true)
            .performClick()

        // Verify that it navigated to ReadingScreen
        composeTestRule.onNodeWithTag("ReadingScreen")
            .assertExists()
    }

}