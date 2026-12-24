package com.damminhchien.calculator.core

import java.math.BigDecimal
import java.math.MathContext
import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.pow
import kotlin.math.round
import kotlin.math.ulp

private const val CANCEL_EPSILON = 1e-15
private const val INTEGER_EPSILON = 1e-10
private const val MAX_INTEGER = 1e15
private const val INTEGER_ULPS = 2
private const val REMAINDER_EPSILON = 1e-14
private const val ROOT_DENOMINATOR = 1000L
private const val CLEAN_DIGITS = 15

/** Làm tròn theo số chữ số có nghĩa để xoá nhiễu nhị phân (0.5000000000000001 -> 0.5). */
internal fun significant(value: Double, digits: Int = CLEAN_DIGITS): Double =
    if (value.isFinite()) BigDecimal(value).round(MathContext(digits)).toDouble() else mathError()

/** Cộng, coi phần dư cỡ sai số làm tròn là 0 (0.1+0.2-0.3 = 0). */
internal fun add(a: Double, b: Double): Double {
    val sum = finite(a + b)
    return if (abs(sum) < maxOf(abs(a), abs(b)) * CANCEL_EPSILON) 0.0 else sum
}

/** Số dư cùng dấu với số chia; dư lệch số chia cỡ sai số làm tròn thì là 0 (0.3 mod 0.1 = 0). */
internal fun modulo(a: Double, b: Double): Double {
    if (b == 0.0) mathError("Divide by zero")
    val remainder = a.mod(b)
    val noise = maxOf(abs(a), abs(b)) * REMAINDER_EPSILON
    return if (abs(remainder) <= noise || abs(b - remainder) <= noise) 0.0 else significant(remainder)
}

internal fun raise(base: Double, exponent: Double): Double {
    if (base == 0.0 && exponent <= 0) mathError("0 to a non-positive power")
    if (base >= 0 || exponent == floor(exponent)) return finite(base.pow(exponent))
    // Số âm mũ phân số chỉ xác định khi mẫu số lẻ, ví dụ (-8)^(1÷3) = -2.
    val fraction = NumberFormatter.toFraction(exponent, ROOT_DENOMINATOR)
    if (fraction == null || fraction.denominator % 2 == 0L) mathError("Negative base")
    val magnitude = significant((-base).pow(exponent))
    return finite(if (fraction.numerator % 2 == 0L) magnitude else -magnitude)
}

/** Số nguyên gần value (bỏ qua nhiễu làm tròn), lỗi nếu không phải số nguyên. */
internal fun integer(value: Double, error: CalcError = CalcError.MATH): Long {
    val nearest = round(value)
    if (abs(value) > MAX_INTEGER || abs(value - nearest) > INTEGER_EPSILON + INTEGER_ULPS * value.ulp) {
        throw CalcException(error, "Integer required")
    }
    return nearest.toLong()
}
