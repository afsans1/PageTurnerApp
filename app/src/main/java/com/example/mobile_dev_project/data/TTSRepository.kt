package com.example.mobile_dev_project.data

import android.content.Context
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.util.Locale

class TTSRepository(private val context: Context) {

    private val repoScope = CoroutineScope(Dispatchers.Default)

    private val _state = MutableStateFlow<TtsState>(TtsState.Idle)
    val state: StateFlow<TtsState> = _state

    private val _rate = MutableStateFlow(1.0f)
    val rate: StateFlow<Float> = _rate

    private val _pitch = MutableStateFlow(1.0f)
    val pitch: StateFlow<Float> = _pitch

    //highlight offset (for syncing UI)
    private val _highlight = MutableStateFlow(0)
    val highlight: StateFlow<Int> = _highlight

    private var tts: TextToSpeech? = null
    private var initialized = false
    private var textToRead: String = ""
    private var offset = 0

    fun initialize() {
        if (initialized) return

        tts = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                tts?.language = Locale.US
                tts?.setPitch(_pitch.value)
                tts?.setSpeechRate(_rate.value)
                setupProgressListener()

                initialized = true
                repoScope.launch { _state.emit(TtsState.Ready) }
            } else {
                repoScope.launch { _state.emit(TtsState.Error("TTS init failed")) }
            }
        }
    }

    private fun setupProgressListener() {
        tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) {
                repoScope.launch { _state.emit(TtsState.Playing) }
            }

            override fun onDone(utteranceId: String?) {
                repoScope.launch {
                    offset = textToRead.length
                    _highlight.emit(offset)
                    _state.emit(TtsState.Ended)
                }
            }

            override fun onError(utteranceId: String?) {
                repoScope.launch { _state.emit(TtsState.Error("Playback error")) }
            }
        })
    }

}
