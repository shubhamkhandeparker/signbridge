package com.shubham.signbridge.ml

import android.content.Context
import android.speech.tts.TextToSpeech
import java.util.Locale

class SpeechHelper(context: Context) {
    private var tts: TextToSpeech? = null
    private var ready = false

    init {
        tts = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                tts?.language = Locale.US
                ready = true
            }
        }
    }

    fun speak(text: String, emotion: String = "neutral") {
        if (!ready) return
        when (emotion) {
            "happy" -> { tts?.setPitch(1.4f); tts?.setSpeechRate(1.15f) }
            "sad" -> { tts?.setPitch(0.7f); tts?.setSpeechRate(0.8f) }
            "surprised" -> { tts?.setPitch(1.6f); tts?.setSpeechRate(1.1f) }
            else -> { tts?.setPitch(1.0f); tts?.setSpeechRate(1.0f) }
        }
        tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "id")
    }

    fun shutdown() {
        tts?.stop()
        tts?.shutdown()
    }
}