package com.example.n5study.drawing

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class StrokeMatcherTest {

    private fun pt(x: Float, y: Float) = floatArrayOf(x, y)
    private fun line(x1: Float, y1: Float, x2: Float, y2: Float, steps: Int = 8): List<FloatArray> =
        (0..steps).map { pt(x1 + (x2 - x1) * it / steps, y1 + (y2 - y1) * it / steps) }

    @Test
    fun `resampling produces exactly 32 points with endpoints kept`() {
        val r = StrokeMatcher.resample(line(0f, 0f, 90f, 0f))
        assertEquals(32, r.size)
        assertEquals(0f, r.first()[0], 1e-3f)
        assertEquals(90f, r.last()[0], 1e-3f)
    }

    private fun match(user: List<List<FloatArray>>, target: List<List<FloatArray>>) =
        StrokeMatcher.match(user, target, 12.0, 18.0, 18.0)

    @Test
    fun `identical strokes pass within tolerances`() {
        val target = listOf(StrokeMatcher.resample(line(5f, 5f, 100f, 5f)))
        val user = listOf(line(5f, 5f, 100f, 5f, 40))
        val r = match(user, target)
        assertTrue(r.pass)
        assertEquals(1, r.errors.size)
    }

    @Test
    fun `wrong stroke count fails with explicit flag`() {
        val target = listOf(StrokeMatcher.resample(line(5f, 5f, 100f, 5f)))
        val user = listOf(line(5f, 5f, 100f, 5f, 20), line(0f, 0f, 10f, 10f))
        val r = match(user, target)
        assertFalse(r.pass)
        assertFalse(r.strokeCountMatches)
    }

    @Test
    fun `reversed stroke direction fails end checks`() {
        val target = listOf(StrokeMatcher.resample(line(5f, 5f, 100f, 5f)))
        val user = listOf(line(100f, 5f, 5f, 5f, 40))
        val r = match(user, target)
        assertFalse(r.pass)
        assertTrue(r.errors.first()!!.start > 18.0)
        assertTrue(r.errors.first()!!.end > 18.0)
    }

    @Test
    fun `scaled and shifted drawing matches after normalisation`() {
        val target = listOf(
            StrokeMatcher.resample(line(10f, 10f, 60f, 60f)),
            StrokeMatcher.resample(line(60f, 60f, 100f, 20f)),
        )
        // User draws the same shape doubled and offset far from origin; the
        // bounding boxes share the target's aspect ratio, like a real trace.
        val user = listOf(
            line(1010f, 1010f, 1060f, 1060f, 30),
            line(1060f, 1060f, 1100f, 1020f, 30),
        )
        val r = match(user, target)
        assertTrue(r.pass)
    }

    @Test
    fun `normalisation keeps points inside the 109x109 space`() {
        val big = listOf(line(1000f, 2000f, 4000f, 2600f, 12))
        val norm = StrokeMatcher.normalise(big)
        for (stroke in norm) for (p in stroke) {
            assertTrue(p[0] in 0f..109f + 0.5f)
            assertTrue(p[1] in 0f..109f + 0.5f)
        }
    }

    @Test
    fun `per-stroke errors reported in stroke order`() {
        val target = listOf(
            StrokeMatcher.resample(line(5f, 5f, 100f, 5f)),
            StrokeMatcher.resample(line(5f, 50f, 100f, 50f)),
        )
        val user = listOf(
            line(5f, 5f, 100f, 5f, 40),      // good stroke
            line(5f, 80f, 100f, 80f, 40),   // badly offset stroke
        )
        val r = match(user, target)
        assertFalse(r.pass)
        assertEquals(2, r.errors.size)
        assertTrue(r.errors[0]!!.mean < r.errors[1]!!.mean)
    }
}
