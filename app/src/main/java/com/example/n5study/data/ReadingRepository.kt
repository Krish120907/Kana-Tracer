package com.example.n5study.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray

object ReadingRepository {

    suspend fun passages(context: Context): List<ReadingPassage> = withContext(Dispatchers.IO) {
        val text = context.assets.open("reading.json").bufferedReader().readText()
        parse(text)
    }

    fun parse(json: String): List<ReadingPassage> {
        val arr = JSONArray(json)
        return List(arr.length()) { i ->
            val p = arr.getJSONObject(i)
            val qArr = p.getJSONArray("questions")
            ReadingPassage(
                id = p.getString("id"),
                title = p.getString("title"),
                titleFurigana = p.optString("titleFurigana", p.getString("title")),
                passage = p.getString("passage"),
                passageFurigana = p.optString("passageFurigana", p.getString("passage")),
                level = p.optString("level", "N5"),
                topic = p.optString("topic", ""),
                reviewed = p.optBoolean("reviewed", false),
                questions = List(qArr.length()) { j ->
                    val q = qArr.getJSONObject(j)
                    val cArr = q.getJSONArray("choices")
                    ReadingQuestion(
                        id = q.getString("id"),
                        prompt = q.getString("prompt"),
                        choices = List(cArr.length()) { k -> cArr.getString(k) },
                        answerIndex = q.getInt("answerIndex"),
                        explanation = q.optString("explanation", ""),
                        reviewed = q.optBoolean("reviewed", false),
                    )
                },
            )
        }
    }
}
