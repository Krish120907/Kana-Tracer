package com.example.n5study.ui.screens.practice

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.example.n5study.data.ReadingPassage
import com.example.n5study.data.ReadingRepository
import com.example.n5study.data.progress.ProgressStore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ReadingViewModel(
    app: Application,
    savedState: SavedStateHandle,
) : AndroidViewModel(app) {

    data class UiState(
        val loading: Boolean = true,
        val passages: List<ReadingPassage> = emptyList(),
        val passageIndex: Int = 0,
        val questionIndex: Int = 0,
        val selected: Int? = null,   // null = not yet answered
        val correctCount: Int = 0,
        val wrongCount: Int = 0,
        val mode: Mode = Mode.READING,
    ) {
        enum class Mode { READING, QUESTIONS, DONE }

        val passage: ReadingPassage? get() = passages.getOrNull(passageIndex)
        val question get() = passage?.questions?.getOrNull(questionIndex)
        val onLastPassage get() = passageIndex >= passages.size - 1
        val onLastQuestion: Boolean get() {
            val p = passages.getOrNull(passageIndex) ?: return true
            return questionIndex >= p.questions.size - 1
        }
    }

    private val _state = MutableStateFlow(UiState())
    val state: StateFlow<UiState> = _state.asStateFlow()

    private val store = ProgressStore(app)
    private val startIndex: Int = savedState.get<Int>("passageIndex") ?: 0

    init {
        viewModelScope.launch {
            store.load()
            val passages = ReadingRepository.passages(app)
            _state.value = UiState(
                loading = false,
                passages = passages,
                passageIndex = startIndex.coerceIn(0, (passages.size - 1).coerceAtLeast(0)),
            )
        }
    }

    fun startQuestions() {
        _state.value = _state.value.copy(mode = UiState.Mode.QUESTIONS, questionIndex = 0, selected = null)
    }

    fun selectAnswer(index: Int) {
        val s = _state.value
        val q = s.question ?: return
        if (s.selected != null) return
        val correct = index == q.answerIndex
        _state.value = s.copy(
            selected = index,
            correctCount = if (correct) s.correctCount + 1 else s.correctCount,
            wrongCount = if (!correct) s.wrongCount + 1 else s.wrongCount,
        )
        viewModelScope.launch { store.record(q.id, correct) }
    }

    fun nextQuestion() {
        val s = _state.value
        if (s.selected == null) return
        if (s.onLastQuestion) {
            _state.value = s.copy(mode = UiState.Mode.DONE, selected = null)
        } else {
            _state.value = s.copy(questionIndex = s.questionIndex + 1, selected = null)
        }
    }

    fun nextPassage() {
        val s = _state.value
        if (s.onLastPassage) return
        _state.value = s.copy(
            passageIndex = s.passageIndex + 1,
            questionIndex = 0,
            selected = null,
            mode = UiState.Mode.READING,
        )
    }
}
