package com.damminhchien.calculator.core

import kotlin.math.E
import kotlin.math.PI
import kotlin.test.Test

class ImplicitMultiplicationTest {
    @Test
    fun numberAndConstant() {
        check(2 * PI, "2π")
        exact(2 * E, "2e")
    }

    @Test
    fun numberAndParenthesis() {
        exact(15.0, "3(4+1)")
        exact(6.0, "(2)3")
    }

    @Test
    fun adjacentParentheses() {
        exact(6.0, "(2)(3)")
    }

    @Test
    fun numberAndFunction() {
        exact(1.0, "2sin(30)")
    }

    @Test
    fun adjacentVariables() {
        exact(12.0, "AB", variables("A" to 3.0, "B" to 4.0))
    }

    @Test
    fun afterPostfix() {
        exact(12.0, "3!2")
        exact(18.0, "3²2")
    }

    @Test
    fun powerBindsTighter() {
        exact(18.0, "2×3^2")
        exact(18.0, "2(3)^2")
        exact(12.0, "2^2(3)")
    }

    @Test
    fun tightBeatsDivision() {
        check(1 / (2 * PI), "1÷2π")
        exact(1.0, "6÷2(1+2)")
    }

    @Test
    fun looseEqualsDivision() {
        check(PI / 2, "1÷2π", loose)
        exact(9.0, "6÷2(1+2)", loose)
    }

    @Test
    fun looseKeepsAddPrecedence() {
        exact(7.0, "1+2(3)", loose)
    }

    @Test
    fun looseInExponentSign() {
        exact(1.5, "2^-1(3)", loose)
    }

    @Test
    fun tightInsideCombination() {
        exact(15.0, "3(2)nCr2")
    }

    @Test
    fun looseOutsideCombination() {
        exact(9.0, "3(3)nCr2", loose)
    }
}
