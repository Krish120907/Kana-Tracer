package com.example.n5study.data

/** One kana character. Romaji is empty for small kana used inside combinations. */
data class KanaItem(
    val id: String,
    val kana: String,
    val romaji: String,
    val script: String,      // hiragana | katakana
    val category: String,    // base | dakuten | handakuten | small
    val reviewed: Boolean,
)

/** KanjiVG-derived strokes, each resampled to 32 points in the 109x109 space. */
data class StrokeData(
    val id: String,
    val char: String,
    val strokeCount: Int,
    val strokes: List<List<FloatArray>>,
)

class KanaData(val items: List<KanaItem>, val strokes: Map<String, StrokeData>)
