package com.damminhchien.calculator.ui.main

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class ExpressionEditorTest {
    @Test
    fun deleteRemovesWholeToken() {
        val editor = ExpressionEditor().insert("5", "nCr", "2", "+", "sin(")
        assertEquals("5nCr2+", editor.delete().text)
        assertEquals("52", editor.delete().delete().left().delete().text)
    }

    @Test
    fun insertAtCursorAndWrapAround() {
        val editor = ExpressionEditor().insert("Ans", "mod", "3")
        assertEquals("Ans2mod3", editor.left().left().insert("2").text)
        assertEquals(0, editor.right().cursor)
        assertEquals(3, ExpressionEditor().insert("Ans").cursorOffset)
        assertEquals(1, editor.moveToOffset(2).cursor)
    }

    @Test
    fun parseSplitsIntoTokens() {
        assertEquals(listOf("sin⁻¹(", "Ans", "×10^", "3", "nPr", "e", ")"), ExpressionEditor.parse("sin⁻¹(Ans×10^3 nPr e)")?.tokens)
        assertNull(ExpressionEditor.parse("abc"))
    }
}
