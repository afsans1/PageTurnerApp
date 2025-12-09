package com.example.mobile_dev_project.data

sealed class TtsState {
    object Idle : TtsState()
    object Ready : TtsState()
    object Preparing : TtsState()
    object Playing : TtsState()
    object Paused : TtsState()
    object Ended : TtsState()
    data class Error(val message: String) : TtsState()
}
