package com.example.n5study.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.n5study.quiz.MockTestEngine

@Composable
fun TestScreen(vm: MockTestViewModel = viewModel()) {
    val state by vm.state.collectAsState()
    Column(
        modifier = Modifier.fillMaxSize().padding(12.dp).verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text("Mock Tests", style = MaterialTheme.typography.headlineMedium)
        when {
            state.loading -> Text("Loading…")
            state.finished -> ResultsPanel(state, vm)
            state.running -> QuestionPanel(state, vm)
            else -> SetPickerPanel(state, vm)
        }
    }
}

@Composable
private fun SetPickerPanel(state: MockTestViewModel.UiState, vm: MockTestViewModel) {
    Text("Choose a test set:", style = MaterialTheme.typography.titleMedium)
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        state.sets.forEachIndexed { i, set ->
            FilterChip(
                selected = state.selectedSet == i,
                onClick = { vm.selectSet(i) },
                label = { Text(set.title) },
            )
        }
    }
    val set = state.sets.getOrNull(state.selectedSet)
    if (set != null) {
        Text("${set.questions.size} questions · ${set.timeLimitMinutes} min", style = MaterialTheme.typography.bodyMedium)
        val sections = set.questions.groupBy { it.section }.mapValues { it.value.size }
        sections.forEach { (section, count) -> Text("  $section: $count", style = MaterialTheme.typography.bodySmall) }
    }
    Button(onClick = vm::startTest, enabled = set != null, modifier = Modifier.fillMaxWidth()) {
        Text("Start test")
    }
}

@Composable
private fun QuestionPanel(state: MockTestViewModel.UiState, vm: MockTestViewModel) {
    val ts = state.testState ?: return
    val q = state.current ?: run { Text("Test complete."); return }

    // Timer
    val remaining = ts.timeLimitSeconds - state.elapsedSeconds
    val mins = remaining / 60; val secs = remaining % 60
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text("Q ${state.currentIndex + 1}/${ts.totalQuestions}", style = MaterialTheme.typography.labelLarge)
        Text("%d:%02d".format(mins, secs), style = MaterialTheme.typography.labelLarge,
            color = if (remaining < 60) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface)
    }

    // Section badge
    Text(q.section.replaceFirstChar { it.uppercase() } + " · " + q.subtype, style = MaterialTheme.typography.labelMedium)

    // Passage (reading)
    if (!q.passage.isNullOrEmpty()) {
        Card(modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
            Text(q.passage, modifier = Modifier.padding(12.dp), style = MaterialTheme.typography.bodyMedium)
        }
    }

    // Audio play for listening
    if (q.section == "listening" && q.audioScript.isNotEmpty()) {
        Button(onClick = vm::playAudio, modifier = Modifier.fillMaxWidth()) { Text("▶  Play audio") }
    }

    // Prompt
    Card(modifier = Modifier.fillMaxWidth()) {
        Text(q.prompt, modifier = Modifier.padding(12.dp), style = MaterialTheme.typography.titleMedium)
    }

    val answered = ts.answers.containsKey(q.id)
    q.choices.forEachIndexed { i, choice ->
        val borderColor = when {
            !answered -> MaterialTheme.colorScheme.outline
            i == q.answerIndex -> Color(0xFF2E7D32)
            i == ts.answers[q.id] -> Color(0xFFC62828)
            else -> MaterialTheme.colorScheme.outline
        }
        OutlinedCard(
            onClick = { if (!answered) vm.answer(i) },
            modifier = Modifier.fillMaxWidth(),
            border = BorderStroke(2.dp, borderColor),
            colors = CardDefaults.outlinedCardColors(
                containerColor = when {
                    !answered -> MaterialTheme.colorScheme.surface
                    i == q.answerIndex -> Color(0xFFE8F5E9)
                    i == ts.answers[q.id] -> Color(0xFFFFEBEE)
                    else -> MaterialTheme.colorScheme.surface
                }
            ),
        ) {
            Text(choice, modifier = Modifier.padding(12.dp))
        }
    }

    if (answered && state.showExplanation) {
        Card(modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)) {
            Text(q.explanation, modifier = Modifier.padding(12.dp), style = MaterialTheme.typography.bodyMedium)
        }
        Button(onClick = vm::next, modifier = Modifier.fillMaxWidth()) {
            Text(if (state.currentIndex + 1 >= ts.totalQuestions) "Finish" else "Next")
        }
    }
}

@Composable
private fun ResultsPanel(state: MockTestViewModel.UiState, vm: MockTestViewModel) {
    val ts = state.testState ?: return
    Text("Test complete!", style = MaterialTheme.typography.headlineSmall)
    Text("Score: ${ts.score}/${ts.totalQuestions}  (${MockTestEngine.percent(ts)}%)")
    val mins = ts.elapsedSeconds / 60; val secs = ts.elapsedSeconds % 60
    Text("Time: %d:%02d".format(mins, secs))
    Divider()
    listOf("vocabulary", "grammar", "reading", "listening").forEach { sec ->
        val (c, t) = ts.sectionScore(sec)
        if (t > 0) Text("${sec.replaceFirstChar { it.uppercase() }}: $c/$t")
    }
    Divider()
    OutlinedButton(onClick = vm::reset, modifier = Modifier.fillMaxWidth()) { Text("Back to test selection") }
}
