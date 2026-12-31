package com.example.n5study.ui.screens

import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.n5study.data.SettingsStore
import com.example.n5study.data.progress.ProgressStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun SettingsScreen() {
    val context = LocalContext.current
    val store = remember { SettingsStore(context) }
    val progressStore = remember { ProgressStore(context) }
    val scope = rememberCoroutineScope()

    val tols = store.tolerances()
    var mean by remember { mutableFloatStateOf(tols.first) }
    var start by remember { mutableFloatStateOf(tols.second) }
    var end by remember { mutableFloatStateOf(tols.third) }
    var dailyNew by remember { mutableFloatStateOf(store.dailyNewWords().toFloat()) }

    var exportText by remember { mutableStateOf("") }
    var importText by remember { mutableStateOf("") }
    var statusMsg by remember { mutableStateOf("") }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp).verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Text("Settings", style = MaterialTheme.typography.headlineMedium)

        // ----- Tracing tolerances -----
        Text("Stroke tracing tolerance (higher = more forgiving)", style = MaterialTheme.typography.titleSmall)
        Text("Mean limit: ${mean.toInt()}")
        Slider(value = mean, onValueChange = { mean = it }, valueRange = 4f..30f,
            onValueChangeFinished = { store.setTolerances(mean, start, end) })
        Text("Start limit: ${start.toInt()}")
        Slider(value = start, onValueChange = { start = it }, valueRange = 6f..40f,
            onValueChangeFinished = { store.setTolerances(mean, start, end) })
        Text("End limit: ${end.toInt()}")
        Slider(value = end, onValueChange = { end = it }, valueRange = 6f..40f,
            onValueChangeFinished = { store.setTolerances(mean, start, end) })

        Divider()

        // ----- Daily new-words limit -----
        Text("Daily new-words goal: ${dailyNew.toInt()}", style = MaterialTheme.typography.titleSmall)
        Slider(value = dailyNew, onValueChange = { dailyNew = it }, valueRange = 1f..50f, steps = 48,
            onValueChangeFinished = { store.setDailyNewWords(dailyNew.toInt()) })

        Divider()

        // ----- Export / Import -----
        Text("Progress backup", style = MaterialTheme.typography.titleSmall)
        Button(onClick = {
            scope.launch {
                val json = withContext(Dispatchers.IO) {
                    progressStore.load()
                    progressStore.exportJson()
                }
                exportText = json
                statusMsg = "Export ready. Copy the text below."
            }
        }, modifier = Modifier.fillMaxWidth()) { Text("Export progress JSON") }

        if (exportText.isNotEmpty()) {
            OutlinedTextField(
                value = exportText,
                onValueChange = {},
                readOnly = true,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Export") },
                maxLines = 6,
            )
            OutlinedButton(onClick = {
                val intent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, exportText)
                }
                context.startActivity(Intent.createChooser(intent, "Share progress"))
            }, modifier = Modifier.fillMaxWidth()) { Text("Share via…") }
        }

        OutlinedTextField(
            value = importText,
            onValueChange = { importText = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Paste JSON to import") },
            maxLines = 6,
        )
        Button(onClick = {
            if (importText.isBlank()) { statusMsg = "Paste JSON above first."; return@Button }
            scope.launch {
                runCatching {
                    withContext(Dispatchers.IO) { progressStore.importJson(importText) }
                    statusMsg = "Import successful."
                    importText = ""
                }.onFailure { statusMsg = "Import failed: ${it.message}" }
            }
        }, modifier = Modifier.fillMaxWidth()) { Text("Import progress") }

        if (statusMsg.isNotEmpty()) {
            Text(statusMsg, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
        }

        Divider()

        // ----- Credits -----
        Text("Credits", style = MaterialTheme.typography.titleSmall)
        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("KanjiVG — Ulrich Apel (CC BY-SA 3.0)", style = MaterialTheme.typography.bodySmall)
                Text("JMdict — EDRDG (CC BY-SA 4.0)", style = MaterialTheme.typography.bodySmall)
                Text("KANJIDIC2 — EDRDG (CC BY-SA 4.0)", style = MaterialTheme.typography.bodySmall)
                Text("OpenJLPT grammar — evanclan/OpenJLPT (CC BY-SA 4.0)", style = MaterialTheme.typography.bodySmall)
                Text("Example sentences — Tatoeba Project (CC BY 2.0 FR)", style = MaterialTheme.typography.bodySmall)
                Text("N5 word lists based on Jonathan Waller's JLPT resources", style = MaterialTheme.typography.bodySmall)
                Text("JLPT N5 is a study guide label; JLPT publishes no official word lists.", style = MaterialTheme.typography.bodySmall)
                Text("All Japanese content is marked reviewed:false until a native speaker checks it.", style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}
