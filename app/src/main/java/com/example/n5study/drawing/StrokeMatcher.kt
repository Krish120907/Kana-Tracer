package com.example.n5study.drawing

import kotlin.math.max
import kotlin.math.min
import kotlin.math.sqrt

/**
 * Stroke matching for the kana tracing screen.
 *
 * User strokes arrive in canvas coordinates; target strokes come from KanjiVG's
 * 109x109 space resampled to 32 points by the content pipeline. With the
 * stencil off the user's whole drawing is scaled and centred before comparing.
 */
object StrokeMatcher {

    const val POINTS = 32

    /** Uniform arc-length resampling to exactly [POINTS] points, endpoints included. */
    fun resample(raw: List<FloatArray>, points: Int = POINTS): List<FloatArray> {
        if (raw.isEmpty()) return List(points) { floatArrayOf(0f, 0f) }
        if (raw.size == 1) return List(points) { raw[0].copyOf() }
        val seg = mutableListOf<Double>()
        var total = 0.0
        for (i in 0 until raw.size - 1) {
            val d = dist(raw[i], raw[i + 1])
            seg.add(d); total += d
        }
        if (total == 0.0) return List(points) { raw[0].copyOf() }
        val out = ArrayList<FloatArray>(points)
        var acc = 0.0
        var idx = 0
        for (k in 0 until points) {
            val target = total * k / (points - 1)
            while (idx < seg.size - 1 && acc + seg[idx] < target) {
                acc += seg[idx]; idx++
            }
            val a = raw[idx]; val b = raw[idx + 1]
            val f = if (seg[idx] == 0.0) 0.0 else ((target - acc) / seg[idx]).coerceIn(0.0, 1.0)
            out.add(floatArrayOf(a[0] + (f * (b[0] - a[0])).toFloat(), a[1] + (f * (b[1] - a[1])).toFloat()))
        }
        return out
    }

    /** Scale and centre the whole drawing into the 109x109 target space. */
    fun normalise(strokes: List<List<FloatArray>>): List<List<FloatArray>> {
        var minX = Float.MAX_VALUE; var minY = Float.MAX_VALUE
        var maxX = -Float.MAX_VALUE; var maxY = -Float.MAX_VALUE
        for (s in strokes) for (p in s) {
            minX = min(minX, p[0]); maxX = max(maxX, p[0])
            minY = min(minY, p[1]); maxY = max(maxY, p[1])
        }
        if (strokes.all { it.isEmpty() } || maxX <= minX || maxY <= minY) return strokes
        val size = 109f
        val scale = size / max(maxX - minX, maxY - minY)
        val cx = (minX + maxX) / 2f
        val cy = (minY + maxY) / 2f
        return strokes.map { s ->
            s.map { p ->
                floatArrayOf((p[0] - cx) * scale + size / 2f, (p[1] - cy) * scale + size / 2f)
            }
        }
    }

    data class StrokeError(val mean: Double, val start: Double, val end: Double)

    data class Result(
        val pass: Boolean,
        val strokeCountMatches: Boolean,
        val errors: List<StrokeError?>,
    )

    /**
     * Compare user strokes against target strokes in stroke order. Both sides
     * are scaled and centred into the canonical 109x109 frame first, so only
     * shape, stroke order and stroke direction decide the result. Tolerances
     * are the adjustable mean/start/end limits (defaults 12/18/18).
     */
    fun match(
        user: List<List<FloatArray>>,
        target: List<List<FloatArray>>,
        tolMean: Double,
        tolStart: Double,
        tolEnd: Double,
    ): Result {
        val userStrokes = normalise(user).map { resample(it) }
        val targetStrokes = normalise(target).map { resample(it) }
        if (userStrokes.size != targetStrokes.size) {
            return Result(pass = false, strokeCountMatches = false, errors = emptyList())
        }
        val errors = ArrayList<StrokeError?>(targetStrokes.size)
        var pass = true
        for (i in targetStrokes.indices) {
            val u = userStrokes[i]
            val t = targetStrokes[i]
            var sum = 0.0
            for (k in u.indices) sum += dist(u[k], t[k])
            val mean = sum / u.size
            val start = dist(u.first(), t.first())
            val end = dist(u.last(), t.last())
            errors.add(StrokeError(mean, start, end))
            if (mean > tolMean || start > tolStart || end > tolEnd) pass = false
        }
        return Result(pass, strokeCountMatches = true, errors = errors)
    }

    private fun dist(a: FloatArray, b: FloatArray): Double {
        val dx = (a[0] - b[0]).toDouble(); val dy = (a[1] - b[1]).toDouble()
        return sqrt(dx * dx + dy * dy)
    }
}
