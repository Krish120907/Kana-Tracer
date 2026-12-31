package com.example.n5study.ui.screens.learn

import com.example.n5study.data.KanaItem
import com.example.n5study.data.KanjiItem
import com.example.n5study.data.GrammarExample
import com.example.n5study.data.GrammarItem
import com.example.n5study.data.VocabItem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LearnFiltersTest {

    private fun kana(k: String, romaji: String) = KanaItem("kana-$k", k, romaji, "hiragana", "base", false)
    private fun vocab(kana: String, kanji: String, romaji: String, meaning: String, topic: String = "noun") =
        VocabItem("v-$kana", kana, kanji, romaji, meaning, "noun", topic, null, false)
    private fun grammar(
        id: String,
        pattern: String,
        meaning: String,
        tags: List<String> = listOf("particle"),
        jaExamples: List<String> = listOf("私は学生です。", "これは本です。", "あれは山です。"),
        enExamples: List<String> = listOf("I am a student.", "This is a book.", "That is a mountain."),
    ) = GrammarItem(
        id = id, pattern = pattern, meaning = meaning, formation = "Noun + $pattern",
        examples = jaExamples.zip(enExamples).map { (ja, en) -> GrammarExample(ja, "", en) },
        commonMistake = "", notes = "", tags = tags, reviewed = false,
    )
    private fun kanji(ch: String, meanings: List<String>, on: List<String>, kun: List<String>) =
        KanjiItem("kanji-$ch", ch, meanings, on, kun, emptyList(), false)

    @Test
    fun `kana search matches character and romaji`() {
        val items = listOf(kana("あ", "a"), kana("き", "ki"), kana("きゃ", ""))
        assertEquals(listOf("あ"), LearnFilters.kana(items, "a").map { it.kana })
        assertEquals(listOf("き"), LearnFilters.kana(items, "KI").map { it.kana })
        assertEquals(3, LearnFilters.kana(items, "").size)
    }

    @Test
    fun `vocab search matches kana kanji romaji meaning and topic`() {
        val items = listOf(
            vocab("あお", "青", "ao", "blue"),
            vocab("あかい", "赤い", "akai", "red", topic = "adjective"),
            vocab("ねこ", "", "neko", "cat"),
        )
        assertEquals(1, LearnFilters.vocab(items, "blue").size)
        assertEquals(1, LearnFilters.vocab(items, "赤い").size)
        assertEquals(1, LearnFilters.vocab(items, "neko").size)
        assertEquals(1, LearnFilters.vocab(items, "adj").size)
        assertEquals(3, LearnFilters.vocab(items, "").size)
        assertEquals(0, LearnFilters.vocab(items, "dog").size)
    }

    @Test
    fun `kanji search matches character meanings and readings`() {
        val items = listOf(
            kanji("日", listOf("day", "sun"), listOf("ニチ"), listOf("ひ")),
            kanji("国", listOf("country"), listOf("コク"), listOf("くに")),
        )
        assertEquals(listOf("日"), LearnFilters.kanji(items, "sun").map { it.character })
        assertEquals(listOf("国"), LearnFilters.kanji(items, "country").map { it.character })
        assertEquals(listOf("日"), LearnFilters.kanji(items, "ニチ").map { it.character })
        assertEquals(listOf("日"), LearnFilters.kanji(items, "ひ").map { it.character })
        assertEquals(2, LearnFilters.kanji(items, "").size)
    }

    @Test
    fun `search trims and lowercases the query`() {
        val items = listOf(kana("あ", "a"))
        assertTrue(LearnFilters.kana(items, "  A ").isNotEmpty())
    }

    @Test
    fun `grammar search matches pattern meaning tag and example text`() {
        val items = listOf(
            grammar("grammar-wa", "〜は", "as for; topic marker"),
            grammar(
                "grammar-ya", "〜や", "and (non-exhaustive list)", tags = listOf("listing"),
                jaExamples = listOf("机の上に本や雑誌があります。", "肉や野菜を買いました。", "ペンや紙が要ります。"),
                enExamples = listOf("There are books and magazines.", "I bought meat and vegetables.", "I need pens and paper."),
            ),
        )
        assertEquals(listOf("〜は"), LearnFilters.grammar(items, "topic").map { it.pattern })
        assertEquals(listOf("〜や"), LearnFilters.grammar(items, "listing").map { it.pattern })
        assertEquals(listOf("〜は"), LearnFilters.grammar(items, "は").map { it.pattern })
        assertEquals(listOf("〜は"), LearnFilters.grammar(items, "student").map { it.pattern })
        assertEquals(2, LearnFilters.grammar(items, "").size)
        assertEquals(0, LearnFilters.grammar(items, "causative").size)
    }
}
