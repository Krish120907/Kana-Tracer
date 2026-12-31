package com.example.n5study.ui.screens

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.n5study.data.SettingsStore
import com.example.n5study.data.progress.ProgressSnapshot
import com.example.n5study.data.progress.ProgressStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class HomeViewModel(app: Application) : AndroidViewModel(app) {

    data class UiState(
        val reviewsDue: Int = 0,
        val streak: Int = 0,
        val newToday: Int = 0,
        val dailyGoal: Int = 10,
        val daysToExam: Int = -1,
    )

    private val _state = MutableStateFlow(UiState())
    val state: StateFlow<UiState> = _state.asStateFlow()

    private val store = ProgressStore(app)
    private val settings = SettingsStore(app)

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            val snapshot: ProgressSnapshot = withContext(Dispatchers.IO) { store.load() }
            val examDay = settings.examDay()
            _state.value = UiState(
                reviewsDue = snapshot.dueIds().size,
                streak = snapshot.streak(),
                newToday = snapshot.newToday,
                dailyGoal = settings.dailyNewWords(),
                daysToExam = if (examDay > 0) (examDay - snapshot.todayDay).toInt() else -1,
            )
        }
    }
}
