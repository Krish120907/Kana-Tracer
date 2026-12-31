package com.example.n5study.ui.screens.practice

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.n5study.data.KanaData
import com.example.n5study.data.KanaItem
import com.example.n5study.data.KanaRepository
import com.example.n5study.data.SettingsStore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class KanaTraceViewModel(app: Application) : AndroidViewModel(app) {

    /**
     * Accuracy for a single drawn stroke (0–100). Null means the stroke
     * hasn't been evaluated yet.
     */
    data class StrokeAccuracy(val strokeIndex: Int, val percent: Int, val pass: Boolean)

    data class UiState(
        val loading: Boolean = true,
        val items: List<KanaItem> = emptyList(),
        val selected: Int = 0,
        val strokes: List<List<FloatArray>> = emptyList(),
        val stencil: Boolean = true,
        /** Per-stroke accuracy results for the current character, indexed by stroke number. */
        val strokeResults: List<StrokeAccuracy?> = emptyList(),
        /** Set true once every stroke has been evaluated so the screen can auto-reset. */
        val allStrokesDone: Boolean = false,
        /** Overall pass/fail for the full character after all strokes. */
        val overallPass: Boolean? = null,
    )

    private val _state = MutableStateFlow(UiState())
    val state: StateFlow<UiState> = _state.asStateFlow()

    private lateinit var data: KanaData
    private var pendingInitialIndex: Int = -1
    val settings = SettingsStore(app)

    fun setInitialIndex(index: Int) {
        pendingInitialIndex = index
        if (_state.value.items.isNotEmpty() && index >= 0) select(index)
    }

    init {
        viewModelScope.launch {
            data = KanaRepository.load(app)
            _state.value = UiState(loading = false, items = data.items, strokes = strokesFor(0))
            if (pendingInitialIndex >= 0) select(pendingInitialIndex)
        }
    }

    fun select(index: Int) {
        val clamped = index.coerceIn(0, _state.value.items.lastIndex)
        val strokes = strokesFor(clamped)
        _state.value = _state.value.copy(
            selected = clamped,
            strokes = strokes,
            strokeResults = List(strokes.size) { null },
            allStrokesDone = false,
            overallPass = null,
        )
    }

    fun setStencil(on: Boolean) {
        _state.value = _state.value.copy(stencil = on)
    }

    private fun strokesFor(index: Int): List<List<FloatArray>> {
        if (!::data.isInitialized) return emptyList()
        val item = data.items.getOrNull(index) ?: return emptyList()
        return data.strokes[item.id]?.strokes ?: emptyList()
    }

    fun targetStrokes(): List<List<FloatArray>> = strokesFor(_state.value.selected)

    fun selectedKana(): KanaItem? = data.items.getOrNull(_state.value.selected)

    /**
     * Record the accuracy result for one stroke. When all strokes have results
     * the state is updated with [allStrokesDone] = true so the screen can
     * trigger an auto-reset countdown.
     */
    fun reportStrokeResult(strokeIndex: Int, percent: Int, pass: Boolean) {
        val current = _state.value
        val updated = current.strokeResults.toMutableList()
        while (updated.size <= strokeIndex) updated.add(null)
        updated[strokeIndex] = StrokeAccuracy(strokeIndex, percent, pass)

        val totalTarget = current.strokes.size
        val done = updated.take(totalTarget).all { it != null }
        val overallPass = if (done) updated.take(totalTarget).all { it?.pass == true } else null

        _state.value = current.copy(
            strokeResults = updated,
            allStrokesDone = done,
            overallPass = overallPass,
        )
    }

    /** Reset just the stroke results (called after auto-reset delay). */
    fun resetStrokes() {
        val strokes = strokesFor(_state.value.selected)
        _state.value = _state.value.copy(
            strokeResults = List(strokes.size) { null },
            allStrokesDone = false,
            overallPass = null,
        )
    }
}
