package com.damminhchien.calculator.ui.main

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class CalculatorMemoryTest {
    private val session = Session()
    private val calculator = session.calculator
    private val variables get() = session.storage.saved.variables

    private fun store(label: String) = session.press("SHIFT", "RCL", label)

    @Test
    fun storeAndRecall() {
        session.press("4", "2")
        store("(−)")
        assertEquals(42.0, variables["A"])
        assertEquals("→A: 42", session.result)
        session.press("AC", "RCL", "(−)")
        assertEquals("A", session.text)
        assertEquals(Pending.NONE, calculator.pending)
    }

    @Test
    fun storeAfterResultDoesNotEvaluateAgain() {
        session.enter("5")
        session.enter("Ans+1")
        store("(−)")
        assertEquals(6.0, variables["A"])
        session.press("M+")
        assertEquals(6.0, variables["M"])
    }

    @Test
    fun storeAfterSolveKeepsRoot() {
        session.enter("2X=8")
        store("(−)")
        assertEquals(4.0, variables["A"])
    }

    @Test
    fun memoryAddAndSubtract() {
        session.press("5", "M+", "M+")
        assertEquals("M = 10", session.result)
        session.press("AC", "3", "SHIFT", "M+")
        assertEquals(7.0, variables["M"])
        assertEquals(3.0, session.storage.saved.ans)
    }

    @Test
    fun memoryOverflowIsAnErrorNotACrash() {
        session.press("AC")
        calculator.paste("9×10^307")
        session.press("M+", "M+")
        assertEquals("Lỗi toán học", session.result)
        assertEquals(9e307, variables["M"])
    }

    @Test
    fun storeOfBadExpressionKeepsVariable() {
        session.press("sin")
        store("(−)")
        assertEquals("Lỗi cú pháp", session.result)
        assertNull(variables["A"])
    }

    @Test
    fun clearVariablesAndClearAll() {
        session.press("5", "M+", "SHIFT", "RCL")
        session.press("AC", "ALPHA", "RCL")
        assertEquals("Đã xóa biến", session.result)
        assertTrue(variables.isEmpty())
        session.press("AC", "1", "=", "SHIFT", "AC")
        assertEquals(Memory(), session.storage.saved)
        assertEquals("", session.text)
    }

    @Test
    fun calcAsksForVariablesThenEvaluates() {
        calculator.paste("A×B+A")
        assertEquals(Effect.AskValues(listOf("A", "B")), session.press("CALC"))
        calculator.calculateWith(mapOf("A" to 2.0, "B" to 3.0), session.settings)
        assertEquals("8", session.result)
        assertEquals(3.0, variables["B"])
    }

    @Test
    fun calcWithoutVariablesEvaluatesAtOnce() {
        session.press("2", "+", "2")
        assertNull(session.press("CALC"))
        assertEquals("4", session.result)
    }

    @Test
    fun solve() {
        calculator.paste("X²=2X")
        session.press("SHIFT", "CALC")
        assertTrue(session.result.startsWith("X = "))
        assertEquals("X²=2X", session.storage.saved.history.first().expression)
        session.enter("X²+1=0")
        assertEquals("Không tìm được nghiệm", session.result)
    }

    @Test
    fun malformedEquationsReportSyntaxError() {
        listOf("=1", "1=", "X=1=2", "X+×=1").forEach {
            session.enter(it)
            assertEquals("Lỗi cú pháp", session.result, it)
        }
    }

    @Test
    fun errorMessages() {
        session.enter("2+")
        assertEquals("Lỗi cú pháp", session.result)
        session.enter("1÷0")
        assertEquals("Lỗi toán học", session.result)
        session.enter("gcd(1.5,2)")
        assertTrue(session.result in listOf("Lỗi đối số", "Lỗi toán học"))
        assertNull(calculator.copyText(session.settings)?.takeIf { it.startsWith("Lỗi") })
    }

    @Test
    fun emptyEqualsDoesNothing() {
        session.press("=")
        assertEquals("", session.result)
        assertTrue(session.storage.saved.history.isEmpty())
    }
}
