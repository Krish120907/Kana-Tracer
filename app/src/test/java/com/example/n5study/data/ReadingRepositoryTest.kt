package com.example.n5study.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ReadingRepositoryTest {

    private val sampleJson = """
    [
      {
        "id": "r-01",
        "title": "テスト",
        "passage": "これはテストです。",
        "questions": [
          {
            "id": "r-01-q1",
            "prompt": "これはなんですか。",
            "choices": ["テスト", "ほん", "えんぴつ", "かばん"],
            "answerIndex": 0,
            "explanation": "文中に「これはテストです」とあります。",
            "reviewed": false
          }
        ],
        "reviewed": false
      }
    ]
    """.trimIndent()

    @Test
    fun `parse returns correct passage count and id`() {
        val passages = ReadingRepository.parse(sampleJson)
        assertEquals(1, passages.size)
        assertEquals("r-01", passages[0].id)
    }

    @Test
    fun `questions are parsed with correct answer index and choices`() {
        val q = ReadingRepository.parse(sampleJson)[0].questions[0]
        assertEquals("r-01-q1", q.id)
        assertEquals(4, q.choices.size)
        assertEquals(0, q.answerIndex)
        assertTrue(q.choices[q.answerIndex] == "テスト")
    }

    @Test
    fun `all passages default to reviewed false`() {
        val passages = ReadingRepository.parse(sampleJson)
        passages.forEach { p ->
            assertFalse("Passage ${p.id} should be unreviewed", p.reviewed)
            p.questions.forEach { q -> assertFalse("Question ${q.id} should be unreviewed", q.reviewed) }
        }
    }

    @Test
    fun `real reading json has 6 passages and 17 questions`() {
        val json = java.io.File("src/main/assets/reading.json").readText()
        val passages = ReadingRepository.parse(json)
        assertEquals(6, passages.size)
        val totalQ = passages.sumOf { it.questions.size }
        assertEquals(17, totalQ)
    }

    @Test
    fun `every answer index is within choices bounds`() {
        val json = java.io.File("src/main/assets/reading.json").readText()
        val passages = ReadingRepository.parse(json)
        passages.forEach { p ->
            p.questions.forEach { q ->
                assertTrue(
                    "answerIndex ${q.answerIndex} out of range for ${q.id}",
                    q.answerIndex in q.choices.indices,
                )
            }
        }
    }
}
