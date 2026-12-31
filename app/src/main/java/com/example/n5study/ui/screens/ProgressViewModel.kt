package com.example.n5study.ui.screens

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.n5study.data.progress.ProgressStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class ProgressViewModel(app: Application) : AndroidViewModel(app) {

    data class UiState(
        val loading: Boolean = true,
        val levelCounts: List<Int> = List(6) { 0 },  // index = level 0..5
        val streak: Int = 0,
        val totalSeen: Int = 0,
        val totalCorrect: Int = 0,
        val dueToday: Int = 0,
        val studiedToday: Int = 0,
    ) {
        val accuracy: Int get() = if (totalSeen == 0) 0 else (totalCorrect * 100) / totalSeen
    }

    private val _state = MutableStateFlow(UiState())
    val state: StateFlow<UiState> = _state.asStateFlow()

    init { refresh() }

    fun refresh() {
        viewModelScope.launch {
            val snap = withContext(Dispatchers.IO) { ProgressStore(getApplication()).load() }
            val counts = MutableList(6) { 0 }
            var seen = 0; var correct = 0
            snap.items.values.forEach { p ->
                counts[p.level.coerceIn(0, 5)]++
                seen += p.seen; correct += p.correct
            }
            _state.value = UiState(
                loading = false,
                levelCounts = counts,
                streak = snap.streak(),
                totalSeen = seen,
                totalCorrect = correct,
                dueToday = snap.dueIds().size,
                studiedToday = snap.newToday,
            )
        }
    }
}
