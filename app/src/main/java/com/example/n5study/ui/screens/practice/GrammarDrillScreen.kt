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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel

/** Grammar fill-in-the-blank drill: 20 questions per session. */
@Composable
fun GrammarDrillScreen(onBack: () -> Unit, vm: GrammarDrillViewModel = viewModel()) {
    val state by vm.state.collectAsState()

    Column(
        modifier = Modifier.fillMaxSize().padding(12.dp).verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            OutlinedButton(onClick = onBack) { Text("Back") }
            Text("Grammar drills", style = MaterialTheme.typography.titleLarge)
            Text("${state.index}/${state.questions.size}")
        }

        when {
            state.loading -> Text("Loading…")

            state.finished -> {
                val total = state.correct + state.wrong
                Text("Session complete!", style = MaterialTheme.typography.headlineSmall)
                Text("Score: ${state.correct}/$total correct")
                Button(onClick = onBack) { Text("Done") }
            }

            else -> {
                val q = state.current ?: return@Column

                // Prompt card
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Choose the correct form:", style = MaterialTheme.typography.labelMedium)
                        Text(q.prompt, style = MaterialTheme.typography.titleLarge)
                    }
                }

                // Choice buttons
                q.choices.forEachIndexed { i, choice ->
                    val selected = state.selected
                    val borderColor = when {
                        selected == null -> MaterialTheme.colorScheme.outline
                        i == q.answerIndex -> Color(0xFF2E7D32)      // green = correct
                        i == selected -> Color(0xFFC62828)             // red = wrong pick
                        else -> MaterialTheme.colorScheme.outline
                    }
                    OutlinedCard(
                        onClick = { if (selected == null) vm.select(i) },
                        modifier = Modifier.fillMaxWidth(),
                        border = BorderStroke(2.dp, borderColor),
                        colors = CardDefaults.outlinedCardColors(
                            containerColor = when {
                                selected == null -> MaterialTheme.colorScheme.surface
                                i == q.answerIndex -> Color(0xFFE8F5E9)
                                i == selected -> Color(0xFFFFEBEE)
                                else -> MaterialTheme.colorScheme.surface
                            }
                        ),
                    ) {
                        Text(choice, modifier = Modifier.padding(12.dp), style = MaterialTheme.typography.bodyLarge)
                    }
                }

                // Explanation + Next after answer
                if (state.selected != null) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("Explanation", style = MaterialTheme.typography.labelMedium)
                            Text(q.explanation, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                    Button(onClick = vm::next, modifier = Modifier.fillMaxWidth()) {
                        Text(if (state.index + 1 >= state.questions.size) "See score" else "Next")
                    }
                }
            }
        }
    }
}
