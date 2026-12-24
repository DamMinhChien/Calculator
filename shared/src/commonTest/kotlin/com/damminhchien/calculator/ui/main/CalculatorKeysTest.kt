package com.damminhchien.calculator.ui.main

import com.damminhchien.calculator.Screen
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class CalculatorKeysTest {
    private val session = Session()
    private val calculator = session.calculator

    @Test
    fun everyKeyInsertsParsableTokens() {
        val keys = (Keys.functionRows + Keys.numberRows).flatten() + listOf(Keys.integral, Keys.inverse, Keys.logBase, Keys.calc)
        keys.flatMap { listOfNotNull(it.main, it.shift, it.alpha) }
            .mapNotNull { (it.action as? KeyAction.Insert)?.tokens?.joinToString("") }
            .forEach { assertEquals(it, ExpressionEditor.parse(it)?.text) }
    }

    @Test
    fun shiftAndAlphaToggle() {
        session.press("SHIFT")
        assertEquals(KeyLayer.SHIFT, calculator.modifier)
        session.press("SHIFT")
        assertEquals(KeyLayer.NONE, calculator.modifier)
        session.press("SHIFT", "ALPHA")
        assertEquals(KeyLayer.ALPHA, calculator.modifier)
        session.press("(−)")
        assertEquals("A", session.text)
        assertEquals(KeyLayer.NONE, calculator.modifier)
    }

    @Test
    fun shiftOnKeyWithoutSecondFaceUsesMain() {
        session.press("SHIFT", "7")
        assertEquals("7", session.text)
        assertEquals(KeyLayer.NONE, calculator.modifier)
    }

    @Test
    fun hypAppliesOnceAndTogglesOff() {
        session.press("hyp", "cos", "cos")
        assertEquals("cosh(cos(", session.text)
        session.press("AC", "hyp", "hyp", "tan")
        assertEquals("tan(", session.text)
    }

    @Test
    fun screenAndUiKeysReturnEffects() {
        assertEquals(Effect.Open(Screen.MATRIX), session.press("SHIFT", "4"))
        assertEquals(Effect.Open(Screen.CONVERTER), session.press("SHIFT", "8"))
        assertEquals(Effect.Menu, session.press("MODE"))
        assertEquals(Effect.History, session.press("HIST"))
        assertEquals(Effect.ToggleFraction, session.press("S⇔D"))
        assertEquals(Effect.Copy, session.press("SHIFT", "0"))
        assertEquals(Effect.Paste, session.press("ALPHA", "0"))
        assertNull(session.press("1"))
    }

    @Test
    fun cursorEditingAndDelete() {
        session.press("1", "2", "3", "4")
        calculator.press(arrow(Command.LEFT), session.settings)
        calculator.press(arrow(Command.LEFT), session.settings)
        session.press("DEL")
        assertEquals("134", session.text)
        calculator.press(arrow(Command.RIGHT), session.settings)
        session.press("9")
        assertEquals("1394", session.text)
        assertEquals("1394", session.storage.saved.expression)
        calculator.moveToOffset(0)
        session.press("DEL")
        assertEquals("1394", session.text)
    }

    @Test
    fun arrowsAfterResultKeepExpression() {
        session.press("1", "2", "=")
        calculator.press(arrow(Command.LEFT), session.settings)
        assertNull(calculator.outcome)
        assertEquals(2, calculator.editor.cursor)
        session.press("=")
        calculator.press(arrow(Command.RIGHT), session.settings)
        assertEquals(0, calculator.editor.cursor)
    }

    @Test
    fun tapAfterResultPutsCursorWhereTapped() {
        session.press("1", "2", "3", "=")
        calculator.moveToOffset(1)
        assertEquals(1, calculator.editor.cursor)
        session.press("=")
        calculator.moveToOffset(3)
        assertEquals(3, calculator.editor.cursor)
    }

    @Test
    fun operatorContinuesFromAnsButNumberStartsOver() {
        session.press("5", "=", "+")
        assertEquals("Ans+", session.text)
        session.press("1", "=", "7")
        assertEquals("7", session.text)
    }

    @Test
    fun typingAfterErrorKeepsExpression() {
        session.press("1", "x/y", "0", "=")
        assertEquals("Lỗi toán học", session.result)
        session.press("+")
        assertEquals("1÷0+", session.text)
    }

    @Test
    fun badPasteKeepsExpression() {
        session.press("1", "2")
        calculator.paste("xin chào")
        assertEquals("Không dán được", session.result)
        session.press("3")
        assertEquals("123", session.text)
    }

    @Test
    fun blankPasteAfterResultDoesNotCrash() {
        session.press("1", "=")
        calculator.paste("  \n ")
        assertEquals("Không dán được", session.result)
    }

    private fun arrow(command: Command) = Key(Face("", KeyAction.Run(command)))
}
