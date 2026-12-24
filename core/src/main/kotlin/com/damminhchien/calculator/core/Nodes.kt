package com.damminhchien.calculator.core

/** Giới hạn tổng số lần tính thân hàm ∫ Σ Π d/dx để biểu thức lồng nhau không treo máy. */
internal class Budget(private var remaining: Int = 2_000_000) {
    fun spend() {
        if (--remaining < 0) mathError("Too many iterations")
    }
}

internal class Scope(val x: Double, val budget: Budget)

internal fun interface Node {
    fun eval(scope: Scope): Double
}

/** Giữ riêng để "a+b%" biết vế phải là phần trăm trần. */
internal class PercentNode(private val child: Node) : Node {
    fun ratio(scope: Scope) = child.eval(scope) / PERCENT

    override fun eval(scope: Scope) = ratio(scope)

    private companion object {
        const val PERCENT = 100.0
    }
}

internal fun mathError(message: String = "Math error"): Nothing = throw CalcException(CalcError.MATH, message)

internal fun finite(value: Double): Double = if (value.isFinite()) value else mathError()
