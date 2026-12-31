package com.example.n5study.ui.screens.learn

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.n5study.data.KanaItem
import com.example.n5study.data.KanaRepository
import com.example.n5study.data.KanjiItem
import com.example.n5study.data.GrammarItem
import com.example.n5study.data.LearnRepository
import com.example.n5study.data.VocabItem
import com.example.n5study.data.progress.ProgressSnapshot
import com.example.n5study.data.progress.ProgressStore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

enum class LearnSection(val label: String) {
    SYLLABUS("Syllabus"), KANA("Kana"), VOCABULARY("Vocabulary"), KANJI("Kanji"), GRAMMAR("Grammar"),
}

class LearnViewModel(app: Application) : AndroidViewModel(app) {

    data class UiState(
        val loading: Boolean = true,
        val sections: List<LearnSection> = LearnSection.entries.toList(),
        val section: LearnSection = LearnSection.SYLLABUS,
        val query: String = "",
        val kana: List<KanaItem> = emptyList(),
        val vocab: List<VocabItem> = emptyList(),
        val kanjiList: List<KanjiItem> = emptyList(),
        val grammar: List<GrammarItem> = emptyList(),
        val snapshot: ProgressSnapshot? = null,
    )

    private val _state = MutableStateFlow(UiState())
    val state: StateFlow<UiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            val kanaData = KanaRepository.load(app)
            val vocab = LearnRepository.vocab(app)
            val kanji = LearnRepository.kanji(app)
            val grammar = LearnRepository.grammar(app)
            val snapshot = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                ProgressStore(app).load()
            }
            _state.value = UiState(
                loading = false,
                kana = kanaData.items,
                vocab = vocab,
                kanjiList = kanji,
                grammar = grammar,
                snapshot = snapshot,
            )
        }
    }

    fun select(section: LearnSection) {
        _state.value = _state.value.copy(section = section)
    }

    fun setQuery(query: String) {
        _state.value = _state.value.copy(query = query)
    }
}
