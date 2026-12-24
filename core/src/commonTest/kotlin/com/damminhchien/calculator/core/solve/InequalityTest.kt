package com.damminhchien.calculator.core.solve

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class InequalityTest {
    private val all = listOf(Interval(null, null))
    private val none = emptyList<Interval>()

    private fun solve(relation: Relation, vararg coefficients: Double) =
        solveInequality(coefficients.toList(), relation)

    private fun point(x: Double) = Interval(x, x, true, true)

    @Test
    fun linearPositiveSlope() = assertEquals(listOf(Interval(2.0, null)), solve(Relation.GREATER, 1.0, -2.0))

    @Test
    fun linearNegativeSlopeClosed() =
        assertEquals(listOf(Interval(2.0, null, fromClosed = true)), solve(Relation.LESS_EQUAL, -1.0, 2.0))

    @Test
    fun degenerateLeadingCoefficientIsRejected() {
        assertFailsWith<IllegalArgumentException> { solve(Relation.GREATER, 0.0, 1.0, 1.0) }
    }

    @Test
    fun negativeLeadingQuadratic() = assertEquals(listOf(Interval(-2.0, 2.0)), solve(Relation.GREATER, -1.0, 0.0, 4.0))

    @Test
    fun doubleRootStrictGreaterExcludesPoint() = assertEquals(
        listOf(Interval(null, 1.0), Interval(1.0, null)),
        solve(Relation.GREATER, 1.0, -2.0, 1.0),
    )

    @Test
    fun doubleRootGreaterEqualIsEverything() = assertEquals(all, solve(Relation.GREATER_EQUAL, 1.0, -2.0, 1.0))

    @Test
    fun doubleRootStrictLessIsEmpty() = assertEquals(none, solve(Relation.LESS, 1.0, -2.0, 1.0))

    @Test
    fun noRealRootLessEqualIsEmpty() = assertEquals(none, solve(Relation.LESS_EQUAL, 1.0, 1.0, 1.0))

    @Test
    fun cubicSignChart() = assertEquals(
        listOf(Interval(1.0, 2.0), Interval(3.0, null)),
        solve(Relation.GREATER, 1.0, -6.0, 11.0, -6.0),
    )

    @Test
    fun quarticSignChartClosed() = assertEquals(
        listOf(Interval(-2.0, -1.0, true, true), Interval(1.0, 2.0, true, true)),
        solve(Relation.LESS_EQUAL, 1.0, 0.0, -5.0, 0.0, 4.0),
    )

    @Test
    fun quarticTouchingPointAndInterval() = assertEquals(
        listOf(point(0.0), Interval(1.0, 2.0, true, true)),
        solve(Relation.LESS_EQUAL, 1.0, -3.0, 2.0, 0.0, 0.0),
    )

    @Test
    fun relationSymbols() = assertEquals(listOf("<", "≤", ">", "≥"), Relation.entries.map { it.symbol })
}
