package com.example.n5study.ui.screens.practice

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.n5study.data.KanaRepository
import com.example.n5study.data.LearnRepository
import com.example.n5study.data.SettingsStore
import com.example.n5study.data.progress.Flashcard
import com.example.n5study.data.progress.FlashcardQueue
import com.example.n5study.data.progress.ProgressSnapshot
import com.example.n5study.data.progress.ProgressStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Builds every flashcard from the four content sets. */
private fun buildCards(
    kana: List<com.example.n5study.data.KanaItem>,
    vocab: List<com.example.n5study.data.VocabItem>,
    kanji: List<com.example.n5study.data.KanjiItem>,
    grammar: List<com.example.n5study.data.GrammarItem>,
): List<Flashcard> {
    val cards = mutableListOf<Flashcard>()
    kana.forEach { cards.add(Flashcard(it.id, "kana", it.kana, it.romaji.ifBlank { "small kana" })) }
    vocab.forEach { w ->
        cards.add(
            Flashcard(
                id = w.id, kind = "vocab",
                front = w.kanji.ifBlank { w.kana },
                back = w.meaning,
                detail = "${w.kana} / ${w.romaji}" + (w.example?.let { " — ${it.en}" } ?: ""),
            )
        )
    }
    kanji.forEach { c -> cards.add(Flashcard(c.id, "kanji", c.character, c.meanings.joinToString("; "), c.onyomi.joinToString("、") + " / " + c.kunyomi.joinToString("、"))) }
    grammar.forEach { g -> cards.add(Flashcard(g.id, "grammar", g.pattern, g.meaning, g.formation)) }
    return cards
}

class FlashcardsViewModel(app: Application) : AndroidViewModel(app) {

    data class UiState(
        val loading: Boolean = true,
        val queue: List<Flashcard> = emptyList(),
        val index: Int = 0,
        val revealed: Boolean = false,
        val done: Int = 0,
        val snapshot: ProgressSnapshot? = null,
    )

    private val _state = MutableStateFlow(UiState())
    val state: StateFlow<UiState> = _state.asStateFlow()

    private val store = ProgressStore(app)
    private val settings = SettingsStore(app)
    private var cards: List<Flashcard> = emptyList()

    init {
        viewModelScope.launch {
            val snapshot = withContext(Dispatchers.IO) { store.load() }
            cards = buildCards(
                KanaRepository.load(app).items,
                LearnRepository.vocab(app),
                LearnRepository.kanji(app),
                LearnRepository.grammar(app),
            )
            val queue = FlashcardQueue.build(cards, snapshot, settings.dailyNewWords(), snapshot.todayDay)
            _state.value = UiState(loading = false, queue = queue, snapshot = snapshot)
        }
    }

    fun reveal() {
        _state.value = _state.value.copy(revealed = true)
    }

    fun answer(correct: Boolean) {
        val current = _state.value.queue.getOrNull(_state.value.index) ?: return
        viewModelScope.launch {
            val snapshot = withContext(Dispatchers.IO) { store.record(current.id, correct) }
            _state.value = _state.value.copy(
                index = _state.value.index + 1,
                revealed = false,
                done = _state.value.done + 1,
                snapshot = snapshot,
            )
        }
    }
}
