package com.damminhchien.calculator.core

import kotlin.math.abs
import kotlin.math.min
import kotlin.random.Random

private const val MAX_FACTORIAL = 170
private const val RANDOM_STEPS = 1000

private fun natural(value: Double): Long = integer(value).also { if (it < 0) mathError("Negative integer") }

internal fun factorial(value: Double): Double {
    val n = natural(value)
    if (n > MAX_FACTORIAL) mathError("Overflow")
    return (2..n).fold(1.0) { product, i -> product * i }
}

internal fun combinations(total: Double, chosen: Double): Double {
    val n = natural(total)
    val r = natural(chosen)
    if (r > n) mathError("r > n")
    val k = min(r, n - r)
    var result = 1.0
    var i = 1L
    while (i <= k) {
        // Tràn số sẽ dừng vòng lặp sớm, nên k lớn không làm treo.
        result = finite(result * (n - k + i) / i)
        i++
    }
    return significant(result)
}

internal fun permutations(total: Double, chosen: Double): Double {
    val n = natural(total)
    val r = natural(chosen)
    if (r > n) mathError("r > n")
    var result = 1.0
    var i = 0L
    while (i < r) {
        result = finite(result * (n - i))
        i++
    }
    return result
}

private fun gcdOf(a: Long, b: Long): Long = if (b == 0L) abs(a) else gcdOf(b, a % b)

internal fun gcd(a: Double, b: Double): Double = gcdOf(integer(a), integer(b)).toDouble()

internal fun lcm(a: Double, b: Double): Double {
    val x = integer(a)
    val y = integer(b)
    if (x == 0L || y == 0L) return 0.0
    return finite(abs((x / gcdOf(x, y)).toDouble() * y))
}

internal fun randomInteger(from: Double, to: Double): Double {
    val a = integer(from, CalcError.ARGUMENT)
    val b = integer(to, CalcError.ARGUMENT)
    if (a > b) throw CalcException(CalcError.ARGUMENT, "Empty range")
    return Random.nextLong(a, b + 1).toDouble()
}

internal fun randomFraction(): Double = Random.nextInt(RANDOM_STEPS).toDouble() / RANDOM_STEPS
