package com.damminhchien.calculator.core

import kotlin.test.Test

class PercentTest {
    @Test
    fun barePercent() {
        exact(0.5, "50%")
    }

    @Test
    fun percentTimes() {
        exact(20.0, "200×10%")
        exact(2000.0, "200÷10%")
    }

    @Test
    fun addPercentOfLeft() {
        exact(120.0, "100+20%")
    }

    @Test
    fun subtractPercentOfLeft() {
        exact(80.0, "100-20%")
    }

    @Test
    fun chainedPercent() {
        exact(121.0, "100+10%+10%")
    }

    @Test
    fun percentOfWholeLeftSide() {
        exact(165.0, "100+50+10%")
    }

    @Test
    fun plainSetting() {
        exact(100.2, "100+20%", plainPercent)
        exact(99.8, "100-20%", plainPercent)
    }

    @Test
    fun parenthesisedPercentIsPlain() {
        exact(100.2, "100+(20%)")
    }

    @Test
    fun productPercentIsPlain() {
        exact(100.2, "100+2×10%")
    }

    @Test
    fun negatedPercentStaysPercent() {
        exact(80.0, "100+-20%")
        exact(120.0, "100--20%")
        exact(120.0, "100++20%")
    }

    @Test
    fun negatedPercentHasNoNoise() {
        exact(-0.07, "-7%")
        exact(0.07, "--7%")
    }

    @Test
    fun doublePercent() {
        exact(0.005, "50%%")
    }
}
