package com.damminhchien.calculator.core

private const val ROUND_UP_FROM = '5'

/**
 * Số thập phân 0.d1d2d3... × 10^point, thay cho java.math.BigDecimal để chạy được trên iOS.
 * digits không có số 0 ở đầu và cuối; số 0 là digits rỗng. Làm tròn kiểu nửa thì ra xa số 0.
 */
internal class Decimal private constructor(private val negative: Boolean, val digits: String, private val point: Int) {
    val isZero: Boolean get() = digits.isEmpty()

    val sign: String get() = if (negative) "-" else ""

    /** Số mũ khi viết dạng d.ddd × 10^exponent. */
    val exponent: Int get() = if (isZero) 0 else point - 1

    /** Giữ tối đa count chữ số có nghĩa. */
    fun round(count: Int): Decimal {
        if (count >= digits.length) return this
        if (count < 0) return of(false, "", 0)
        val kept = digits.take(count)
        if (digits[count] < ROUND_UP_FROM) return of(negative, kept, point)
        val head = kept.trimEnd('9')
        return if (head.isEmpty()) {
            of(negative, "1", point + 1)
        } else {
            of(negative, head.dropLast(1) + (head.last() + 1), point)
        }
    }

    /** Giữ tối đa places chữ số sau dấu chấm. */
    fun roundToPlaces(places: Int): Decimal = round(point + places)

    fun movePointLeft(places: Int): Decimal = if (isZero) this else of(negative, digits, point - places)

    /** Phần nguyên và phần thập phân không dấu; phần thập phân được đệm số 0 đủ places chữ số. */
    fun unsignedParts(places: Int = 0): Pair<String, String> {
        val whole = if (point > 0) digits.take(point).padEnd(point, '0') else "0"
        val fraction = if (point > 0) digits.drop(point) else "0".repeat(if (isZero) 0 else -point) + digits
        return whole to fraction.padEnd(places, '0')
    }

    fun toDouble(): Double = if (isZero) 0.0 else "${sign}0.${digits}E$point".toDouble()

    companion object {
        private fun of(negative: Boolean, digits: String, point: Int): Decimal {
            val trimmed = digits.trimEnd('0')
            return if (trimmed.isEmpty()) Decimal(false, "", 0) else Decimal(negative, trimmed, point)
        }

        /** Theo dạng thập phân ngắn nhất của value (value phải hữu hạn). */
        fun of(value: Double): Decimal {
            val text = value.toString().removePrefix("-")
            val mantissa = text.substringBefore('E').substringBefore('e')
            val power = if (mantissa.length == text.length) 0 else text.substring(mantissa.length + 1).toInt()
            val whole = mantissa.substringBefore('.')
            val all = whole + mantissa.substringAfter('.', "")
            val digits = all.trimStart('0')
            return of(value < 0, digits, whole.length + power - (all.length - digits.length))
        }
    }
}
