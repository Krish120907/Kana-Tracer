package com.example.n5study.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel

/** Home: reviews due, today's goal, streak, days to exam and next lesson. */
@Composable
fun HomeScreen(onOpenSettings: () -> Unit, vm: HomeViewModel = viewModel()) {
    val state by vm.state.collectAsState()
    LaunchedEffect(Unit) { vm.refresh() }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text("Home", style = MaterialTheme.typography.headlineMedium)
        Card(modifier = Modifier.fillMaxSize()) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Reviews due: ${state.reviewsDue}", style = MaterialTheme.typography.titleMedium)
                Text("Today's goal: ${state.newToday}/${state.dailyGoal} new words")
                Text("Streak: ${state.streak} days")
                Text(if (state.daysToExam >= 0) "Days to exam: ${state.daysToExam}" else "Exam date not set")
                Text("Next lesson: Kana tracing and flashcards are ready in Practice.", style = MaterialTheme.typography.bodyMedium)
            }
        }
        TextButton(onClick = onOpenSettings) { Text("Settings") }
    }
}
