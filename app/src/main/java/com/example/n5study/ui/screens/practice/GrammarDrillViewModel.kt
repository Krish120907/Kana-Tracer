package com.example.n5study.ui.screens.practice

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.n5study.data.GrammarDrillGenerator
import com.example.n5study.data.GrammarDrillQuestion
import com.example.n5study.data.LearnRepository
import com.example.n5study.data.progress.ProgressStore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class GrammarDrillViewModel(app: Application) : AndroidViewModel(app) {

    data class UiState(
        val loading: Boolean = true,
        val questions: List<GrammarDrillQuestion> = emptyList(),
        val index: Int = 0,
        val selected: Int? = null,   // null = not answered yet
        val correct: Int = 0,
        val wrong: Int = 0,
    ) {
        val current: GrammarDrillQuestion? get() = questions.getOrNull(index)
        val finished: Boolean get() = !loading && index >= questions.size
    }

    private val _state = MutableStateFlow(UiState())
    val state: StateFlow<UiState> = _state.asStateFlow()

    private val store = ProgressStore(app)

    init {
        viewModelScope.launch {
            val grammar = LearnRepository.grammar(app)
            store.load()
            val seed = System.currentTimeMillis()
            val questions = GrammarDrillGenerator.generate(grammar, seed = seed, limit = 20)
            _state.value = UiState(loading = false, questions = questions)
        }
    }

    /** Record the user's choice; call once per question. */
    fun select(choiceIndex: Int) {
        val s = _state.value
        val q = s.current ?: return
        if (s.selected != null) return
        val isCorrect = choiceIndex == q.answerIndex
        _state.value = s.copy(
            selected = choiceIndex,
            correct = if (isCorrect) s.correct + 1 else s.correct,
            wrong = if (!isCorrect) s.wrong + 1 else s.wrong,
        )
        viewModelScope.launch {
            store.record(q.patternId, isCorrect)
        }
    }

    fun next() {
        val s = _state.value
        if (s.selected == null) return
        _state.value = s.copy(index = s.index + 1, selected = null)
    }
}
