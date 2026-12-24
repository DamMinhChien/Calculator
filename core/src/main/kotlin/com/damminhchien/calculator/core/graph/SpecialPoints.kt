package com.damminhchien.calculator.core.graph

import kotlin.math.abs
import kotlin.math.max

private const val ITERATIONS = 60
private const val TOLERANCE = 1e-7
private const val NOISE = 1e-10
private const val ESCAPE = 4.0
private const val GOLDEN = 0.6180339887498949

/** Nghiệm của f(x) = 0 trên [xMin, xMax]: đổi dấu giữa hai mẫu, hoặc cực trị chạm trục (nghiệm kép). */
fun roots(function: RealFunction, xMin: Double, xMax: Double, count: Int): List<Double> {
    val xs = DoubleArray(count + 1) { xMin + (xMax - xMin) * it / count }
    val ys = xs.map { function.finite(it) }
    val found = mutableListOf<Double>()
    for (i in 0..count) {
        val y = ys[i] ?: continue
        val next = ys.getOrNull(i + 1)
        if (y == 0.0) {
            // Bỏ qua đoạn hàm bằng 0 liên tục.
            if (ys.getOrNull(i - 1) != 0.0 && next != 0.0) found.add(xs[i])
        } else if (next != null && y * next < 0) {
            bisect(function, xs[i], xs[i + 1], y)?.let(found::add)
        }
    }
    val touching = extrema(function, xMin, xMax, count).filter { abs(it.y) < TOLERANCE }.map { it.x }
    val gap = (xMax - xMin) / count
    return (found + touching).sorted().fold(mutableListOf()) { result, x ->
        if (result.isEmpty() || x - result.last() > gap) result.add(x)
        result
    }
}

private fun bisect(function: RealFunction, from: Double, to: Double, fromY: Double): Double? {
    var a = from
    var b = to
    repeat(ITERATIONS) {
        val mid = (a + b) / 2
        val y = function.finite(mid) ?: return null
        if (y * fromY > 0) a = mid else b = mid
    }
    val x = (a + b) / 2
    // Đổi dấu qua tiệm cận (như 1÷x) thì |f| không nhỏ đi.
    return x.takeIf { abs(function.finite(x) ?: return null) <= abs(fromY) * TOLERANCE + TOLERANCE }
}

/** Cực đại, cực tiểu địa phương trên [xMin, xMax]. */
fun extrema(function: RealFunction, xMin: Double, xMax: Double, count: Int): List<Point> {
    val step = (xMax - xMin) / count
    val ys = List(count + 1) { function.finite(xMin + step * it) }
    return (1 until count).mapNotNull { i ->
        val left = ys[i - 1] ?: return@mapNotNull null
        val mid = ys[i] ?: return@mapNotNull null
        val right = ys[i + 1] ?: return@mapNotNull null
        val noise = NOISE * max(1.0, abs(mid))
        val sign = when {
            mid - left > noise && mid - right >= -noise -> 1.0
            left - mid > noise && right - mid >= -noise -> -1.0
            else -> return@mapNotNull null
        }
        val x = xMin + step * i
        val best = goldenSection(function, x - step, x + step, sign) ?: return@mapNotNull null
        val spread = max(abs(mid - left), abs(mid - right))
        // Giá trị vọt đi xa khi thu hẹp nghĩa là tiệm cận, không phải cực trị.
        best.takeIf { abs(it.y - mid) <= spread * ESCAPE }
    }
}

private fun goldenSection(function: RealFunction, from: Double, to: Double, sign: Double): Point? {
    var a = from
    var b = to
    repeat(ITERATIONS) {
        val c = b - (b - a) * GOLDEN
        val d = a + (b - a) * GOLDEN
        val fc = function.finite(c) ?: return null
        val fd = function.finite(d) ?: return null
        if (fc * sign > fd * sign) b = d else a = c
    }
    val x = (a + b) / 2
    return function.finite(x)?.let { Point(x, it) }
}

/** Giao điểm của hai đồ thị trên [xMin, xMax]. */
fun intersections(first: RealFunction, second: RealFunction, xMin: Double, xMax: Double, count: Int): List<Point> {
    val difference: RealFunction = { x ->
        val a = first.finite(x)
        val b = second.finite(x)
        if (a == null || b == null) null else a - b
    }
    return roots(difference, xMin, xMax, count).mapNotNull { x -> first.finite(x)?.let { Point(x, it) } }
}
