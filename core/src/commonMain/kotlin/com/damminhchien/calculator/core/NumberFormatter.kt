package com.damminhchien.calculator.core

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
        val number = Decimal.of(finite(value))
        val significant = options.digits.coerceIn(1, MAX_DIGITS)
        val group = options.groupDigits
        return when (options.style) {
            NumberStyle.NORM -> normal(number.round(significant), significant, group)
            NumberStyle.FIX ->
                if (abs(value) >= LARGEST_FIXED) {
                    normal(number.round(MAX_DIGITS), MAX_DIGITS, group)
                } else {
                    val places = options.digits.coerceIn(0, MAX_DIGITS)
                    plain(number.roundToPlaces(places), places, group)
                }
            NumberStyle.SCI -> {
                val rounded = number.round(significant)
                scientific(rounded, rounded.exponent, significant - 1, group)
            }
            NumberStyle.ENG -> {
                val rounded = number.round(significant)
                scientific(rounded, rounded.exponent.floorDiv(ENGINEERING_STEP) * ENGINEERING_STEP, 0, group)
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

    private fun normal(number: Decimal, digits: Int, group: Boolean): String {
        if (number.isZero) return "0"
        val exponent = number.exponent
        return if (exponent >= digits || exponent < SMALLEST_PLAIN_EXPONENT) {
            scientific(number, exponent, 0, group)
        } else {
            plain(number, 0, group)
        }
    }

    /** places: đệm số 0 cho phần định trị đủ số chữ số sau dấu chấm (kiểu SCI). */
    private fun scientific(number: Decimal, exponent: Int, places: Int, group: Boolean): String =
        "${plain(number.movePointLeft(exponent), places, group)}×10^$exponent"

    private fun plain(number: Decimal, places: Int, group: Boolean): String {
        val (whole, fraction) = number.unsignedParts(places)
        val grouped = if (group) whole.reversed().chunked(GROUP).joinToString(" ").reversed() else whole
        return number.sign + grouped + if (fraction.isEmpty()) "" else ".$fraction"
    }
}
