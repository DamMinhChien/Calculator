package com.damminhchien.calculator.ui.main

import kotlin.math.abs
import kotlin.math.max

/** Tìm nghiệm số của f(x) = 0: Newton từ vài điểm đầu, không được thì quét đổi dấu rồi chia đôi. */
object Solver {
    private const val MAX_NEWTON = 100
    private const val MAX_BISECT = 200
    private const val STEP = 1e-6
    private const val X_TOLERANCE = 1e-10
    private const val Y_TOLERANCE = 1e-7
    private val starts = listOf(0.0, 1.0, -1.0, 2.0, -2.0, 0.5, 10.0, -10.0, 100.0, -100.0)
    private val grid: List<Double> = buildList {
        val positive = generateSequence(1e-4) { it * 1.05 }.takeWhile { it < 1e8 }.toList()
        positive.asReversed().forEach { add(-it) }
        add(0.0)
        addAll(positive)
    }

    /** [f] trả null tại điểm không xác định. Trả null nếu không tìm được nghiệm. */
    fun solve(f: (Double) -> Double?, guess: Double = 0.0): Double? =
        (listOf(guess) + starts).firstNotNullOfOrNull { newton(f, it) } ?: scan(f)

    private fun newton(f: (Double) -> Double?, start: Double): Double? {
        var x = start
        repeat(MAX_NEWTON) {
            val y = f(x) ?: return null
            if (y == 0.0) return x
            val h = STEP * max(1.0, abs(x))
            val high = f(x + h) ?: return null
            val low = f(x - h) ?: return null
            val next = x - y * 2 * h / (high - low)
            if (!next.isFinite()) return null
            if (abs(next - x) <= X_TOLERANCE * max(1.0, abs(x))) return next.takeIf { isRoot(f, it) }
            x = next
        }
        return null
    }

    private fun scan(f: (Double) -> Double?): Double? {
        var previous: Pair<Double, Double>? = null
        for (x in grid) {
            val y = f(x)
            val last = previous
            if (y != null && last != null && (y > 0) != (last.second > 0)) {
                bisect(f, last.first, x, last.second > 0)?.let { return it }
            }
            previous = y?.let { x to it }
        }
        return null
    }

    private fun bisect(f: (Double) -> Double?, from: Double, to: Double, fromPositive: Boolean): Double? {
        var low = from
        var high = to
        repeat(MAX_BISECT) {
            val mid = (low + high) / 2
            val y = f(mid) ?: return null
            if (y == 0.0) return mid
            if ((y > 0) == fromPositive) low = mid else high = mid
        }
        // Loại điểm gián đoạn (đổi dấu nhưng f không tiến về 0).
        return low.takeIf { isRoot(f, it) }
    }

    private fun isRoot(f: (Double) -> Double?, x: Double) = f(x)?.let { abs(it) <= Y_TOLERANCE } == true
}
