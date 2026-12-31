package com.example.n5study.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/** Learn: syllabus plus Kana, Vocabulary, Kanji and Grammar by topic, with search (later phases). */
@Composable
fun LearnScreen() {
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Learn", style = MaterialTheme.typography.headlineMedium)
        Text("Syllabus and lessons will appear here.", style = MaterialTheme.typography.bodyMedium)
    }
}
