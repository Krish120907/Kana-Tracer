package com.example.n5study.drawing

import kotlin.math.max
import kotlin.math.min
import kotlin.math.sqrt

/**
 * Stroke shape matching used by the kana tracing screen.
 *
 * Stroke data lives in KanjiVG's 109×109 coordinate space, resampled to 32
 * evenly-spaced points by the content pipeline. User strokes arrive in raw
 * canvas pixels and are normalised to the same space before comparison.
 *
 * Matching is shape-only: each stroke is translated so its start point sits at
 * the origin and then scaled by its own bounding diagonal. Position on the
 * canvas does not affect the result — only the direction and curvature do.
 */
object StrokeMatcher {

    /** Number of points every stroke is resampled to before comparison. */
    const val POINTS = 32

    /**
     * Resample [raw] to exactly [points] evenly spaced points (arc-length
     * parametrisation). Both endpoints are always included.
     */
    fun resample(raw: List<FloatArray>, points: Int = POINTS): List<FloatArray> {
        if (raw.isEmpty()) return List(points) { floatArrayOf(0f, 0f) }
        if (raw.size == 1) return List(points) { raw[0].copyOf() }

        // Compute segment lengths and total arc length.
        val seg = DoubleArray(raw.size - 1) { i -> dist(raw[i], raw[i + 1]) }
        val total = seg.sum()
        if (total == 0.0) return List(points) { raw[0].copyOf() }

        val out = ArrayList<FloatArray>(points)
        var acc = 0.0
        var idx = 0
        for (k in 0 until points) {
            val target = total * k / (points - 1)
            while (idx < seg.size - 1 && acc + seg[idx] < target) {
                acc += seg[idx]; idx++
            }
            val a = raw[idx]
            val b = raw.getOrElse(idx + 1) { raw.last() }
            val f = if (seg[idx] == 0.0) 0.0 else ((target - acc) / seg[idx]).coerceIn(0.0, 1.0)
            out.add(floatArrayOf(
                a[0] + (f * (b[0] - a[0])).toFloat(),
                a[1] + (f * (b[1] - a[1])).toFloat(),
            ))
        }
        return out
    }

    /**
     * Scale and centre all strokes in [strokes] into the 109×109 target space
     * as a group. Used when position within the character matters (e.g. the
     * full-character match in [match]).
     */
    fun normalise(strokes: List<List<FloatArray>>): List<List<FloatArray>> {
        var minX = Float.MAX_VALUE; var minY = Float.MAX_VALUE
        var maxX = -Float.MAX_VALUE; var maxY = -Float.MAX_VALUE
        for (s in strokes) for (p in s) {
            if (p[0] < minX) minX = p[0]; if (p[0] > maxX) maxX = p[0]
            if (p[1] < minY) minY = p[1]; if (p[1] > maxY) maxY = p[1]
        }
        if (strokes.all { it.isEmpty() } || maxX <= minX || maxY <= minY) return strokes
        val scale = 109f / max(maxX - minX, maxY - minY)
        val cx = (minX + maxX) / 2f
        val cy = (minY + maxY) / 2f
        return strokes.map { s ->
            s.map { p ->
                floatArrayOf(
                    (p[0] - cx) * scale + 54.5f,
                    (p[1] - cy) * scale + 54.5f,
                )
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
     * Compare [user] strokes against [target] strokes.
     *
     * Both sides are group-normalised into the 109×109 frame, then each stroke
     * is resampled to 32 points. A stroke passes when its mean point distance,
     * start-point distance, and end-point distance are all within their
     * respective tolerances.
     */
    fun match(
        user: List<List<FloatArray>>,
        target: List<List<FloatArray>>,
        tolMean: Double,
        tolStart: Double,
        tolEnd: Double,
    ): Result {
        if (user.size != target.size) {
            return Result(pass = false, strokeCountMatches = false, errors = emptyList())
        }
        val userR   = normalise(user).map { resample(it) }
        val targetR = normalise(target).map { resample(it) }

        val errors = ArrayList<StrokeError?>(targetR.size)
        var allPass = true
        for (i in targetR.indices) {
            val u = userR[i]; val t = targetR[i]
            var sum = 0.0
            for (k in u.indices) sum += dist(u[k], t[k])
            val mean  = sum / u.size
            val start = dist(u.first(), t.first())
            val end   = dist(u.last(),  t.last())
            errors.add(StrokeError(mean, start, end))
            if (mean > tolMean || start > tolStart || end > tolEnd) allPass = false
        }
        return Result(allPass, strokeCountMatches = true, errors = errors)
    }

    private fun dist(a: FloatArray, b: FloatArray): Double {
        val dx = (a[0] - b[0]).toDouble()
        val dy = (a[1] - b[1]).toDouble()
        return sqrt(dx * dx + dy * dy)
    }
}
