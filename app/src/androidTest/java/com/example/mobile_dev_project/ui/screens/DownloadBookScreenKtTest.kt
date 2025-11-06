//package com.example.mobile_dev_project.ui.screens
//
//import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
//import androidx.compose.ui.test.assertIsDisplayed
//import androidx.compose.ui.test.assertTextEquals
//import androidx.compose.ui.test.junit4.createComposeRule
//import androidx.compose.ui.test.onNodeWithTag
//import androidx.compose.ui.test.onNodeWithText
//import androidx.compose.ui.test.performClick
//import androidx.navigation.compose.NavHost
//import androidx.navigation.compose.composable
//import androidx.navigation.compose.rememberNavController
//import com.example.mobile_dev_project.data.BookViewModel
//import com.example.mobile_dev_project.ui.theme.MobileDevProjectTheme
//import org.junit.Rule
//import org.junit.Test
//import org.junit.Before
//
//
//class DownloadBookScreenKtTest {
//
//    // Get and setup code copied / edited from:
//    // https://gitlab.com/crdavis/testingexamplecode
//    @get:Rule
//    val composeTestRule = createComposeRule()
//
//    //Set up the content before running each test
//    @Before
//    fun setUP() {
//        composeTestRule.setContent {
//            val navController = rememberNavController()
//            val viewModel = BookViewModel()
//            NavHost(navController, startDestination = "download_book") {
//                composable("download_book") {
//                    DownloadBookScreen(viewModel, onNavigate = { route -> navController.navigate(route) })
//                }
//                composable("home") {
//                    HomeScreen(
//                        onNavigate = {},
//                        widthSizeClass = WindowWidthSizeClass.Compact)
//                }
//            }
//        }
//    }
//
//    @Test
//    fun surfaceColumnExit_isDisplayed() {
//        composeTestRule.onNodeWithTag("DownloadSurface").assertExists().assertIsDisplayed()
//        composeTestRule.onNodeWithTag("DownloadColumn").assertExists().assertIsDisplayed()
//
//        composeTestRule.onNodeWithTag("exitButton").assertExists().assertIsDisplayed()
//
//    }
//
//    @Test
//    fun headerSection_isDisplayed() {
//        composeTestRule.onNodeWithTag("DownloadHeaderRow").assertExists().assertIsDisplayed()
//
//        val headerText =  composeTestRule.onNodeWithTag("DownloadHeaderText")
//        headerText.assertExists().assertIsDisplayed()
//        headerText.assertTextEquals("Page Turner App")
//
//        composeTestRule.onNodeWithTag("DownloadHeaderImage").assertExists().assertIsDisplayed()
//    }
//
//    @Test
//    fun bookUrlInput_isDisplayed() {
//        val urlText = composeTestRule.onNodeWithText("Enter a url for a HTML-formatted book:")
//
//        urlText.assertExists().assertIsDisplayed()
//        urlText.assertTextEquals("Enter a url for a HTML-formatted book:")
//
//        composeTestRule.onNodeWithTag("UrlTextField").assertExists().assertIsDisplayed()
//    }
//
//    @Test
//    fun outputLog_isDisplayed() {
//        composeTestRule.onNodeWithTag("OutputLogSurface").assertExists().assertIsDisplayed()
//
//        val outputText =  composeTestRule.onNodeWithText("Output Log")
//        outputText.assertExists().assertIsDisplayed()
//        outputText.assertTextEquals("Output Log")
//    }
//
//
//    @Test
//    fun exitButtonPressed_NavigateHomePage(){
//        composeTestRule.onNodeWithTag("exitButton")
//            .assertExists().assertIsDisplayed()
//            .performClick()
//        composeTestRule.onNodeWithText("Add Book")
//            .assertExists().assertIsDisplayed()
//    }
//}