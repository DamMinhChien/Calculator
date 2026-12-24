package com.damminhchien.calculator.core.stats

import kotlin.math.sqrt
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull

private const val EPS = 1e-9

class OneVariableTest {
    private fun of(vararg values: Double) = OneVariable.summarize(values.toList())

    private fun assertQuartiles(s: Summary, q1: Double, median: Double, q3: Double) {
        assertEquals(q1, s.q1, EPS)
        assertEquals(median, s.median, EPS)
        assertEquals(q3, s.q3, EPS)
    }

    @Test
    fun textbookStandardDeviation() {
        val s = of(2.0, 4.0, 4.0, 4.0, 5.0, 5.0, 7.0, 9.0)
        assertEquals(40.0, s.sum, EPS)
        assertEquals(5.0, s.mean, EPS)
        assertEquals(2.0, s.populationSd, EPS)
        assertEquals(sqrt(32.0 / 7), s.sampleSd!!, EPS)
    }

    @Test
    fun singleValue() {
        val s = of(3.0)
        assertNull(s.sampleVariance)
        assertNull(s.sampleSd)
        assertEquals(0.0, s.populationVariance, EPS)
        assertQuartiles(s, 3.0, 3.0, 3.0)
    }

    @Test
    fun quartilesOfTwo() = assertQuartiles(of(1.0, 3.0), 1.0, 2.0, 3.0)

    @Test
    fun quartilesEvenCount() = assertQuartiles(of(1.0, 2.0, 3.0, 4.0, 5.0, 6.0, 7.0, 8.0), 2.5, 4.5, 6.5)

    @Test
    fun quartilesOddCountSkipsMedian() = assertQuartiles(of(1.0, 2.0, 3.0, 4.0, 5.0, 6.0, 7.0), 2.0, 4.0, 6.0)

    @Test
    fun unsortedNegativeValues() {
        val s = of(3.0, -5.0, 0.0)
        assertEquals(-5.0, s.min, EPS)
        assertEquals(3.0, s.max, EPS)
    }

    @Test
    fun frequenciesMatchExpandedData() = assertEquals(
        of(1.0, 1.0, 2.0, 2.0, 2.0, 5.0),
        OneVariable.summarize(listOf(5.0, 1.0, 2.0), listOf(1, 2, 3)),
    )

    @Test
    fun hugeFrequencies() {
        val s = OneVariable.summarize(listOf(1.0, 3.0), listOf(1_000_000_000_000, 1_000_000_000_000))
        assertEquals(2.0, s.mean, EPS)
        assertQuartiles(s, 1.0, 2.0, 3.0)
    }

    @Test
    fun largeOffsetKeepsVariance() = assertEquals(2.0 / 3, of(1e9 + 1, 1e9 + 2, 1e9 + 3).populationVariance, 1e-6)

    @Test
    fun invalidFrequencies() {
        assertFailsWith<IllegalArgumentException> { OneVariable.summarize(listOf(1.0), listOf(1, 2)) }
        assertFailsWith<IllegalArgumentException> { OneVariable.summarize(listOf(1.0), listOf(-1)) }
        assertFailsWith<IllegalArgumentException> { OneVariable.summarize(listOf(1.0), listOf(0)) }
    }
}
