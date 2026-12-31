package com.example.n5study

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.example.n5study.ui.AppRoot
import com.example.n5study.ui.theme.N5Theme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            N5Theme {
                AppRoot()
            }
        }
    }
}
