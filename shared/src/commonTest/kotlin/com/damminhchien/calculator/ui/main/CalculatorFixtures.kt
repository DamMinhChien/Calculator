package com.damminhchien.calculator.ui.main

import com.damminhchien.calculator.AppSettings

class MemoryStorage(var saved: Memory = Memory()) : CalcStorage {
    override fun load() = saved

    override fun save(memory: Memory) {
        saved = memory
    }
}

/** Máy tính với Evaluator thật, bấm phím theo nhãn mặt chính. */
class Session(val storage: MemoryStorage = MemoryStorage(), var settings: AppSettings = AppSettings()) {
    val calculator = Calculator(storage)
    private val keys = (Keys.functionRows + Keys.numberRows).flatten() +
        listOf(Keys.shift, Keys.alpha, Keys.calc, Keys.integral, Keys.inverse, Keys.logBase, Keys.menu, Keys.history)

    fun press(vararg labels: String): Effect? =
        labels.map { label -> calculator.press(keys.first { it.main.label == label }, settings) }.lastOrNull()

    /** Gõ chuỗi bằng cách dán rồi bấm "=". */
    fun enter(expression: String) {
        press("AC")
        calculator.paste(expression)
        press("=")
    }

    val text get() = calculator.editor.text
    val result get() = calculator.resultText(settings, null)
}
