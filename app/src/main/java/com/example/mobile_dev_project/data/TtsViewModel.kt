package com.example.mobile_dev_project.data

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class TtsViewModel(context: Context) : ViewModel() {

    private val repo = TTSRepository(context)

    // expose StateFlows to the UI
    val state: StateFlow<TtsState> = repo.state
    val rate: StateFlow<Float> = repo.rate
    val pitch: StateFlow<Float> = repo.pitch
    val highlight: StateFlow<Int> = repo.highlight

    init {
        repo.initialize()
    }

    fun prepare(text: String) {
        viewModelScope.launch {
            repo.prepare(text)
        }
    }

    fun play() {
        viewModelScope.launch {
            repo.play()
        }
    }

    fun pause() {
        viewModelScope.launch {
            repo.pause()
        }
    }

    fun stop() {
        viewModelScope.launch {
            repo.stop()
        }
    }

    fun seekTo(offset: Int) {
        viewModelScope.launch {
            repo.seekTo(offset)
        }
    }

    fun setRate(value: Float) {
        viewModelScope.launch {
            repo.setRate(value)
        }
    }

    fun setPitch(value: Float) {
        viewModelScope.launch {
            repo.setPitch(value)
        }
    }

    override fun onCleared() {
        super.onCleared()
        repo.release()
    }
}
