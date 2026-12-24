package com.damminhchien.calculator.core.graph

import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.log10
import kotlin.math.pow
import kotlin.math.roundToLong

private const val BASE = 10.0
private const val HALF_STEP = 5.0
private const val SCI_UPPER = 1e6
private const val SCI_LOWER = 1e-4
private const val MAX_TICKS = 1000
private const val ZERO = 1e-12
private const val STEP_SLACK = 1e-9

/** Bước chia "đẹp" (1, 2, 5 × 10^n) để khoảng [range] có nhiều nhất chừng [targetCount] vạch. */
fun niceStep(range: Double, targetCount: Int): Double {
    val raw = range / targetCount
    val power = BASE.pow(floor(log10(raw)))
    val fraction = raw / power
    val nice = when {
        fraction <= 1.0 -> 1.0
        fraction <= 2.0 -> 2.0
        fraction <= HALF_STEP -> HALF_STEP
        else -> BASE
    }
    return nice * power
}

/** Các bội của [step] nằm trong [min, max]. */
fun ticks(min: Double, max: Double, step: Double): List<Double> {
    // Nới một chút để sai số làm tròn (0.3 / 0.1 = 2.999…) không làm mất vạch ở mép.
    val first = ceil(min / step - STEP_SLACK)
    val count = floor(max / step + STEP_SLACK) - first
    if (!(count >= 0 && count <= MAX_TICKS)) return emptyList()
    return List(count.toInt() + 1) { (first + it) * step }
}

/** Chuỗi ngắn gọn của một toạ độ, tối đa [decimals] chữ số sau dấu chấm; số quá lớn hoặc quá nhỏ viết dạng a×10^n. */
fun formatCoordinate(value: Double, decimals: Int = 6): String {
    val size = abs(value)
    if (size < ZERO) return "0"
    if (size >= SCI_UPPER || size < SCI_LOWER) {
        var exponent = floor(log10(size)).toInt()
        // Phần định trị làm tròn lên 10 thì chuyển sang số mũ kế tiếp.
        if (fixed(size / BASE.pow(exponent), decimals) == "10") exponent++
        return "${fixed(value / BASE.pow(exponent), decimals)}×10^$exponent"
    }
    return fixed(value, decimals)
}

private fun fixed(value: Double, decimals: Int): String {
    val scale = BASE.pow(decimals)
    val scaled = (abs(value) * scale).roundToLong()
    val unit = scale.roundToLong()
    val fraction = (scaled % unit).toString().padStart(decimals, '0').trimEnd('0')
    val sign = if (value < 0 && scaled != 0L) "-" else ""
    return sign + (scaled / unit) + if (fraction.isEmpty()) "" else ".$fraction"
}
