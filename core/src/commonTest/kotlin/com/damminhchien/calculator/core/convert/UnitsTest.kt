package com.damminhchien.calculator.core.convert

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

private const val EPS = 1e-9

class UnitsTest {
    @Test
    fun conversions() {
        assertEquals(212.0, MeasureUnit.CELSIUS.convert(100.0, MeasureUnit.FAHRENHEIT), EPS)
        assertEquals(-273.15, MeasureUnit.KELVIN.convert(0.0, MeasureUnit.CELSIUS), EPS)
        assertEquals(36.0, MeasureUnit.METER_PER_SECOND.convert(10.0, MeasureUnit.KILOMETER_PER_HOUR), EPS)
        assertEquals(180.0, MeasureUnit.TURN.convert(0.5, MeasureUnit.DEGREE), EPS)
    }

    @Test
    fun everyCategoryHasUnits() {
        UnitCategory.entries.forEach { assertTrue(it.units.size >= 2) }
    }
}
