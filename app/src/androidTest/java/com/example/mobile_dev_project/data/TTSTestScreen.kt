package com.example.mobile_dev_project.data

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun TtsTestScreen(vm: TtsViewModel = viewModel()) {

    val state by vm.state.collectAsState()
    val rate by vm.rate.collectAsState()
    val pitch by vm.pitch.collectAsState()

    Column(modifier = Modifier.padding(16.dp)) {
        // Display current TTS state (Idle / Playing / Paused)
        Text(
            text = "State: $state",
            modifier = Modifier.testTag("stateText")
        )

        // Play button triggers TTS playback
        Button(
            onClick = { vm.play() },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("playButton")
        ) { Text("Play") }

        // Pause button pauses TTS playback
        Button(
            onClick = { vm.pause() },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("pauseButton")
        ) { Text("Pause") }


        // Stop button resets state and stops playback
        Button(
            onClick = { vm.stop() },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("stopButton")
        ) { Text("Stop") }


    }
}
