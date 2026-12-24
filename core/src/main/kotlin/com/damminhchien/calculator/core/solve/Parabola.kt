package com.damminhchien.calculator.core.solve

import com.damminhchien.calculator.core.matrix.clean

/** Đỉnh (x, y) của parabol y = ax² + bx + c. */
fun parabolaVertex(a: Double, b: Double, c: Double): Pair<Double, Double> {
    val x = -b / (2 * a)
    return clean(x) to clean(c - b * b / (2 * a) / 2)
}
