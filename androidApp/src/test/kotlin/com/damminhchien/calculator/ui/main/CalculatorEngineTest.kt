package com.damminhchien.calculator.ui.main

import com.damminhchien.calculator.AppSettings
import kotlin.test.Test
import kotlin.test.assertEquals

private class MemoryStorage(private var saved: Memory = Memory()) : CalcStorage {
    override fun load() = saved

    override fun save(memory: Memory) {
        saved = memory
    }
}

/** Chạy với Evaluator thật: chuỗi do bàn phím sinh ra phải được engine hiểu. */
class CalculatorEngineTest {
    private val settings = AppSettings()

    private fun calculator(expression: String) = Calculator(MemoryStorage(Memory(expression))).also {
        it.press(Keys.numberRows.last().last(), settings)
    }

    private fun result(expression: String) = calculator(expression).resultText(settings, null)

    @Test
    fun keyExpressionsEvaluate() {
        assertEquals("10", result("5nCr2"))
        assertEquals("1", result("sin(90)"))
        assertEquals("2 000", result("2×10^3"))
        assertEquals("0.5", result("2⁻¹"))
        assertEquals("55", result("Σ(X,1,10)"))
    }

    @Test
    fun solvesEquation() {
        assertEquals("X = 3", result("2X+1=7"))
        assertEquals("Lỗi cú pháp", result("2+×=7"))
    }

    @Test
    fun copiedValueCanBePasted() {
        val source = calculator("1000×1000")
        val target = calculator("")
        target.paste(source.copyText(settings)!!)
        assertEquals("1000000", target.editor.text)
    }
}
