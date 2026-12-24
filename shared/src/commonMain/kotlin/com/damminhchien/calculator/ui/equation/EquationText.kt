package com.damminhchien.calculator.ui.equation

import com.damminhchien.calculator.AppSettings
import com.damminhchien.calculator.core.solve.Complex
import com.damminhchien.calculator.core.solve.Interval
import com.damminhchien.calculator.core.solve.Relation
import com.damminhchien.calculator.core.solve.SystemSolution
import com.damminhchien.calculator.core.solve.parabolaVertex
import com.damminhchien.calculator.core.solve.solveInequality
import com.damminhchien.calculator.core.solve.solveLinearSystem
import com.damminhchien.calculator.core.solve.solvePolynomial
import kotlin.math.abs

internal val unknownNames = listOf("x", "y", "z", "t")

internal fun polynomialText(coefficients: List<Double>, settings: AppSettings): String {
    if (coefficients[0] == 0.0) return "Hệ số a phải khác 0"
    val roots = solvePolynomial(coefficients)
    val lines = roots.mapIndexed { i, root -> "x${subscript(i + 1)} = ${complexText(root, settings)}" }.toMutableList()
    if (roots.none { it.isReal }) lines.add(0, "Không có nghiệm thực. Nghiệm phức:")
    if (coefficients.size == QUADRATIC_COEFFICIENTS) {
        val (a, b, c) = coefficients
        val (x, y) = parabolaVertex(a, b, c)
        lines.add("Đỉnh parabol: (${formatNumber(x, settings)}; ${formatNumber(y, settings)})")
    }
    return lines.joinToString("\n")
}

internal fun inequalityText(coefficients: List<Double>, relation: Relation, settings: AppSettings): String {
    if (coefficients[0] == 0.0) return "Hệ số a phải khác 0"
    val intervals = solveInequality(coefficients, relation)
    return if (intervals.isEmpty()) "Vô nghiệm" else "x ∈ " + intervals.joinToString(" ∪ ") { intervalText(it, settings) }
}

internal fun systemText(augmented: List<List<Double>>, settings: AppSettings): String =
    when (val solution = solveLinearSystem(augmented)) {
        is SystemSolution.Unique -> solution.values.mapIndexed { i, v -> "${unknownNames[i]} = ${formatNumber(v, settings)}" }.joinToString("\n")
        SystemSolution.None -> "Hệ vô nghiệm"
        SystemSolution.Infinite -> "Hệ có vô số nghiệm"
    }

private const val QUADRATIC_COEFFICIENTS = 3

private fun subscript(n: Int) = "₀₁₂₃₄"[n].toString()

private fun complexText(z: Complex, settings: AppSettings): String {
    if (z.isReal) return formatNumber(z.re, settings)
    val size = abs(z.im)
    val im = if (size == 1.0) "i" else formatNumber(size, settings).let { if ('/' in it) "($it)i" else "${it}i" }
    val sign = if (z.im < 0) "−" else "+"
    return when {
        z.re != 0.0 -> "${formatNumber(z.re, settings)} $sign $im"
        z.im < 0 -> "−$im"
        else -> im
    }
}

private fun intervalText(interval: Interval, settings: AppSettings): String {
    val from = interval.from
    val to = interval.to
    if (from != null && from == to) return "{${formatNumber(from, settings)}}"
    val left = if (interval.fromClosed) "[" else "("
    val right = if (interval.toClosed) "]" else ")"
    val start = from?.let { formatNumber(it, settings) } ?: "−∞"
    val end = to?.let { formatNumber(it, settings) } ?: "+∞"
    return "$left$start; $end$right"
}
