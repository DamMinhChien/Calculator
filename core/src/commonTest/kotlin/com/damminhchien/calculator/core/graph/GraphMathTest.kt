package com.damminhchien.calculator.core.graph

import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.sqrt
import kotlin.math.tan
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class GraphMathTest {
    private fun assertNear(expected: List<Double>, actual: List<Double>) {
        assertEquals(expected.size, actual.size, "$actual")
        expected.zip(actual).forEach { (e, a) -> assertEquals(e, a, 1e-5) }
    }

    @Test
    fun niceStepsAndTicks() {
        assertEquals(2.0, niceStep(14.0, 8))
        assertEquals(0.5, niceStep(3.0, 7))
        assertEquals(listOf(-4.0, -2.0, 0.0, 2.0, 4.0), ticks(-5.0, 5.0, 2.0))
    }

    @Test
    fun formatsCoordinates() {
        assertEquals("-2.5", formatCoordinate(-2.5))
        assertEquals("3", formatCoordinate(2.9999999999))
        assertEquals("0", formatCoordinate(1e-15))
        assertEquals("1.5×10^7", formatCoordinate(1.5e7))
    }

    @Test
    fun continuousCurveIsOneSegment() {
        assertEquals(1, sample({ it * it * it }, -5.0, 5.0, 200, 10.0).size)
    }

    @Test
    fun breaksAtPolesAndJumps() {
        assertEquals(2, sample({ 1 / it }, -5.0, 5.0, 200, 10.0).size)
        assertEquals(2, sample({ 1 / it }, -5.0, 5.0, 201, 10.0).size)
        assertEquals(3, sample({ tan(it) }, -4.0, 4.0, 300, 10.0).size)
        assertEquals(3, sample({ floor(it) }, -0.5, 1.5, 100, 4.0).size)
    }

    @Test
    fun reachesDomainEdge() {
        val segment = sample({ if (it < 0) null else sqrt(it) }, -1.03, 1.0, 50, 2.0).single()
        assertTrue(segment.first().x < 1e-6)
    }

    @Test
    fun findsRoots() {
        assertNear(listOf(-2.0, 2.0), roots({ it * it - 4 }, -5.0, 5.0, 333))
        assertNear(listOf(1.0), roots({ (it - 1) * (it - 1) }, -5.0, 5.0, 333))
        assertNear(emptyList(), roots({ 1 / it }, -5.0, 5.0, 333))
        assertNear(emptyList(), roots({ 0.0 }, -5.0, 5.0, 100))
    }

    @Test
    fun findsExtremaButNotPoles() {
        val points = extrema({ it * it * it - 3 * it }, -5.0, 5.0, 333)
        assertNear(listOf(-1.0, 1.0), points.map { it.x })
        assertTrue(abs(points[0].y - 2) < 1e-6)
        assertEquals(emptyList(), extrema({ 1 / (it * it) }, -5.0, 5.0, 333))
    }

    @Test
    fun findsIntersections() {
        val points = intersections({ it * it }, { it + 2 }, -5.0, 5.0, 333)
        assertNear(listOf(-1.0, 2.0), points.map { it.x })
        assertNear(listOf(1.0, 4.0), points.map { it.y })
    }
}
