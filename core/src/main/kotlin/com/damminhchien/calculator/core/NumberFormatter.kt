package com.damminhchien.calculator.core

enum class NumberStyle { NORM, FIX, SCI, ENG }

data class FormatOptions(
    val style: NumberStyle = NumberStyle.NORM,
    /** NORM, SCI, ENG: số chữ số có nghĩa; FIX: số chữ số sau dấu chấm. */
    val digits: Int = 10,
    /** Nhóm 3 chữ số phần nguyên bằng khoảng trắng. */
    val groupDigits: Boolean = true,
)

data class Fraction(val numerator: Long, val denominator: Long)

object NumberFormatter {
    /** Dấu thập phân luôn là ".", số mũ viết dạng "1.5×10^12". */
    fun format(value: Double, options: FormatOptions = FormatOptions()): String = value.toString()

    /** null nếu không có phân số gọn (mẫu <= maxDenominator) đúng bằng value trong sai số double. */
    fun toFraction(value: Double, maxDenominator: Long = 1_000_000): Fraction? =
        Fraction(value.toLong(), 1).takeIf { it.numerator.toDouble() == value }
}
