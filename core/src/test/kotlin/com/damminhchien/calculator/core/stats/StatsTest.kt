package com.damminhchien.calculator.core.stats

import kotlin.math.exp
import kotlin.math.pow
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

private const val EPS = 1e-9

class StatsTest {
    @Test
    fun summaryWithQuartiles() {
        val s = OneVariable.summarize(listOf(5.0, 1.0, 4.0, 2.0, 3.0))
        assertEquals(3.0, s.mean, EPS)
        assertEquals(2.0, s.populationVariance, EPS)
        assertEquals(2.5, s.sampleVariance!!, EPS)
        assertEquals(1.5, s.q1, EPS)
        assertEquals(3.0, s.median, EPS)
        assertEquals(4.5, s.q3, EPS)
        assertEquals(55.0, s.sumSquares, EPS)
    }

    @Test
    fun frequencies() {
        val s = OneVariable.summarize(listOf(1.0, 2.0, 9.0), listOf(3, 1, 0))
        assertEquals(4, s.n)
        assertEquals(2.0, s.max, EPS)
        assertEquals(1.0, s.median, EPS)
        assertEquals(1.5, s.q3, EPS)
        assertFailsWith<IllegalArgumentException> { OneVariable.summarize(emptyList()) }
    }

    @Test
    fun regressions() {
        val x = listOf(1.0, 2.0, 3.0, 4.0)
        val quad = Regression.fit(RegressionType.QUADRATIC, x, x.map { 1 + 2 * it + 3 * it * it })
        assertEquals(1.0, quad.a, EPS)
        assertEquals(2.0, quad.b, EPS)
        assertEquals(3.0, quad.c!!, EPS)
        val exponential = Regression.fit(RegressionType.EXPONENTIAL, x, x.map { 2 * exp(0.5 * it) })
        assertEquals(2.0, exponential.a, EPS)
        assertEquals(0.5, exponential.b, EPS)
        val power = Regression.fit(RegressionType.POWER, x, x.map { 3 * it.pow(2) })
        assertEquals(75.0, power.predict(5.0), 1e-6)
        val linear = Regression.fit(RegressionType.LINEAR, x, x.map { 5 - it })
        assertEquals(-1.0, linear.r!!, EPS)
        assertFailsWith<IllegalArgumentException> { Regression.fit(RegressionType.LOGARITHMIC, listOf(-1.0, 2.0), listOf(1.0, 2.0)) }
    }

    @Test
    fun distributions() {
        val b = Distributions.binomial(4, 0.5, 1)
        assertEquals(0.25, b.equal, EPS)
        assertEquals(0.3125, b.atMost, EPS)
        assertEquals(0.9375, b.atLeast, EPS)
        assertEquals(0.5, Distributions.normalCdf(0.0), EPS)
        assertEquals(0.975002104852, Distributions.normalCdf(1.96), EPS)
        assertEquals(0.001349898032, Distributions.normalCdf(-3.0), EPS)
    }

    @Test
    fun ranges() {
        assertEquals(11, ValueRange.values(0.0, 1.0, 0.1).size)
        assertEquals(listOf(3.0, 2.0, 1.0), ValueRange.values(3.0, 1.0, -1.0))
        assertFailsWith<IllegalArgumentException> { ValueRange.values(0.0, 200.0, 1.0) }
    }
}
