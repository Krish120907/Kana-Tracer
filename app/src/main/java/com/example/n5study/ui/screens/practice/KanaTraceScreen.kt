package com.example.n5study.ui.screens.practice


import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.n5study.audio.TtsSpeaker
import com.example.n5study.drawing.StrokeMatcher
import kotlinx.coroutines.delay

// ── Palette ──────────────────────────────────────────────────────────────────
private val TraceBackground  = Color(0xFFF5F5FF)
private val CanvasWhite      = Color(0xFFFFFFFF)
private val CanvasBorder     = Color(0xFFD8D8EC)
private val CanvasGrid       = Color(0xFFF0F0F8)
private val StencilColor     = Color(0xFFBBBBD8)   // grey-blue guide
private val UserStrokeColor  = Color(0xFF3D5AFE)   // indigo — in-progress
private val AnimStrokeColor  = Color(0xFF00BFA5)   // teal — demo
private val AccuracyGood     = Color(0xFF1B8A3A)   // green
private val AccuracyMid      = Color(0xFFD46000)   // amber-orange
private val AccuracyBad      = Color(0xFFBF1D1D)   // red
private val ChipBg           = Color(0xFFECECFF)
private val BottomBarBg      = Color(0xFFFFFFFF)

// Stroke widths are expressed as a fraction of the canvas width so they look
// the same on every screen density. 109 is the KanjiVG coordinate space.
// At a typical ~340dp canvas that's ~1030px on a ×3 device:
//   stencil = 109 * 0.045 ≈ 4.9 "kanjivg units" → 1030/109 * 4.9 ≈ 46px ≈ 15dp  ✓ thick
//   user    = 109 * 0.055 ≈ 6.0 "kanjivg units" → 1030/109 * 6.0 ≈ 57px ≈ 19dp  ✓ bolder
private const val STENCIL_WIDTH_FRAC = 0.045f   // fraction of canvas px
private const val USER_WIDTH_FRAC    = 0.055f
private const val ANIM_WIDTH_FRAC    = 0.050f

private fun accuracyColor(pct: Int) = when {
    pct >= 80 -> AccuracyGood
    pct >= 50 -> AccuracyMid
    else      -> AccuracyBad
}

private fun normaliseStrokeShape(stroke: List<FloatArray>): List<FloatArray> {
    if (stroke.isEmpty()) return stroke
    val ox = stroke.first()[0]; val oy = stroke.first()[1]
    val translated = stroke.map { floatArrayOf(it[0] - ox, it[1] - oy) }
    var maxX = 0f; var maxY = 0f
    for (p in translated) { if (p[0] > maxX) maxX = p[0]; if (p[1] > maxY) maxY = p[1] }
    val diag = kotlin.math.sqrt((maxX * maxX + maxY * maxY).toDouble()).toFloat()
    if (diag < 1e-4f) return translated
    val scale = 109f / diag
    return translated.map { floatArrayOf(it[0] * scale, it[1] * scale) }
}

private fun meanToPercent(mean: Double, tolMean: Double): Int {
    if (tolMean <= 0) return 0
    return ((1.0 - (mean / (tolMean * 2)).coerceIn(0.0, 1.0)) * 100).toInt()
}

