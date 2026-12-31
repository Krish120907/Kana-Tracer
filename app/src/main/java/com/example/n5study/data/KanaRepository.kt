package com.example.n5study.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray

/**
 * Loads [KanaData] from the read-only app assets, off the main thread.
 * Result is cached in memory after the first load.
 */
object KanaRepository {

    @Volatile private var cache: KanaData? = null

    suspend fun load(context: Context): KanaData {
        cache?.let { return it }
        return withContext(Dispatchers.IO) {
            val app = context.applicationContext
            val items  = parseKana(app)
            val strokes = parseStrokes(app)
            KanaData(items, strokes).also { cache = it }
        }
    }

    private fun parseKana(context: Context): List<KanaItem> {
        val json = JSONArray(context.assets.open("kana.json").bufferedReader().use { it.readText() })
        return List(json.length()) { i ->
            val o = json.getJSONObject(i)
            KanaItem(
                id       = o.getString("id"),
                kana     = o.getString("kana"),
                romaji   = o.optString("romaji"),
                script   = o.getString("script"),
                category = o.getString("category"),
                reviewed = o.getBoolean("reviewed"),
            )
        }
    }

    private fun parseStrokes(context: Context): Map<String, StrokeData> {
        val json = JSONArray(context.assets.open("strokes.json").bufferedReader().use { it.readText() })
        val map  = HashMap<String, StrokeData>(json.length())
        for (i in 0 until json.length()) {
            val o      = json.getJSONObject(i)
            val id     = o.getString("id")
            val sArr   = o.getJSONArray("strokes")
            val strokes = List(sArr.length()) { s ->
                val pts = sArr.getJSONArray(s)
                List(pts.length()) { p ->
                    val pt = pts.getJSONArray(p)
                    floatArrayOf(pt.getDouble(0).toFloat(), pt.getDouble(1).toFloat())
                }
            }
            map[id] = StrokeData(id, o.getString("char"), o.getInt("strokeCount"), strokes)
        }
        return map
    }
}
