package com.example.mobile_dev_project.data

import TTSRepositoryTest
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import org.junit.Rule
import org.junit.Test

class TtsUiTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun playButton_changes_state_to_playing() {
        val repo = TTSRepositoryTest()
        val vm = TtsViewModel(repo)

        composeRule.setContent { TtsTestScreen(vm) }

        composeRule.onNodeWithTag("playButton").performClick()

        assert(vm.state.value is TtsState.Playing)
    }

    @Test
    fun pauseButton_changes_state_to_paused() {
        val repo = TTSRepositoryTest()
        val vm = TtsViewModel(repo)

        composeRule.setContent { TtsTestScreen(vm) }

        composeRule.onNodeWithTag("pauseButton").performClick()

        assert(vm.state.value is TtsState.Paused)
    }

    @Test
    fun stopButton_changes_state_to_idle() {
        val repo = TTSRepositoryTest()
        val vm = TtsViewModel(repo)

        composeRule.setContent { TtsTestScreen(vm) }

        composeRule.onNodeWithTag("stopButton").performClick()

        assert(vm.state.value is TtsState.Idle)
    }

    @Test
    fun rateSlider_updates_rate() {
        val repo = TTSRepositoryTest()
        val vm = TtsViewModel(repo)

        composeRule.setContent { TtsTestScreen(vm) }

        composeRule.onNodeWithTag("rateSlider")
            .performTouchInput { swipeRight() }

        assert(vm.rate.value > 1.0f)
    }

    @Test
    fun pitchSlider_updates_pitch() {
        val repo = TTSRepositoryTest()
        val vm = TtsViewModel(repo)

        composeRule.setContent { TtsTestScreen(vm) }

        composeRule.onNodeWithTag("pitchSlider")
            .performTouchInput { swipeRight() }

        assert(vm.pitch.value > 1.0f)
    }
}
