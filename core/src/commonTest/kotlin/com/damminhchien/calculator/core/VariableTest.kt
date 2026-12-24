package com.damminhchien.calculator.core

import kotlin.math.E
import kotlin.math.PI
import kotlin.test.Test

class VariableTest {
    @Test
    fun everyVariableName() {
        listOf("A", "B", "C", "D", "E", "F", "M", "X", "Y").forEach {
            exact(3.0, it, variables(it to 3.0))
        }
    }

    @Test
    fun unsetVariableIsZero() {
        exact(0.0, "Y")
        exact(1.0, "M+1")
    }

    @Test
    fun ans() {
        exact(14.0, "2Ans", EvalContext(ans = 7.0))
        exact(49.0, "Ans²", EvalContext(ans = 7.0))
    }

    @Test
    fun constants() {
        exact(PI, "π")
        exact(E, "e")
    }

    @Test
    fun eAndVariableEAreDistinct() {
        exact(E * 2, "eE", variables("E" to 2.0))
    }

    @Test
    fun variableAndNumber() {
        exact(10.0, "X5", variables("X" to 2.0))
    }

    @Test
    fun nonFiniteInputs() {
        fails(CalcError.MATH, "Ans", EvalContext(ans = Double.NaN))
        fails(CalcError.MATH, "A", variables("A" to Double.POSITIVE_INFINITY))
        fails(CalcError.MATH, "X", variables("X" to Double.NaN))
    }
}
