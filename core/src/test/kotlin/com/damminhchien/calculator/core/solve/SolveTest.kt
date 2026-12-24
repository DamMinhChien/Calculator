package com.damminhchien.calculator.core.solve

import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class SolveTest {
    private fun check(coefficients: List<Double>, vararg expected: Complex) {
        val actual = solvePolynomial(coefficients)
        assertEquals(expected.size, actual.size)
        val rest = actual.toMutableList()
        for (e in expected) {
            val match = rest.firstOrNull { abs(it.re - e.re) < 1e-7 && abs(it.im - e.im) < 1e-7 }
            assertTrue(match != null, "thiếu nghiệm $e trong $actual")
            rest.remove(match)
        }
    }

    private fun r(x: Double) = Complex(x)

    @Test
    fun quadratic() {
        check(listOf(1.0, -3.0, 2.0), r(1.0), r(2.0))
        check(listOf(1.0, -2.0, 1.0), r(1.0), r(1.0))
        check(listOf(1.0, 2.0, 5.0), Complex(-1.0, 2.0), Complex(-1.0, -2.0))
        assertEquals(2.0 to -1.0, parabolaVertex(1.0, -4.0, 3.0))
    }

    @Test
    fun cubic() {
        check(listOf(1.0, -6.0, 11.0, -6.0), r(1.0), r(2.0), r(3.0))
        check(listOf(1.0, -3.0, 3.0, -1.0), r(1.0), r(1.0), r(1.0))
        check(listOf(2.0, -8.0, 10.0, -4.0), r(1.0), r(1.0), r(2.0))
        check(listOf(1.0, -1.0, 1.0, -1.0), r(1.0), Complex(0.0, 1.0), Complex(0.0, -1.0))
    }

    @Test
    fun quartic() {
        check(listOf(1.0, -10.0, 35.0, -50.0, 24.0), r(1.0), r(2.0), r(3.0), r(4.0))
        check(listOf(1.0, 0.0, -5.0, 0.0, 4.0), r(-2.0), r(-1.0), r(1.0), r(2.0))
        check(listOf(1.0, 0.0, 2.0, 0.0, 1.0), Complex(0.0, 1.0), Complex(0.0, 1.0), Complex(0.0, -1.0), Complex(0.0, -1.0))
        check(listOf(1.0, -5.0, 7.0, -5.0, 6.0), r(2.0), r(3.0), Complex(0.0, 1.0), Complex(0.0, -1.0))
        check(listOf(1.0, -2.0, -1.0, 2.0, 10.0), Complex(-1.0, 1.0), Complex(-1.0, -1.0), Complex(2.0, 1.0), Complex(2.0, -1.0))
    }

    @Test
    fun linearSystem() {
        assertEquals(SystemSolution.Unique(listOf(2.0, 1.0)), solveLinearSystem(listOf(listOf(1.0, 1.0, 3.0), listOf(1.0, -1.0, 1.0))))
        assertEquals(SystemSolution.None, solveLinearSystem(listOf(listOf(1.0, 1.0, 1.0), listOf(2.0, 2.0, 3.0))))
        assertEquals(SystemSolution.Infinite, solveLinearSystem(listOf(listOf(1.0, 1.0, 1.0), listOf(2.0, 2.0, 2.0))))
    }

    @Test
    fun inequality() {
        assertEquals(listOf(Interval(null, 1.0), Interval(2.0, null)), solveInequality(listOf(1.0, -3.0, 2.0), Relation.GREATER))
        assertEquals(listOf(Interval(1.0, 2.0, true, true)), solveInequality(listOf(1.0, -3.0, 2.0), Relation.LESS_EQUAL))
        assertEquals(listOf(Interval(1.0, 1.0, true, true)), solveInequality(listOf(1.0, -2.0, 1.0), Relation.LESS_EQUAL))
        assertEquals(listOf(Interval(null, null)), solveInequality(listOf(1.0, 0.0, 1.0), Relation.GREATER))
        assertEquals(emptyList(), solveInequality(listOf(1.0, 0.0, 1.0), Relation.LESS))
    }
}
