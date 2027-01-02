package com.example.n5study.ui.screens.pronunciation

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.n5study.audio.TtsSpeaker
import com.example.n5study.ui.screens.pronunciation.PronunciationViewModel.MicState

private val BgColor    = Color(0xFFF5F5FF)
private val CardColor  = Color(0xFFFFFFFF)
private val CardBorder = Color(0xFFD8D8EC)
private val MicActive  = Color(0xFF3D5AFE)
private val FlashGreen = Color(0xFF00C853)
private val FlashRed   = Color(0xFFD50000)

@Composable
fun PronunciationScreen(
    onBack: () -> Unit,
    vm: PronunciationViewModel = viewModel(),
) {
    val state by vm.state.collectAsState()
    val context = LocalContext.current
    val speaker = remember { TtsSpeaker(context) }
    DisposableEffect(Unit) { onDispose { speaker.shutdown() } }

    // ── Permission ────────────────────────────────────────────────────────────
    val permLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted -> if (granted) vm.startListening() }

    fun requestMic() {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO)
            == PackageManager.PERMISSION_GRANTED
        ) vm.startListening()
        else permLauncher.launch(Manifest.permission.RECORD_AUDIO)
    }

    // ── Animations ────────────────────────────────────────────────────────────
    val rotation by animateFloatAsState(
        targetValue = if (state.micState == MicState.CORRECT) 360f else 0f,
        animationSpec = tween(600, easing = FastOutSlowInEasing),
        label = "flip",
    )
    val flashAlpha by animateFloatAsState(
        targetValue = if (state.micState == MicState.CORRECT || state.micState == MicState.WRONG) 0.16f else 0f,
        animationSpec = tween(220),
        label = "flash",
    )
    val flashColor = if (state.micState == MicState.WRONG) FlashRed else FlashGreen

    // Mic button appearance
    val micBg = when (state.micState) {
        MicState.LISTENING -> MicActive
        MicState.CORRECT   -> FlashGreen
        MicState.WRONG     -> FlashRed
        MicState.IDLE      -> MaterialTheme.colorScheme.primaryContainer
    }
    val micIcon = if (state.micState == MicState.LISTENING) Icons.Filled.Close else Icons.Filled.PlayArrow
    val micTint = if (state.micState == MicState.IDLE) MaterialTheme.colorScheme.onPrimaryContainer else Color.White

    Box(Modifier.fillMaxSize()) {

        Surface(color = BgColor, modifier = Modifier.fillMaxSize()) {
            Column(Modifier.fillMaxSize()) {

                // ── Top bar ───────────────────────────────────────────────────
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(onClick = { vm.stopListening(); onBack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Spacer(Modifier.weight(1f))
                    Text("Pronunciation Drill", fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface)
                    Spacer(Modifier.weight(1f))
                    Spacer(Modifier.width(48.dp)) // balance the back button
                }

                Spacer(Modifier.weight(1f))

                // ── Kana card ─────────────────────────────────────────────────
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 40.dp)
                        .height(240.dp)
                        .shadow(8.dp, RoundedCornerShape(24.dp))
                        .clip(RoundedCornerShape(24.dp))
                        .background(CardColor)
                        .border(1.5.dp, CardBorder, RoundedCornerShape(24.dp))
                        .graphicsLayer {
                            rotationY = rotation
                            cameraDistance = 12f * density
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = state.current?.kana ?: "",
                        fontSize = 108.sp,
                        fontWeight = FontWeight.Light,
                        color = Color(0xFF1A1B22),
                        lineHeight = 112.sp,
                    )
                }

                Spacer(Modifier.height(20.dp))

                // ── Answer reveal ─────────────────────────────────────────────
                AnimatedVisibility(
                    visible = state.answerVisible,
                    enter = fadeIn(tween(200)) + expandVertically(),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = state.current?.romaji?.uppercase() ?: "",
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            letterSpacing = 3.sp,
                        )
                        Spacer(Modifier.width(16.dp))
                        // TTS button — plays the pronunciation
                        FilledTonalButton(
                            onClick = { state.current?.kana?.let { speaker.speak(it) } },
                            shape = RoundedCornerShape(12.dp),
                        ) {
                            Icon(Icons.Filled.PlayArrow, "Hear", Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Hear", fontSize = 13.sp)
                        }
                    }
                }

                // ── Show Answer button (only when answer is hidden) ───────────
                AnimatedVisibility(visible = !state.answerVisible) {
                    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        OutlinedButton(
                            onClick = { vm.showAnswer() },
                            shape = RoundedCornerShape(12.dp),
                        ) {
                            Text("Show Answer", fontSize = 14.sp)
                        }
                    }
                }

                Spacer(Modifier.weight(1f))

                // ── Mic button ────────────────────────────────────────────────
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 24.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        modifier = Modifier
                            .size(88.dp)
                            .shadow(6.dp, CircleShape)
                            .clip(CircleShape)
                            .background(micBg),
                        contentAlignment = Alignment.Center,
                    ) {
                        IconButton(
                            onClick = {
                                when (state.micState) {
                                    MicState.LISTENING -> vm.stopListening()
                                    MicState.IDLE      -> requestMic()
                                    else               -> { /* CORRECT/WRONG — auto-advancing */ }
                                }
                            },
                            modifier = Modifier.size(88.dp),
                        ) {
                            Icon(micIcon, contentDescription = null,
                                tint = micTint, modifier = Modifier.size(40.dp))
                        }
                    }
                }

                // ── Status bar ────────────────────────────────────────────────
                Surface(color = Color.White, shadowElevation = 8.dp,
                    modifier = Modifier.fillMaxWidth()) {
                    Box(
                        modifier = Modifier
                            .navigationBarsPadding()
                            .fillMaxWidth()
                            .padding(vertical = 14.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = when (state.micState) {
                                MicState.IDLE      -> "Tap ▶ then say the character"
                                MicState.LISTENING -> "Listening…"
                                MicState.CORRECT   -> "✓  Correct!"
                                MicState.WRONG     -> "✗  Try again"
                            },
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            color = when (state.micState) {
                                MicState.CORRECT -> FlashGreen
                                MicState.WRONG   -> FlashRed
                                else             -> MaterialTheme.colorScheme.onSurfaceVariant
                            },
                        )
                    }
                }
            }
        }

        // ── Full-screen flash overlay ─────────────────────────────────────────
        if (flashAlpha > 0f) {
            Box(Modifier.fillMaxSize().background(flashColor.copy(alpha = flashAlpha)))
        }
    }
}
