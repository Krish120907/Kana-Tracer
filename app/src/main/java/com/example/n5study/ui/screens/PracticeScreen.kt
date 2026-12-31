package com.example.n5study.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/** Practice hub: kana tracing, flashcards, grammar drills and reading. Listening arrives later. */
@Composable
fun PracticeScreen(
    onOpenKanaTrace: () -> Unit,
    onOpenFlashcards: () -> Unit,
    onOpenGrammarDrill: () -> Unit,
    onOpenReading: () -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("Practice", style = MaterialTheme.typography.headlineMedium)
        Button(onClick = onOpenFlashcards) { Text("Flashcards and reviews") }
        Button(onClick = onOpenGrammarDrill) { Text("Grammar drills") }
        Button(onClick = onOpenReading) { Text("Reading comprehension") }
        OutlinedButton(onClick = onOpenKanaTrace) { Text("Kana tracing") }
        Text("Listening arrives in a later phase.", style = MaterialTheme.typography.bodyMedium)
    }
}
