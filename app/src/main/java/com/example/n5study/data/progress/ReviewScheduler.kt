package com.example.n5study.data.progress

/**
 * Review scheduling: levels 0-5, review after 0, 1, 3, 7, 14, 30 days.
 * Correct answers raise the level, wrong answers lower it (bounded 0..5).
 */
object ReviewScheduler {

    val INTERVAL_DAYS = intArrayOf(0, 1, 3, 7, 14, 30)
    const val MAX_LEVEL = 5

    /** Returns the next level and its due day for an answer on [todayDay]. */
    fun next(level: Int, correct: Boolean, todayDay: Long): Pair<Int, Long> {
        val current = level.coerceIn(0, MAX_LEVEL)
        val newLevel = if (correct) (current + 1).coerceAtMost(MAX_LEVEL) else (current - 1).coerceAtLeast(0)
        val interval = INTERVAL_DAYS[newLevel].toLong()
        return newLevel to todayDay + interval
    }

    fun isDue(level: Int, dueDay: Long, todayDay: Long): Boolean = dueDay <= todayDay && level <= MAX_LEVEL
}
