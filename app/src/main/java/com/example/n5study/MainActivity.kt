package com.example.n5study

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.view.WindowCompat
import com.example.n5study.ui.screens.practice.KanaTraceScreen
import com.example.n5study.ui.theme.N5Theme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        WindowCompat.getInsetsController(window, window.decorView).apply {
            isAppearanceLightStatusBars = true
            isAppearanceLightNavigationBars = true
        }
        setContent {
            N5Theme {
                KanaTraceScreen(onBack = { /* top-level screen, nothing to go back to */ })
            }
        }
    }
}
