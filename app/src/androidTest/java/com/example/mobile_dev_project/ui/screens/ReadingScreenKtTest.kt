//package com.example.mobile_dev_project.ui.screens
//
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
//class ReadingScreenKtTest {
//    @get: Rule
//    val composeTestRule = createComposeRule()
//
//    @Test
//    fun textsAreDisplayed() {
//        composeTestRule.setContent {
//            ReadingScreen(onNavigate = {})  // composable under test
//        }
//        composeTestRule.onNodeWithTag("text1")
//            .assertExists().assertIsDisplayed()
//            .assertTextEquals("Lorem ipsum dolor sit amet. \nSed autem fugiat et repudiandae quia est \nlaudantium atque cum tempore tenetur At \nnatus voluptatem. \nCum magni amet ut itaque quia qui voluptatem quisquam \na asperiores aliquid qui eveniet fugit. \n");
//
//        composeTestRule.onNodeWithTag("text2")
//            // used https://developer.android.com/develop/ui/compose/navigation as an example for this test
//            .performScrollTo()
//            .assertExists().assertIsDisplayed()
//            .assertTextEquals("Et deserunt debitis eum dolor \nnon maxime iusto aut optio nisi est \nvoluptates similique. Sed porro doloremque \nsit nihil voluptate est quos fugit \nqui porro distinctio eum deleniti quae.");
//
//
//    }
//
//    @Test
//    fun exitButton_navigatesToSearchScreen() {
//        composeTestRule.setContent {
//            val navController = rememberNavController()
//            NavHost(navController, startDestination = "reading") {
//                composable("reading") {
//                    ReadingScreen(onNavigate = { route -> navController.navigate(route) })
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
//}