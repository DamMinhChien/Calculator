package com.damminhchien.calculator.core

import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode
import kotlin.math.abs
import kotlin.math.floor

enum class NumberStyle { NORM, FIX, SCI, ENG }

data class FormatOptions(
    val style: NumberStyle = NumberStyle.NORM,
    /** NORM, SCI, ENG: số chữ số có nghĩa; FIX: số chữ số sau dấu chấm. */
    val digits: Int = 10,
    /** Nhóm 3 chữ số phần nguyên bằng khoảng trắng. */
    val groupDigits: Boolean = true,
)

data class Fraction(val numerator: Long, val denominator: Long)

private const val MAX_DIGITS = 15
private const val SMALLEST_PLAIN_EXPONENT = -9
private const val LARGEST_FIXED = 1e16
private const val ENGINEERING_STEP = 3
private const val GROUP = 3
private const val FRACTION_EPSILON = 1e-14
private const val MAX_TERM = 1e15

object NumberFormatter {
    /** Dấu thập phân luôn là ".", số mũ viết dạng "1.5×10^12". */
    fun format(value: Double, options: FormatOptions = FormatOptions()): String {
        val number = BigDecimal.valueOf(finite(value))
        val significant = MathContext(options.digits.coerceIn(1, MAX_DIGITS), RoundingMode.HALF_UP)
        val group = options.groupDigits
        return when (options.style) {
            NumberStyle.NORM -> normal(number.round(significant), significant.precision, group)
            NumberStyle.FIX ->
                if (abs(value) >= LARGEST_FIXED) {
                    normal(number.round(MathContext(MAX_DIGITS)), MAX_DIGITS, group)
                } else {
                    val places = options.digits.coerceIn(0, MAX_DIGITS)
                    plain(number.setScale(places, RoundingMode.HALF_UP), group)
                }
            NumberStyle.SCI -> {
                val rounded = number.round(significant)
                scientific(rounded, exponentOf(rounded), significant.precision, group)
            }
            NumberStyle.ENG -> {
                val rounded = number.round(significant)
                val exponent = Math.floorDiv(exponentOf(rounded), ENGINEERING_STEP) * ENGINEERING_STEP
                scientific(rounded, exponent, null, group)
            }
        }
    }

    /** null nếu không có phân số gọn (mẫu <= maxDenominator) đúng bằng value trong sai số double. */
    fun toFraction(value: Double, maxDenominator: Long = 1_000_000): Fraction? {
        if (!value.isFinite() || abs(value) > MAX_TERM) return null
        val target = abs(value)
        // Liên phân số: các giản phân p/q là xấp xỉ tốt nhất theo mẫu.
        var rest = target
        var previous = Fraction(0, 1)
        var current = Fraction(1, 0)
        while (true) {
            val term = floor(rest)
            val p = term * current.numerator + previous.numerator
            val q = term * current.denominator + previous.denominator
            if (p > MAX_TERM || q > maxDenominator) return null
            previous = current
            current = Fraction(p.toLong(), q.toLong())
            if (abs(p / q - target) <= FRACTION_EPSILON * target) break
            rest = 1 / (rest - term)
        }
        return if (value < 0) Fraction(-current.numerator, current.denominator) else current
    }

    private fun exponentOf(number: BigDecimal) =
        if (number.signum() == 0) 0 else number.precision() - number.scale() - 1

    private fun normal(number: BigDecimal, digits: Int, group: Boolean): String {
        if (number.signum() == 0) return "0"
        val exponent = exponentOf(number)
        return if (exponent >= digits || exponent < SMALLEST_PLAIN_EXPONENT) {
            scientific(number, exponent, null, group)
        } else {
            plain(number.stripTrailingZeros(), group)
        }
    }

    /** digits != null: đệm số 0 cho đủ chữ số có nghĩa (kiểu SCI). */
    private fun scientific(number: BigDecimal, exponent: Int, digits: Int?, group: Boolean): String {
        var mantissa = number.movePointLeft(exponent)
        mantissa =
            if (digits != null) {
                mantissa.setScale(digits - 1, RoundingMode.HALF_UP)
            } else {
                mantissa.stripTrailingZeros()
            }
        return "${plain(mantissa, group)}×10^$exponent"
    }

    private fun plain(number: BigDecimal, group: Boolean): String {
        val text = number.abs().toPlainString()
        val integerPart = text.substringBefore('.')
        val grouped =
            if (group) {
                integerPart.reversed().chunked(GROUP).joinToString(" ").reversed()
            } else {
                integerPart
            }
        val sign = if (number.signum() < 0) "-" else ""
        return sign + grouped + text.substring(integerPart.length)
    }
}
