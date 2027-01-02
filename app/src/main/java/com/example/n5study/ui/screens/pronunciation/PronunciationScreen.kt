package com.example.n5study.ui.screens.pronunciation

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.n5study.audio.TtsSpeaker
import com.example.n5study.ui.screens.pronunciation.PronunciationViewModel.MicState

// ── Palette ───────────────────────────────────────────────────────────────────
private val BgColor     = Color(0xFFF5F5FF)
private val CardColor   = Color(0xFFFFFFFF)
private val CardBorder  = Color(0xFFD8D8EC)
private val ChipBg      = Color(0xFFECECFF)
private val GoodGreen   = Color(0xFF1B8A3A)
private val BadRed      = Color(0xFFBF1D1D)
private val MicActive   = Color(0xFF3D5AFE)
private val BottomBg    = Color(0xFFFFFFFF)

@Composable
fun PronunciationScreen(
    onBack: () -> Unit,
    vm: PronunciationViewModel = viewModel(),
) {
    val state by vm.state.collectAsState()
    val context = LocalContext.current
    val speaker = remember { TtsSpeaker(context) }
    DisposableEffect(Unit) { onDispose { speaker.shutdown() } }

    // ── Permission handling ───────────────────────────────────────────────────
    val permLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted -> if (granted) vm.startListening() }

    fun requestMic() {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO)
            == PackageManager.PERMISSION_GRANTED
        ) {
            vm.startListening()
        } else {
            permLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    // ── Card flip animation ───────────────────────────────────────────────────
    // When state transitions to CORRECT, the card rotates 360° then lands back
    // on the front face showing the next character.
    val isCorrect = state.micState == MicState.CORRECT
    val rotation by animateFloatAsState(
        targetValue = if (isCorrect) 360f else 0f,
        animationSpec = tween(durationMillis = 700, easing = FastOutSlowInEasing),
        label = "cardFlip",
    )

    // Card border glows green on correct, red on wrong
    val borderColor by animateColorAsState(
        targetValue = when (state.micState) {
            MicState.CORRECT -> GoodGreen
            MicState.WRONG   -> BadRed
            else             -> CardBorder
        },
        animationSpec = tween(300),
        label = "cardBorder",
    )
    val borderWidth = if (state.micState == MicState.CORRECT || state.micState == MicState.WRONG) 2.dp else 1.5.dp

    Surface(color = BgColor, modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {

            // ── Top bar ───────────────────────────────────────────────────────
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = { vm.stopListening(); onBack() }) {
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowBack, "Back",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Text(
                    "Pronunciation Drill",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                // Counter chip (right side of top bar)
                Box(
                    Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(ChipBg)
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                ) {
                    Text(
                        "${state.index + 1} / ${state.items.size}",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }

            Spacer(Modifier.weight(0.5f))

            // ── Flip card ─────────────────────────────────────────────────────
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 32.dp)
                    .height(280.dp)
                    .shadow(8.dp, RoundedCornerShape(24.dp))
                    .clip(RoundedCornerShape(24.dp))
                    .background(CardColor)
                    .border(borderWidth, borderColor, RoundedCornerShape(24.dp))
                    .graphicsLayer {
                        // Y-axis flip creates a natural card-turn feel
                        rotationY = rotation
                        cameraDistance = 12f * density
                    },
                contentAlignment = Alignment.Center,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    // Show the kana large
                    Text(
                        text = state.current?.kana ?: "",
                        fontSize = 96.sp,
                        fontWeight = FontWeight.Light,
                        color = Color(0xFF1A1B22),
                        lineHeight = 100.sp,
                    )

                    // On correct, reveal the romaji reading
                    if (state.micState == MicState.CORRECT || state.micState == MicState.WRONG) {
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = when (state.micState) {
                                MicState.CORRECT -> "✓  ${state.current?.romaji?.uppercase()}"
                                MicState.WRONG   -> "✗  I heard: ${state.heard}"
                                else             -> ""
                            },
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Medium,
                            color = if (state.micState == MicState.CORRECT) GoodGreen else BadRed,
                            textAlign = TextAlign.Center,
                        )
                    } else {
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = state.current?.let {
                                if (it.category == "base") it.romaji.uppercase() else it.romaji
                            } ?: "",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.primary,
                            letterSpacing = 2.sp,
                        )
                    }
                }
            }

            Spacer(Modifier.weight(0.5f))

            // ── Mic button ────────────────────────────────────────────────────
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp),
                contentAlignment = Alignment.Center,
            ) {
                val isListening = state.micState == MicState.LISTENING
                val micBgColor by animateColorAsState(
                    targetValue = when {
                        isListening -> MicActive
                        state.micState == MicState.CORRECT -> GoodGreen
                        state.micState == MicState.WRONG   -> BadRed
                        else -> MaterialTheme.colorScheme.primaryContainer
                    },
                    animationSpec = tween(200),
                    label = "micBg",
                )
                val micContentColor = when {
                    isListening || state.micState == MicState.CORRECT || state.micState == MicState.WRONG ->
                        Color.White
                    else -> MaterialTheme.colorScheme.onPrimaryContainer
                }

                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .shadow(4.dp, CircleShape)
                        .clip(CircleShape)
                        .background(micBgColor),
                    contentAlignment = Alignment.Center,
                ) {
                    IconButton(
                        onClick = {
                            when (state.micState) {
                                MicState.LISTENING -> vm.stopListening()
                                MicState.IDLE      -> requestMic()
                                else               -> { /* CORRECT/WRONG — do nothing, auto-advances */ }
                            }
                        },
                        modifier = Modifier.size(80.dp),
                    ) {
                        Icon(
                            imageVector = if (isListening) Icons.Filled.Close else Icons.Filled.PlayArrow,
                            contentDescription = if (isListening) "Stop" else "Speak",
                            tint = micContentColor,
                            modifier = Modifier.size(36.dp),
                        )
                    }
                }
            }

            // ── Bottom nav bar ────────────────────────────────────────────────
            Surface(
                color = BottomBg,
                shadowElevation = 10.dp,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Button(
                        onClick = { vm.prev() },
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

                    Button(
                        onClick = { vm.next() },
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
