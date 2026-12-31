package com.example.n5study.data

/** One N5 vocabulary item. `example` is filled when a licensed example exists. */
data class VocabExample(val ja: String, val furigana: String, val en: String, val tatoebaId: String?)

data class VocabItem(
    val id: String,
    val kana: String,
    val kanji: String,
    val romaji: String,
    val meaning: String,
    val partOfSpeech: String,
    val topic: String,
    val example: VocabExample?,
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

/** One furigana-annotated grammar example sentence with its translation. */
data class GrammarExample(val ja: String, val furigana: String, val en: String)

/** One N5 grammar pattern from the licensed grammar dataset. */
data class GrammarItem(
    val id: String,
    val pattern: String,
    val meaning: String,
    val formation: String,
    val examples: List<GrammarExample>,
    val commonMistake: String,
    val notes: String,
    val tags: List<String>,
    val reviewed: Boolean,
)
