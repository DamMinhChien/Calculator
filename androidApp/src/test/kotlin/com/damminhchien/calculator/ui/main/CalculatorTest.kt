package com.damminhchien.calculator.ui.main

import com.damminhchien.calculator.AppSettings
import kotlin.test.Test
import kotlin.test.assertEquals

private class FakeStorage : CalcStorage {
    var saved = Memory()

    override fun load() = saved

    override fun save(memory: Memory) {
        saved = memory
    }
}

class CalculatorTest {
    private val storage = FakeStorage()
    private val calculator = Calculator(storage) { _, _ -> 7.0 }
    private val settings = AppSettings()
    private val keys = (Keys.functionRows + Keys.numberRows).flatten() + listOf(Keys.shift, Keys.alpha, Keys.calc)

    private fun press(vararg labels: String) =
        labels.forEach { label -> calculator.press(keys.first { it.main.label == label }, settings) }

    @Test
    fun operatorAfterResultContinuesFromAns() {
        press("1", "+", "2", "=")
        assertEquals(7.0, storage.saved.ans)
        press("×")
        assertEquals("Ans×", calculator.editor.text)
        press("=", "5")
        assertEquals("5", calculator.editor.text)
    }

    @Test
    fun shiftHypAndStore() {
        press("hyp", "SHIFT", "sin")
        assertEquals("sinh⁻¹(", calculator.editor.text)
        press("AC", "3", "SHIFT", "RCL", "(−)")
        assertEquals(7.0, storage.saved.variables["A"])
    }
}
