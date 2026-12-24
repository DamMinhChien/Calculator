package com.damminhchien.calculator.core.graph

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.ln
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class CurveTest {
    private fun assertNear(expected: List<Double>, actual: List<Double>) {
        assertEquals(expected.size, actual.size, "$actual")
        expected.zip(actual).forEach { (e, a) -> assertEquals(e, a, 1e-5) }
    }

    @Test
    fun sineRoots() = assertNear(listOf(-PI, 0.0, PI), roots({ sin(it) }, -4.0, 4.0, 333))

    @Test
    fun rootsOfCubic() =
        assertNear(listOf(-sqrt(3.0), 0.0, sqrt(3.0)), roots({ it * it * it - 3 * it }, -5.0, 5.0, 333))

    @Test
    fun rootAtRangeEnd() = assertNear(listOf(5.0), roots({ it - 5 }, -5.0, 5.0, 100))

    @Test
    fun noRootForPositiveFunction() = assertNear(emptyList(), roots({ exp(it) }, -5.0, 5.0, 100))

    @Test
    fun logRoot() = assertNear(listOf(1.0), roots({ if (it > 0) ln(it) else null }, -5.0, 5.0, 333))

    @Test
    fun cosineExtrema() {
        val points = extrema({ cos(it) }, -4.0, 4.0, 333)
        assertNear(listOf(-PI, 0.0, PI), points.map { it.x })
        assertTrue(abs(points[1].y - 1) < 1e-9)
    }

    @Test
    fun monotoneHasNoExtrema() = assertEquals(emptyList(), extrema({ it }, -5.0, 5.0, 100))

    @Test
    fun parallelLinesNeverIntersect() = assertEquals(emptyList(), intersections({ it }, { it + 1 }, -5.0, 5.0, 100))

    @Test
    fun tangentCurvesIntersectOnce() =
        assertNear(listOf(1.0), intersections({ it * it }, { 2 * it - 1 }, -5.0, 5.0, 333).map { it.x })

    @Test
    fun undefinedEverywhereDrawsNothing() {
        assertEquals(emptyList(), sample({ null }, -1.0, 1.0, 10, 2.0))
        assertEquals(emptyList(), sample({ Double.NaN }, -1.0, 1.0, 10, 2.0))
    }

    @Test
    fun sampleCoversWholeRange() {
        val segment = sample({ it }, -2.0, 2.0, 4, 100.0).single()
        assertEquals(Point(-2.0, -2.0), segment.first())
        assertEquals(Point(2.0, 2.0), segment.last())
        assertEquals(5, segment.size)
    }
}
