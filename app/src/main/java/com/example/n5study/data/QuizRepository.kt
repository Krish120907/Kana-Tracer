package com.example.n5study.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray

object QuizRepository {

    suspend fun sets(context: Context): List<QuizSet> = withContext(Dispatchers.IO) {
        val text = context.assets.open("questions.json").bufferedReader().readText()
        parse(text)
    }

    fun parse(json: String): List<QuizSet> {
        val arr = JSONArray(json)
        return List(arr.length()) { i ->
            val s = arr.getJSONObject(i)
            val qArr = s.getJSONArray("questions")
            QuizSet(
                setId = s.getString("setId"),
                title = s.getString("title"),
                timeLimitMinutes = s.optLong("timeLimitMinutes", 90L),
                questions = List(qArr.length()) { j ->
                    val q = qArr.getJSONObject(j)
                    val cArr = q.getJSONArray("choices")
                    val pitchArr = q.optJSONArray("speakerPitches")
                    val itemArr = q.optJSONArray("itemIds")
                    QuizQuestion(
                        id = q.getString("id"),
                        section = q.getString("section"),
                        subtype = q.optString("subtype", ""),
                        passage = q.optString("passage", "").ifEmpty { null },
                        audioScript = q.optString("audioScript", ""),
                        speakerPitches = if (pitchArr != null) List(pitchArr.length()) { k -> pitchArr.getDouble(k).toFloat() } else listOf(1.0f),
                        prompt = q.getString("prompt"),
                        choices = List(cArr.length()) { k -> cArr.getString(k) },
                        answerIndex = q.getInt("answerIndex"),
                        explanation = q.optString("explanation", ""),
                        itemIds = if (itemArr != null) List(itemArr.length()) { k -> itemArr.getString(k) } else emptyList(),
                        reviewed = q.optBoolean("reviewed", false),
                    )
                },
            )
        }
    }
}
