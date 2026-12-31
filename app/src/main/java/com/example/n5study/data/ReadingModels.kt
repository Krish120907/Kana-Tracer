package com.example.n5study.data

data class ReadingQuestion(
    val id: String,
    val prompt: String,
    val choices: List<String>,
    val answerIndex: Int,
    val explanation: String,
    val reviewed: Boolean,
)

data class ReadingPassage(
    val id: String,
    val title: String,
    val titleFurigana: String,
    val passage: String,
    val passageFurigana: String,
    val level: String,
    val topic: String,
    val questions: List<ReadingQuestion>,
    val reviewed: Boolean,
)
