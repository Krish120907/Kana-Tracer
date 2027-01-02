package com.example.n5study.ui.screens.pronunciation

import android.app.Application
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.n5study.data.KanaItem
import com.example.n5study.data.KanaRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class PronunciationViewModel(app: Application) : AndroidViewModel(app) {

    enum class MicState { IDLE, LISTENING, CORRECT, WRONG }

    data class UiState(
        val loading: Boolean = true,
        val items: List<KanaItem> = emptyList(),
        val index: Int = 0,
        val micState: MicState = MicState.IDLE,
        /** Text from the last recognition attempt, shown for feedback. */
        val heard: String = "",
    ) {
        val current: KanaItem? get() = items.getOrNull(index)
    }

    private val _state = MutableStateFlow(UiState())
    val state: StateFlow<UiState> = _state.asStateFlow()

    private var recognizer: SpeechRecognizer? = null

    init {
        viewModelScope.launch {
            val data = KanaRepository.load(app)
            // Only use base kana that have a romaji reading (skip pure combiners)
            val items = data.items.filter { it.romaji.isNotBlank() }
            _state.value = UiState(loading = false, items = items)
        }
    }

    // ── Navigation ────────────────────────────────────────────────────────────

    /** Move forward; wraps around from last to first. */
    fun next() {
        val s = _state.value
        if (s.items.isEmpty()) return
        val nextIdx = (s.index + 1) % s.items.size
        _state.value = s.copy(index = nextIdx, micState = MicState.IDLE, heard = "")
    }

    fun prev() {
        val s = _state.value
        if (s.items.isEmpty()) return
        val prevIdx = (s.index - 1 + s.items.size) % s.items.size
        _state.value = s.copy(index = prevIdx, micState = MicState.IDLE, heard = "")
    }

    fun jumpTo(index: Int) {
        val s = _state.value
        val i = index.coerceIn(0, s.items.lastIndex)
        _state.value = s.copy(index = i, micState = MicState.IDLE, heard = "")
    }

    // ── Speech recognition ────────────────────────────────────────────────────

    fun startListening() {
        val s = _state.value
        if (s.micState == MicState.LISTENING || s.current == null) return

        _state.value = s.copy(micState = MicState.LISTENING, heard = "")

        val context = getApplication<Application>()
        recognizer?.destroy()
        recognizer = SpeechRecognizer.createSpeechRecognizer(context).apply {
            setRecognitionListener(object : RecognitionListener {
                override fun onResults(results: Bundle) {
                    val matches = results.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    handleResult(matches)
                }
                override fun onError(error: Int) {
                    _state.value = _state.value.copy(micState = MicState.IDLE, heard = "")
                }
                // Unused callbacks
                override fun onReadyForSpeech(p: Bundle?) = Unit
                override fun onBeginningOfSpeech() = Unit
                override fun onRmsChanged(v: Float) = Unit
                override fun onBufferReceived(b: ByteArray?) = Unit
                override fun onEndOfSpeech() = Unit
                override fun onPartialResults(p: Bundle?) = Unit
                override fun onEvent(t: Int, p: Bundle?) = Unit
            })
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, "ja-JP")
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, "ja-JP")
                putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, false)
                putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 5)
            }
            startListening(intent)
        }
    }

    private fun handleResult(matches: List<String>?) {
        val current = _state.value.current ?: return
        if (matches.isNullOrEmpty()) {
            _state.value = _state.value.copy(micState = MicState.IDLE, heard = "")
            return
        }

        // Accept if any match contains the kana character itself OR its romaji reading.
        // Romaji comparison is done in lowercase and stripped of long-vowel marks.
        val target = current.kana
        val targetRomaji = current.romaji.lowercase().normaliseRomaji()
        val correct = matches.any { heard ->
            heard.contains(target) ||
                heard.lowercase().normaliseRomaji().contains(targetRomaji)
        }

        val heard = matches.first()
        _state.value = _state.value.copy(
            micState = if (correct) MicState.CORRECT else MicState.WRONG,
            heard = heard,
        )

        if (correct) {
            // Auto-advance after the flip animation (800 ms) + brief hold (400 ms)
            viewModelScope.launch {
                delay(1200)
                next()
            }
        } else {
            // Reset to IDLE after showing the wrong feedback
            viewModelScope.launch {
                delay(1500)
                _state.value = _state.value.copy(micState = MicState.IDLE, heard = "")
            }
        }
    }

    fun stopListening() {
        recognizer?.stopListening()
        if (_state.value.micState == MicState.LISTENING) {
            _state.value = _state.value.copy(micState = MicState.IDLE, heard = "")
        }
    }

    override fun onCleared() {
        super.onCleared()
        recognizer?.destroy()
        recognizer = null
    }
}

// Strip macrons / long-vowel markers so "oo" == "ō" etc.
private fun String.normaliseRomaji(): String =
    this.replace('ā', 'a').replace('ī', 'i').replace('ū', 'u')
        .replace('ē', 'e').replace('ō', 'o')
        .replace("oh", "o").replace("oo", "o").replace("ou", "o")
        .replace("uu", "u").replace("aa", "a")
