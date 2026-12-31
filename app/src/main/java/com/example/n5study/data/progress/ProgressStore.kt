package com.example.n5study.data.progress

import android.content.Context
import org.json.JSONObject
import java.io.File

/**
 * Progress persistence: a JSON file saved atomically off the main thread.
 * Supports export/import of the same JSON document.
 */
class ProgressStore(private val file: File) {

    constructor(context: Context) : this(File(context.filesDir, "progress.json"))

    @Volatile private var snapshot: ProgressSnapshot = ProgressSnapshot(emptyMap(), 0, epochDayNow(), emptyMap())

    /**
     * Synchronous by design: ViewModels call these from Dispatchers.IO so
     * writes stay off the main thread.
     */
    fun load(): ProgressSnapshot {
        if (file.exists()) {
            runCatching { parse(file.readText()) }.getOrNull()?.also { snapshot = it }
        } else {
            snapshot = ProgressSnapshot(emptyMap(), 0, epochDayNow(), emptyMap())
        }
        return snapshot
    }

    fun current(): ProgressSnapshot = snapshot

    fun record(itemId: String, correct: Boolean): ProgressSnapshot {
        val today = epochDayNow()
        val items = snapshot.items.toMutableMap()
        val old = items[itemId] ?: ItemProgress()
        val wasNew = !old.introduced
        val (level, due) = ReviewScheduler.next(old.level, correct, today)
        items[itemId] = old.copy(
            level = level,
            dueDay = due,
            seen = old.seen + 1,
            correct = old.correct + if (correct) 1 else 0,
        )
        val history = snapshot.history.toMutableMap()
        history[today] = (history[today] ?: 0) + 1
        val newToday = if (today == snapshot.todayDay) {
            if (wasNew) snapshot.newToday + 1 else snapshot.newToday
        } else 0
        snapshot = ProgressSnapshot(items, newToday, today, history)
        saveLocked()
        return snapshot
    }

    private fun saveLocked() {
        val dir = file.parentFile
        if (dir != null && !dir.exists()) dir.mkdirs()
        val tmp = File(file.parentFile, file.name + ".tmp")
        tmp.writeText(encode(snapshot))
        if (!tmp.renameTo(file)) {
            file.writeText(encode(snapshot))
            tmp.delete()
        }
    }

    fun exportJson(): String = encode(snapshot)

    fun importJson(text: String): ProgressSnapshot {
        val parsed = parse(text)
        snapshot = parsed
        saveLocked()
        return parsed
    }

    private fun encode(s: ProgressSnapshot): String {
        val root = JSONObject()
        root.put("version", 1)
        val items = JSONObject()
        s.items.forEach { (id, p) ->
            val o = JSONObject()
            o.put("level", p.level); o.put("due", p.dueDay)
            o.put("seen", p.seen); o.put("correct", p.correct)
            items.put(id, o)
        }
        root.put("items", items)
        root.put("todayDay", s.todayDay)
        root.put("newToday", s.newToday)
        val history = JSONObject()
        s.history.forEach { (day, count) -> history.put(day.toString(), count) }
        root.put("history", history)
        return root.toString()
    }

    private fun parse(text: String): ProgressSnapshot {
        val root = JSONObject(text)
        val items = mutableMapOf<String, ItemProgress>()
        val itemMap = root.optJSONObject("items") ?: JSONObject()
        itemMap.keys().forEach { id ->
            val o = itemMap.getJSONObject(id)
            items[id] = ItemProgress(
                level = o.optInt("level", 0),
                dueDay = o.optLong("due", 0),
                seen = o.optInt("seen", 0),
                correct = o.optInt("correct", 0),
            )
        }
        val history = mutableMapOf<Long, Int>()
        val hist = root.optJSONObject("history") ?: JSONObject()
        hist.keys().forEach { day -> history[day.toLong()] = hist.optInt(day, 0) }
        return ProgressSnapshot(
            items = items,
            newToday = root.optInt("newToday", 0),
            todayDay = root.optLong("todayDay", epochDayNow()),
            history = history,
        )
    }

    companion object {
        fun epochDayNow(): Long = System.currentTimeMillis() / 86_400_000L
    }
}
