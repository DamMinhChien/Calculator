package com.damminhchien.calculator.core.stats

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

private const val EPS = 1e-9

class DistributionsTest {
    private fun assertBinomial(n: Int, p: Double, k: Int, equal: Double, atMost: Double, atLeast: Double) {
        val b = Distributions.binomial(n, p, k)
        assertEquals(equal, b.equal, EPS)
        assertEquals(atMost, b.atMost, EPS)
        assertEquals(atLeast, b.atLeast, EPS)
    }

    @Test
    fun binomialFairCoin() = assertBinomial(10, 0.5, 5, 252.0 / 1024, 638.0 / 1024, 638.0 / 1024)

    @Test
    fun binomialSkewed() = assertBinomial(3, 0.2, 0, 0.512, 0.512, 1.0)

    @Test
    fun binomialCertainFailure() = assertBinomial(5, 0.0, 0, 1.0, 1.0, 1.0)

    @Test
    fun binomialCertainSuccess() = assertBinomial(5, 1.0, 4, 0.0, 0.0, 1.0)

    @Test
    fun binomialNoTrials() = assertBinomial(0, 0.3, 0, 1.0, 1.0, 1.0)

    @Test
    fun binomialHugeN() {
        val b = Distributions.binomial(Distributions.MAX_TRIALS, 0.5, 50_000)
        assertEquals(0.00252313, b.equal, 1e-7)
        assertEquals(0.50126156, b.atMost, 1e-6)
    }

    @Test
    fun binomialInvalid() {
        assertFailsWith<IllegalArgumentException> { Distributions.binomial(-1, 0.5, 0) }
        assertFailsWith<IllegalArgumentException> { Distributions.binomial(Distributions.MAX_TRIALS + 1, 0.5, 0) }
        assertFailsWith<IllegalArgumentException> { Distributions.binomial(5, 1.5, 0) }
        assertFailsWith<IllegalArgumentException> { Distributions.binomial(5, 0.5, 6) }
    }

    @Test
    fun normalTableValues() {
        assertEquals(0.841344746069, Distributions.normalCdf(1.0), EPS)
        assertEquals(0.158655253931, Distributions.normalCdf(-1.0), EPS)
        assertEquals(0.977249868052, Distributions.normalCdf(2.0), EPS)
        assertEquals(0.993790334674, Distributions.normalCdf(2.5), EPS)
    }

    @Test
    fun normalFarTail() {
        assertEquals(2.866515719e-7, Distributions.normalCdf(-5.0), 1e-15)
        assertEquals(1.0, Distributions.normalCdf(40.0), EPS)
        assertEquals(0.0, Distributions.normalCdf(-40.0), EPS)
    }

    @Test
    fun normalWithMeanAndSd() =
        assertEquals(0.841344746069, Distributions.normalCdf(115.0, mean = 100.0, sd = 15.0), EPS)

    @Test
    fun normalRejectsNonPositiveSd() {
        assertFailsWith<IllegalArgumentException> { Distributions.normalCdf(0.0, sd = 0.0) }
    }
}
