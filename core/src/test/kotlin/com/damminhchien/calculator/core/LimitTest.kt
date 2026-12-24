package com.damminhchien.calculator.core

import kotlin.test.Test

class LimitTest {
    @Test
    fun longestAllowedExpression() {
        exact(1.0, "1" + " ".repeat(1999))
    }

    @Test
    fun tooLongExpression() {
        fails(CalcError.SYNTAX, "1" + " ".repeat(2000))
        fails(CalcError.SYNTAX, "1+".repeat(5000) + "1")
    }

    @Test
    fun longChainEvaluates() {
        exact(900.0, "1+".repeat(899) + "1")
    }

    @Test
    fun nestingAtLimit() {
        exact(1.0, "(".repeat(149) + "1")
    }

    @Test
    fun nestingOverLimit() {
        fails(CalcError.SYNTAX, "(".repeat(150) + "1")
        fails(CalcError.SYNTAX, "(".repeat(1000) + "1")
    }

    @Test
    fun tooManySigns() {
        fails(CalcError.SYNTAX, "-".repeat(1000) + "1")
    }

    @Test
    fun tooManyExponents() {
        fails(CalcError.SYNTAX, "2^".repeat(900) + "1")
    }

    @Test
    fun depthIsReleasedAfterEachGroup() {
        exact(200.0, "(1)+".repeat(199) + "(1)")
    }
}
