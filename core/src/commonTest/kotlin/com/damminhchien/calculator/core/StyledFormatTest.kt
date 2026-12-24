package com.damminhchien.calculator.core

import kotlin.math.PI
import kotlin.test.Test
import kotlin.test.assertEquals

private fun format(value: Double, style: NumberStyle = NumberStyle.NORM, digits: Int = 10) =
    NumberFormatter.format(value, FormatOptions(style, digits))

class StyledFormatTest {
    @Test
    fun fixRounds() {
        assertEquals("3.14", format(3.14159, NumberStyle.FIX, 2))
        assertEquals("1.01", format(1.005, NumberStyle.FIX, 2))
        assertEquals("-1.01", format(-1.005, NumberStyle.FIX, 2))
    }

    @Test
    fun fixPads() {
        assertEquals("2.00", format(2.0, NumberStyle.FIX, 2))
        assertEquals("0.00", format(0.0, NumberStyle.FIX, 2))
    }

    @Test
    fun fixZeroPlaces() {
        assertEquals("1 235", format(1234.5, NumberStyle.FIX, 0))
    }

    @Test
    fun fixCarry() {
        assertEquals("1 000.00", format(999.999, NumberStyle.FIX, 2))
    }

    @Test
    fun fixHasNoNegativeZero() {
        assertEquals("0.00", format(-0.001, NumberStyle.FIX, 2))
        assertEquals("0.00", format(-0.0, NumberStyle.FIX, 2))
    }

    @Test
    fun fixPlacesAreClamped() {
        assertEquals("3", format(PI, NumberStyle.FIX, -1))
        assertEquals("0.100000000000000", format(0.1, NumberStyle.FIX, 99))
    }

    @Test
    fun fixHugeFallsBackToScientific() {
        assertEquals("1×10^16", format(1e16, NumberStyle.FIX, 2))
        assertEquals("-1×10^20", format(-1e20, NumberStyle.FIX, 2))
    }

    @Test
    fun sciPadsMantissa() {
        assertEquals("1.23×10^3", format(1234.0, NumberStyle.SCI, 3))
        assertEquals("5.00×10^0", format(5.0, NumberStyle.SCI, 3))
    }

    @Test
    fun sciCarry() {
        assertEquals("1.00×10^1", format(9.999, NumberStyle.SCI, 3))
    }

    @Test
    fun sciNegativeAndSmall() {
        assertEquals("-1.23×10^-4", format(-0.00012345, NumberStyle.SCI, 3))
    }

    @Test
    fun sciZero() {
        assertEquals("0.00×10^0", format(0.0, NumberStyle.SCI, 3))
    }

    @Test
    fun sciOneDigit() {
        assertEquals("2×10^1", format(15.0, NumberStyle.SCI, 1))
    }

    @Test
    fun engExponentIsMultipleOfThree() {
        assertEquals("12.345×10^3", format(12345.0, NumberStyle.ENG, 10))
        assertEquals("100×10^-6", format(0.0001, NumberStyle.ENG, 10))
        assertEquals("1×10^0", format(1.0, NumberStyle.ENG, 10))
        assertEquals("-1×10^-3", format(-0.001, NumberStyle.ENG, 10))
    }

    @Test
    fun engCarry() {
        assertEquals("1×10^3", format(999.9999, NumberStyle.ENG, 3))
    }

    @Test
    fun engZero() {
        assertEquals("0×10^0", format(0.0, NumberStyle.ENG, 10))
    }
}
