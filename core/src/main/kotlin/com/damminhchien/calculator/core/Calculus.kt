package com.damminhchien.calculator.core

import kotlin.math.abs

private const val MAX_TERMS = 100_000L
private const val PIECES = 32
private const val MAX_SPLITS = 40
private const val TOLERANCE = 1e-11
private const val MAX_UNRESOLVED = 1e-6
private const val INTEGRAL_DIGITS = 11
private const val DERIVATIVE_DIGITS = 10
private const val STEP = 1e-3
private const val ZERO = 1e-11
private const val SIMPSON_WEIGHT = 4
private const val SIMPSON_DIVISOR = 6
private const val RICHARDSON = 15

private fun Node.at(x: Double, budget: Budget): Double {
    budget.spend()
    return finite(eval(Scope(x, budget)))
}

private fun clean(value: Double, digits: Int) = if (abs(value) < ZERO) 0.0 else significant(finite(value), digits)

internal fun series(
    body: Node,
    from: Double,
    to: Double,
    budget: Budget,
    identity: Double,
    combine: (Double, Double) -> Double,
): Double {
    val first = integer(from, CalcError.ARGUMENT)
    val last = integer(to, CalcError.ARGUMENT)
    if (first > last || last - first >= MAX_TERMS) throw CalcException(CalcError.ARGUMENT, "Bad bounds")
    return (first..last).fold(identity) { total, i -> combine(total, body.at(i.toDouble(), budget)) }
}

/** Sai phân trung tâm, ngoại suy Richardson. */
internal fun derivative(body: Node, x: Double, budget: Budget): Double {
    val step = STEP * maxOf(1.0, abs(x))

    fun difference(h: Double) = (body.at(x + h, budget) - body.at(x - h, budget)) / (2 * h)
    val fine = difference(step / 2)
    return clean(fine + (fine - difference(step)) / (2 + 1), DERIVATIVE_DIGITS)
}

private class Segment(val a: Double, val b: Double, val fa: Double, val fm: Double, val fb: Double) {
    val middle = (a + b) / 2
    val area = (b - a) / SIMPSON_DIVISOR * (fa + SIMPSON_WEIGHT * fm + fb)
}

/** Simpson thích nghi; phần không hội tụ còn lớn (hàm phân kỳ) thì báo lỗi. */
private class Simpson(private val body: Node, private val budget: Budget) {
    var unresolved = 0.0

    fun segment(a: Double, b: Double, fa: Double = body.at(a, budget), fb: Double = body.at(b, budget)) =
        Segment(a, b, fa, body.at((a + b) / 2, budget), fb)

    fun refine(whole: Segment, tolerance: Double, splits: Int): Double {
        val left = segment(whole.a, whole.middle, whole.fa, whole.fm)
        val right = segment(whole.middle, whole.b, whole.fm, whole.fb)
        val delta = left.area + right.area - whole.area
        val converged = abs(delta) <= RICHARDSON * tolerance
        if (converged || splits == 0) {
            if (!converged) unresolved += abs(delta)
            return left.area + right.area + delta / RICHARDSON
        }
        return refine(left, tolerance / 2, splits - 1) + refine(right, tolerance / 2, splits - 1)
    }
}

internal fun integral(body: Node, from: Double, to: Double, budget: Budget): Double {
    val simpson = Simpson(body, budget)
    val width = (to - from) / PIECES
    // Chia sẵn nhiều đoạn để hàm dao động không bị lấy mẫu trùng pha.
    val pieces =
        (0 until PIECES).map {
            val end = if (it == PIECES - 1) to else from + width * (it + 1)
            simpson.segment(from + width * it, end)
        }
    val scale = maxOf(1.0, abs(finite(pieces.sumOf { it.area })))
    val result = pieces.sumOf { simpson.refine(it, TOLERANCE * scale / PIECES, MAX_SPLITS) }
    if (simpson.unresolved > MAX_UNRESOLVED * maxOf(1.0, abs(result))) mathError("Integral does not converge")
    return clean(result, INTEGRAL_DIGITS)
}
