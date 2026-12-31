package com.example.n5study.ui.screens.practice

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel

/** Flashcards: flip to see the back, then mark the answer right or wrong. */
@Composable
fun FlashcardsScreen(onBack: () -> Unit, vm: FlashcardsViewModel = viewModel()) {
    val state by vm.state.collectAsState()

    Column(
        modifier = Modifier.fillMaxSize().padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            OutlinedButton(onClick = onBack) { Text("Back") }
            Text("Flashcards", style = MaterialTheme.typography.titleLarge)
            Text("${state.index}/${state.queue.size}")
        }

        when {
            state.loading -> Text("Loading…")
            state.index >= state.queue.size -> Text("Nothing due. Come back tomorrow!")
            else -> {
                val card = state.queue[state.index]
                Card(modifier = Modifier.fillMaxWidth().weight(1f)) {
                    Column(
                        modifier = Modifier.fillMaxSize().padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text(card.kind, style = MaterialTheme.typography.labelMedium)
                        Text(card.front, style = MaterialTheme.typography.displayMedium)
                        if (state.revealed) {
                            Text(card.back, style = MaterialTheme.typography.titleMedium)
                            if (card.detail.isNotEmpty()) Text(card.detail, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
                if (state.revealed) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(onClick = { vm.answer(false) }) { Text("Wrong") }
                        Button(onClick = { vm.answer(true) }) { Text("Correct") }
                    }
                } else {
                    Button(onClick = vm::reveal) { Text("Show answer") }
                }
            }
        }
    }
}
