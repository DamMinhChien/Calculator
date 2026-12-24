package com.damminhchien.calculator.core

import kotlin.math.abs
import kotlin.math.acosh
import kotlin.math.asinh
import kotlin.math.atanh
import kotlin.math.cbrt
import kotlin.math.ceil
import kotlin.math.cosh
import kotlin.math.floor
import kotlin.math.ln
import kotlin.math.log10
import kotlin.math.sinh
import kotlin.math.sqrt
import kotlin.math.tanh

private fun trigonometric(name: String, angle: AngleUnit): ((Double) -> Double)? = when (name) {
    "sin" -> { v -> sine(v, angle) }
    "cos" -> { v -> cosine(v, angle) }
    "tan" -> { v -> tangent(v, angle) }
    "sin⁻¹" -> { v -> arcSine(v, angle) }
    "cos⁻¹" -> { v -> arcCosine(v, angle) }
    "tan⁻¹" -> { v -> arcTangent(v, angle) }
    else -> null
}

private val plainFunctions: Map<String, (Double) -> Double> =
    mapOf(
        "sinh" to ::sinh,
        "cosh" to ::cosh,
        "tanh" to ::tanh,
        "sinh⁻¹" to ::asinh,
        "cosh⁻¹" to ::acosh,
        "tanh⁻¹" to ::atanh,
        "ln" to ::ln,
        "√" to ::sqrt,
        "³√" to ::cbrt,
        "abs" to { v -> abs(v) },
        "floor" to ::floor,
        "ceil" to ::ceil,
    )

private fun binary(name: String): ((Double, Double) -> Double)? = when (name) {
    "root" -> ::nthRoot
    "gcd" -> ::gcd
    "lcm" -> ::lcm
    "ranint" -> ::randomInteger
    else -> null
}

private fun nthRoot(degree: Double, value: Double): Double {
    if (degree == 0.0) mathError("Zeroth root")
    return significant(raise(value, 1 / degree))
}

private fun logarithm(base: Double, value: Double): Double {
    if (base <= 0 || base == 1.0 || value <= 0) mathError("log domain")
    return significant(ln(value) / ln(base))
}

internal fun buildFunction(name: String, arguments: List<Node>, angle: AngleUnit): Node {
    fun expect(count: Int) {
        if (arguments.size != count) throw CalcException(CalcError.ARGUMENT, "$name needs $count argument(s)")
    }
    val first = arguments.first()
    (plainFunctions[name] ?: trigonometric(name, angle))?.let { function ->
        expect(1)
        return Node { finite(function(first.eval(it))) }
    }
    binary(name)?.let { function ->
        expect(2)
        return Node { finite(function(first.eval(it), arguments[1].eval(it))) }
    }
    return when (name) {
        "log" ->
            if (arguments.size == 1) {
                Node { finite(log10(first.eval(it))) }
            } else {
                expect(2)
                Node { logarithm(first.eval(it), arguments[1].eval(it)) }
            }
        "d/dx" -> {
            expect(2)
            Node { derivative(first, arguments[1].eval(it), it.budget) }
        }
        else -> {
            expect(RANGE_ARGUMENTS)
            Node {
                val from = arguments[1].eval(it)
                val to = arguments[2].eval(it)
                when (name) {
                    "∫" -> integral(first, from, to, it.budget)
                    "Σ" -> series(first, from, to, it.budget, 0.0) { total, term -> add(total, term) }
                    else -> series(first, from, to, it.budget, 1.0) { total, term -> finite(total * term) }
                }
            }
        }
    }
}

private const val RANGE_ARGUMENTS = 3
