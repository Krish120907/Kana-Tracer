package com.example.n5study.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/** Test: section tests and the full mock test (later phases). */
@Composable
fun TestScreen() {
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Test", style = MaterialTheme.typography.headlineMedium)
        Text("Section and mock tests will appear here.", style = MaterialTheme.typography.bodyMedium)
    }
}
