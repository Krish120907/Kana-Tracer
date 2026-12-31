package com.example.n5study.quiz

import com.example.n5study.data.QuizQuestion
import com.example.n5study.data.QuizRepository
import com.example.n5study.data.QuizSet
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MockTestEngineTest {

    private fun makeSet(nQuestions: Int = 3): QuizSet {
        val qs = List(nQuestions) { i ->
            QuizQuestion(
                id = "q$i", section = "vocabulary", subtype = "kanji-reading",
                passage = null, audioScript = "",
                speakerPitches = listOf(1.0f),
                prompt = "Question $i",
                choices = listOf("A", "B", "C", "D"),
                answerIndex = 1,
                explanation = "B is correct.",
                itemIds = emptyList(), reviewed = false,
            )
        }
        return QuizSet("set-1", "Test", 90L, qs)
    }

    @Test
    fun `correct answer increments score`() {
        val state = MockTestState(set = makeSet())
        val after = MockTestEngine.answer(state, "q0", 1)  // correct
        assertEquals(1, after.score)
        assertTrue(after.wasCorrect(after.set.questions[0]) == true)
    }

    @Test
    fun `wrong answer does not increment score`() {
        val state = MockTestState(set = makeSet())
        val after = MockTestEngine.answer(state, "q0", 0)  // wrong
        assertEquals(0, after.score)
        assertFalse(after.wasCorrect(after.set.questions[0]) == true)
    }

    @Test
    fun `unanswered question returns null for wasCorrect`() {
        val state = MockTestState(set = makeSet())
        assertNull(state.wasCorrect(state.set.questions[0]))
    }

    @Test
    fun `test finishes when last question answered`() {
        var state = MockTestState(set = makeSet(3))
        state = MockTestEngine.answer(state, "q0", 1)
        state = MockTestEngine.answer(state, "q1", 1)
        assertFalse(state.finished)
        state = MockTestEngine.answer(state, "q2", 1)
        assertTrue(state.finished)
    }

    @Test
    fun `duplicate answer is ignored`() {
        var state = MockTestState(set = makeSet())
        state = MockTestEngine.answer(state, "q0", 1)
        val before = state.answers
        state = MockTestEngine.answer(state, "q0", 0)  // duplicate
        assertEquals(before, state.answers)
    }

    @Test
    fun `percent score is calculated correctly`() {
        var state = MockTestState(set = makeSet(4))
        state = MockTestEngine.answer(state, "q0", 1) // correct
        state = MockTestEngine.answer(state, "q1", 0) // wrong
        state = MockTestEngine.answer(state, "q2", 1) // correct
        state = MockTestEngine.answer(state, "q3", 1) // correct
        assertEquals(75, MockTestEngine.percent(state))
    }

    @Test
    fun `section score counts only questions in that section`() {
        val mixed = QuizSet("s", "T", 90L, listOf(
            QuizQuestion("v1","vocabulary","",null,"",listOf(1f),"Q",listOf("A","B","C","D"),0,"",emptyList(),false),
            QuizQuestion("v2","vocabulary","",null,"",listOf(1f),"Q",listOf("A","B","C","D"),0,"",emptyList(),false),
            QuizQuestion("g1","grammar","",null,"",listOf(1f),"Q",listOf("A","B","C","D"),0,"",emptyList(),false),
        ))
        var state = MockTestState(set = mixed)
        state = MockTestEngine.answer(state, "v1", 0)
        state = MockTestEngine.answer(state, "v2", 1)  // wrong
        state = MockTestEngine.answer(state, "g1", 0)
        assertEquals(1 to 2, state.sectionScore("vocabulary"))
        assertEquals(1 to 1, state.sectionScore("grammar"))
        assertEquals(0 to 0, state.sectionScore("listening"))
    }
}

class QuizRepositoryTest {

    @Test
    fun `real questions json has 3 sets and 87 questions total`() {
        val json = java.io.File("src/main/assets/questions.json").readText()
        val sets = QuizRepository.parse(json)
        assertEquals(3, sets.size)
        assertEquals(87, sets.sumOf { it.questions.size })
    }

    @Test
    fun `all question ids are unique across sets`() {
        val json = java.io.File("src/main/assets/questions.json").readText()
        val ids = QuizRepository.parse(json).flatMap { it.questions }.map { it.id }
        assertEquals(ids.size, ids.toSet().size)
    }

    @Test
    fun `every answer index is within bounds`() {
        val json = java.io.File("src/main/assets/questions.json").readText()
        QuizRepository.parse(json).forEach { set ->
            set.questions.forEach { q ->
                assertTrue("${q.id} answerIndex out of range", q.answerIndex in q.choices.indices)
            }
        }
    }
}
