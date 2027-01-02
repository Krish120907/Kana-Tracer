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
            val items = data.items
                .filter { it.romaji.isNotBlank() }
                .shuffled()                          // randomise order up front
            _state.value = UiState(loading = false, items = items)
        }
    }

    // ── Navigation ────────────────────────────────────────────────────────────

    /** Pick a random card that is not the one currently shown. */
    fun next() {
        val s = _state.value
        if (s.items.size <= 1) return
        val nextIdx = (0 until s.items.size)
            .filter { it != s.index }
            .random()
        _state.value = s.copy(index = nextIdx, micState = MicState.IDLE, heard = "")
    }

    fun prev() {
        // Prev still moves randomly — there's no meaningful "previous" in a random drill
        next()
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

        val target = current.kana
        val targetRomaji = current.romaji.lowercase().normaliseRomaji()
        val correct = matches.any { heard ->
            heard.contains(target) ||
                heard.lowercase().normaliseRomaji().contains(targetRomaji)
        }

        _state.value = _state.value.copy(
            micState = if (correct) MicState.CORRECT else MicState.WRONG,
            heard = matches.first(),
        )

        if (correct) {
            // Auto-advance to a random next card after the flash settles
            viewModelScope.launch {
                delay(900)
                next()
            }
        } else {
            // Reset mic after showing the red flash
            viewModelScope.launch {
                delay(1000)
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

private fun String.normaliseRomaji(): String =
    this.replace('ā', 'a').replace('ī', 'i').replace('ū', 'u')
        .replace('ē', 'e').replace('ō', 'o')
        .replace("oh", "o").replace("oo", "o").replace("ou", "o")
        .replace("uu", "u").replace("aa", "a")
