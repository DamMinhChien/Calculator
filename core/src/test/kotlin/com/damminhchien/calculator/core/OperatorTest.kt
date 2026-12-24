package com.damminhchien.calculator.core

import kotlin.test.Test

class OperatorTest {
    @Test
    fun addAndSubtract() {
        exact(4.0, "7+2-5")
    }

    @Test
    fun subtractionIsLeftAssociative() {
        exact(5.0, "10-3-2")
    }

    @Test
    fun divisionIsLeftAssociative() {
        exact(2.0, "8÷2÷2")
    }

    @Test
    fun asciiAliases() {
        exact(14.0, "2+3*4")
        exact(5.0, "10−10/2")
    }

    @Test
    fun multiplyBeforeAdd() {
        exact(14.0, "2+3×4")
        exact(5.0, "10-10÷2")
    }

    @Test
    fun parenthesesOverride() {
        exact(20.0, "(2+3)×4")
    }

    @Test
    fun missingCloseParenthesesAreAdded() {
        exact(20.0, "(2+3)×(1+3")
        exact(9.0, "((((9")
    }

    @Test
    fun unaryMinusBelowPower() {
        exact(-4.0, "-2^2")
        exact(4.0, "(-2)^2")
        exact(-9.0, "-3²")
    }

    @Test
    fun repeatedSigns() {
        exact(2.0, "--2")
        exact(-2.0, "-+-+-2")
        exact(5.0, "+5")
        exact(3.0, "1--2")
    }

    @Test
    fun signAfterOperator() {
        exact(-6.0, "2×-3")
        exact(-2.0, "6÷-3")
    }

    @Test
    fun powerIsRightAssociative() {
        exact(512.0, "2^3^2")
    }

    @Test
    fun negativeExponent() {
        exact(0.125, "2^-3")
        exact(0.0625, "2^-2^2")
    }

    @Test
    fun plusExponent() {
        exact(8.0, "2^+3")
    }

    @Test
    fun zeroExponent() {
        exact(1.0, "5^0")
    }

    @Test
    fun zeroBase() {
        exact(0.0, "0^3")
    }

    @Test
    fun square() {
        exact(9.0, "3²")
        exact(81.0, "3²²")
    }

    @Test
    fun cube() {
        exact(27.0, "3³")
        exact(-8.0, "(-2)³")
    }

    @Test
    fun reciprocal() {
        exact(0.25, "4⁻¹")
        exact(4.0, "4⁻¹⁻¹")
    }

    @Test
    fun postfixBindsTighterThanPower() {
        exact(64.0, "2^3!")
        exact(36.0, "3!²")
    }

    @Test
    fun factorialAfterSign() {
        exact(-6.0, "-3!")
    }

    @Test
    fun modulo() {
        exact(2.0, "7 mod 5")
        exact(2.0, "-7mod3")
        exact(-2.0, "7mod-3")
        exact(1.5, "7.5mod2")
    }

    @Test
    fun moduloRemovesRoundingNoise() {
        exact(0.0, "0.3 mod 0.1")
        exact(0.0, "1 mod 0.1")
        exact(0.1, "0.4 mod 0.3")
    }

    @Test
    fun moduloSharesTimesPrecedence() {
        exact(2.0, "2×4mod3")
        exact(3.0, "1+5mod3")
    }

    @Test
    fun additionCancelsNoise() {
        exact(0.0, "0.1+0.2-0.3")
    }

    @Test
    fun smallDifferenceIsKept() {
        check(1e-10, "1.0000000001-1", delta = 1e-15)
    }

    @Test
    fun negativeBaseOddRootExponent() {
        exact(-2.0, "(-8)^(1÷3)")
        exact(4.0, "(-8)^(2÷3)")
        exact(-0.5, "(-8)^(-1÷3)")
    }

    @Test
    fun negativeBaseEvenRootExponent() {
        fails(CalcError.MATH, "(-8)^0.5")
        fails(CalcError.MATH, "(-8)^(1÷4)")
        fails(CalcError.MATH, "(-8)^π")
    }

    @Test
    fun divideByZero() {
        fails(CalcError.MATH, "1÷0")
        fails(CalcError.MATH, "0÷0")
        fails(CalcError.MATH, "1÷(2-2)")
    }

    @Test
    fun moduloByZero() {
        fails(CalcError.MATH, "1 mod 0")
    }

    @Test
    fun zeroToNonPositive() {
        fails(CalcError.MATH, "0^0")
        fails(CalcError.MATH, "0^-1")
        fails(CalcError.MATH, "0⁻¹")
    }

    @Test
    fun overflow() {
        fails(CalcError.MATH, "10^400")
        fails(CalcError.MATH, "(10^200)²")
        fails(CalcError.MATH, "(10^200)³")
        fails(CalcError.MATH, "10^200×10^200")
        fails(CalcError.MATH, "10^308+10^308")
    }

    @Test
    fun danglingOperators() {
        fails(CalcError.SYNTAX, "2+")
        fails(CalcError.SYNTAX, "×2")
        fails(CalcError.SYNTAX, "2^")
        fails(CalcError.SYNTAX, "2^-")
        fails(CalcError.SYNTAX, "-")
        fails(CalcError.SYNTAX, "%")
        fails(CalcError.SYNTAX, "!5")
    }

    @Test
    fun emptyAndUnbalanced() {
        fails(CalcError.SYNTAX, "")
        fails(CalcError.SYNTAX, "  ")
        fails(CalcError.SYNTAX, "()")
        fails(CalcError.SYNTAX, "2)")
        fails(CalcError.SYNTAX, ")(")
        fails(CalcError.SYNTAX, "2,3")
        fails(CalcError.SYNTAX, "(1,2)")
        fails(CalcError.SYNTAX, "5nCr")
    }
}
