package com.damminhchien.calculator.core.stats

import kotlin.math.floor

/** Dãy giá trị x cho bảng giá trị. */
object ValueRange {
    const val MAX_ROWS = 200
    private const val TOLERANCE = 1e-9

    /** Ném [IllegalArgumentException] khi bước sai hoặc bảng vượt [MAX_ROWS] dòng. */
    fun values(start: Double, end: Double, step: Double): List<Double> {
        require(step != 0.0) { "Bước phải khác 0" }
        val steps = (end - start) / step
        require(steps >= 0) { "Bước phải cùng chiều từ đầu đến cuối" }
        require(steps + TOLERANCE < MAX_ROWS) { "Tối đa $MAX_ROWS dòng, hãy tăng bước" }
        return List(floor(steps + TOLERANCE).toInt() + 1) { start + it * step }
    }
}
