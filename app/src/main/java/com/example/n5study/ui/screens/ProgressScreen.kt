package com.example.n5study.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel

private val LEVEL_COLORS = listOf(
    Color(0xFFB0BEC5), // 0 = new (grey)
    Color(0xFFFFCC80), // 1 (amber)
    Color(0xFFFFB74D), // 2
    Color(0xFF66BB6A), // 3 (green)
    Color(0xFF42A5F5), // 4 (blue)
    Color(0xFF5C6BC0), // 5 = mastered (indigo)
)

@Composable
fun ProgressScreen(vm: ProgressViewModel = viewModel()) {
    val state by vm.state.collectAsState()
    LaunchedEffect(Unit) { vm.refresh() }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp).verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("Progress", style = MaterialTheme.typography.headlineMedium)

        if (state.loading) {
            Text("Loading…")
            return@Column
        }

        // Stats row
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
            StatCard("Streak", "${state.streak} days")
            StatCard("Reviews due", "${state.dueToday}")
            StatCard("Accuracy", "${state.accuracy}%")
        }

        // Level bar chart
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Items by level", style = MaterialTheme.typography.titleMedium)
                LevelBarChart(state.levelCounts)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    LEVEL_COLORS.forEachIndexed { i, color ->
                        Text(
                            text = "L$i: ${state.levelCounts[i]}",
                            style = MaterialTheme.typography.labelSmall,
                            color = color,
                        )
                    }
                }
            }
        }

        // Totals
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Totals", style = MaterialTheme.typography.titleMedium)
                Text("Items seen: ${state.totalSeen}")
                Text("Correct answers: ${state.totalCorrect}")
                Text("Studied today: ${state.studiedToday} new words")
            }
        }

        // Level legend
        Card(modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text("Level guide", style = MaterialTheme.typography.labelMedium)
                listOf("0 — New", "1 — Seen once (+1 day)", "2 — Learning (+3 days)",
                    "3 — Familiar (+7 days)", "4 — Strong (+14 days)", "5 — Mastered (+30 days)"
                ).forEach { Text(it, style = MaterialTheme.typography.bodySmall) }
            }
        }
    }
}

@Composable
private fun StatCard(label: String, value: String) {
    Card {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
            Text(value, style = MaterialTheme.typography.titleLarge)
            Text(label, style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
private fun LevelBarChart(counts: List<Int>) {
    val max = counts.maxOrNull()?.takeIf { it > 0 } ?: 1
    Spacer(Modifier.height(4.dp))
    Canvas(modifier = Modifier.fillMaxWidth().height(80.dp)) {
        val barWidth = size.width / (counts.size * 1.5f)
        val gap = barWidth * 0.5f
        counts.forEachIndexed { i, count ->
            val barHeight = (count.toFloat() / max) * size.height
            val x = i * (barWidth + gap) + gap / 2f
            drawRect(
                color = LEVEL_COLORS[i],
                topLeft = Offset(x, size.height - barHeight),
                size = Size(barWidth, barHeight),
            )
        }
    }
    Spacer(Modifier.height(4.dp))
}
