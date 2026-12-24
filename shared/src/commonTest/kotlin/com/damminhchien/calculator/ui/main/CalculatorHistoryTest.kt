package com.damminhchien.calculator.ui.main

import com.damminhchien.calculator.AppSettings
import com.damminhchien.calculator.core.NumberStyle
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class CalculatorHistoryTest {
    private val session = Session()
    private val calculator = session.calculator
    private val up = Key(Face("", KeyAction.Run(Command.UP)))
    private val down = Key(Face("", KeyAction.Run(Command.DOWN)))

    private fun press(key: Key) = calculator.press(key, session.settings)

    @Test
    fun historyIsLimitedToFiftyNewestFirst() {
        repeat(55) { session.enter("$it+0") }
        assertEquals(50, calculator.memory.history.size)
        assertEquals("54+0", calculator.memory.history.first().expression)
        assertEquals("5+0", calculator.memory.history.last().expression)
    }

    @Test
    fun browseUpAndDown() {
        session.enter("1")
        session.enter("2")
        session.press("AC")
        press(up)
        assertEquals("2", session.text)
        press(up)
        press(up)
        assertEquals("1", session.text)
        press(down)
        assertEquals("2", session.text)
        press(down)
        assertEquals("", session.text)
        press(down)
        assertEquals("", session.text)
    }

    @Test
    fun recallAndClear() {
        session.enter("1+1")
        session.press("AC")
        calculator.recall(calculator.memory.history.first())
        assertEquals("1+1", session.text)
        calculator.clearHistory()
        assertEquals(emptyList(), session.storage.saved.history)
        press(up)
        assertEquals("1+1", session.text)
    }

    @Test
    fun restoresFromStorage() {
        session.press("1", "+")
        val restored = Calculator(session.storage)
        assertEquals("1+", restored.editor.text)
        assertEquals("", Calculator(MemoryStorage(Memory("???"))).editor.text)
    }

    @Test
    fun resultFormats() {
        session.enter("1÷3")
        assertEquals("0.3333333333", session.result)
        session.settings = AppSettings(resultAsFraction = true)
        assertEquals("1/3", session.result)
        session.press("ENG")
        assertEquals("333.3333333×10^-3", session.result)
        session.settings = AppSettings(numberStyle = NumberStyle.FIX, digits = 2)
        session.press("ENG")
        assertEquals("0.33", session.result)
    }

    @Test
    fun previewWhileTyping() {
        val settings = session.settings
        session.press("2", "+")
        assertNull(calculator.preview(settings))
        session.press("3")
        assertEquals("5", calculator.resultText(settings, calculator.preview(settings)))
        assertEquals("5", calculator.copyText(settings))
        session.press("AC", "SHIFT", ".")
        assertNull(calculator.preview(settings))
        assertNull(calculator.copyText(settings))
    }
}
