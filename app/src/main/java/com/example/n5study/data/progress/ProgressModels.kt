package com.example.n5study.data.progress

/** Scheduling state for one study item (vocab, kanji, grammar or kana id). */
data class ItemProgress(
    val level: Int = 0,
    val dueDay: Long = 0,
    val seen: Int = 0,
    val correct: Int = 0,
) {
    val introduced: Boolean get() = seen > 0
}

/** Progress snapshot for Home and Learn. */
data class ProgressSnapshot(
    val items: Map<String, ItemProgress>,
    val newToday: Int,
    val todayDay: Long,
    val history: Map<Long, Int>,
) {
    fun levelOf(id: String): Int = items[id]?.level ?: 0
    fun dueIds(todayDay: Long = this.todayDay): List<String> =
        items.filter { ReviewScheduler.isDue(it.value.level, it.value.dueDay, todayDay) }.keys.toList()
    fun streak(): Int {
        var day = todayDay
        if (history[day] == null && history[day - 1] == null) return 0
        if (history[day] == null) day -= 1
        var count = 0
        while (history[day] != null && history[day]!! > 0) {
            count += 1; day -= 1
        }
        return count
    }
}

/** One flashcard regardless of item type. */
data class Flashcard(
    val id: String,
    val kind: String,     // vocab | kanji | grammar | kana
    val front: String,
    val back: String,
    val detail: String = "",
)

/** Builds today's queue: due cards first, then new cards up to the daily limit. */
object FlashcardQueue {

    fun build(
        cards: List<Flashcard>,
        snapshot: ProgressSnapshot,
        dailyNewLimit: Int,
        todayDay: Long,
    ): List<Flashcard> {
        val due = mutableListOf<Flashcard>()
        val fresh = mutableListOf<Flashcard>()
        for (card in cards) {
            val progress = snapshot.items[card.id]
            when {
                progress == null -> fresh.add(card)
                ReviewScheduler.isDue(progress.level, progress.dueDay, todayDay) -> due.add(card)
            }
        }
        val allowance = (dailyNewLimit - snapshot.newToday).coerceAtLeast(0)
        return due + fresh.take(allowance)
    }
}
