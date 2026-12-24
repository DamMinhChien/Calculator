package com.damminhchien.calculator.core

import kotlin.test.Test

class FunctionTest {
    @Test
    fun hyperbolic() {
        check(1.1752011936438014, "sinh(1)")
        check(1.5430806348152437, "cosh(1)")
        check(0.7615941559557649, "tanh(1)")
    }

    @Test
    fun inverseHyperbolic() {
        check(0.881373587019543, "sinh⁻¹(1)")
        check(1.3169578969248166, "cosh⁻¹(2)")
        check(0.5493061443340549, "tanh⁻¹(0.5)")
    }

    @Test
    fun hyperbolicIgnoresAngleUnit() {
        check(1.1752011936438014, "sinh(1)", grad)
    }

    @Test
    fun hyperbolicDomain() {
        fails(CalcError.MATH, "cosh⁻¹(0)")
        fails(CalcError.MATH, "tanh⁻¹(1)")
        fails(CalcError.MATH, "tanh⁻¹(2)")
        fails(CalcError.MATH, "sinh(1000)")
    }

    @Test
    fun commonLog() {
        exact(3.0, "log(1000)")
        exact(-2.0, "log(0.01)")
    }

    @Test
    fun logWithBase() {
        exact(3.0, "log(2,8)")
        exact(-1.0, "log(2,0.5)")
        exact(2.0, "log(0.5,0.25)")
    }

    @Test
    fun naturalLog() {
        exact(1.0, "ln(e)")
        exact(0.0, "ln(1)")
        check(2.302585092994046, "ln(10)")
    }

    @Test
    fun logDomain() {
        fails(CalcError.MATH, "ln(0)")
        fails(CalcError.MATH, "ln(-1)")
        fails(CalcError.MATH, "log(0)")
        fails(CalcError.MATH, "log(-1)")
        fails(CalcError.MATH, "log(1,5)")
        fails(CalcError.MATH, "log(0,5)")
        fails(CalcError.MATH, "log(-2,5)")
        fails(CalcError.MATH, "log(2,0)")
    }

    @Test
    fun logArgumentCount() {
        fails(CalcError.ARGUMENT, "log(1,2,3)")
        fails(CalcError.ARGUMENT, "ln(1,2)")
    }

    @Test
    fun squareRoot() {
        exact(3.0, "√(9)")
        exact(0.0, "√(0)")
        check(1.4142135623730951, "√(2)", delta = 1e-15)
        fails(CalcError.MATH, "√(-1)")
    }

    @Test
    fun cubeRoot() {
        exact(-2.0, "³√(-8)")
        exact(4.0, "³√(64)")
    }

    @Test
    fun nthRoot() {
        exact(3.0, "root(3,27)")
        exact(-2.0, "root(3,-8)")
        exact(2.0, "root(10,1024)")
        exact(0.0, "root(2,0)")
        exact(0.5, "root(-3,8)")
    }

    @Test
    fun largeOddRootOfNegative() {
        exact(-1.0, "root(1001,-1)")
    }

    @Test
    fun nthRootErrors() {
        fails(CalcError.MATH, "root(0,5)")
        fails(CalcError.MATH, "root(2,-4)")
        fails(CalcError.MATH, "root(4,-4)")
        fails(CalcError.MATH, "root(-2,0)")
        fails(CalcError.ARGUMENT, "root(2)")
    }

    @Test
    fun absolute() {
        exact(5.0, "abs(-5)")
        exact(5.0, "abs(5)")
    }

    @Test
    fun floorAndCeil() {
        exact(-3.0, "floor(-2.5)")
        exact(-2.0, "ceil(-2.5)")
        exact(2.0, "floor(2.9)")
        exact(3.0, "ceil(2.1)")
    }

    @Test
    fun floorAndCeilIgnoreNoise() {
        exact(8.0, "floor((0.1+0.7)×10)")
        exact(3.0, "ceil(0.1×3×10)")
    }

    @Test
    fun nestedFunctions() {
        exact(2.0, "√(abs(-√(16)))")
    }

    @Test
    fun functionWithoutCloseParenthesis() {
        exact(0.5, "sin(30")
    }

    @Test
    fun functionWithoutArgument() {
        fails(CalcError.SYNTAX, "sin()")
        fails(CalcError.SYNTAX, "sin(")
        fails(CalcError.SYNTAX, "log(1,)")
    }
}
