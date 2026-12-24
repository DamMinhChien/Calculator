package com.damminhchien.calculator.core.solve

enum class Relation(val symbol: String) {
    LESS("<"),
    LESS_EQUAL("≤"),
    GREATER(">"),
    GREATER_EQUAL("≥"),
    ;

    val includesZero get() = this == LESS_EQUAL || this == GREATER_EQUAL

    fun holds(value: Double) = if (this == LESS || this == LESS_EQUAL) value < 0 else value > 0
}

/** Khoảng nghiệm; null là vô cực. from == to (đều đóng) là một điểm. */
data class Interval(val from: Double?, val to: Double?, val fromClosed: Boolean = false, val toClosed: Boolean = false)

/** Tập nghiệm của P(x) ⋚ 0; danh sách rỗng là vô nghiệm. */
fun solveInequality(coefficients: List<Double>, relation: Relation): List<Interval> {
    val roots = solvePolynomial(coefficients).filter { it.isReal }.map { it.re }.distinct()
    // Trục số chia thành: khoảng, nghiệm, khoảng, ..., khoảng.
    val bounds = listOf<Double?>(null) + roots + null
    val pieces = mutableListOf<Pair<Interval, Boolean>>()
    for (i in 0..roots.size) {
        val from = bounds[i]
        val to = bounds[i + 1]
        val sample = when {
            from == null -> if (to == null) 0.0 else to - 1
            to == null -> from + 1
            else -> (from + to) / 2
        }
        pieces.add(Interval(from, to) to relation.holds(evaluatePolynomial(coefficients, sample)))
        if (to != null) pieces.add(Interval(to, to, fromClosed = true, toClosed = true) to relation.includesZero)
    }
    return merge(pieces)
}

private fun merge(pieces: List<Pair<Interval, Boolean>>): List<Interval> {
    val result = mutableListOf<Interval>()
    var open = false
    for ((piece, included) in pieces) {
        if (included && open) {
            val last = result.removeAt(result.lastIndex)
            result.add(last.copy(to = piece.to, toClosed = piece.toClosed))
        } else if (included) {
            result.add(piece)
        }
        open = included
    }
    return result
}
