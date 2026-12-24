package com.damminhchien.calculator.core

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

private fun format(value: Double, style: NumberStyle = NumberStyle.NORM, digits: Int = 10) =
    NumberFormatter.format(value, FormatOptions(style, digits))

class NumberFormatterTest {
    @Test
    fun normal() {
        assertEquals("0", format(0.0))
        assertEquals("0", format(-0.0))
        assertEquals("1 234 567.5", format(1234567.5))
        assertEquals("-1 000", format(-1000.0))
        assertEquals("0.3333333333", format(1.0 / 3))
        assertEquals("1×10^10", format(1e10))
        assertEquals("1.5×10^12", format(1.5e12))
        assertEquals("0.000000001", format(1e-9))
        assertEquals("-2.5×10^-12", format(-2.5e-12))
        assertEquals("1234", NumberFormatter.format(1234.0, FormatOptions(groupDigits = false)))
    }

    @Test
    fun fixedScientificEngineering() {
        assertEquals("3.14", format(3.14159, NumberStyle.FIX, 2))
        assertEquals("2.00", format(2.0, NumberStyle.FIX, 2))
        assertEquals("0.00", format(-0.001, NumberStyle.FIX, 2))
        assertEquals("1 235", format(1234.5, NumberStyle.FIX, 0))
        assertEquals("1.23×10^3", format(1234.0, NumberStyle.SCI, 3))
        assertEquals("1.00×10^1", format(9.999, NumberStyle.SCI, 3))
        assertEquals("12.345×10^3", format(12345.0, NumberStyle.ENG))
        assertEquals("100×10^-6", format(0.0001, NumberStyle.ENG))
    }

    @Test
    fun fractions() {
        assertEquals(Fraction(1, 3), NumberFormatter.toFraction(1.0 / 3))
        assertEquals(Fraction(-7, 4), NumberFormatter.toFraction(-1.75))
        assertEquals(Fraction(3, 10), NumberFormatter.toFraction(0.1 + 0.2))
        assertEquals(Fraction(5, 1), NumberFormatter.toFraction(5.0))
        assertEquals(Fraction(0, 1), NumberFormatter.toFraction(0.0))
        assertNull(NumberFormatter.toFraction(Math.PI))
        assertNull(NumberFormatter.toFraction(kotlin.math.sqrt(2.0)))
        assertNull(NumberFormatter.toFraction(1e-20))
        assertNull(NumberFormatter.toFraction(Double.NaN))
    }
}
