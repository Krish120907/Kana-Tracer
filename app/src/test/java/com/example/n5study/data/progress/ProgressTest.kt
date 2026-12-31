package com.example.n5study.data.progress

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ReviewSchedulerTest {

    @Test
    fun `correct answers raise the level and schedule by interval table`() {
        assertEquals(1 to 10L, ReviewScheduler.next(0, correct = true, todayDay = 9))
        assertEquals(2 to 103L, ReviewScheduler.next(1, correct = true, todayDay = 100))
        assertEquals(5 to 130L, ReviewScheduler.next(4, correct = true, todayDay = 100))
    }

    @Test
    fun `level caps at five`() {
        assertEquals(5 to 130L, ReviewScheduler.next(5, correct = true, todayDay = 100))
    }

    @Test
    fun `wrong answers lower the level and review sooner`() {
        assertEquals(2 to 103L, ReviewScheduler.next(3, correct = false, todayDay = 100))
        assertEquals(0 to 100L, ReviewScheduler.next(0, correct = false, todayDay = 100))
    }

    @Test
    fun `due items are those whose due day has arrived`() {
        assertTrue(ReviewScheduler.isDue(2, 100, 100))
        assertTrue(ReviewScheduler.isDue(2, 99, 100))
        assertFalse(ReviewScheduler.isDue(2, 101, 100))
    }
}

class FlashcardQueueTest {

    private fun card(id: String) = Flashcard(id, "vocab", id, "meaning of $id")

    @Test
    fun `queue lists due cards then new cards up to the daily allowance`() {
        val today = 50L
        val snapshot = ProgressSnapshot(
            items = mapOf(
                "a" to ItemProgress(level = 1, dueDay = today, seen = 2, correct = 1),
                "b" to ItemProgress(level = 3, dueDay = today + 5, seen = 2, correct = 2),
            ),
            newToday = 2,
            todayDay = today,
            history = emptyMap(),
        )
        val cards = listOf(card("a"), card("b"), card("c"), card("d"), card("e"))
        val queue = FlashcardQueue.build(cards, snapshot, dailyNewLimit = 4, todayDay = today)
        assertEquals(listOf("a", "c", "d"), queue.map { it.id })
    }

    @Test
    fun `no new cards once the daily limit is used`() {
        val snapshot = ProgressSnapshot(emptyMap(), newToday = 10, todayDay = 1L, history = emptyMap())
        val queue = FlashcardQueue.build(listOf(card("x")), snapshot, dailyNewLimit = 10, todayDay = 1L)
        assertTrue(queue.isEmpty())
    }

    @Test
    fun `snapshot computes due ids and streak`() {
        val snapshot = ProgressSnapshot(
            items = mapOf(
                "due" to ItemProgress(level = 2, dueDay = 5),
                "later" to ItemProgress(level = 2, dueDay = 6),
            ),
            newToday = 0, todayDay = 5,
            history = mapOf(3L to 4, 4L to 2, 5L to 1),
        )
        assertEquals(listOf("due"), snapshot.dueIds())
        assertEquals(3, snapshot.streak())
    }
}
