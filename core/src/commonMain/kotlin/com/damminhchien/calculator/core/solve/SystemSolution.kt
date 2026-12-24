package com.damminhchien.calculator.core.solve

import com.damminhchien.calculator.core.matrix.clean
import com.damminhchien.calculator.core.matrix.reduce
import kotlin.math.abs
import kotlin.math.max

private const val RESIDUAL_TOLERANCE = 1e-9

sealed interface SystemSolution {
    data class Unique(val values: List<Double>) : SystemSolution
    data object None : SystemSolution
    data object Infinite : SystemSolution
}

/** Giải hệ tuyến tính; mỗi hàng của [augmented] là [a1, ..., an, c] ứng với a1·x1 + ... + an·xn = c. */
fun solveLinearSystem(augmented: List<List<Double>>): SystemSolution {
    val unknowns = augmented[0].size - 1
    val reduced = reduce(augmented, unknowns)
    val inconsistent = (reduced.pivots.size until reduced.rows.size).any {
        abs(reduced.rows[it].last()) > RESIDUAL_TOLERANCE * max(1.0, reduced.magnitudes[it])
    }
    return when {
        inconsistent -> SystemSolution.None
        reduced.pivots.size < unknowns -> SystemSolution.Infinite
        else -> SystemSolution.Unique(reduced.rows.take(unknowns).map { clean(it.last()) })
    }
}
