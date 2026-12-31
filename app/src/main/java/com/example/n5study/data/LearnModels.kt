package com.example.n5study.data

/** One N5 vocabulary item. `example` stays empty until examples are authored. */
data class VocabItem(
    val id: String,
    val kana: String,
    val kanji: String,
    val romaji: String,
    val meaning: String,
    val partOfSpeech: String,
    val topic: String,
    val example: String,
    val reviewed: Boolean,
)

/** One N5 kanji with source-derived readings and example words. */
data class ExampleWord(val word: String, val kana: String, val meaning: String)

data class KanjiItem(
    val id: String,
    val character: String,
    val meanings: List<String>,
    val onyomi: List<String>,
    val kunyomi: List<String>,
    val exampleWords: List<ExampleWord>,
    val reviewed: Boolean,
)

/** One N5 grammar pattern. Authored later; all fields required once present. */
data class GrammarItem(
    val id: String,
    val pattern: String,
    val meaning: String,
    val formation: String,
    val examples: List<String>,
    val commonMistake: String,
    val reviewed: Boolean,
)
