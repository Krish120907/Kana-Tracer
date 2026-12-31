package com.example.n5study.data

import android.content.Context

/** App settings backed by SharedPreferences. Tracing tolerances are adjustable. */
class SettingsStore(context: Context) {

    private val prefs = context.applicationContext
        .getSharedPreferences("n5_settings", Context.MODE_PRIVATE)

    fun tolerances(): Triple<Float, Float, Float> = Triple(
        prefs.getFloat(KEY_TOL_MEAN, 12f),
        prefs.getFloat(KEY_TOL_START, 18f),
        prefs.getFloat(KEY_TOL_END, 18f),
    )

    fun setTolerances(mean: Float, start: Float, end: Float) {
        prefs.edit()
            .putFloat(KEY_TOL_MEAN, mean)
            .putFloat(KEY_TOL_START, start)
            .putFloat(KEY_TOL_END, end)
            .apply()
    }

    fun dailyNewWords(): Int = prefs.getInt(KEY_DAILY_NEW, 10)

    fun setDailyNewWords(limit: Int) {
        prefs.edit().putInt(KEY_DAILY_NEW, limit.coerceIn(1, 50)).apply()
    }

    fun examDay(): Long = prefs.getLong(KEY_EXAM_DAY, 0L)

    fun setExamDay(day: Long) {
        prefs.edit().putLong(KEY_EXAM_DAY, day).apply()
    }

    companion object {
        const val KEY_TOL_MEAN = "stroke_tol_mean"
        const val KEY_TOL_START = "stroke_tol_start"
        const val KEY_TOL_END = "stroke_tol_end"
        const val KEY_DAILY_NEW = "daily_new_words"
        const val KEY_EXAM_DAY = "exam_day"
    }
}
