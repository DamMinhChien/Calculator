package com.damminhchien.calculator.core.graph

import kotlin.test.Test
import kotlin.test.assertEquals

class TicksTest {
    @Test
    fun niceStepPicksOneTwoFive() {
        assertEquals(1.0, niceStep(10.0, 10))
        assertEquals(5.0, niceStep(40.0, 10))
        assertEquals(10.0, niceStep(70.0, 10))
        assertEquals(200.0, niceStep(1500.0, 10))
    }

    @Test
    fun ticksKeepBothEndsDespiteRounding() {
        val result = ticks(-0.3, 0.3, 0.1)
        assertEquals(7, result.size)
        assertEquals(-0.3, result.first(), 1e-12)
        assertEquals(0.3, result.last(), 1e-12)
    }

    @Test
    fun ticksOfBadRangeAreEmpty() {
        assertEquals(emptyList(), ticks(1.0, -1.0, 1.0))
        assertEquals(emptyList(), ticks(0.0, 1e9, 1.0))
        assertEquals(emptyList(), ticks(0.0, 1.0, Double.NaN))
    }

    @Test
    fun formatsPlainNumbers() {
        assertEquals("0.333333", formatCoordinate(1.0 / 3))
        assertEquals("-0.67", formatCoordinate(-2.0 / 3, 2))
        assertEquals("999999", formatCoordinate(999999.0))
    }

    @Test
    fun formatsScientific() {
        assertEquals("-2.5×10^-7", formatCoordinate(-2.5e-7))
        assertEquals("1×10^6", formatCoordinate(1e6))
    }

    @Test
    fun scientificMantissaNeverReachesTen() {
        assertEquals("1×10^7", formatCoordinate(9999999.9999))
        assertEquals("-1×10^-4", formatCoordinate(-0.00009999999999))
    }
}
