package com.example.mobile_dev_project.data

import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener

class TTSTestScreen : TextToSpeech(null, null) {

    var lastTextSpoken: String? = null
    var listener: UtteranceProgressListener? = null

    override fun speak(
        text: String?,
        queueMode: Int,
        params: Bundle?,
        utteranceId: String?
    ): Int {
        lastTextSpoken = text
        // simulate playback finishing instantly
        listener?.onStart(utteranceId)
        listener?.onDone(utteranceId)
        return SUCCESS
    }

    override fun setOnUtteranceProgressListener(l: UtteranceProgressListener?) {
        listener = l
    }
}
