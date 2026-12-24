package com.damminhchien.calculator.core.solve

import kotlin.math.abs
import kotlin.math.sqrt
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class PolynomialTest {
    private fun r(x: Double) = Complex(x)

    private fun c(re: Double, im: Double) = Complex(re, im)

    private fun check(coefficients: List<Double>, vararg expected: Complex, eps: Double = 1e-7) {
        val actual = solvePolynomial(coefficients)
        assertEquals(expected.size, actual.size, "$actual")
        val rest = actual.toMutableList()
        for (e in expected) {
            val match = rest.firstOrNull { abs(it.re - e.re) < eps && abs(it.im - e.im) < eps }
            assertTrue(match != null, "thiếu nghiệm $e trong $actual")
            rest.remove(match)
        }
    }

    @Test
    fun linear() = check(listOf(4.0, -10.0), r(2.5))

    @Test
    fun zeroLeadingCoefficientIsRejected() {
        assertFailsWith<IllegalArgumentException> { solvePolynomial(listOf(0.0, 1.0, 1.0)) }
        assertFailsWith<IllegalArgumentException> { solvePolynomial(listOf(0.0, 1.0)) }
    }

    @Test
    fun unsupportedDegreeIsRejected() {
        assertFailsWith<IllegalArgumentException> { solvePolynomial(listOf(1.0)) }
        assertFailsWith<IllegalArgumentException> { solvePolynomial(List(6) { 1.0 }) }
    }

    @Test
    fun quadraticDistinctRoots() = check(listOf(2.0, -10.0, 12.0), r(2.0), r(3.0))

    @Test
    fun quadraticNegativeLeading() = check(listOf(-1.0, 0.0, 9.0), r(-3.0), r(3.0))

    @Test
    fun quadraticIrrationalRoots() = check(listOf(1.0, -1.0, -1.0), r((1 - sqrt(5.0)) / 2), r((1 + sqrt(5.0)) / 2))

    @Test
    fun quadraticZeroRoot() = check(listOf(1.0, -5.0, 0.0), r(0.0), r(5.0))

    @Test
    fun quadraticAllZeroExceptLeading() = check(listOf(3.0, 0.0, 0.0), r(0.0), r(0.0))

    @Test
    fun quadraticRepeatedDecimalRoot() = check(listOf(1.0, -0.2, 0.01), r(0.1), r(0.1))

    @Test
    fun quadraticComplexRoots() = check(listOf(1.0, -4.0, 13.0), c(2.0, 3.0), c(2.0, -3.0))

    @Test
    fun quadraticPureImaginary() = check(listOf(1.0, 0.0, 4.0), c(0.0, 2.0), c(0.0, -2.0))

    @Test
    fun quadraticIllConditionedKeepsSmallRoot() {
        val roots = solvePolynomial(listOf(1.0, -1e8, 1.0)).map { it.re }
        assertEquals(1e-8, roots[0], 1e-20)
        assertEquals(1e8, roots[1], 1e-6)
    }

    @Test
    fun cubicDistinct() = check(listOf(1.0, 0.0, -7.0, 6.0), r(-3.0), r(1.0), r(2.0))

    @Test
    fun cubicTripleRoot() = check(listOf(1.0, 6.0, 12.0, 8.0), r(-2.0), r(-2.0), r(-2.0))

    @Test
    fun cubicDoubleRoot() = check(listOf(1.0, -1.0, -8.0, 12.0), r(-3.0), r(2.0), r(2.0))

    @Test
    fun cubeRootsOfOne() = check(listOf(1.0, 0.0, 0.0, -1.0), r(1.0), c(-0.5, sqrt(3.0) / 2), c(-0.5, -sqrt(3.0) / 2))

    @Test
    fun cubicWideSpread() = check(listOf(1.0, -1001.001, 1001.001, -1.0), r(0.001), r(1.0), r(1000.0))

    @Test
    fun cubicCloseRoots() = check(listOf(1.0, -3.0001, 3.0002, -1.0001), r(1.0), r(1.0), r(1.0001), eps = 1e-6)

    @Test
    fun quarticQuadrupleRoot() = check(listOf(1.0, -4.0, 6.0, -4.0, 1.0), r(1.0), r(1.0), r(1.0), r(1.0))

    @Test
    fun quarticTripleRoot() = check(listOf(1.0, -5.0, 9.0, -7.0, 2.0), r(1.0), r(1.0), r(1.0), r(2.0))

    @Test
    fun quarticTwoDoubleRoots() = check(listOf(1.0, -6.0, 13.0, -12.0, 4.0), r(1.0), r(1.0), r(2.0), r(2.0))

    @Test
    fun quarticIrrationalDoubleRoots() =
        check(listOf(1.0, 0.0, -4.0, 0.0, 4.0), r(sqrt(2.0)), r(sqrt(2.0)), r(-sqrt(2.0)), r(-sqrt(2.0)))

    @Test
    fun fourthRootsOfMinusFour() =
        check(listOf(1.0, 0.0, 0.0, 0.0, 4.0), c(1.0, 1.0), c(1.0, -1.0), c(-1.0, 1.0), c(-1.0, -1.0))

    @Test
    fun quarticComplexPairs() =
        check(listOf(1.0, -6.0, 18.0, -30.0, 25.0), c(1.0, 2.0), c(1.0, -2.0), c(2.0, 1.0), c(2.0, -1.0))

    @Test
    fun quarticScaledLeading() = check(listOf(2.0, -20.0, 70.0, -100.0, 48.0), r(1.0), r(2.0), r(3.0), r(4.0))

    @Test
    fun quarticWideSpread() =
        check(listOf(1.0, -1006.0, 6011.0, -11006.0, 6000.0), r(1.0), r(2.0), r(3.0), r(1000.0), eps = 1e-6)

    @Test
    fun realRootsComeFirstInAscendingOrder() {
        val roots = solvePolynomial(listOf(1.0, -5.0, 7.0, -5.0, 6.0))
        assertEquals(listOf(true, true, false, false), roots.map { it.isReal })
        assertTrue(roots[0].re < roots[1].re && roots[2].im > roots[3].im)
    }

    @Test
    fun evaluatesByHorner() = assertEquals(18.0, evaluatePolynomial(listOf(2.0, -1.0, 3.0), 3.0))

    @Test
    fun vertexOfDownwardParabola() = assertEquals(1.0 to 3.0, parabolaVertex(-2.0, 4.0, 1.0))
}
