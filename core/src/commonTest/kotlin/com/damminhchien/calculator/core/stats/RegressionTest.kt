package com.damminhchien.calculator.core.stats

import kotlin.math.exp
import kotlin.math.ln
import kotlin.math.pow
import kotlin.math.sqrt
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull

private const val EPS = 1e-9

class RegressionTest {
    private val x = listOf(1.0, 2.0, 3.0, 4.0, 5.0)

    private fun fit(type: RegressionType, y: List<Double>, xs: List<Double> = x) = Regression.fit(type, xs, y)

    @Test
    fun linearTextbook() {
        val r = fit(RegressionType.LINEAR, listOf(2.0, 4.0, 5.0, 4.0, 5.0))
        assertEquals(2.2, r.a, EPS)
        assertEquals(0.6, r.b, EPS)
        assertEquals(sqrt(0.6), r.r!!, EPS)
        assertEquals(0.6, r.rSquared!!, EPS)
        assertNull(r.c)
        assertEquals(5.8, r.predict(6.0), EPS)
    }

    @Test
    fun linearLargeOffsetInX() {
        val r = fit(RegressionType.LINEAR, listOf(1.0, 2.0, 3.0), listOf(1e7 + 1, 1e7 + 2, 1e7 + 3))
        assertEquals(1.0, r.b, 1e-6)
    }

    @Test
    fun constantYHasNoCorrelation() {
        val r = fit(RegressionType.LINEAR, listOf(0.1, 0.1, 0.1), listOf(1.0, 2.0, 3.0))
        assertNull(r.r)
        assertNull(r.rSquared)
        assertEquals(0.1, r.a, EPS)
        assertEquals(0.0, r.b, EPS)
    }

    @Test
    fun quadraticConstantYHasNoRSquared() =
        assertNull(fit(RegressionType.QUADRATIC, listOf(0.1, 0.1, 0.1), listOf(1.0, 2.0, 3.0)).rSquared)

    @Test
    fun quadraticLeastSquares() {
        val r = fit(RegressionType.QUADRATIC, listOf(1.0, 0.0, 0.0, 1.0), listOf(-2.0, -1.0, 1.0, 2.0))
        assertEquals(-1.0 / 3, r.a, EPS)
        assertEquals(0.0, r.b, EPS)
        assertEquals(1.0 / 3, r.c!!, EPS)
        assertEquals(1.0, r.rSquared!!, EPS)
        assertNull(r.r)
    }

    @Test
    fun quadraticWithYearsAsX() {
        val years = listOf(2020.0, 2021.0, 2022.0, 2023.0)
        val r = fit(RegressionType.QUADRATIC, years.map { (it - 2020).pow(2) }, years)
        assertEquals(1.0, r.c!!, 1e-6)
        assertEquals(16.0, r.predict(2024.0), 1e-4)
    }

    @Test
    fun exponentialDecay() {
        val r = fit(RegressionType.EXPONENTIAL, x.map { 10 * exp(-0.3 * it) })
        assertEquals(10.0, r.a, EPS)
        assertEquals(-0.3, r.b, EPS)
        assertEquals(-1.0, r.r!!, EPS)
    }

    @Test
    fun logarithmic() {
        val r = fit(RegressionType.LOGARITHMIC, x.map { 4 + 3 * ln(it) })
        assertEquals(4.0, r.a, EPS)
        assertEquals(3.0, r.b, EPS)
        assertEquals(4 + 3 * ln(10.0), r.predict(10.0), EPS)
    }

    @Test
    fun power() {
        val r = fit(RegressionType.POWER, x.map { 5 * it.pow(-1.5) })
        assertEquals(5.0, r.a, EPS)
        assertEquals(-1.5, r.b, EPS)
    }

    @Test
    fun rejectsBadData() {
        assertFailsWith<IllegalArgumentException> { fit(RegressionType.LINEAR, listOf(1.0)) }
        assertFailsWith<IllegalArgumentException> { fit(RegressionType.LINEAR, listOf(1.0), listOf(1.0)) }
        assertFailsWith<IllegalArgumentException> { fit(RegressionType.LINEAR, listOf(1.0, 2.0), listOf(3.0, 3.0)) }
        assertFailsWith<IllegalArgumentException> {
            fit(RegressionType.QUADRATIC, listOf(1.0, 2.0, 3.0), listOf(1.0, 1.0, 2.0))
        }
    }

    @Test
    fun rejectsNonPositiveForLogForms() {
        val zero = listOf(0.0, 1.0, 2.0, 3.0, 4.0)
        assertFailsWith<IllegalArgumentException> { fit(RegressionType.EXPONENTIAL, zero) }
        assertFailsWith<IllegalArgumentException> { fit(RegressionType.POWER, zero) }
        assertFailsWith<IllegalArgumentException> { fit(RegressionType.POWER, x, zero) }
        assertFailsWith<IllegalArgumentException> { fit(RegressionType.LOGARITHMIC, x, zero) }
    }
}
