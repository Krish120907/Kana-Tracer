package com.example.n5study.data

data class ListeningItem(
    val id: String,
    val type: String,          // "task" | "key-point" | "quick-response"
    val situation: String,
    val audioScript: String,
    val speakerPitches: List<Float>,
    val prompt: String,
    val choices: List<String>,
    val answerIndex: Int,
    val explanation: String,
    val reviewed: Boolean,
)
