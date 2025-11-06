//package com.example.mobile_dev_project.ui.screens
//
//import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
//import androidx.compose.ui.test.assertIsDisplayed
//import androidx.compose.ui.test.assertTextEquals
//import androidx.compose.ui.test.junit4.createComposeRule
//import androidx.compose.ui.test.onNodeWithTag
//import androidx.compose.ui.test.onNodeWithText
//import androidx.compose.ui.test.performClick
//import androidx.compose.ui.test.performScrollTo
//import androidx.navigation.compose.NavHost
//import androidx.navigation.compose.composable
//import androidx.navigation.compose.rememberNavController
//import org.junit.Rule
//import org.junit.Test
//
//
//class TableOfContentsScreenKtTest {
//    @get: Rule
//    val composeTestRule = createComposeRule()
//
//    @Test
//    fun chapterRowIsDisplayed() {
//        composeTestRule.setContent {
//            TableOfContentsScreen(onNavigate = {})  // composable under test
//        }
//        val chapters: List<String> = listOf("Chapter 1", "Chapter 2", "Chapter 3", "Chapter 4", "Chapter 5", "Chapter 6", "Chapter 7")
//        chapters.forEachIndexed { index, chapter ->
//            //found the useUnmergedTree by the error kotlin gave me and used the example here:
//            //https://developer.android.com/develop/ui/compose/accessibility/semantics
//            composeTestRule.onNodeWithTag("chapterRow$index", useUnmergedTree = true)
//                .assertExists().assertIsDisplayed()
//
//            composeTestRule.onNodeWithTag("Chapter$index", useUnmergedTree = true)
//                .assertExists()
//                .assertTextEquals(chapter);
//
//            val exitButton = composeTestRule.onNodeWithTag("goToButton$index",useUnmergedTree = true)
//            exitButton
//                .assertExists()
//                .assertIsDisplayed()
//            exitButton.performClick()
//        }
//    }
//    @Test
//    fun exitButton_navigatesToSearchScreen() {
//        composeTestRule.setContent {
//            val navController = rememberNavController()
//            NavHost(navController, startDestination = "table_of_contents") {
//                composable("table_of_contents") {
//                    TableOfContentsScreen(onNavigate = { route -> navController.navigate(route) })
//                }
//                composable("search") {
//                    SearchScreen(onNavigate = {})
//                }
//            }
//        }
//        composeTestRule.onNodeWithTag("exitButton")
//            .assertExists().assertIsDisplayed()
//            .performClick()
//        composeTestRule.onNodeWithTag("SearchFooter")
//            .assertExists().assertIsDisplayed()
//            .assertIsDisplayed()
//    }
//
//
//    @Test
//    fun homeButton_navigatesToHomeScreen() {
//        composeTestRule.setContent {
//            val navController = rememberNavController()
//            NavHost(navController, startDestination = "table_of_contents") {
//                composable("table_of_contents") {
//                    TableOfContentsScreen(onNavigate = { route -> navController.navigate(route) })
//                }
//                composable("home") {
//                    HomeScreen(
//                        onNavigate = {},
//                        widthSizeClass = WindowWidthSizeClass.Compact
//                    )
//                }
//            }
//        }
//        composeTestRule.onNodeWithTag("homeButton")
//            .assertExists().assertIsDisplayed()
//            .performClick()
//        composeTestRule.onNodeWithText("Page Turner App")
//            .assertExists().assertIsDisplayed()
//            .assertIsDisplayed()
//    }
//}