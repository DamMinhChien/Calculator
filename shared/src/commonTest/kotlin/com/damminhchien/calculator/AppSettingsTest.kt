package com.damminhchien.calculator

import com.damminhchien.calculator.core.AngleUnit
import com.damminhchien.calculator.core.NumberStyle
import kotlin.test.Test
import kotlin.test.assertEquals

class AppSettingsTest {
    private val prefs = FakeStore()
    private val store = SettingsStore(prefs)

    @Test
    fun emptyStoreGivesDefaults() = assertEquals(AppSettings(), store.load())

    @Test
    fun roundTripKeepsEveryField() {
        val settings = AppSettings(
            angle = AngleUnit.GRAD,
            resultAsFraction = true,
            percentOfAdd = false,
            implicitMulTighter = false,
            numberStyle = NumberStyle.FIX,
            digits = 0,
            groupDigits = false,
            vibrate = false,
            keepScreenOn = true,
            autoCheckUpdate = false,
            notifyUpdate = true,
        )
        store.save(settings)
        assertEquals(settings, store.load())
    }

    @Test
    fun updateSettingsDefaultToAutoCheckWithoutNotification() {
        prefs.values.putAll(mapOf("autoCheckUpdate" to "no", "notifyUpdate" to 1))
        val settings = store.load()
        assertEquals(true, settings.autoCheckUpdate)
        assertEquals(false, settings.notifyUpdate)
    }

    @Test
    fun outOfRangeValuesFallBack() {
        prefs.values.putAll(mapOf("angle" to 99, "style" to -1, "digits" to 1000))
        assertEquals(AppSettings(digits = 15), store.load())
        prefs.values.putAll(mapOf("style" to NumberStyle.FIX.ordinal, "digits" to -5))
        assertEquals(0, store.load().digits)
    }

    @Test
    fun wrongTypesFallBack() {
        prefs.values.putAll(mapOf("angle" to "RAD", "vibrate" to 3, "digits" to true, "style" to 1L))
        assertEquals(AppSettings(), store.load())
    }

    @Test
    fun changingStyleResetsDigitsOnlyWhenMeaningChanges() {
        val fix = AppSettings(digits = 12).withStyle(NumberStyle.FIX)
        assertEquals(4, fix.digits)
        assertEquals(10, fix.withStyle(NumberStyle.SCI).digits)
        assertEquals(12, AppSettings(digits = 12).withStyle(NumberStyle.ENG).digits)
        assertEquals(1..15, digitRange(NumberStyle.NORM))
    }

    @Test
    fun settingsReachTheEngine() {
        val context = AppSettings(AngleUnit.RAD, percentOfAdd = false).evalContext(mapOf("A" to 2.0), 3.0)
        assertEquals(AngleUnit.RAD, context.angle)
        assertEquals(false, context.percentOfAdd)
        assertEquals(2.0, context.variables["A"])
        assertEquals(3.0, context.ans)
    }
}
