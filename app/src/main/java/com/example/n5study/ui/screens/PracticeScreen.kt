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

/** Practice hub: kana tracing and flashcards now; drills, reading and listening later. */
@Composable
fun PracticeScreen(
    onOpenKanaTrace: () -> Unit,
    onOpenFlashcards: () -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("Practice", style = MaterialTheme.typography.headlineMedium)
        Button(onClick = onOpenFlashcards) { Text("Flashcards and reviews") }
        OutlinedButton(onClick = onOpenKanaTrace) { Text("Kana tracing") }
        Text("Grammar drills, reading and listening arrive in later phases.", style = MaterialTheme.typography.bodyMedium)
    }
}
