package com.example.n5study.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray

object ListeningRepository {

    suspend fun items(context: Context): List<ListeningItem> = withContext(Dispatchers.IO) {
        val text = context.assets.open("listening.json").bufferedReader().readText()
        parse(text)
    }

    fun parse(json: String): List<ListeningItem> {
        val arr = JSONArray(json)
        return List(arr.length()) { i ->
            val o = arr.getJSONObject(i)
            val pitchArr = o.getJSONArray("speakerPitches")
            val choicesArr = o.getJSONArray("choices")
            ListeningItem(
                id = o.getString("id"),
                type = o.getString("type"),
                situation = o.optString("situation", ""),
                audioScript = o.getString("audioScript"),
                speakerPitches = List(pitchArr.length()) { j -> pitchArr.getDouble(j).toFloat() },
                prompt = o.getString("prompt"),
                choices = List(choicesArr.length()) { j -> choicesArr.getString(j) },
                answerIndex = o.getInt("answerIndex"),
                explanation = o.optString("explanation", ""),
                reviewed = o.optBoolean("reviewed", false),
            )
        }
    }
}
