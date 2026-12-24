package com.damminhchien.calculator.core

import kotlin.math.PI
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

private fun value(expression: String, context: EvalContext = EvalContext()) = Evaluator.evaluate(expression, context)

private fun check(expected: Double, expression: String, context: EvalContext = EvalContext(), delta: Double = 1e-9) {
    assertEquals(expected, value(expression, context), delta, expression)
}

private fun exact(expected: Double, expression: String, context: EvalContext = EvalContext()) {
    assertEquals(expected.toString(), value(expression, context).toString(), expression)
}

private fun fails(error: CalcError, expression: String, context: EvalContext = EvalContext()) {
    val thrown = assertFailsWith<CalcException>(expression) { value(expression, context) }
    assertEquals(error, thrown.error, expression)
}

private val rad = EvalContext(angle = AngleUnit.RAD)
private val grad = EvalContext(angle = AngleUnit.GRAD)

class EvaluatorTest {
    @Test
    fun precedence() {
        exact(14.0, "2+3×4")
        exact(14.0, "2+3*4")
        exact(5.0, "10-10÷2")
        exact(5.0, "10−10/2")
        exact(20.0, "(2+3)×4")
        exact(20.0, "(2+3)×(1+3")
        exact(-4.0, "-2^2")
        exact(4.0, "(-2)^2")
        exact(512.0, "2^3^2")
        exact(0.125, "2^-3")
        exact(-6.0, "2×-3")
        exact(64.0, "2^3!")
        exact(9.0, "3²")
        exact(27.0, "3³")
        exact(0.25, "4⁻¹")
        exact(2.0, "7 mod 5")
        exact(2.0, "-7mod3")
        exact(0.0, "0.1+0.2-0.3")
        exact(-10.0, "-5nCr2")
        exact(20.0, "2×5nCr2")
    }

    @Test
    fun implicitMultiplication() {
        val loose = EvalContext(implicitMulTighter = false)
        check(2 * PI, "2π")
        exact(15.0, "3(4+1)")
        exact(1.0, "2sin(30)")
        check(1 / (2 * PI), "1÷2π")
        check(PI / 2, "1÷2π", loose)
        exact(1.0, "6÷2(1+2)")
        exact(9.0, "6÷2(1+2)", loose)
        exact(12.0, "AB", EvalContext(variables = mapOf("A" to 3.0, "B" to 4.0)))
        exact(18.0, "2×3^2")
        exact(18.0, "2(3)^2")
    }

    @Test
    fun percent() {
        val plain = EvalContext(percentOfAdd = false)
        exact(120.0, "100+20%")
        exact(80.0, "100-20%")
        exact(100.2, "100+20%", plain)
        exact(20.0, "200×10%")
        exact(0.5, "50%")
        exact(100.2, "100+(20%)")
        exact(100.2, "100+2×10%")
    }

    @Test
    fun trigonometry() {
        exact(0.0, "sin(180)")
        exact(0.0, "cos(90)")
        exact(-1.0, "cos(180)")
        exact(-1.0, "sin(-90)")
        exact(0.5, "sin(30)")
        exact(0.5, "cos(60)")
        exact(1.0, "tan(45)")
        exact(30.0, "sin⁻¹(0.5)")
        exact(60.0, "cos⁻¹(0.5)")
        exact(45.0, "tan⁻¹(1)")
        exact(0.0, "sin(π)", rad)
        exact(0.0, "cos(π÷2)", rad)
        exact(1.0, "sin(100)", grad)
        exact(50.0, "tan⁻¹(1)", grad)
        check(PI / 2, "sin⁻¹(1)", rad)
        check(1e-13, "sin(1×10^-13)", rad, delta = 1e-27)
        fails(CalcError.MATH, "tan(90)")
        fails(CalcError.MATH, "tan(π÷2)", rad)
        fails(CalcError.MATH, "sin⁻¹(2)")
        fails(CalcError.MATH, "cos⁻¹(-2)")
    }

    @Test
    fun hyperbolicAndLogs() {
        check(1.1752011936438014, "sinh(1)")
        check(1.5430806348152437, "cosh(1)")
        check(0.7615941559557649, "tanh(1)")
        check(1.0, "sinh⁻¹(sinh(1))")
        check(1.0, "cosh⁻¹(cosh(1))")
        check(1.0, "tanh⁻¹(tanh(1))")
        exact(3.0, "log(1000)")
        exact(3.0, "log(2,8)")
        exact(1.0, "ln(e)")
        fails(CalcError.MATH, "ln(0)")
        fails(CalcError.MATH, "log(-1)")
        fails(CalcError.MATH, "log(1,5)")
        fails(CalcError.MATH, "cosh⁻¹(0)")
        fails(CalcError.MATH, "tanh⁻¹(1)")
    }

