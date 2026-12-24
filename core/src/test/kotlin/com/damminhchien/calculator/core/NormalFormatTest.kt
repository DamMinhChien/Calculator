package com.damminhchien.calculator.core

import kotlin.math.PI
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

private fun format(value: Double, style: NumberStyle = NumberStyle.NORM, digits: Int = 10) =
    NumberFormatter.format(value, FormatOptions(style, digits))

class NormalFormatTest {
    @Test
    fun zeroAndNegativeZero() {
        assertEquals("0", format(0.0, NumberStyle.NORM, 10))
        assertEquals("0", format(-0.0, NumberStyle.NORM, 10))
    }

    @Test
    fun integers() {
        assertEquals("100", format(100.0, NumberStyle.NORM, 10))
        assertEquals("-1 000", format(-1000.0, NumberStyle.NORM, 10))
        assertEquals("1 000 000", format(1e6, NumberStyle.NORM, 10))
    }

    @Test
    fun decimals() {
        assertEquals("1 234 567.5", format(1234567.5, NumberStyle.NORM, 10))
        assertEquals("0.3333333333", format(1.0 / 3, NumberStyle.NORM, 10))
        assertEquals("0.6666666667", format(2.0 / 3, NumberStyle.NORM, 10))
        assertEquals("0.3", format(0.1 + 0.2, NumberStyle.NORM, 10))
    }

    @Test
    fun withoutGrouping() {
        assertEquals("1234567", NumberFormatter.format(1234567.0, FormatOptions(groupDigits = false)))
    }

    @Test
    fun largeSwitchesToScientific() {
        assertEquals("9 999 999 999", format(9999999999.0, NumberStyle.NORM, 10))
        assertEquals("1×10^10", format(1e10, NumberStyle.NORM, 10))
        assertEquals("1.5×10^12", format(1.5e12, NumberStyle.NORM, 10))
        assertEquals("-1.23456789×10^15", format(-1.23456789e15, NumberStyle.NORM, 10))
    }

    @Test
    fun roundingCarryToScientific() {
        assertEquals("1×10^10", format(9999999999.9, NumberStyle.NORM, 10))
    }

    @Test
    fun smallStaysPlain() {
        assertEquals("0.000000001", format(1e-9, NumberStyle.NORM, 10))
        assertEquals("0.00000000123", format(1.23e-9, NumberStyle.NORM, 10))
    }

    @Test
    fun tinySwitchesToScientific() {
        assertEquals("1×10^-10", format(1e-10, NumberStyle.NORM, 10))
        assertEquals("-2.5×10^-12", format(-2.5e-12, NumberStyle.NORM, 10))
    }

    @Test
    fun roundingCarryToPlain() {
        assertEquals("0.000000001", format(9.9999999999999e-10, NumberStyle.NORM, 10))
    }

    @Test
    fun extremes() {
        assertEquals("1.797693135×10^308", format(Double.MAX_VALUE, NumberStyle.NORM, 10))
        assertEquals("4.9×10^-324", format(Double.MIN_VALUE, NumberStyle.NORM, 10))
    }

    @Test
    fun fewerDigits() {
        assertEquals("3.14", format(PI, NumberStyle.NORM, 3))
        assertEquals("1.2×10^3", format(1234.0, NumberStyle.NORM, 2))
    }

    @Test
    fun digitsAreClamped() {
        assertEquals("3", format(PI, NumberStyle.NORM, 0))
        assertEquals("3.14159265358979", format(PI, NumberStyle.NORM, 99))
    }

    @Test
    fun nonFiniteIsMathError() {
        listOf(Double.NaN, Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY).forEach {
            val thrown = assertFailsWith<CalcException> { format(it) }
            assertEquals(CalcError.MATH, thrown.error)
        }
    }
}
