package com.damminhchien.calculator.core

import kotlin.math.PI
import kotlin.test.Test

class TrigonometryTest {
    @Test
    fun sineDegrees() {
        exact(0.0, "sin(0)")
        exact(0.5, "sin(30)")
        exact(1.0, "sin(90)")
        exact(0.0, "sin(180)")
        exact(-1.0, "sin(270)")
    }

    @Test
    fun cosineDegrees() {
        exact(1.0, "cos(0)")
        exact(0.5, "cos(60)")
        exact(0.0, "cos(90)")
        exact(-1.0, "cos(180)")
        exact(0.0, "cos(270)")
    }

    @Test
    fun tangentDegrees() {
        exact(0.0, "tan(0)")
        exact(1.0, "tan(45)")
        exact(-1.0, "tan(135)")
    }

    @Test
    fun periodAndSign() {
        exact(0.5, "sin(390)")
        exact(-1.0, "sin(-90)")
        exact(0.5, "cos(-60)")
    }

    @Test
    fun knownIrrationalValues() {
        check(0.8660254037844386, "sin(60)", delta = 1e-14)
        check(1.7320508075688772, "tan(60)", delta = 1e-14)
    }

    @Test
    fun radians() {
        exact(0.0, "sin(π)", rad)
        exact(0.0, "cos(π÷2)", rad)
        exact(0.0, "sin(1000π)", rad)
        check(0.8414709848078965, "sin(1)", rad, delta = 1e-14)
        check(0.5403023058681398, "cos(1)", rad, delta = 1e-14)
    }

    @Test
    fun tinyRadiansAreNotZeroed() {
        check(1e-13, "sin(1×10^-13)", rad, delta = 1e-27)
    }

    @Test
    fun hugeRadiansAreNotZeroed() {
        check(-0.6452512852657808, "sin(10^20)", rad, delta = 1e-12)
        check(0.8582727931702359, "sin(10^15)", rad, delta = 1e-12)
    }

    @Test
    fun gradians() {
        exact(1.0, "sin(100)", grad)
        exact(-1.0, "cos(200)", grad)
        exact(1.0, "tan(50)", grad)
    }

    @Test
    fun tangentUndefined() {
        fails(CalcError.MATH, "tan(90)")
        fails(CalcError.MATH, "tan(-90)")
        fails(CalcError.MATH, "tan(270)")
        fails(CalcError.MATH, "tan(100)", grad)
        fails(CalcError.MATH, "tan(π÷2)", rad)
    }

    @Test
    fun inverseDegrees() {
        exact(30.0, "sin⁻¹(0.5)")
        exact(60.0, "cos⁻¹(0.5)")
        exact(45.0, "tan⁻¹(1)")
        exact(-90.0, "sin⁻¹(-1)")
        exact(180.0, "cos⁻¹(-1)")
    }

    @Test
    fun inverseRadians() {
        check(PI / 2, "sin⁻¹(1)", rad)
        check(PI / 4, "tan⁻¹(1)", rad)
    }

    @Test
    fun inverseGradians() {
        exact(50.0, "tan⁻¹(1)", grad)
        exact(100.0, "cos⁻¹(0)", grad)
    }

    @Test
    fun inverseOutOfDomain() {
        fails(CalcError.MATH, "sin⁻¹(2)")
        fails(CalcError.MATH, "cos⁻¹(-2)")
    }

    @Test
    fun wrongArgumentCount() {
        fails(CalcError.ARGUMENT, "sin(1,2)")
        fails(CalcError.ARGUMENT, "tan⁻¹(1,2)")
    }
}
