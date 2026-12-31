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

    companion object {
        const val KEY_TOL_MEAN = "stroke_tol_mean"
        const val KEY_TOL_START = "stroke_tol_start"
        const val KEY_TOL_END = "stroke_tol_end"
    }
}
