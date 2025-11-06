//package com.example.mobile_dev_project.ui.screens
//
//import androidx.annotation.RequiresPermission
//import androidx.compose.ui.test.assertIsDisplayed
//import androidx.compose.ui.test.assertTextEquals
//import androidx.compose.ui.test.junit4.createComposeRule
//import androidx.compose.ui.test.onNodeWithContentDescription
//import androidx.compose.ui.test.onNodeWithTag
//import androidx.compose.ui.test.onNodeWithText
//import androidx.compose.ui.test.performClick
//import androidx.navigation.compose.NavHost
//import androidx.navigation.compose.composable
//import androidx.navigation.compose.rememberNavController
//import com.example.mobile_dev_project.data.BookViewModel
//import com.example.mobile_dev_project.ui.theme.MobileDevProjectTheme
//import org.junit.Before
//import org.junit.Rule
//import org.junit.Test
//
//class SearchScreenKtTest {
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
//            NavHost(navController, startDestination = "search") {
//                composable("search") {
//                    SearchScreen(onNavigate = { route -> navController.navigate(route) })
//                }
//                composable("reading") {
//                    ReadingScreen(onNavigate = {})
//                }
//                composable("table_of_contents") {
//                    TableOfContentsScreen(onNavigate = {})
//                }
//            }
//        }
//    }
//
//    @Test
//    fun searchScreenComponents_isDisplayed() {
//        composeTestRule.onNodeWithTag("SearchSurface").assertExists().assertIsDisplayed()
//        composeTestRule.onNodeWithTag("SearchColumn").assertExists().assertIsDisplayed()
//
//        composeTestRule.onNodeWithTag("SearchMainContent").assertExists().assertIsDisplayed()
//
//        // the example text will be replaced in milestone 2
//        val exampleText1 = composeTestRule.onNodeWithTag("ExampleText1")
//        exampleText1.assertExists().assertIsDisplayed()
//        exampleText1.assertTextEquals("Lorem ipsum dolor sit amet. \nSed autem fugiat et repudiandae quia est \nlaudantium atque cum tempore tenetur At \nnatus voluptatem. \nCum magni amet ut itaque quia qui voluptatem quisquam \na asperiores aliquid qui eveniet fugit. \n")
//
//        val exampleText2 = composeTestRule.onNodeWithTag("ExampleText2")
//        exampleText2.assertExists() // it is not displayed unless the user scrolls
//        exampleText2.assertTextEquals("Et deserunt debitis eum dolor \nnon maxime iusto aut optio nisi est \nvoluptates similique. Sed porro doloremque \nsit nihil voluptate est quos fugit \nqui porro distinctio eum deleniti quae.")
//
//
//        composeTestRule.onNodeWithTag("SearchFooter").assertExists().assertIsDisplayed()
//    }
//
//
//    @Test
//    fun customTextField() {
//        composeTestRule.onNodeWithTag("CustomTextField").assertExists().assertIsDisplayed()
//    }
//
//    @Test
//    fun searchScreenHeader() {
//        composeTestRule.onNodeWithTag("SearchHeaderRow").assertExists().assertIsDisplayed()
//
//        val searchIcon = composeTestRule.onNodeWithContentDescription("magnifying glass search icon")
//        searchIcon.assertExists().assertIsDisplayed()
//
//        val fullscreenIcon =  composeTestRule.onNodeWithContentDescription("fullscreen icon")
//        fullscreenIcon.assertExists().assertIsDisplayed()
//
//        val hamburgerMenuIcon = composeTestRule.onNodeWithContentDescription("hamburger meun icon")
//        hamburgerMenuIcon.assertExists().assertIsDisplayed()
//    }
//
//    @Test
//    fun tableOfContentsIcon_NavigateTableOfContents(){
//        composeTestRule.onNodeWithContentDescription("hamburger meun icon")
//            .assertExists().assertIsDisplayed()
//            .performClick()
//        composeTestRule.onNodeWithContentDescription("home icon")
//            .assertExists().assertIsDisplayed()
//
//    }
//
//    @Test
//    fun fullscreenIcon_NavigateReading(){
//        composeTestRule.onNodeWithContentDescription("fullscreen icon")
//            .assertExists().assertIsDisplayed()
//            .performClick()
//        composeTestRule.onNodeWithText("Book Name: Chapter #")
//            .assertExists().assertIsDisplayed()
//
//    }
//}