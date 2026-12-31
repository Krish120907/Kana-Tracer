package com.example.n5study.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ListeningRepositoryTest {

    private val minimalJson = """
    [
      {
        "id": "l-01",
        "type": "task",
        "situation": "Test situation.",
        "audioScript": "テストです。",
        "speakerPitches": [1.0, 1.2],
        "prompt": "どれですか。",
        "choices": ["A", "B", "C", "D"],
        "answerIndex": 1,
        "explanation": "Bが正解です。",
        "reviewed": false
      }
    ]
    """.trimIndent()

    @Test
    fun `parse returns correct item count and id`() {
        val items = ListeningRepository.parse(minimalJson)
        assertEquals(1, items.size)
        assertEquals("l-01", items[0].id)
    }

    @Test
    fun `speakerPitches are parsed correctly`() {
        val item = ListeningRepository.parse(minimalJson)[0]
        assertEquals(2, item.speakerPitches.size)
        assertEquals(1.0f, item.speakerPitches[0], 0.001f)
        assertEquals(1.2f, item.speakerPitches[1], 0.001f)
    }

    @Test
    fun `all items default to reviewed false`() {
        val items = ListeningRepository.parse(minimalJson)
        items.forEach { assertFalse("${it.id} should be unreviewed", it.reviewed) }
    }

    @Test
    fun `real listening json has 20 items with correct type distribution`() {
        val json = java.io.File("src/main/assets/listening.json").readText()
        val items = ListeningRepository.parse(json)
        assertEquals(20, items.size)
        assertEquals(7, items.count { it.type == "task" })
        assertEquals(6, items.count { it.type == "key-point" })
        assertEquals(7, items.count { it.type == "quick-response" })
    }

    @Test
    fun `every answer index is within choices bounds`() {
        val json = java.io.File("src/main/assets/listening.json").readText()
        val items = ListeningRepository.parse(json)
        items.forEach { item ->
            assertTrue(
                "answerIndex ${item.answerIndex} out of range for ${item.id}",
                item.answerIndex in item.choices.indices,
            )
        }
    }

    @Test
    fun `quick-response items have exactly 3 choices, task and key-point have 4`() {
        val json = java.io.File("src/main/assets/listening.json").readText()
        val items = ListeningRepository.parse(json)
        items.forEach { item ->
            val expected = if (item.type == "quick-response") 3 else 4
            assertEquals("${item.id} should have $expected choices", expected, item.choices.size)
        }
    }
}
