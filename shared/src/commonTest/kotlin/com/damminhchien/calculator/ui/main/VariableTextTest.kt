package com.damminhchien.calculator.ui.main

import com.damminhchien.calculator.AppSettings
import com.damminhchien.calculator.ui.evaluateInput
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class VariableTextTest {
    @Test
    fun dialogTextKeepsPrecision() {
        listOf(0.0, -2.5, 0.000012345, 123456.789, 6.02e23).forEach {
            assertEquals(it, evaluateInput(variableText(it), AppSettings())!!, abs(it) * 1e-14, variableText(it))
        }
    }

    @Test
    fun inputAcceptsExpressionsOnly() {
        assertEquals(0.5, evaluateInput("1/2", AppSettings()))
        assertNull(evaluateInput(" ", AppSettings()))
        assertNull(evaluateInput("1,5", AppSettings()))
    }
}
