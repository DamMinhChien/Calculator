package com.damminhchien.calculator.ui.convert

import com.damminhchien.calculator.AppSettings
import com.damminhchien.calculator.core.convert.MeasureUnit
import com.damminhchien.calculator.core.convert.UnitCategory
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ConverterTextTest {
    private val settings = AppSettings()

    @Test
    fun formatsValueWithUnit() {
        assertEquals("1.5 km", convertedText(1500.0, MeasureUnit.METER, MeasureUnit.KILOMETER, settings))
        assertEquals("212 °F", convertedText(100.0, MeasureUnit.CELSIUS, MeasureUnit.FAHRENHEIT, settings))
        assertEquals("—", convertedText(null, MeasureUnit.METER, MeasureUnit.KILOMETER, settings))
        assertEquals("Vượt phạm vi m", convertedText(1e308, MeasureUnit.KILOMETER, MeasureUnit.METER, settings))
    }

    @Test
    fun everyCategoryHasTwoUnitsForTheDefaultPair() {
        assertTrue(UnitCategory.entries.all { it.units.size >= 2 })
    }
}
