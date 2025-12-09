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

    /**
     * Creates a real TtsViewModel using the real repository.
     * We use ApplicationProvider so the ViewModel can access context safely in tests.
     * https://developer.android.com/reference/androidx/test/core/app/ApplicationProvider
     */
    private fun createViewModel(): TtsViewModel {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = TTSRepository(context)
        return TtsViewModel(repo)
    }


    /**
     * Test: Clicking the "Play" button changes the state to Playing.
     */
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

    /**
     * Test: Clicking "Pause" sets state to Paused (only valid if already playing).
     */
    @Test
    fun pauseButton_changes_state_to_paused() {
        val vm = createViewModel()

        composeRule.setContent {
            TtsTestScreen(vm)
        }

        composeRule.runOnIdle {
            vm.prepare("Hello from test")
            vm.play()
        }

        composeRule.onNodeWithTag("pauseButton").performClick()

        composeRule.runOnIdle {
            assert(vm.state.value is TtsState.Paused)
        }
    }

    /**
     * Test: Clicking "Stop" sets state to Idle.
     * We must already be playing for stop() to change anything.
     */
    @Test
    fun stopButton_changes_state_to_idle() {
        val vm = createViewModel()

        composeRule.setContent {
            TtsTestScreen(vm)
        }

        composeRule.runOnIdle {
            vm.prepare ("Hello from test")
            vm.play()
        }

        composeRule.onNodeWithTag("stopButton").performClick()

        composeRule.runOnIdle {
            assert(vm.state.value is TtsState.Idle)
        }
    }




}
