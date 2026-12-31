package com.example.n5study.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.n5study.data.SettingsStore

/** Settings opened from Home: adjustable tracing tolerances now, more later. */
@Composable
fun SettingsScreen() {
    val context = LocalContext.current
    val store = remember { SettingsStore(context) }
    val defaults = store.tolerances()
    var mean by remember { mutableFloatStateOf(defaults.first) }
    var start by remember { mutableFloatStateOf(defaults.second) }
    var end by remember { mutableFloatStateOf(defaults.third) }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("Settings", style = MaterialTheme.typography.headlineMedium)
        Text("Stroke checking tolerance (higher = more forgiving)", style = MaterialTheme.typography.bodyMedium)
        Text("Mean distance limit: ${mean.toInt()}")
        Slider(value = mean, onValueChange = { mean = it }, valueRange = 4f..30f, onValueChangeFinished = { store.setTolerances(mean, start, end) })
        Text("Start point limit: ${start.toInt()}")
        Slider(value = start, onValueChange = { start = it }, valueRange = 6f..40f, onValueChangeFinished = { store.setTolerances(mean, start, end) })
        Text("End point limit: ${end.toInt()}")
        Slider(value = end, onValueChange = { end = it }, valueRange = 6f..40f, onValueChangeFinished = { store.setTolerances(mean, start, end) })
        Text("Credits and content licences appear here in a later phase.", style = MaterialTheme.typography.bodyMedium)
    }
}
