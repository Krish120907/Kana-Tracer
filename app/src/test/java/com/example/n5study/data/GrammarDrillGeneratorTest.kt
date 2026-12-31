package com.example.n5study.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GrammarDrillGeneratorTest {

    private fun fakeGrammar(): List<GrammarItem> = listOf(
        GrammarItem(
            id = "g-wa", pattern = "〜は", meaning = "topic marker", formation = "N + は",
            examples = listOf(GrammarExample("私は学生です。", "", "I am a student.")),
            commonMistake = "Don't use が here.", notes = "", tags = listOf("particle"), reviewed = false,
        ),
        GrammarItem(
            id = "g-ga", pattern = "〜が", meaning = "subject marker", formation = "N + が",
            examples = listOf(GrammarExample("猫が好きです。", "", "I like cats.")),
            commonMistake = "Don't omit が.", notes = "", tags = listOf("particle"), reviewed = false,
        ),
        GrammarItem(
            id = "g-o", pattern = "〜を", meaning = "object marker", formation = "N + を",
            examples = listOf(GrammarExample("本を読みます。", "", "I read a book.")),
            commonMistake = "Don't drop を.", notes = "", tags = listOf("particle"), reviewed = false,
        ),
        GrammarItem(
            id = "g-ni", pattern = "〜に", meaning = "direction/time", formation = "N + に",
            examples = listOf(GrammarExample("学校に行きます。", "", "I go to school.")),
            commonMistake = "Don't use で here.", notes = "", tags = listOf("particle"), reviewed = false,
        ),
    )

    @Test
    fun `generates one question per grammar item using example sentence`() {
        val qs = GrammarDrillGenerator.generate(fakeGrammar(), seed = 1L, limit = 20)
        assertTrue("Expected at least 4 questions, got ${qs.size}", qs.size >= 4)
    }

    @Test
    fun `prompt contains blank marker and not the original particle`() {
        val qs = GrammarDrillGenerator.generate(fakeGrammar(), seed = 1L)
        val q = qs.first { it.patternId == "g-wa" }
        assertTrue("Prompt should contain ___", q.prompt.contains("___"))
        // The correct form 'は' should not remain at the blanked position
        assertTrue("Prompt should not still contain the full original", q.prompt != "私は学生です。")
    }

    @Test
    fun `answer choice is present in choices and index is correct`() {
        val qs = GrammarDrillGenerator.generate(fakeGrammar(), seed = 42L)
        for (q in qs) {
            assertEquals(4, q.choices.size)
            val correct = q.choices[q.answerIndex]
            val form = GrammarDrillGenerator.extractForm(
                fakeGrammar().first { it.id == q.patternId }.pattern
            )
            assertEquals("Answer should equal extracted form", form, correct)
        }
    }

    @Test
    fun `extract form strips tilde and parenthetical`() {
        assertEquals("は", GrammarDrillGenerator.extractForm("〜は"))
        assertEquals("に", GrammarDrillGenerator.extractForm("〜に（time）"))
        assertEquals("ではありません", GrammarDrillGenerator.extractForm("〜ではありません / 〜じゃない"))
        assertEquals("て", GrammarDrillGenerator.extractForm("〜て"))
    }

    @Test
    fun `limit is respected`() {
        val qs = GrammarDrillGenerator.generate(fakeGrammar(), seed = 0L, limit = 2)
        assertTrue(qs.size <= 2)
    }
}
