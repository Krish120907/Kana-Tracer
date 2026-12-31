package com.example.n5study.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/** Progress: mastery per category and weak items (later phases). */
@Composable
fun ProgressScreen() {
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Progress", style = MaterialTheme.typography.headlineMedium)
        Text("Mastery and weak items will appear here.", style = MaterialTheme.typography.bodyMedium)
    }
}
