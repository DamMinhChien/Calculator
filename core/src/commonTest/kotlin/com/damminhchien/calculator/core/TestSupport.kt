package com.damminhchien.calculator.core

import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

internal fun value(expression: String, context: EvalContext = EvalContext()) = Evaluator.evaluate(expression, context)

internal fun check(expected: Double, expression: String, context: EvalContext = EvalContext(), delta: Double = 1e-9) {
    assertEquals(expected, value(expression, context), delta, expression)
}

/** So từng bit, để bắt cả nhiễu làm tròn và -0.0. */
internal fun exact(expected: Double, expression: String, context: EvalContext = EvalContext()) {
    assertEquals(expected.toString(), value(expression, context).toString(), expression)
}

internal fun fails(error: CalcError, expression: String, context: EvalContext = EvalContext()) {
    val thrown = assertFailsWith<CalcException>(expression) { value(expression, context) }
    assertEquals(error, thrown.error, expression)
}

internal val rad = EvalContext(angle = AngleUnit.RAD)
internal val grad = EvalContext(angle = AngleUnit.GRAD)
internal val loose = EvalContext(implicitMulTighter = false)
internal val plainPercent = EvalContext(percentOfAdd = false)

internal fun variables(vararg pairs: Pair<String, Double>) = EvalContext(variables = mapOf(*pairs))
