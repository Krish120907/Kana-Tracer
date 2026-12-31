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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel

/** Listening practice: TTS plays the script, user picks the correct answer. */
@Composable
fun ListeningScreen(onBack: () -> Unit, vm: ListeningViewModel = viewModel()) {
    val state by vm.state.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(12.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        // Header row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            OutlinedButton(onClick = onBack) { Text("Back") }
            Text("Listening", style = MaterialTheme.typography.titleLarge)
            Text("${minOf(state.index + 1, state.items.size)}/${state.items.size}")
        }

        when {
            state.loading -> Text("Loading…")

            state.finished -> {
                val total = state.correct + state.wrong
                Text("Session complete!", style = MaterialTheme.typography.headlineSmall)
                Text("Score: ${state.correct}/$total correct")
                OutlinedButton(onClick = onBack) { Text("Done") }
            }

            else -> {
                val item = state.current ?: return@Column

                // Situation card
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(item.type.replaceFirstChar { it.uppercase() }, style = MaterialTheme.typography.labelMedium)
                        Text(item.situation, style = MaterialTheme.typography.bodyMedium)
                    }
                }

                // Play button
                if (state.selected == null) {
                    Button(onClick = vm::play, modifier = Modifier.fillMaxWidth()) {
                        Text("▶  Play audio")
                    }
                } else {
                    OutlinedButton(onClick = vm::play, modifier = Modifier.fillMaxWidth()) {
                        Text("▶  Play again")
                    }
                }

                // Transcript toggle (always available in practice mode)
                TextButton(onClick = vm::toggleTranscript) {
                    Text(if (state.showTranscript) "Hide transcript" else "Show transcript")
                }
                if (state.showTranscript) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    ) {
                        Text(item.audioScript, modifier = Modifier.padding(12.dp), style = MaterialTheme.typography.bodyMedium)
                    }
                }

                // Prompt
                Text(item.prompt, style = MaterialTheme.typography.titleMedium)

                // Choices
                item.choices.forEachIndexed { i, choice ->
                    val sel = state.selected
                    val borderColor = when {
                        sel == null -> MaterialTheme.colorScheme.outline
                        i == item.answerIndex -> Color(0xFF2E7D32)
                        i == sel -> Color(0xFFC62828)
                        else -> MaterialTheme.colorScheme.outline
                    }
                    OutlinedCard(
                        onClick = { if (sel == null) vm.select(i) },
                        modifier = Modifier.fillMaxWidth(),
                        border = BorderStroke(2.dp, borderColor),
                        colors = CardDefaults.outlinedCardColors(
                            containerColor = when {
                                sel == null -> MaterialTheme.colorScheme.surface
                                i == item.answerIndex -> Color(0xFFE8F5E9)
                                i == sel -> Color(0xFFFFEBEE)
                                else -> MaterialTheme.colorScheme.surface
                            }
                        ),
                    ) {
                        Text(choice, modifier = Modifier.padding(12.dp))
                    }
                }

                // Explanation + Next after answer
                if (state.selected != null) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("Explanation", style = MaterialTheme.typography.labelMedium)
                            Text(item.explanation, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                    Button(onClick = vm::next, modifier = Modifier.fillMaxWidth()) {
                        Text(if (state.index + 1 >= state.items.size) "See score" else "Next")
                    }
                }
            }
        }
    }
}
