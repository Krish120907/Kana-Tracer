package com.example.n5study.ui.screens

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.example.n5study.audio.TtsSpeaker
import com.example.n5study.data.QuizQuestion
import com.example.n5study.data.QuizRepository
import com.example.n5study.data.QuizSet
import com.example.n5study.quiz.MockTestEngine
import com.example.n5study.quiz.MockTestState
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class MockTestViewModel(app: Application, private val saved: SavedStateHandle) : AndroidViewModel(app) {

    data class UiState(
        val loading: Boolean = true,
        val sets: List<QuizSet> = emptyList(),
        val selectedSet: Int = 0,
        val testState: MockTestState? = null,
        val currentIndex: Int = 0,
        val elapsedSeconds: Long = 0L,
        val showExplanation: Boolean = false,
    ) {
        val current: QuizQuestion? get() = testState?.set?.questions?.getOrNull(currentIndex)
        val running: Boolean get() = testState != null && !testState.finished
        val finished: Boolean get() = testState?.finished == true
    }

    private val _state = MutableStateFlow(UiState())
    val state: StateFlow<UiState> = _state.asStateFlow()
    val speaker = TtsSpeaker(app)

    private var timerJob: Job? = null

    init {
        viewModelScope.launch {
            val sets = QuizRepository.sets(app)
            _state.value = UiState(loading = false, sets = sets)
        }
    }

    fun selectSet(index: Int) {
        _state.value = _state.value.copy(selectedSet = index)
    }

    fun startTest() {
        val set = _state.value.sets.getOrNull(_state.value.selectedSet) ?: return
        val testState = MockTestState(set = set, startMs = System.currentTimeMillis())
        _state.value = _state.value.copy(testState = testState, currentIndex = 0, elapsedSeconds = 0L)
        startTimer()
    }

    private fun startTimer() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (true) {
                delay(1000L)
                val s = _state.value
                val ts = s.testState ?: break
                val elapsed = ts.elapsedSeconds
                if (elapsed >= ts.timeLimitSeconds) {
                    _state.value = s.copy(testState = MockTestEngine.finish(ts), elapsedSeconds = elapsed)
                    break
                }
                _state.value = s.copy(elapsedSeconds = elapsed)
            }
        }
    }

    fun answer(choiceIndex: Int) {
        val s = _state.value
        val ts = s.testState ?: return
        val q = s.current ?: return
        val newTs = MockTestEngine.answer(ts, q.id, choiceIndex)
        _state.value = s.copy(testState = newTs, showExplanation = true)
        if (newTs.finished) timerJob?.cancel()
        // play audio for listening questions
        if (q.section == "listening" && q.audioScript.isNotEmpty()) {
            speaker.speak(q.audioScript, pitch = q.speakerPitches.firstOrNull() ?: 1.0f, id = q.id)
        }
    }

    fun playAudio() {
        val q = _state.value.current ?: return
        if (q.audioScript.isNotEmpty()) {
            speaker.speak(q.audioScript, pitch = q.speakerPitches.firstOrNull() ?: 1.0f, id = q.id)
        }
    }

    fun next() {
        val s = _state.value
        _state.value = s.copy(currentIndex = s.currentIndex + 1, showExplanation = false)
    }

    fun reset() {
        timerJob?.cancel()
        _state.value = _state.value.copy(testState = null, currentIndex = 0, elapsedSeconds = 0L)
    }

    override fun onCleared() {
        timerJob?.cancel()
        speaker.shutdown()
        super.onCleared()
    }
}
