package com.damminhchien.calculator.core.solve

import kotlin.test.Test
import kotlin.test.assertEquals

class LinearSystemTest {
    private fun solve(vararg rows: List<Double>) = solveLinearSystem(rows.toList())

    private fun assertValues(solution: SystemSolution, vararg expected: Double) {
        val values = (solution as SystemSolution.Unique).values
        assertEquals(expected.size, values.size)
        expected.forEachIndexed { i, e -> assertEquals(e, values[i], 1e-8) }
    }

    @Test
    fun threeUnknowns() = assertValues(
        solve(listOf(2.0, 1.0, -1.0, 8.0), listOf(-3.0, -1.0, 2.0, -11.0), listOf(-2.0, 1.0, 2.0, -3.0)),
        2.0,
        3.0,
        -1.0,
    )

    @Test
    fun fourUnknowns() = assertValues(
        solve(
            listOf(1.0, 1.0, 1.0, 1.0, 10.0),
            listOf(1.0, -1.0, 0.0, 0.0, -1.0),
            listOf(0.0, 1.0, -1.0, 0.0, -1.0),
            listOf(0.0, 0.0, 1.0, -1.0, -1.0),
        ),
        1.0,
        2.0,
        3.0,
        4.0,
    )

    @Test
    fun needsPivoting() = assertValues(solve(listOf(0.0, 1.0, 2.0), listOf(1.0, 0.0, 3.0)), 3.0, 2.0)

    @Test
    fun rowsOfVeryDifferentMagnitude() =
        assertValues(solve(listOf(1e12, 1e12, 3e12), listOf(1e-12, -1e-12, 1e-12)), 2.0, 1.0)

    @Test
    fun illConditioned() = assertValues(solve(listOf(1.0, 1.0, 2.0), listOf(1.0, 1.0001, 2.0001)), 1.0, 1.0)

    @Test
    fun parallelPlanes() = assertEquals(
        SystemSolution.None,
        solve(listOf(1.0, 1.0, 1.0, 1.0), listOf(1.0, 1.0, 1.0, 2.0), listOf(0.0, 1.0, 0.0, 0.0)),
    )

    @Test
    fun dependentEquationsWithDecimals() =
        assertEquals(SystemSolution.Infinite, solve(listOf(0.1, 0.2, 0.3), listOf(0.3, 0.6, 0.9)))

    @Test
    fun zeroRowWithNonZeroRightSide() =
        assertEquals(SystemSolution.None, solve(listOf(1.0, 0.0, 1.0), listOf(0.0, 0.0, 1.0)))

    @Test
    fun contradictionNextToHugeConstant() =
        assertEquals(SystemSolution.None, solve(listOf(1.0, 0.0, 1e12), listOf(0.0, 0.0, 1.0)))

    @Test
    fun allZero() = assertEquals(SystemSolution.Infinite, solve(listOf(0.0, 0.0, 0.0), listOf(0.0, 0.0, 0.0)))
}
