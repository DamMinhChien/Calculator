package com.damminhchien.calculator.core

import kotlin.math.PI
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class FractionTest {
    @Test
    fun simple() {
        assertEquals(Fraction(1, 2), NumberFormatter.toFraction(0.5))
        assertEquals(Fraction(1, 3), NumberFormatter.toFraction(1.0 / 3))
        assertEquals(Fraction(22, 7), NumberFormatter.toFraction(22.0 / 7))
    }

    @Test
    fun negative() {
        assertEquals(Fraction(-7, 4), NumberFormatter.toFraction(-1.75))
    }

    @Test
    fun noisySum() {
        assertEquals(Fraction(3, 10), NumberFormatter.toFraction(0.1 + 0.2))
    }

    @Test
    fun integersAndZero() {
        assertEquals(Fraction(5, 1), NumberFormatter.toFraction(5.0))
        assertEquals(Fraction(0, 1), NumberFormatter.toFraction(0.0))
        assertEquals(Fraction(0, 1), NumberFormatter.toFraction(-0.0))
    }

    @Test
    fun denominatorLimit() {
        assertEquals(Fraction(1, 1000000), NumberFormatter.toFraction(1e-6))
        assertNull(NumberFormatter.toFraction(1e-7))
        assertEquals(Fraction(1, 7), NumberFormatter.toFraction(1.0 / 7, 7))
        assertNull(NumberFormatter.toFraction(1.0 / 7, 6))
    }

    @Test
    fun irrational() {
        assertNull(NumberFormatter.toFraction(Math.PI))
        assertNull(NumberFormatter.toFraction(kotlin.math.sqrt(2.0)))
        assertNull(NumberFormatter.toFraction(1e-20))
    }

    @Test
    fun outOfRange() {
        assertNull(NumberFormatter.toFraction(1e16))
        assertNull(NumberFormatter.toFraction(Double.NaN))
        assertNull(NumberFormatter.toFraction(Double.NEGATIVE_INFINITY))
    }
}
