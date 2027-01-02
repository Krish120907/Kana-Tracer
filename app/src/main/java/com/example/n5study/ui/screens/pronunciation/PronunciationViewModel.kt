package com.example.n5study.ui.screens.pronunciation

import android.app.Application
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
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
        /** True when the user has tapped "Show Answer" for the current card. */
        val answerVisible: Boolean = false,
    ) {
        val current: KanaItem? get() = items.getOrNull(index)
    }

    private val _state = MutableStateFlow(UiState())
    val state: StateFlow<UiState> = _state.asStateFlow()

    // SpeechRecognizer must live on the main thread
    private val mainHandler = Handler(Looper.getMainLooper())
    private var recognizer: SpeechRecognizer? = null

    init {
        viewModelScope.launch {
            val data = KanaRepository.load(app)
            val items = data.items
                .filter { it.romaji.isNotBlank() }
                .shuffled()
            _state.value = UiState(loading = false, items = items)
        }
    }

    // ── Navigation ────────────────────────────────────────────────────────────

    fun next() {
        val s = _state.value
        if (s.items.size <= 1) return
        val nextIdx = (0 until s.items.size).filter { it != s.index }.random()
        stopListeningInternal()
        _state.value = s.copy(
            index = nextIdx,
            micState = MicState.IDLE,
            heard = "",
            answerVisible = false,
        )
    }

    fun showAnswer() {
        _state.value = _state.value.copy(answerVisible = true)
    }

    // ── Speech recognition ────────────────────────────────────────────────────

    fun startListening() {
        val s = _state.value
        if (s.micState == MicState.LISTENING || s.current == null) return
        _state.value = s.copy(micState = MicState.LISTENING, heard = "")

        // SpeechRecognizer must be created on the main thread
        mainHandler.post {
            recognizer?.destroy()
            recognizer = null

            val ctx = getApplication<Application>()
            if (!SpeechRecognizer.isRecognitionAvailable(ctx)) {
                // No recognizer on this device — go back to IDLE gracefully
                _state.value = _state.value.copy(micState = MicState.IDLE, heard = "")
                return@post
            }

            recognizer = SpeechRecognizer.createSpeechRecognizer(ctx).also { sr ->
                sr.setRecognitionListener(object : RecognitionListener {
                    override fun onResults(results: Bundle) {
                        val matches = results.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                        handleResult(matches)
                    }

                    override fun onError(error: Int) {
                        // ERROR_NO_MATCH (7) and ERROR_SPEECH_TIMEOUT (6) are normal —
                        // just return to IDLE so the user can try again.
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
                    putExtra(RecognizerIntent.EXTRA_ONLY_RETURN_LANGUAGE_PREFERENCE, true)
                    putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, false)
                    putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 5)
                    // Keep listening for up to 5 s of speech before auto-stopping
                    putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_COMPLETE_SILENCE_LENGTH_MILLIS, 1500L)
                    putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_MINIMUM_LENGTH_MILLIS, 200L)
                }
                sr.startListening(intent)
            }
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
            viewModelScope.launch {
                delay(900)
                next()
            }
        } else {
            viewModelScope.launch {
                delay(1200)
                _state.value = _state.value.copy(micState = MicState.IDLE, heard = "")
            }
        }
    }

    fun stopListening() {
        stopListeningInternal()
        if (_state.value.micState == MicState.LISTENING) {
            _state.value = _state.value.copy(micState = MicState.IDLE, heard = "")
        }
    }

    private fun stopListeningInternal() {
        mainHandler.post {
            recognizer?.stopListening()
            recognizer?.destroy()
            recognizer = null
        }
    }

    override fun onCleared() {
        super.onCleared()
        stopListeningInternal()
    }
}

private fun String.normaliseRomaji(): String =
    this.replace('ā', 'a').replace('ī', 'i').replace('ū', 'u')
        .replace('ē', 'e').replace('ō', 'o')
        .replace("oh", "o").replace("oo", "o").replace("ou", "o")
        .replace("uu", "u").replace("aa", "a")
