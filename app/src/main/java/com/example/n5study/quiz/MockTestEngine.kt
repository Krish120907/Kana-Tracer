package com.example.n5study.quiz

import com.example.n5study.data.QuizQuestion
import com.example.n5study.data.QuizSet

/** Scoring and progress for a single mock test run. */
data class MockTestState(
    val set: QuizSet,
    val answers: Map<String, Int> = emptyMap(),   // questionId -> chosen index
    val startMs: Long = System.currentTimeMillis(),
    val finishedMs: Long? = null,
) {
    val totalQuestions: Int get() = set.questions.size
    val answered: Int get() = answers.size
    val finished: Boolean get() = finishedMs != null

    /** Null until the question has been answered. */
    fun wasCorrect(q: QuizQuestion): Boolean? {
        val chosen = answers[q.id] ?: return null
        return chosen == q.answerIndex
    }

    val score: Int get() = set.questions.count { wasCorrect(it) == true }

    val elapsedSeconds: Long get() {
        val end = finishedMs ?: System.currentTimeMillis()
        return (end - startMs) / 1000L
    }

    val timeLimitSeconds: Long get() = set.timeLimitMinutes * 60L

    val timeExpired: Boolean get() = elapsedSeconds >= timeLimitSeconds

    fun sectionScore(section: String): Pair<Int, Int> {
        val qs = set.questions.filter { it.section == section }
        return Pair(qs.count { wasCorrect(it) == true }, qs.size)
    }
}

object MockTestEngine {

    /** Record an answer. Returns the updated state. */
    fun answer(state: MockTestState, questionId: String, choiceIndex: Int): MockTestState {
        if (state.finished || state.answers.containsKey(questionId)) return state
        val newAnswers = state.answers + (questionId to choiceIndex)
        val done = newAnswers.size >= state.totalQuestions
        return state.copy(
            answers = newAnswers,
            finishedMs = if (done) System.currentTimeMillis() else null,
        )
    }

    /** Force-finish when timer expires. */
    fun finish(state: MockTestState): MockTestState =
        if (state.finished) state else state.copy(finishedMs = System.currentTimeMillis())

    /** Percentage score 0–100. */
    fun percent(state: MockTestState): Int =
        if (state.totalQuestions == 0) 0
        else (state.score * 100) / state.totalQuestions
}
