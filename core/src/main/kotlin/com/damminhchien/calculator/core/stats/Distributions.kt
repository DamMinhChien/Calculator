package com.damminhchien.calculator.core.stats

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.ln
import kotlin.math.ln1p
import kotlin.math.sqrt

data class BinomialProbability(val equal: Double, val atMost: Double, val atLeast: Double)

object Distributions {
    const val MAX_TRIALS = 100_000
    private const val SERIES_LIMIT = 2.0
    private const val SERIES_TERMS = 60
    private const val FRACTION_TERMS = 80

    /** X ~ B(n, p): P(X = k), P(X ≤ k), P(X ≥ k). */
    fun binomial(n: Int, p: Double, k: Int): BinomialProbability {
        require(n in 0..MAX_TRIALS) { "n phải từ 0 đến $MAX_TRIALS" }
        require(p in 0.0..1.0) { "p phải từ 0 đến 1" }
        require(k in 0..n) { "k phải từ 0 đến n" }
        if (p == 0.0 || p == 1.0) {
            val only = if (p == 0.0) 0 else n
            return BinomialProbability(indicator(k == only), indicator(only <= k), indicator(only >= k))
        }
        val logRatio = ln(p) - ln1p(-p)
        var logTerm = n * ln1p(-p)
        var equal = 0.0
        var below = 0.0
        var above = 0.0
        for (i in 0..n) {
            val term = exp(logTerm)
            when {
                i < k -> below += term
                i > k -> above += term
                else -> equal = term
            }
            logTerm += logRatio + ln((n - i).toDouble() / (i + 1))
        }
        return BinomialProbability(equal, (below + equal).coerceAtMost(1.0), (above + equal).coerceAtMost(1.0))
    }

    /** P(X ≤ x) với X ~ N(mean, sd²). */
    fun normalCdf(x: Double, mean: Double = 0.0, sd: Double = 1.0): Double {
        require(sd > 0) { "σ phải lớn hơn 0" }
        return erfc(-(x - mean) / (sd * sqrt(2.0))) / 2
    }

    private fun indicator(condition: Boolean) = if (condition) 1.0 else 0.0

    /** Chuỗi Taylor khi |x| nhỏ, liên phân số khi ở đuôi. */
    private fun erfc(x: Double): Double {
        if (abs(x) <= SERIES_LIMIT) {
            var power = x
            var sum = x
            for (i in 1..SERIES_TERMS) {
                power *= -x * x / i
                sum += power / (2 * i + 1)
            }
            return 1 - 2 / sqrt(PI) * sum
        }
        val z = abs(x)
        var fraction = z
        for (i in FRACTION_TERMS downTo 1) fraction = z + i / 2.0 / fraction
        val tail = exp(-z * z) / sqrt(PI) / fraction
        return if (x > 0) tail else 2 - tail
    }
}
