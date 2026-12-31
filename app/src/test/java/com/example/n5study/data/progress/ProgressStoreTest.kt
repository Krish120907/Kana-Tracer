package com.example.n5study.data.progress

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.json.JSONObject

class ProgressStoreTest {

    @get:Rule val tmp = TemporaryFolder()

    private fun store() = ProgressStore(tmp.newFile("progress-${System.nanoTime()}.json"))

    @Test
    fun `answers update levels, history and the daily new-word counter`() {
        val s = store()
        s.load()
        s.record("vocab-1", correct = true)
        s.record("vocab-1", correct = false)
        s.record("vocab-2", correct = true)
        val snap = s.current()
        assertEquals(0, snap.items.getValue("vocab-1").level) // raised then lowered
        assertEquals(2, snap.items.getValue("vocab-1").seen)
        assertEquals(1, snap.items.getValue("vocab-2").level)
        assertEquals(2, snap.newToday)
        assertEquals(3, snap.history.values.sum())
    }

    @Test
    fun `progress survives a restart through the same file`() {
        val file = tmp.newFile("progress.json")
        val first = ProgressStore(file)
        first.load()
        first.record("kana-3042", correct = true)
        first.record("grammar-wa", correct = true)
        val exported = first.exportJson()

        val second = ProgressStore(file)
        val reloaded = second.load()
        assertEquals(first.current().items.keys, reloaded.items.keys)
        assertEquals(first.current().items.getValue("kana-3042"), reloaded.items.getValue("kana-3042"))
        assertEquals(first.current().streak(), reloaded.streak())

        val third = ProgressStore(tmp.newFile("other.json"))
        third.load()
        val imported = third.importJson(exported)
        assertEquals(reloaded.items, imported.items)
    }

    @Test
    fun `exported document is plain JSON with expected keys`() {
        val s = store()
        s.load()
        s.record("vocab-9", correct = true)
        val root = JSONObject(s.exportJson())
        assertEquals(1, root.getInt("version"))
        assertTrue(root.getJSONObject("items").has("vocab-9"))
        assertTrue(root.getJSONObject("history").length() >= 1)
    }
}
