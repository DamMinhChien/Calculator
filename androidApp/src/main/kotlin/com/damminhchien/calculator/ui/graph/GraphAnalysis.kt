package com.damminhchien.calculator.ui.graph

import com.damminhchien.calculator.core.CalcError
import com.damminhchien.calculator.core.CalcException
import com.damminhchien.calculator.core.EvalContext
import com.damminhchien.calculator.core.Evaluator
import com.damminhchien.calculator.core.graph.Point
import com.damminhchien.calculator.core.graph.RealFunction
import com.damminhchien.calculator.core.graph.extrema
import com.damminhchien.calculator.core.graph.intersections
import com.damminhchien.calculator.core.graph.roots

private const val SEARCH_SAMPLES = 240
private const val MAX_SPECIAL_POINTS = 60

internal enum class PointKind(val label: String) {
    ROOT("Nghiệm"),
    EXTREMUM("Cực trị"),
    INTERSECTION("Giao điểm"),
}

internal data class SpecialPoint(val kind: PointKind, val point: Point)

/** Người dùng có thể gõ "x" thường; không tên hàm nào chứa chữ x. */
private fun normalize(expression: String) = expression.replace('x', 'X')

internal fun functionOf(expression: String, context: (x: Double) -> EvalContext): RealFunction? {
    if (expression.isBlank()) return null
    val normalized = normalize(expression)
    return { x ->
        try {
            Evaluator.evaluate(normalized, context(x))
        } catch (expected: CalcException) {
            null
        }
    }
}

internal fun hasSyntaxError(expression: String, context: EvalContext): Boolean = try {
    if (expression.isNotBlank()) Evaluator.evaluate(normalize(expression), context)
    false
} catch (expected: CalcException) {
    expected.error == CalcError.SYNTAX
}

internal fun specialPoints(functions: List<RealFunction>, projection: Projection): List<SpecialPoint> {
    val xMin = projection.xMin
    val xMax = projection.xMax
    val result = mutableListOf<SpecialPoint>()
    functions.forEachIndexed { i, f ->
        roots(f, xMin, xMax, SEARCH_SAMPLES).forEach { result.add(SpecialPoint(PointKind.ROOT, Point(it, 0.0))) }
        extrema(f, xMin, xMax, SEARCH_SAMPLES).forEach { result.add(SpecialPoint(PointKind.EXTREMUM, it)) }
        functions.drop(i + 1).forEach { g ->
            intersections(f, g, xMin, xMax, SEARCH_SAMPLES).forEach { result.add(SpecialPoint(PointKind.INTERSECTION, it)) }
        }
    }
    // Quá dày (ví dụ sin(100X) thu nhỏ) thì vẽ chấm chỉ làm rối.
    return result.filter { projection.contains(it.point) }.takeIf { it.size <= MAX_SPECIAL_POINTS }.orEmpty()
}
