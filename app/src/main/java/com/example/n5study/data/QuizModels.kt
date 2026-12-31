package com.example.n5study.data

data class QuizQuestion(
    val id: String,
    val section: String,       // vocabulary | grammar | reading | listening
    val subtype: String,
    val passage: String?,      // reading sub-passages, null for other sections
    val audioScript: String,
    val speakerPitches: List<Float>,
    val prompt: String,
    val choices: List<String>,
    val answerIndex: Int,
    val explanation: String,
    val itemIds: List<String>,
    val reviewed: Boolean,
)

data class QuizSet(
    val setId: String,
    val title: String,
    val timeLimitMinutes: Long,
    val questions: List<QuizQuestion>,
)
