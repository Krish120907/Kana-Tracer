package com.example.n5study.ui.screens.practice

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.n5study.data.KanaData
import com.example.n5study.data.KanaItem
import com.example.n5study.data.KanaRepository
import com.example.n5study.data.SettingsStore
import com.example.n5study.data.StrokeData
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class KanaTraceViewModel(app: Application) : AndroidViewModel(app) {

    data class UiState(
        val loading: Boolean = true,
        val items: List<KanaItem> = emptyList(),
        val selected: Int = 0,
        val strokes: List<List<FloatArray>> = emptyList(),
        val stencil: Boolean = true,
        val lastResultPass: Boolean? = null,
        val lastResultDetail: String = "",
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
        _state.value = _state.value.copy(selected = clamped, strokes = strokesFor(clamped), lastResultPass = null)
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

    fun reportResult(pass: Boolean, detail: String) {
        _state.value = _state.value.copy(lastResultPass = pass, lastResultDetail = detail)
    }
}
