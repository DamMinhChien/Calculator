package com.damminhchien.calculator.core.solve

import com.damminhchien.calculator.core.matrix.clean
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.sqrt

private const val ZERO_TOLERANCE = 1e-12
private const val BISECTION_STEPS = 2200
private const val POLISH_STEPS = 3
private const val QUADRATIC = 2
private const val CUBIC = 3
private const val QUARTIC = 4

/** Nghiệm a + bi. */
data class Complex(val re: Double, val im: Double = 0.0) {
    val isReal get() = im == 0.0
}

/** Giá trị đa thức, hệ số xếp từ bậc cao xuống. */
fun evaluatePolynomial(coefficients: List<Double>, x: Double): Double = coefficients.fold(0.0) { acc, c -> acc * x + c }

private fun derivative(p: List<Double>) = p.dropLast(1).mapIndexed { i, c -> c * (p.size - 1 - i) }

/** Mọi nghiệm (kể cả phức, lặp theo bội) của đa thức bậc 1..4, hệ số xếp từ bậc cao xuống, a ≠ 0. */
fun solvePolynomial(coefficients: List<Double>): List<Complex> {
    require(coefficients.size in 2..QUARTIC + 1 && coefficients[0] != 0.0) { "Hệ số a phải khác 0" }
    val monic = coefficients.map { it / coefficients[0] }
    return solveMonic(monic).map { Complex(clean(it.re) + 0.0, clean(it.im) + 0.0) }.sortedWith(compareBy({ !it.isReal }, { it.re }, { -it.im }))
}

private fun solveMonic(p: List<Double>): List<Complex> {
    val degree = p.size - 1
    if (degree == 1) return listOf(Complex(-p[1]))
    if (degree == QUADRATIC) return quadratic(p[1], p[2])
    val repeated = repeatedRoot(p)
    return when {
        repeated != null -> listOf(Complex(repeated), Complex(repeated)) + solveMonic(deflate(deflate(p, repeated), repeated))
        degree == CUBIC -> realRootOfOdd(p).let { listOf(Complex(it)) + solveMonic(deflate(p, it)) }
        else -> quartic(p)
    }
}

/** Nghiệm bội: nghiệm của đạo hàm mà đa thức cũng triệt tiêu. */
private fun repeatedRoot(p: List<Double>): Double? = solveMonic(derivative(p).let { d -> d.map { it / d[0] } })
    .filter { it.isReal }
    .map { it.re }
    // Nhiều ứng viên lọt ngưỡng (nghiệm sát nhau) thì lấy ứng viên sai số nhỏ nhất.
    .minByOrNull { abs(evaluatePolynomial(p, it)) }
    ?.takeIf { abs(evaluatePolynomial(p, it)) <= ZERO_TOLERANCE * evaluatePolynomial(p.map(::abs), abs(it)) }

/** Chia đa thức cho (x - root). */
private fun deflate(p: List<Double>, root: Double): List<Double> =
    p.dropLast(1).runningReduce { acc, c -> c + acc * root }

private fun quadratic(b: Double, c: Double): List<Complex> {
    val raw = b * b - 4 * c
    val d = if (abs(raw) <= ZERO_TOLERANCE * (b * b + abs(4 * c))) 0.0 else raw
    if (d < 0) {
        val im = sqrt(-d) / 2
        return listOf(Complex(-b / 2, im), Complex(-b / 2, -im))
    }
    // Tránh trừ hai số gần nhau.
    val q = -(b + if (b >= 0) sqrt(d) else -sqrt(d)) / 2
    return listOf(Complex(q), Complex(if (q == 0.0) 0.0 else c / q))
}

/** Một nghiệm thực của đa thức monic bậc lẻ: chia đôi rồi làm mịn bằng Newton. */
private fun realRootOfOdd(p: List<Double>): Double {
    var high = 1 + p.drop(1).maxOf(::abs)
    var low = -high
    repeat(BISECTION_STEPS) {
        val mid = (low + high) / 2
        if (evaluatePolynomial(p, mid) < 0) low = mid else high = mid
    }
    return polish(p, (low + high) / 2)
}

private fun polish(p: List<Double>, start: Double): Double {
    var x = start
    val d = derivative(p)
    repeat(POLISH_STEPS) {
        val slope = evaluatePolynomial(d, x)
        val next = if (slope == 0.0) x else x - evaluatePolynomial(p, x) / slope
        if (abs(evaluatePolynomial(p, next)) < abs(evaluatePolynomial(p, x))) x = next
    }
    return x
}

/** Phương pháp Ferrari: tách thành hai tam thức bậc hai. */
private fun quartic(p: List<Double>): List<Complex> {
    val (_, a, b, c, d) = p
    val shift = a / 4
    val y2 = b - 6 * shift * shift
    val y1 = c - 2 * b * shift + 8 * shift * shift * shift
    val y0 = d - c * shift + b * shift * shift - 3 * shift * shift * shift * shift
    val scale = max(1.0, max(abs(a * a * a), abs(c)))
    val roots = if (abs(y1) <= ZERO_TOLERANCE * scale) {
        biquadratic(y2, y0)
    } else {
        val m = realRootOfOdd(listOf(1.0, y2, y2 * y2 / 4 - y0, -y1 * y1 / 8))
        val s = sqrt(2 * m)
        quadratic(-s, y2 / 2 + m + y1 / (2 * s)) + quadratic(s, y2 / 2 + m - y1 / (2 * s))
    }
    return roots.map { if (it.isReal) Complex(polish(p, it.re - shift)) else Complex(it.re - shift, it.im) }
}

/** y⁴ + py² + r = 0. */
private fun biquadratic(p: Double, r: Double): List<Complex> = quadratic(p, r).flatMap { t ->
    // √t của số phức t; hai căn đối nhau.
    val modulus = sqrt(t.re * t.re + t.im * t.im)
    val re = sqrt(max(0.0, (modulus + t.re) / 2))
    val im = sqrt(max(0.0, (modulus - t.re) / 2)).let { if (t.im < 0) -it else it }
    listOf(Complex(re, im), Complex(-re, -im))
}
