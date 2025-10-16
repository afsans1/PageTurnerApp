package com.example.mobile_dev_project.ui.screens

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import org.junit.Rule
import org.junit.Test


class ReadingScreenKtTest {
    @get: Rule
    val composeTestRule = createComposeRule()

    @Test
    fun texts_areDisplayed() {
        composeTestRule.setContent {
            ReadingScreen(onNavigate = {})  // composable under test
        }
        composeTestRule.onNodeWithTag("text1")
            .assertExists().assertIsDisplayed()
            .assertTextEquals("Lorem ipsum dolor sit amet. \nSed autem fugiat et repudiandae quia est \nlaudantium atque cum tempore tenetur At \nnatus voluptatem. \nCum magni amet ut itaque quia qui voluptatem quisquam \na asperiores aliquid qui eveniet fugit. \n");

        composeTestRule.onNodeWithTag("text2")
            // used https://developer.android.com/develop/ui/compose/navigation as an example for this test
            .performScrollTo()
            .assertExists().assertIsDisplayed()
            .assertTextEquals("Et deserunt debitis eum dolor \nnon maxime iusto aut optio nisi est \nvoluptates similique. Sed porro doloremque \nsit nihil voluptate est quos fugit \nqui porro distinctio eum deleniti quae.");
    }

//    @Test
//    fun texts_areDisplayed() {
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
//    }

}