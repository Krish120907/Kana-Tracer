package com.example.n5study.audio

import android.content.Context
import android.speech.tts.TextToSpeech
import java.util.Locale

/**
 * Japanese TextToSpeech wrapper. Works when a ja-JP voice is installed; when
 * no voice exists [ready] stays false and callers show a hint instead of
 * crashing, so the app remains usable offline.
 */
class TtsSpeaker(context: Context) {

    @Volatile var ready: Boolean = false
        private set

    private var tts: TextToSpeech? = null

    init {
        tts = TextToSpeech(context.applicationContext) { status ->
            ready = status == TextToSpeech.SUCCESS && setJapaneseVoice()
        }
    }

    private fun setJapaneseVoice(): Boolean {
        val engine = tts ?: return false
        val result = engine.setLanguage(Locale.JAPAN)
        if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
            return false
        }
        engine.setSpeechRate(0.9f)
        return true
    }

    /** Pitch varies per speaker so listening practice hears two voices. */
    fun speak(text: String, pitch: Float = 1.0f, id: String = "n5") {
        val engine = tts ?: return
        if (!ready) return
        engine.setPitch(pitch)
        engine.speak(text, TextToSpeech.QUEUE_FLUSH, null, id)
    }

    fun shutdown() {
        tts?.shutdown()
        tts = null
        ready = false
    }
}
