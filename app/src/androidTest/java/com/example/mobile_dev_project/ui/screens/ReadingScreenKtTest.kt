package com.example.mobile_dev_project.ui.screens

import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.mobile_dev_project.data.Chapter
import com.example.mobile_dev_project.data.ChapterRepository
import com.example.mobile_dev_project.ui.theme.MobileDevProjectTheme
import io.mockk.mockk
import org.junit.Rule
import org.junit.Test
import java.io.File

/**
 * UI tests for ReadingScreen
 */
class ReadingScreenKtTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    /**
     * Test: ReadingScreen should be displayed when there are no chapters
     */
    @Test
    fun readingScreen_noChapters_displaysEmptyState() {
        // Create a chapter file that doesn't exist (to simulate no chapters)
        val chapterFile = File("/test/path/nonexistent/chapter.html")
        val chapter = Chapter(
            chapterId = 1,
            bookId = 1,
            title = "Chapter 1",
            order = 1,
            url = chapterFile.absolutePath
        )
        val mockChapterRepository = mockk<ChapterRepository>(relaxed = true)

        composeTestRule.setContent {
            MobileDevProjectTheme {
                ReadingScreen(
                    chapterFile = chapterFile,
                    chapter = chapter,
                    chapterRepository = mockChapterRepository,
                    onNavigate = {}
                )
            }
        }

        // ReadingScreen should be displayed (shows "No chapters found" message)
        composeTestRule.onNodeWithTag("ReadingScreen")
            .assertExists()
            .assertIsDisplayed()

        // Exit button should be visible
        composeTestRule.onNodeWithContentDescription("magnifying glass search icon")
            .assertExists()
            .assertIsDisplayed()
            .performClick()

    }

    /**
     * Test: Clicking exit button in empty state should navigate to HomeScreen
     */
    @Test
    fun readingScreen_exitButtonEmptyState_navigatesToHomeScreen() {
        // Create a chapter file that doesn't exist (to simulate no chapters)
        val chapterFile = File("/test/path/nonexistent/chapter.html")
        val chapter = Chapter(
            chapterId = 1,
            bookId = 1,
            title = "Chapter 1",
            order = 1,
            url = chapterFile.absolutePath
        )
        val mockChapterRepository = mockk<ChapterRepository>(relaxed = true)
        
        composeTestRule.setContent {
            MobileDevProjectTheme {
                val navController = rememberNavController()
                NavHost(navController, startDestination = "reading") {
                    composable("reading") {
                        ReadingScreen(
                            chapterFile = chapterFile,
                            chapter = chapter,
                            chapterRepository = mockChapterRepository,
                            onNavigate = { route -> navController.navigate(route) }
                        )
                    }
                    composable("home") {
                        // Simple fake HomeScreen for testing navigation
                        Text(
                            text = "HomeScreen",
                            modifier = Modifier.testTag("HomeScreenTag")
                        )
                    }
                }
            }
        }

        // User clicks the exit button (in empty state)
        composeTestRule.onNodeWithTag("exitButton")
            .assertExists()
            .assertIsDisplayed()
            .performClick()

        // HomeScreen should be displayed
        composeTestRule.onNodeWithTag("HomeScreenTag")
            .assertExists()
            .assertIsDisplayed()
    }

    /**
     * Test: Clicking exit button in reading mode (with chapters) should navigate to SearchScreen
     * Note: In reading mode with chapters, the header exit button navigates to SearchScreen.
     */
    @Test
    fun readingScreen_exitButtonReadingMode_navigatesToSearchScreen() {
        // test directory structure with a mock chapter file
        // This allows us to test the header exit button behavior (when chapters exist)
        val testDir = File.createTempFile("test_book", null)
        testDir.delete()
        testDir.mkdirs()
        val chaptersDir = File(testDir, "chapters")
        chaptersDir.mkdirs()
        val chapterFile = File(chaptersDir, "chapter1.html")
        chapterFile.writeText("<html><body>Test chapter</body></html>")
        
        val chapter = Chapter(
            chapterId = 1,
            bookId = 1,
            title = "Chapter 1",
            order = 1,
            url = chapterFile.absolutePath
        )
        val mockChapterRepository = mockk<ChapterRepository>(relaxed = true)
        
        try {
            composeTestRule.setContent {
                MobileDevProjectTheme {
                    val navController = rememberNavController()
                    NavHost(navController, startDestination = "reading") {
                        composable("reading") {
                            ReadingScreen(
                                chapterFile = chapterFile,
                                chapter = chapter,
                                chapterRepository = mockChapterRepository,
                                onNavigate = { route -> navController.navigate(route) }
                            )
                        }
                        composable("search") {
                            SearchScreen(
                                chapter = chapter,
                                chapters = listOf(chapter),
                                searchViewModel = mockk(relaxed = true),
                                onNavigate = {}
                            )
                        }

                    }
                }
            }

            // User clicks the exit button (in header when chapters exist)
            composeTestRule.onNodeWithTag("exitButton")
                .assertExists()
                .assertIsDisplayed()
                .performClick()

            // SearchScreen should be displayed (indicated by SearchFooter)
            composeTestRule.onNodeWithTag("SearchFooter")
                .assertExists()
                .assertIsDisplayed()
        } finally {
            // Clean up test files
            chapterFile.delete()
            chaptersDir.delete()
            testDir.delete()
        }
    }
}