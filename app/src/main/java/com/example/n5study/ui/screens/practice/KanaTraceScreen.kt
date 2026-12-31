package com.example.n5study.ui.screens.practice

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.n5study.audio.TtsSpeaker
import com.example.n5study.drawing.StrokeMatcher

/** Kana tracing: character, romaji, play button, square canvas with controls. */
@Composable
fun KanaTraceScreen(
    onBack: () -> Unit,
    initialIndex: Int = -1,
    vm: KanaTraceViewModel = viewModel(),
) {
    val state by vm.state.collectAsState()
    val context = LocalContext.current
    val speaker = remember { TtsSpeaker(context) }
    DisposableEffect(Unit) { onDispose { speaker.shutdown() } }
    LaunchedEffect(initialIndex) { if (initialIndex >= 0) vm.setInitialIndex(initialIndex) }

    val userStrokes = remember { mutableStateListOf<MutableList<FloatArray>>() }
    var animate by remember { mutableStateOf(false) }
    var animProgress by remember { mutableFloatStateOf(0f) }
    var canvasSize by remember { mutableStateOf(1f) }

    LaunchedEffect(animate, state.selected) {
        if (!animate) return@LaunchedEffect
        animProgress = 0f
        val startTime = System.currentTimeMillis()
        while (System.currentTimeMillis() - startTime < 4000) {
            withFrameNanos { }
            animProgress = (System.currentTimeMillis() - startTime) / 4000f
        }
        animate = false
    }

    val tolerances = vm.settings.tolerances()

    Column(
        modifier = Modifier.fillMaxSize().padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            OutlinedButton(onClick = onBack) { Text("Back") }
            Text(
                text = state.items.getOrNull(state.selected)?.kana ?: "",
                style = MaterialTheme.typography.displayLarge,
            )
            Text(text = state.items.getOrNull(state.selected)?.romaji ?: "")
            Button(onClick = { state.items.getOrNull(state.selected)?.kana?.let { speaker.speak(it) } }) {
                Text("Play")
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            FilterChip(selected = state.stencil, onClick = { vm.setStencil(!state.stencil) }, label = { Text("Stencil") })
            OutlinedButton(onClick = { userStrokes.removeAt(userStrokes.lastIndex) }, enabled = userStrokes.isNotEmpty()) { Text("Undo") }
            OutlinedButton(onClick = { userStrokes.clear() }, enabled = userStrokes.isNotEmpty()) { Text("Clear") }
            OutlinedButton(onClick = { animate = !animate }) { Text("Animate") }
            Button(onClick = {
                val target = vm.targetStrokes()
                val user = userStrokes.map { s -> s.map { p -> p.copyOf() } }
                val r = StrokeMatcher.match(
                    user, target,
                    tolerances.first.toDouble(), tolerances.second.toDouble(), tolerances.third.toDouble(),
                )
                vm.reportResult(
                    r.pass,
                    if (!r.strokeCountMatches)
                        "Strokes: ${userStrokes.size} drawn vs ${target.size} expected"
                    else "Closest stroke error: " +
                        (r.errors.filterNotNull().minOfOrNull { it.mean }?.let { "%.1f".format(it) } ?: "n/a"),
                )
                animate = false
            }, enabled = !state.loading) { Text("Check") }
        }

        state.lastResultPass?.let { pass ->
            Text(
                text = if (pass) "Correct shape and stroke order" else "Not quite: ${state.lastResultDetail}",
                color = if (pass) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
            )
        }

        val target = vm.targetStrokes()
        Box(
            modifier = Modifier.fillMaxWidth().aspectRatio(1f).weight(1f),
            contentAlignment = Alignment.Center,
        ) {
            Canvas(modifier = Modifier.fillMaxSize().pointerInput(state.selected, state.stencil) {
                detectDragGestures(
                    onDragStart = { offset -> userStrokes.add(mutableStateListOf(floatArrayOf(offset.x, offset.y))) },
                    onDrag = { change, _ ->
                        change.consume()
                        userStrokes.lastOrNull()?.add(floatArrayOf(change.position.x, change.position.y))
                    },
                )
            }) {
                canvasSize = size.width
                val scale = size.width / 109f
                if (state.stencil) {
                    target.forEach { stroke ->
                        drawPath(pathOf(stroke.map { p -> p[0] * scale to p[1] * scale }), Color.LightGray, style = Stroke(width = 6f))
                    }
                }
                if (animate && target.isNotEmpty()) {
                    val shown = (animProgress * target.size).toInt().coerceIn(0, target.size)
                    target.take(shown).forEach { stroke ->
                        drawPath(pathOf(stroke.map { p -> p[0] * scale to p[1] * scale }), Color.Blue, style = Stroke(width = 8f))
                    }
                }
                userStrokes.forEach { stroke ->
                    if (stroke.size > 1) {
                        drawPath(pathOf(stroke.map { it[0] to it[1] }), Color(0xFF3F51B5), style = Stroke(width = 8f))
                    }
                }
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            OutlinedButton(onClick = { vm.select(state.selected - 1) }, enabled = state.selected > 0) { Text("<") }
            AssistChip(onClick = {}, label = { Text("${state.selected + 1}/${state.items.size}") })
            OutlinedButton(onClick = { vm.select(state.selected + 1) }, enabled = state.selected < state.items.lastIndex) { Text(">") }
        }
    }
}

private fun pathOf(points: List<Pair<Float, Float>>): Path = Path().apply {
    points.firstOrNull()?.let { moveTo(it.first, it.second) }
    points.drop(1).forEach { lineTo(it.first, it.second) }
}
