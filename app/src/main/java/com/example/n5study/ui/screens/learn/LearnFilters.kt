package com.example.n5study.ui.screens.learn

import com.example.n5study.data.KanaItem
import com.example.n5study.data.KanjiItem
import com.example.n5study.data.GrammarExample
import com.example.n5study.data.GrammarItem
import com.example.n5study.data.VocabItem

/**
 * Pure search filters for the Learn lists so behaviour is unit-testable
 * without Android. Matching is case-insensitive on romaji/meanings.
 */
object LearnFilters {

    fun kana(items: List<KanaItem>, query: String): List<KanaItem> {
        val q = query.trim().lowercase()
        if (q.isEmpty()) return items
        return items.filter { it.kana.contains(q) || it.romaji.lowercase().contains(q) }
    }

    fun vocab(items: List<VocabItem>, query: String): List<VocabItem> {
        val q = query.trim().lowercase()
        if (q.isEmpty()) return items
        return items.filter {
            it.kana.contains(q) ||
                it.kanji.contains(q) ||
                it.romaji.lowercase().contains(q) ||
                it.meaning.lowercase().contains(q) ||
                it.topic.lowercase().contains(q)
        }
    }

    fun kanji(items: List<KanjiItem>, query: String): List<KanjiItem> {
        val q = query.trim().lowercase()
        if (q.isEmpty()) return items
        return items.filter {
            it.character.contains(q) ||
                it.meanings.any { m -> m.lowercase().contains(q) } ||
                it.onyomi.any { r -> r.contains(q) } ||
                it.kunyomi.any { r -> r.contains(q) }
        }
    }

    fun grammar(items: List<GrammarItem>, query: String): List<GrammarItem> {
        val q = query.trim().lowercase()
        if (q.isEmpty()) return items
        return items.filter {
            it.pattern.contains(q) ||
                it.meaning.lowercase().contains(q) ||
                it.formation.contains(q) ||
                it.tags.any { t -> t.lowercase().contains(q) } ||
                it.examples.any { e -> e.ja.contains(q) || e.en.lowercase().contains(q) }
        }
    }
}
