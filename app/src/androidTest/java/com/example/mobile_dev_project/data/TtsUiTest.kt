package com.example.mobile_dev_project.data

import android.content.Context
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.core.app.ApplicationProvider
import org.junit.Rule
import org.junit.Test

class TtsUiTest {

    @get:Rule
    val composeRule = createComposeRule()

    private fun createViewModel(): TtsViewModel {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = TTSRepository(context)
        return TtsViewModel(repo)
    }

    @Test
    fun playButton_changes_state_to_playing() {
        val vm = createViewModel()

        composeRule.setContent {
            TtsTestScreen(vm)
        }

        //make sure there is some text prepared so play() actually does something
        composeRule.runOnIdle {
            vm.prepare("Hello from test")
        }

        composeRule.onNodeWithTag("playButton").performClick()

        composeRule.runOnIdle {
            assert(vm.state.value is TtsState.Playing)
        }
    }




}
