package com.damminhchien.calculator.core

import kotlin.test.Test

class NumberInputTest {
    @Test
    fun integerLiteral() {
        exact(42.0, "42")
    }

    @Test
    fun decimalLiteral() {
        exact(12.5, "12.5")
    }

    @Test
    fun leadingDot() {
        exact(0.5, ".5")
    }

    @Test
    fun trailingDot() {
        exact(5.0, "5.")
    }

    @Test
    fun leadingZeros() {
        exact(7.0, "007")
    }

    @Test
    fun whitespaceIsIgnored() {
        exact(3.0, " 1 + 2 ")
    }

    @Test
    fun timesTenToPower() {
        exact(1500.0, "1.5×10^3")
        exact(0.015, "1.5×10^-2")
    }

    @Test
    fun twoDots() {
        fails(CalcError.SYNTAX, "1.2.3")
        fails(CalcError.SYNTAX, "1..2")
    }

    @Test
    fun loneDot() {
        fails(CalcError.SYNTAX, ".")
    }

    @Test
    fun adjacentNumbers() {
        fails(CalcError.SYNTAX, "1 000")
        fails(CalcError.SYNTAX, "2 3")
    }

    @Test
    fun unknownSymbols() {
        fails(CalcError.SYNTAX, "abc")
        fails(CalcError.SYNTAX, "2\$")
        fails(CalcError.SYNTAX, "x")
        fails(CalcError.SYNTAX, "√9")
        fails(CalcError.SYNTAX, "sin")
    }

    @Test
    fun hugeLiteralIsMathError() {
        fails(CalcError.MATH, "9".repeat(400))
    }

    @Test
    fun resultIsNeverNegativeZero() {
        exact(0.0, "-0")
        exact(0.0, "0×-1")
        exact(0.0, "-X")
    }
}
