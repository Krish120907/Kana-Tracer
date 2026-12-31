package com.example.n5study.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/** Practice: kana tracing, flashcards, grammar drills, reading and listening (later phases). */
@Composable
fun PracticeScreen() {
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Practice", style = MaterialTheme.typography.headlineMedium)
        Text("Practice activities will appear here.", style = MaterialTheme.typography.bodyMedium)
    }
}
