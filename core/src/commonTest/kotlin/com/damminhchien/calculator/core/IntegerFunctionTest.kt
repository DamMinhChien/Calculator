package com.damminhchien.calculator.core

import kotlin.test.Test
import kotlin.test.assertTrue

class IntegerFunctionTest {
    @Test
    fun factorial() {
        exact(1.0, "0!")
        exact(1.0, "1!")
        exact(120.0, "5!")
        exact(3628800.0, "10!")
    }

    @Test
    fun largestFactorial() {
        check(7.257415615307999e306, "170!", delta = 1e293)
    }

    @Test
    fun factorialErrors() {
        fails(CalcError.MATH, "171!")
        fails(CalcError.MATH, "(-1)!")
        fails(CalcError.MATH, "1.5!")
        fails(CalcError.MATH, "(10^16)!")
    }

    @Test
    fun factorialAcceptsNoisyInteger() {
        exact(6.0, "(0.1×3×10)!")
    }

    @Test
    fun combinations() {
        exact(10.0, "5nCr2")
        exact(1.0, "5nCr0")
        exact(1.0, "5nCr5")
        exact(2598960.0, "52nCr5")
        exact(155117520.0, "30nCr15")
    }

    @Test
    fun largeCombination() {
        check(1.0089134454556419e29, "100nCr50", delta = 1e16)
    }

    @Test
    fun permutations() {
        exact(20.0, "5nPr2")
        exact(1.0, "5nPr0")
        exact(120.0, "5nPr5")
    }

    @Test
    fun combinationPrecedence() {
        exact(-10.0, "-5nCr2")
        exact(20.0, "2×5nCr2")
        exact(45.0, "5nCr2nCr2")
    }

    @Test
    fun combinationErrors() {
        fails(CalcError.MATH, "2nCr5")
        fails(CalcError.MATH, "2nPr5")
        fails(CalcError.MATH, "(-5)nCr2")
        fails(CalcError.MATH, "5.5nPr2")
        fails(CalcError.MATH, "100000nCr50000")
        fails(CalcError.MATH, "100000nPr50000")
    }

    @Test
    fun greatestCommonDivisor() {
        exact(6.0, "gcd(12,18)")
        exact(6.0, "gcd(-12,18)")
        exact(5.0, "gcd(0,5)")
        exact(0.0, "gcd(0,0)")
    }

    @Test
    fun leastCommonMultiple() {
        exact(36.0, "lcm(12,18)")
        exact(36.0, "lcm(-12,18)")
        exact(0.0, "lcm(0,5)")
    }

    @Test
    fun nonIntegerIsRejected() {
        fails(CalcError.MATH, "gcd(1.5,2)")
        fails(CalcError.MATH, "lcm(2,0.5)")
    }

    @Test
    fun largeNonIntegerIsRejected() {
        fails(CalcError.MATH, "gcd(10000000000.4,2)")
        fails(CalcError.MATH, "10000000000.5 nPr 1")
    }

    @Test
    fun argumentCount() {
        fails(CalcError.ARGUMENT, "gcd(1)")
        fails(CalcError.ARGUMENT, "lcm(1,2,3)")
    }

    @Test
    fun randomInteger() {
        repeat(200) { assertTrue(value("ranint(1,3)") in setOf(1.0, 2.0, 3.0)) }
        exact(4.0, "ranint(4,4)")
    }

    @Test
    fun randomIntegerErrors() {
        fails(CalcError.ARGUMENT, "ranint(3,1)")
        fails(CalcError.ARGUMENT, "ranint(1.5,3)")
        fails(CalcError.ARGUMENT, "ranint(1,2.5)")
    }

    @Test
    fun randomFraction() {
        repeat(200) { assertTrue(value("Ran#") in 0.0..<1.0) }
        assertTrue(value("2Ran#") < 2.0)
    }
}