private fun DrawScope.strokeWidth(frac: Float) = size.width * frac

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
    var currentStrokeIndex by remember { mutableIntStateOf(0) }
    var showJumpDialog by remember { mutableStateOf(false) }

    // Auto-advance on correct (wrap around); retry on wrong
    LaunchedEffect(state.allStrokesDone) {
        if (!state.allStrokesDone) return@LaunchedEffect
        delay(1200)
        userStrokes.clear()
        currentStrokeIndex = 0
        if (state.overallPass == true) {
            // Wrap: after the last character go back to the first
            val next = (state.selected + 1) % state.items.size.coerceAtLeast(1)
            vm.select(next)
        } else {
            vm.resetStrokes()
        }
    }

    LaunchedEffect(state.selected) { userStrokes.clear(); currentStrokeIndex = 0; animate = false }

    LaunchedEffect(animate, state.selected) {
        if (!animate) return@LaunchedEffect
        animProgress = 0f
        val t0 = System.currentTimeMillis()
        while (System.currentTimeMillis() - t0 < 4000) {
            delay(16); animProgress = (System.currentTimeMillis() - t0) / 4000f
        }
        animate = false
    }

    val tolerances = vm.settings.tolerances()
    val target = vm.targetStrokes()
    val kanaItem = state.items.getOrNull(state.selected)

    // ── Jump-to dialog ────────────────────────────────────────────────────────
    if (showJumpDialog) {
        var input by remember { mutableStateOf("") }
        val total = state.items.size
        AlertDialog(
            onDismissRequest = { showJumpDialog = false },
            title = { Text("Jump to character") },
            text = {
                Column {
                    Text("Enter a number between 1 and $total", fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(12.dp))
                    OutlinedTextField(
                        value = input,
                        onValueChange = { v ->
                            // Allow only digits, cap at 3 chars so the field doesn't grow
                            if (v.all { it.isDigit() } && v.length <= 3) input = v
                        },
                        label = { Text("Character number") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    val n = input.toIntOrNull()
                    if (n != null && n in 1..total) {
                        userStrokes.clear()
                        currentStrokeIndex = 0
                        vm.select(n - 1)   // UI is 1-based, index is 0-based
                    }
                    showJumpDialog = false
                }) { Text("Go") }
            },
            dismissButton = {
                TextButton(onClick = { showJumpDialog = false }) { Text("Cancel") }
            },
        )
    }

    Surface(color = TraceBackground, modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {

            // ── Top bar ──────────────────────────────────────────────────
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = kanaItem?.kana ?: "",
                        fontSize = 64.sp,
                        fontWeight = FontWeight.Light,
                        color = Color(0xFF1A1B22),
                        lineHeight = 68.sp,
                    )
                    Text(
                        text = kanaItem?.romaji?.uppercase() ?: "",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.primary,
                        letterSpacing = 2.sp,
                    )
                }

                FilledTonalButton(
                    onClick = { kanaItem?.kana?.let { speaker.speak(it) } },
                    shape = RoundedCornerShape(12.dp),
                ) {
                    Icon(Icons.Filled.PlayArrow, "Play", modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Hear")
                }
            }

            // ── Stroke pills ─────────────────────────────────────────────
            if (target.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 2.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Stroke", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    target.indices.forEach { i ->
                        val result = state.strokeResults.getOrNull(i)
                        val pct = result?.percent
                        val isNext = i == currentStrokeIndex && !state.allStrokesDone
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(when {
                                    pct != null -> accuracyColor(pct).copy(alpha = 0.13f)
                                    isNext      -> MaterialTheme.colorScheme.primary.copy(alpha = 0.10f)
                                    else        -> ChipBg
                                })
                                .border(
                                    if (isNext) 2.dp else 1.dp,
                                    when {
                                        pct != null -> accuracyColor(pct)
                                        isNext      -> MaterialTheme.colorScheme.primary
                                        else        -> CanvasBorder
                                    },
                                    CircleShape,
                                )
                        ) {
                            if (pct != null) {
                                Text("$pct%", fontSize = 10.sp, fontWeight = FontWeight.Bold,
                                    color = accuracyColor(pct), textAlign = TextAlign.Center)
                            } else {
                                Text("${i + 1}", fontSize = 14.sp,
                                    color = if (isNext) MaterialTheme.colorScheme.primary
                                            else Color(0xFF8888A8))
                            }
                        }
                    }
                }
            }

            // ── Result banner ────────────────────────────────────────────
            AnimatedVisibility(
                visible = state.allStrokesDone,
                enter = fadeIn() + scaleIn(initialScale = 0.92f),
                exit = fadeOut(tween(300)),
            ) {
                val pass = state.overallPass == true
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (pass) AccuracyGood.copy(0.09f) else AccuracyBad.copy(0.09f))
                        .border(1.dp, if (pass) AccuracyGood.copy(0.4f) else AccuracyBad.copy(0.4f), RoundedCornerShape(14.dp))
                        .padding(horizontal = 16.dp, vertical = 11.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                ) {
                    Text(
                        if (pass) "✓  Correct!  Moving to next…" else "✗  Try again",
                        fontSize = 15.sp, fontWeight = FontWeight.SemiBold,
                        color = if (pass) AccuracyGood else AccuracyBad,
                    )
                }
            }

            // ── Drawing canvas ───────────────────────────────────────────
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
                    .weight(1f)
                    .shadow(6.dp, RoundedCornerShape(20.dp))
                    .clip(RoundedCornerShape(20.dp))
                    .background(CanvasWhite)
                    .border(1.5.dp, CanvasBorder, RoundedCornerShape(20.dp)),
            ) {
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(state.selected, state.allStrokesDone) {
                            if (state.allStrokesDone) return@pointerInput
                            detectDragGestures(
                                onDragStart = { offset ->
                                    userStrokes.add(mutableStateListOf(floatArrayOf(offset.x, offset.y)))
                                },
                                onDragEnd = {
                                    val strokeIdx = userStrokes.lastIndex
                                    if (strokeIdx < 0) return@detectDragGestures
                                    val targetStroke = target.getOrNull(strokeIdx) ?: return@detectDragGestures
                                    val userStroke = userStrokes[strokeIdx].map { it.copyOf() }
                                    if (userStroke.size < 2) return@detectDragGestures
                                    val tol = tolerances
                                    val uR = StrokeMatcher.resample(normaliseStrokeShape(userStroke))
                                    val tR = StrokeMatcher.resample(normaliseStrokeShape(targetStroke))
                                    var sum = 0.0
                                    for (k in uR.indices) {
                                        val dx = (uR[k][0] - tR[k][0]).toDouble()
                                        val dy = (uR[k][1] - tR[k][1]).toDouble()
                                        sum += kotlin.math.sqrt(dx * dx + dy * dy)
                                    }
                                    val mean = sum / uR.size
                                    val startD = run { val dx = (uR.first()[0]-tR.first()[0]).toDouble(); val dy = (uR.first()[1]-tR.first()[1]).toDouble(); kotlin.math.sqrt(dx*dx+dy*dy) }
                                    val endD   = run { val dx = (uR.last()[0] -tR.last()[0] ).toDouble(); val dy = (uR.last()[1] -tR.last()[1] ).toDouble(); kotlin.math.sqrt(dx*dx+dy*dy) }
                                    val pass = mean <= tol.first && startD <= tol.second && endD <= tol.third
                                    val pct = meanToPercent(mean, tol.first.toDouble())
                                    vm.reportStrokeResult(strokeIdx, pct, pass)
                                    if (strokeIdx + 1 < target.size) currentStrokeIndex = strokeIdx + 1
                                },
                                onDrag = { change, _ ->
                                    change.consume()
                                    userStrokes.lastOrNull()?.add(floatArrayOf(change.position.x, change.position.y))
                                },
                            )
                        }
                ) {
                    val scale = size.width / 109f

                    // Subtle grid cross
                    drawLine(CanvasGrid, androidx.compose.ui.geometry.Offset(size.width/2f, 0f),
                        androidx.compose.ui.geometry.Offset(size.width/2f, size.height), strokeWidth = 1.5f)
                    drawLine(CanvasGrid, androidx.compose.ui.geometry.Offset(0f, size.height/2f),
                        androidx.compose.ui.geometry.Offset(size.width, size.height/2f), strokeWidth = 1.5f)

                    // Stencil — thick so it's easy to follow
                    if (state.stencil) {
                        target.forEach { stroke ->
                            drawPath(
                                pathOf(stroke.map { p -> p[0] * scale to p[1] * scale }),
                                StencilColor,
                                style = Stroke(strokeWidth(STENCIL_WIDTH_FRAC), cap = StrokeCap.Round, join = StrokeJoin.Round),
                            )
                        }
                    }

                    // Animation
                    if (animate && target.isNotEmpty()) {
                        val totalPts = target.sumOf { it.size }
                        var remaining = (animProgress * totalPts).toInt()
                        for (stroke in target) {
                            if (remaining <= 0) break
                            val pts = minOf(remaining, stroke.size)
                            if (pts > 1) drawPath(
                                pathOf(stroke.take(pts).map { p -> p[0]*scale to p[1]*scale }),
                                AnimStrokeColor,
                                style = Stroke(strokeWidth(ANIM_WIDTH_FRAC), cap = StrokeCap.Round, join = StrokeJoin.Round),
                            )
                            remaining -= pts
                        }
                    }

                    // User strokes — thick and colour-coded after evaluation
                    userStrokes.forEachIndexed { idx, stroke ->
                        if (stroke.size > 1) {
                            val result = state.strokeResults.getOrNull(idx)
                            val color = when {
                                result == null -> UserStrokeColor
                                result.pass   -> AccuracyGood
                                else          -> AccuracyBad
                            }
                            drawPath(
                                pathOf(stroke.map { it[0] to it[1] }),
                                color,
                                style = Stroke(strokeWidth(USER_WIDTH_FRAC), cap = StrokeCap.Round, join = StrokeJoin.Round),
                            )
                        }
                    }
                }
            }

            // ── Bottom bar ───────────────────────────────────────────────
            Surface(
                color = BottomBarBg,
                shadowElevation = 10.dp,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    // Row 1: guide toggle · redo · demo
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        // Guide toggle
                        Switch(
                            checked = state.stencil,
                            onCheckedChange = { vm.setStencil(it) },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = MaterialTheme.colorScheme.primary,
                                checkedTrackColor = MaterialTheme.colorScheme.primaryContainer,
                            ),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text("Guide", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)

                        Spacer(Modifier.weight(1f))

                        OutlinedButton(
                            onClick = { userStrokes.clear(); currentStrokeIndex = 0; vm.resetStrokes() },
                            enabled = userStrokes.isNotEmpty() && !state.allStrokesDone,
                            shape = RoundedCornerShape(10.dp),
                        ) {
                            Icon(Icons.Filled.Refresh, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Redo", fontSize = 13.sp)
                        }

                        Spacer(Modifier.width(8.dp))

                        OutlinedButton(
                            onClick = { animate = !animate },
                            shape = RoundedCornerShape(10.dp),
                        ) {
                            Icon(Icons.Filled.PlayArrow, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(if (animate) "Stop" else "Demo", fontSize = 13.sp)
                        }
                    }

                    // Row 2: prev · counter · next
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Button(
                            onClick = {
                                val prev = (state.selected - 1 + state.items.size.coerceAtLeast(1)) % state.items.size.coerceAtLeast(1)
                                vm.select(prev)
                            },
                            modifier = Modifier.weight(1f).height(48.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            ),
                        ) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, "Prev", Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Prev", fontWeight = FontWeight.Medium)
                        }

                        Box(
                            Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(ChipBg)
                                .clickable { showJumpDialog = true }
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            Alignment.Center,
                        ) {
                            Text(
                                "${state.selected + 1} / ${state.items.size}",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }

                        Button(
                            onClick = { vm.select((state.selected + 1) % state.items.size.coerceAtLeast(1)) },
                            modifier = Modifier.weight(1f).height(48.dp),
                            shape = RoundedCornerShape(12.dp),
                        ) {
                            Text("Next", fontWeight = FontWeight.Medium)
                            Spacer(Modifier.width(4.dp))
                            Icon(Icons.AutoMirrored.Filled.ArrowForward, "Next", Modifier.size(18.dp))
                        }
                    }
                }
            }
        }
    }
}

private fun pathOf(points: List<Pair<Float, Float>>): Path = Path().apply {
    points.firstOrNull()?.let { moveTo(it.first, it.second) }
    points.drop(1).forEach { lineTo(it.first, it.second) }
}
