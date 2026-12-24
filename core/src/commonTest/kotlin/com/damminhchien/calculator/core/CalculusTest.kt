package com.damminhchien.calculator.core

import kotlin.math.E
import kotlin.math.PI
import kotlin.test.Test

class CalculusTest {
    @Test
    fun polynomialIntegral() {
        exact(9.0, "∫(X²,0,3)")
        exact(-9.0, "∫(X²,3,0)")
        exact(0.0, "∫(X,2,2)")
        exact(5.0, "∫(1,0,5)")
    }

    @Test
    fun trigIntegral() {
        check(2.0, "∫(sin(X),0,π)", rad)
        check(0.0, "∫(sin(X),0,20π)", rad)
    }

    @Test
    fun knownIntegrals() {
        check(0.746824132812427, "∫(e^(-X²),0,1)")
        check(PI, "∫(4÷(1+X²),0,1)")
        check(1.0, "∫(1÷X,1,e)")
    }

    @Test
    fun endpointSlopeSingularity() {
        check(2.0 / 3, "∫(√(X),0,1)", delta = 1e-7)
    }

    @Test
    fun divergentIntegral() {
        fails(CalcError.MATH, "∫(1÷X,-1,2)")
        fails(CalcError.MATH, "∫(1÷X,0,1)")
        fails(CalcError.MATH, "∫(ln(X),-1,1)")
    }

    @Test
    fun integralUsesOuterXInBounds() {
        exact(8.0, "∫(X,0,X)", variables("X" to 4.0))
    }

    @Test
    fun derivative() {
        exact(6.0, "d/dx(X²,3)")
        exact(12.0, "d/dx(X³,-2)")
        exact(0.0, "d/dx(5,1)")
    }

    @Test
    fun derivativeOfTranscendentals() {
        check(1.0, "d/dx(sin(X),0)", rad)
        check(PI / 180, "d/dx(sin(X),0)")
        check(E, "d/dx(e^X,1)")
        check(0.25, "d/dx(√(X),4)")
    }

    @Test
    fun derivativeNearDomainEdge() {
        check(1000.0, "d/dx(ln(X),0.001)", delta = 1e-5)
        check(100.0, "d/dx(ln(X),0.01)", delta = 1e-6)
        check(-10000.0, "d/dx(1÷X,0.01)", delta = 1e-3)
    }

    @Test
    fun derivativeAtLargePoint() {
        check(0.9367521275331447, "d/dx(sin(X),10^6)", rad, delta = 1e-6)
    }

    @Test
    fun derivativeUndefined() {
        fails(CalcError.MATH, "d/dx(1÷X,0)")
        fails(CalcError.MATH, "d/dx(√(X),0)")
        fails(CalcError.MATH, "d/dx(ln(X),-1)")
    }

    @Test
    fun sum() {
        exact(55.0, "Σ(X,1,10)")
        exact(385.0, "Σ(X²,1,10)")
        exact(0.0, "Σ(X,-3,3)")
        exact(7.0, "Σ(X,7,7)")
    }

    @Test
    fun product() {
        exact(120.0, "Π(X,1,5)")
        exact(0.0, "Π(X,-1,1)")
    }

    @Test
    fun nestedSum() {
        exact(18.0, "Σ(Σ(X,1,3),1,3)")
        exact(10.0, "Σ(Σ(X,1,X),1,3)")
    }

    @Test
    fun sumBoundsMustBeIntegers() {
        fails(CalcError.ARGUMENT, "Σ(X,1.5,3)")
        fails(CalcError.ARGUMENT, "Π(X,1,2.5)")
    }

    @Test
    fun sumBoundsMustBeOrdered() {
        fails(CalcError.ARGUMENT, "Σ(X,3,1)")
        fails(CalcError.ARGUMENT, "Π(X,3,1)")
    }

    @Test
    fun termLimit() {
        exact(100000.0, "Σ(1,1,100000)")
        fails(CalcError.ARGUMENT, "Σ(1,1,100001)")
        fails(CalcError.ARGUMENT, "Σ(1,0,100000)")
        fails(CalcError.ARGUMENT, "Σ(X,1,10^9)")
    }

    @Test
    fun iterationBudget() {
        fails(CalcError.MATH, "Σ(Σ(Σ(X,1,1000),1,1000),1,1000)")
        fails(CalcError.MATH, "Σ(Σ(1,1,100000),1,100)")
    }

    @Test
    fun productOverflow() {
        fails(CalcError.MATH, "Π(X,1,200)")
    }

    @Test
    fun argumentCount() {
        fails(CalcError.ARGUMENT, "∫(X,1)")
        fails(CalcError.ARGUMENT, "Σ(X,1)")
        fails(CalcError.ARGUMENT, "Π(X)")
        fails(CalcError.ARGUMENT, "d/dx(X)")
        fails(CalcError.ARGUMENT, "d/dx(X,1,2)")
    }
}
