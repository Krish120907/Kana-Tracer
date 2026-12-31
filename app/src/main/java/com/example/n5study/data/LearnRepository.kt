package com.example.n5study.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray

/** Loads vocab, kanji and grammar JSON assets off the main thread. */
object LearnRepository {

    @Volatile private var vocabCache: List<VocabItem>? = null
    @Volatile private var kanjiCache: List<KanjiItem>? = null

    suspend fun vocab(context: Context): List<VocabItem> {
        vocabCache?.let { return it }
        return withContext(Dispatchers.IO) {
            val app = context.applicationContext
            val arr = JSONArray(readAsset(app, "vocab.json"))
            val items = buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    add(
                        VocabItem(
                            id = o.getString("id"),
                            kana = o.getString("kana"),
                            kanji = o.optString("kanji"),
                            romaji = o.optString("romaji"),
                            meaning = o.getString("meaning"),
                            partOfSpeech = o.optString("partOfSpeech"),
                            topic = o.optString("topic"),
                            example = o.optJSONObject("example")?.let { ex ->
                                VocabExample(
                                    ja = ex.optString("ja"),
                                    furigana = ex.optString("furigana"),
                                    en = ex.optString("en"),
                                    tatoebaId = ex.optString("tatoebaId").takeIf { it.isNotEmpty() },
                                )
                            },
                            reviewed = o.getBoolean("reviewed"),
                        )
                    )
                }
            }
            items.also { vocabCache = it }
        }
    }

    suspend fun kanji(context: Context): List<KanjiItem> {
        kanjiCache?.let { return it }
        return withContext(Dispatchers.IO) {
            val app = context.applicationContext
            val arr = JSONArray(readAsset(app, "kanji.json"))
            val items = buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    val examples = mutableListOf<ExampleWord>()
                    val exArr = o.optJSONArray("exampleWords") ?: JSONArray()
                    for (e in 0 until exArr.length()) {
                        val w = exArr.getJSONObject(e)
                        examples.add(
                            ExampleWord(
                                word = w.getString("word"),
                                kana = w.getString("kana"),
                                meaning = w.optString("meaning"),
                            )
                        )
                    }
                    add(
                        KanjiItem(
                            id = o.getString("id"),
                            character = o.getString("character"),
                            meanings = o.optJSONArray("meanings")?.toStringList() ?: emptyList(),
                            onyomi = o.optJSONArray("onyomi")?.toStringList() ?: emptyList(),
                            kunyomi = o.optJSONArray("kunyomi")?.toStringList() ?: emptyList(),
                            exampleWords = examples,
                            reviewed = o.getBoolean("reviewed"),
                        )
                    )
                }
            }
            items.also { kanjiCache = it }
        }
    }

    /** Grammar asset does not exist yet; returns empty until a source is approved. */
    suspend fun grammar(context: Context): List<GrammarItem> {
        val app = context.applicationContext
        return withContext(Dispatchers.IO) {
            val text = runCatching { app.assets.open("grammar.json").bufferedReader().use { it.readText() } }
                .getOrNull() ?: return@withContext emptyList()
            val arr = JSONArray(text)
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    add(
                        GrammarItem(
                            id = o.getString("id"),
                            pattern = o.getString("pattern"),
                            meaning = o.getString("meaning"),
                            formation = o.getString("formation"),
                            examples = buildList {
                                val exArr = o.optJSONArray("examples") ?: JSONArray()
                                for (e in 0 until exArr.length()) {
                                    val x = exArr.getJSONObject(e)
                                    add(
                                        GrammarExample(
                                            ja = x.optString("ja"),
                                            furigana = x.optString("furigana"),
                                            en = x.optString("en"),
                                        )
                                    )
                                }
                            },
                            commonMistake = o.optString("commonMistake"),
                            notes = o.optString("notes"),
                            tags = o.optJSONArray("tags")?.toStringList() ?: emptyList(),
                            reviewed = o.getBoolean("reviewed"),
                        )
                    )
                }
            }
        }
    }

    private fun JSONArray.toStringList(): List<String> =
        List(length()) { optString(it) }.filter { it.isNotBlank() }

    private fun readAsset(app: Context, name: String): String =
        app.assets.open(name).bufferedReader().use { it.readText() }
}
