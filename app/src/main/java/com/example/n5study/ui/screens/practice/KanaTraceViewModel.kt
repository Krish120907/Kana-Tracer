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

/**
 * ViewModel for the kana tracing screen.
 *
 * Loads all kana items and their stroke paths, tracks which character is
 * selected, and records per-stroke accuracy results as the user draws.
 */
class KanaTraceViewModel(app: Application) : AndroidViewModel(app) {

    /** Accuracy result for one drawn stroke (0–100 %). */
    data class StrokeAccuracy(
        val strokeIndex: Int,
        val percent: Int,
        val pass: Boolean,
    )

    data class UiState(
        val loading: Boolean = true,
        val items: List<KanaItem> = emptyList(),
        val selected: Int = 0,
        val strokes: List<List<FloatArray>> = emptyList(),
        val stencil: Boolean = true,
        // Per-stroke accuracy, indexed by stroke number. Null = not yet drawn.
        val strokeResults: List<StrokeAccuracy?> = emptyList(),
        // True once every required stroke has been evaluated.
        val allStrokesDone: Boolean = false,
        // Overall result after all strokes; null while still drawing.
        val overallPass: Boolean? = null,
    )

    private val _state = MutableStateFlow(UiState())
    val state: StateFlow<UiState> = _state.asStateFlow()

    val settings = SettingsStore(app)

    private lateinit var data: KanaData
    private var pendingInitialIndex = -1

    init {
        viewModelScope.launch {
            data = KanaRepository.load(app)
            _state.value = UiState(
                loading = false,
                items = data.items,
                strokes = strokesFor(0),
                strokeResults = List(strokesFor(0).size) { null },
            )
            if (pendingInitialIndex >= 0) select(pendingInitialIndex)
        }
    }

    /** Set the initial character index before data has finished loading. */
    fun setInitialIndex(index: Int) {
        pendingInitialIndex = index
        if (_state.value.items.isNotEmpty() && index >= 0) select(index)
    }

    /** Navigate to [index], clamped to valid range. Resets all stroke results. */
    fun select(index: Int) {
        val i = index.coerceIn(0, _state.value.items.lastIndex)
        val strokes = strokesFor(i)
        _state.value = _state.value.copy(
            selected = i,
            strokes = strokes,
            strokeResults = List(strokes.size) { null },
            allStrokesDone = false,
            overallPass = null,
        )
    }

    fun setStencil(on: Boolean) {
        _state.value = _state.value.copy(stencil = on)
    }

    /** Target stroke paths for the currently selected character. */
    fun targetStrokes(): List<List<FloatArray>> = strokesFor(_state.value.selected)

    fun selectedKana(): KanaItem? = _state.value.items.getOrNull(_state.value.selected)

    /**
     * Record accuracy for one completed stroke. When every required stroke has
     * a result, [UiState.allStrokesDone] is set to true so the screen can
     * trigger the auto-advance timer.
     */
    fun reportStrokeResult(strokeIndex: Int, percent: Int, pass: Boolean) {
        val current = _state.value
        val results = current.strokeResults.toMutableList()
        while (results.size <= strokeIndex) results.add(null)
        results[strokeIndex] = StrokeAccuracy(strokeIndex, percent, pass)

        val total = current.strokes.size
        val done = results.take(total).all { it != null }
        val overallPass = if (done) results.take(total).all { it?.pass == true } else null

        _state.value = current.copy(
            strokeResults = results,
            allStrokesDone = done,
            overallPass = overallPass,
        )
    }

    /** Clear stroke results so the user can retry the same character. */
    fun resetStrokes() {
        val strokes = strokesFor(_state.value.selected)
        _state.value = _state.value.copy(
            strokeResults = List(strokes.size) { null },
            allStrokesDone = false,
            overallPass = null,
        )
    }

    private fun strokesFor(index: Int): List<List<FloatArray>> {
        if (!::data.isInitialized) return emptyList()
        val item = data.items.getOrNull(index) ?: return emptyList()
        return data.strokes[item.id]?.strokes ?: emptyList()
    }
}
