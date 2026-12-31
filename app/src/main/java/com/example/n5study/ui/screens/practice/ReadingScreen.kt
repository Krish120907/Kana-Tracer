package com.example.n5study.ui.screens.practice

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

/** Reading comprehension: read the passage then answer questions. */
@Composable
fun ReadingScreen(onBack: () -> Unit, vm: ReadingViewModel = viewModel()) {
    val state by vm.state.collectAsState()

    Column(
        modifier = Modifier.fillMaxSize().padding(12.dp).verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            OutlinedButton(onClick = onBack) { Text("Back") }
            Text("Reading", style = MaterialTheme.typography.titleLarge)
            val p = state.passage
            Text(if (p != null) "${state.passageIndex + 1}/${state.passages.size}" else "")
        }

        when {
            state.loading -> Text("Loading…")

            state.mode == ReadingViewModel.UiState.Mode.DONE -> DonePanel(state, vm)

            state.passage == null -> Text("No passages available.")

            state.mode == ReadingViewModel.UiState.Mode.READING -> ReadingPanel(state, vm)

            state.mode == ReadingViewModel.UiState.Mode.QUESTIONS -> QuestionsPanel(state, vm)
        }
    }
}

@Composable
private fun ReadingPanel(state: ReadingViewModel.UiState, vm: ReadingViewModel) {
    val passage = state.passage ?: return
    Text(passage.title, style = MaterialTheme.typography.headlineSmall)
    Text("Topic: ${passage.topic}", style = MaterialTheme.typography.labelMedium)
    Divider()
    Card(modifier = Modifier.fillMaxWidth()) {
        Text(
            passage.passage,
            modifier = Modifier.padding(14.dp),
            style = MaterialTheme.typography.bodyLarge,
        )
    }
    Button(onClick = vm::startQuestions, modifier = Modifier.fillMaxWidth()) {
        Text("Answer questions (${passage.questions.size})")
    }
}

@Composable
private fun QuestionsPanel(state: ReadingViewModel.UiState, vm: ReadingViewModel) {
    val passage = state.passage ?: return
    val q = state.question ?: return

    Text(
        "Q ${state.questionIndex + 1} of ${passage.questions.size}",
        style = MaterialTheme.typography.labelMedium,
    )
    Card(modifier = Modifier.fillMaxWidth()) {
        Text(q.prompt, modifier = Modifier.padding(12.dp), style = MaterialTheme.typography.titleMedium)
    }

    q.choices.forEachIndexed { i, choice ->
        val sel = state.selected
        val border = when {
            sel == null -> MaterialTheme.colorScheme.outline
            i == q.answerIndex -> Color(0xFF2E7D32)
            i == sel -> Color(0xFFC62828)
            else -> MaterialTheme.colorScheme.outline
        }
        OutlinedCard(
            onClick = { if (sel == null) vm.selectAnswer(i) },
            modifier = Modifier.fillMaxWidth(),
            border = BorderStroke(2.dp, border),
            colors = CardDefaults.outlinedCardColors(
                containerColor = when {
                    sel == null -> MaterialTheme.colorScheme.surface
                    i == q.answerIndex -> Color(0xFFE8F5E9)
                    i == sel -> Color(0xFFFFEBEE)
                    else -> MaterialTheme.colorScheme.surface
                }
            ),
        ) {
            Text(choice, modifier = Modifier.padding(12.dp))
        }
    }

    if (state.selected != null) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text("Explanation", style = MaterialTheme.typography.labelMedium)
                Text(q.explanation, style = MaterialTheme.typography.bodyMedium)
            }
        }
        Button(onClick = vm::nextQuestion, modifier = Modifier.fillMaxWidth()) {
            Text(if (state.onLastQuestion) "See results" else "Next question")
        }
    }
}

@Composable
private fun DonePanel(state: ReadingViewModel.UiState, vm: ReadingViewModel) {
    val total = state.correctCount + state.wrongCount
    Text("Passage complete!", style = MaterialTheme.typography.headlineSmall)
    Text("Score: ${state.correctCount}/$total correct")
    if (!state.onLastPassage) {
        Button(onClick = vm::nextPassage, modifier = Modifier.fillMaxWidth()) {
            Text("Next passage")
        }
    }
}
