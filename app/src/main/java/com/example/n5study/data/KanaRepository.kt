package com.example.n5study.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray

/** Loads kana and stroke JSON from read-only assets, off the main thread. */
object KanaRepository {

    @Volatile private var cached: KanaData? = null

    suspend fun load(context: Context): KanaData {
        cached?.let { return it }
        return withContext(Dispatchers.IO) {
            val app = context.applicationContext
            val items = mutableListOf<KanaItem>()
            val kanaArr = JSONArray(app.assets.open("kana.json").bufferedReader().use { it.readText() })
            for (i in 0 until kanaArr.length()) {
                val o = kanaArr.getJSONObject(i)
                items.add(
                    KanaItem(
                        id = o.getString("id"),
                        kana = o.getString("kana"),
                        romaji = o.optString("romaji"),
                        script = o.getString("script"),
                        category = o.getString("category"),
                        reviewed = o.getBoolean("reviewed"),
                    )
                )
            }
            val strokes = mutableMapOf<String, StrokeData>()
            val strokeArr = JSONArray(app.assets.open("strokes.json").bufferedReader().use { it.readText() })
            for (i in 0 until strokeArr.length()) {
                val o = strokeArr.getJSONObject(i)
                val id = o.getString("id")
                val strokeList = mutableListOf<List<FloatArray>>()
                val arr = o.getJSONArray("strokes")
                for (s in 0 until arr.length()) {
                    val pts = mutableListOf<FloatArray>()
                    val stroke = arr.getJSONArray(s)
                    for (p in 0 until stroke.length()) {
                        val pt = stroke.getJSONArray(p)
                        pts.add(floatArrayOf(pt.getDouble(0).toFloat(), pt.getDouble(1).toFloat()))
                    }
                    strokeList.add(pts)
                }
                strokes[id] = StrokeData(id, o.getString("char"), o.getInt("strokeCount"), strokeList)
            }
            KanaData(items, strokes).also { cached = it }
        }
    }
}
