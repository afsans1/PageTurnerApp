package com.example.mobile_dev_project.ui.screens

import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.mobile_dev_project.ui.theme.MobileDevProjectTheme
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
     * Test: ReadingScreen should be displayed when bookDir has no chapters
     */
    @Test
    fun readingScreen_noChapters_displaysEmptyState() {
        // A book directory with no chapters
        val emptyBookDir = File("/test/path/empty")

        // When: ReadingScreen is set up
        composeTestRule.setContent {
            MobileDevProjectTheme {
                ReadingScreen(bookDir = emptyBookDir, onNavigate = {})
            }
        }

        // Then: ReadingScreen should be displayed (shows "No chapters found" message)
        composeTestRule.onNodeWithTag("ReadingScreen")
            .assertExists()
            .assertIsDisplayed()

        // And: Exit button should be visible
        composeTestRule.onNodeWithTag("exitButton")
            .assertExists()
            .assertIsDisplayed()

        // And: "No chapters found" message should be visible
        composeTestRule.onNodeWithText("No chapters found. Exit back to Home.")
            .assertExists()
            .assertIsDisplayed()
    }

    /**
     * Test: Clicking exit button in empty state should navigate to HomeScreen
     */
    @Test
    fun readingScreen_exitButtonEmptyState_navigatesToHomeScreen() {
        // ReadingScreen with empty state is set up with navigation
        val emptyBookDir = File("/test/path/empty")
        
        composeTestRule.setContent {
            MobileDevProjectTheme {
                val navController = rememberNavController()
                NavHost(navController, startDestination = "reading") {
                    composable("reading") {
                        ReadingScreen(
                            bookDir = emptyBookDir,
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

        // When: User clicks the exit button (in empty state)
        composeTestRule.onNodeWithTag("exitButton")
            .assertExists()
            .assertIsDisplayed()
            .performClick()

        // Then: HomeScreen should be displayed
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
        val testDir = java.io.File.createTempFile("test_book", null)
        testDir.delete()
        testDir.mkdirs()
        val chaptersDir = java.io.File(testDir, "chapters")
        chaptersDir.mkdirs()
        val chapterFile = java.io.File(chaptersDir, "chapter1.html")
        chapterFile.writeText("<html><body>Test chapter</body></html>")
        
        try {
            composeTestRule.setContent {
                MobileDevProjectTheme {
                    val navController = rememberNavController()
                    NavHost(navController, startDestination = "reading") {
                        composable("reading") {
                            ReadingScreen(
                                bookDir = testDir,
                                onNavigate = { route -> navController.navigate(route) }
                            )
                        }
                        composable("search") {
                            SearchScreen(onNavigate = {})
                        }
                    }
                }
            }

            // When: User clicks the exit button (in header when chapters exist)
            composeTestRule.onNodeWithTag("exitButton")
                .assertExists()
                .assertIsDisplayed()
                .performClick()

            // Then: SearchScreen should be displayed (indicated by SearchFooter)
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