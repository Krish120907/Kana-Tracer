package com.example.n5study.ui.screens.practice

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.n5study.audio.TtsSpeaker
import com.example.n5study.data.ListeningItem
import com.example.n5study.data.ListeningRepository
import com.example.n5study.data.progress.ProgressStore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ListeningViewModel(app: Application) : AndroidViewModel(app) {

    data class UiState(
        val loading: Boolean = true,
        val items: List<ListeningItem> = emptyList(),
        val index: Int = 0,
        val selected: Int? = null,
        val showTranscript: Boolean = false,
        val ttsReady: Boolean = false,
        val correct: Int = 0,
        val wrong: Int = 0,
    ) {
        val current: ListeningItem? get() = items.getOrNull(index)
        val finished: Boolean get() = !loading && index >= items.size
    }

    private val _state = MutableStateFlow(UiState())
    val state: StateFlow<UiState> = _state.asStateFlow()

    private val store = ProgressStore(app)
    val speaker = TtsSpeaker(app)   // exposed so the screen can observe readiness if needed

    init {
        viewModelScope.launch {
            store.load()
            val items = ListeningRepository.items(app)
            _state.value = UiState(loading = false, items = items, ttsReady = speaker.ready)
        }
    }

    /** Play the audio script for the current item. */
    fun play() {
        val item = _state.value.current ?: return
        // Use the first pitch for the entire script; multi-speaker is handled in mock test phase.
        val pitch = item.speakerPitches.firstOrNull() ?: 1.0f
        speaker.speak(item.audioScript, pitch = pitch, id = item.id)
    }

    fun select(choiceIndex: Int) {
        val s = _state.value
        val item = s.current ?: return
        if (s.selected != null) return
        val correct = choiceIndex == item.answerIndex
        _state.value = s.copy(
            selected = choiceIndex,
            correct = if (correct) s.correct + 1 else s.correct,
            wrong = if (!correct) s.wrong + 1 else s.wrong,
        )
        viewModelScope.launch { store.record(item.id, correct) }
    }

    fun toggleTranscript() {
        _state.value = _state.value.copy(showTranscript = !_state.value.showTranscript)
    }

    fun next() {
        if (_state.value.selected == null) return
        _state.value = _state.value.copy(index = _state.value.index + 1, selected = null, showTranscript = false)
    }

    override fun onCleared() {
        speaker.shutdown()
        super.onCleared()
    }
}