    @Test
    fun rootsAndRounding() {
        exact(3.0, "√(9)")
        exact(-2.0, "³√(-8)")
        exact(3.0, "root(3,27)")
        exact(-2.0, "root(3,-8)")
        exact(-2.0, "(-8)^(1÷3)")
        exact(5.0, "abs(-5)")
        exact(-3.0, "floor(-2.5)")
        exact(-2.0, "ceil(-2.5)")
        fails(CalcError.MATH, "√(-1)")
        fails(CalcError.MATH, "root(2,-4)")
        fails(CalcError.MATH, "(-8)^0.5")
    }

    @Test
    fun integersAndRandom() {
        exact(120.0, "5!")
        exact(1.0, "0!")
        exact(10.0, "5nCr2")
        exact(20.0, "5nPr2")
        exact(6.0, "gcd(12,18)")
        exact(36.0, "lcm(12,18)")
        repeat(50) {
            assertTrue(value("ranint(1,3)") in 1.0..3.0)
            assertTrue(value("Ran#") in 0.0..<1.0)
        }
        fails(CalcError.MATH, "(-1)!")
        fails(CalcError.MATH, "1.5!")
        fails(CalcError.MATH, "171!")
        fails(CalcError.MATH, "2nCr5")
        fails(CalcError.MATH, "100000nCr50000")
        fails(CalcError.MATH, "100000nPr50000")
        fails(CalcError.MATH, "gcd(1.5,2)")
        fails(CalcError.ARGUMENT, "ranint(3,1)")
    }

    @Test
    fun calculus() {
        exact(9.0, "∫(X²,0,3)")
        exact(-9.0, "∫(X²,3,0)")
        check(2.0, "∫(sin(X),0,π)", rad)
        check(0.0, "∫(sin(X),0,20π)", rad)
        check(2.0 / 3, "∫(√(X),0,1)", delta = 1e-7)
        exact(6.0, "d/dx(X²,3)")
        check(1.0, "d/dx(sin(X),0)", rad)
        exact(55.0, "Σ(X,1,10)")
        exact(120.0, "Π(X,1,5)")
        exact(18.0, "Σ(Σ(X,1,3),1,3)")
        fails(CalcError.MATH, "∫(1÷X,-1,2)")
        fails(CalcError.MATH, "∫(1÷X,0,1)")
        fails(CalcError.ARGUMENT, "Σ(X,1.5,3)")
        fails(CalcError.ARGUMENT, "Σ(X,3,1)")
        fails(CalcError.ARGUMENT, "Σ(X,1,10^9)")
        fails(CalcError.MATH, "Σ(Σ(Σ(X,1,1000),1,1000),1,1000)")
        fails(CalcError.ARGUMENT, "∫(X,1)")
    }

    @Test
    fun variablesAndAns() {
        val context = EvalContext(ans = 7.0, variables = mapOf("X" to 2.0, "M" to 5.0))
        exact(14.0, "2Ans", context)
        exact(10.0, "XM", context)
        exact(0.0, "Y", context)
    }

    @Test
    fun errors() {
        fails(CalcError.MATH, "1÷0")
        fails(CalcError.MATH, "1 mod 0")
        fails(CalcError.MATH, "0^0")
        fails(CalcError.MATH, "0⁻¹")
        fails(CalcError.MATH, "10^400")
        fails(CalcError.MATH, "9".repeat(400))
        fails(CalcError.MATH, "Ans", EvalContext(ans = Double.NaN))
        listOf("", "2+", "×2", "()", "2)", "1.2.3", ".", "1 000", "abc", "sin", "2,3", "(1,2)", "5nCr").forEach {
            fails(CalcError.SYNTAX, it)
        }
        fails(CalcError.ARGUMENT, "sin(1,2)")
        fails(CalcError.ARGUMENT, "gcd(1)")
    }

    @Test
    fun deepInputNeverCrashes() {
        fails(CalcError.SYNTAX, "(".repeat(1000) + "1")
        fails(CalcError.SYNTAX, "-".repeat(1000) + "1")
        fails(CalcError.SYNTAX, "2^".repeat(900) + "1")
        fails(CalcError.SYNTAX, "1+".repeat(5000) + "1")
        exact(900.0, "1+".repeat(899) + "1")
    }
}
