package com.damminhchien.calculator.core.matrix

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull

class MatrixPropertyTest {
    private fun m(vararg rows: List<Double>) = Matrix(rows.toList())

    private val wide = m(listOf(1.0, 2.0, 3.0), listOf(4.0, 5.0, 6.0))
    private val three = m(listOf(6.0, 1.0, 1.0), listOf(4.0, -2.0, 5.0), listOf(2.0, 8.0, 7.0))

    private fun identity(n: Int) = Matrix.build(n, n) { i, j -> if (i == j) 1.0 else 0.0 }

    private fun assertNear(expected: Matrix, actual: Matrix) {
        assertEquals(expected.rowCount, actual.rowCount)
        assertEquals(expected.columnCount, actual.columnCount)
        for (i in 0 until expected.rowCount) {
            for (j in 0 until expected.columnCount) assertEquals(expected[i, j], actual[i, j], 1e-8)
        }
    }

    @Test
    fun rejectsEmptyAndJagged() {
        assertFailsWith<IllegalArgumentException> { Matrix(emptyList()) }
        assertFailsWith<IllegalArgumentException> { m(emptyList()) }
        assertFailsWith<IllegalArgumentException> { m(listOf(1.0), listOf(1.0, 2.0)) }
    }

    @Test
    fun rectangularProduct() = assertEquals(m(listOf(14.0, 32.0), listOf(32.0, 77.0)), wide * wide.transpose())

    @Test
    fun subtractAndScale() {
        assertEquals(m(listOf(0.0, 0.0, 0.0), listOf(0.0, 0.0, 0.0)), wide - wide)
        assertEquals(m(listOf(2.0, 4.0, 6.0), listOf(8.0, 10.0, 12.0)), wide * 2.0)
    }

    @Test
    fun sizeMismatchIsRejected() {
        assertFailsWith<IllegalArgumentException> { wide + wide.transpose() }
        assertFailsWith<IllegalArgumentException> { wide * wide }
        assertFailsWith<IllegalArgumentException> { wide.determinant() }
        assertFailsWith<IllegalArgumentException> { wide.inverse() }
    }

    @Test
    fun determinantThreeByThree() = assertEquals(-306.0, three.determinant())

    @Test
    fun determinantOneByOne() = assertEquals(-7.0, m(listOf(-7.0)).determinant())

    @Test
    fun determinantWithZeroPivot() = assertEquals(-1.0, m(listOf(0.0, 1.0), listOf(1.0, 0.0)).determinant())

    @Test
    fun determinantOfTransposeAndSwap() {
        assertEquals(-306.0, three.transpose().determinant())
        assertEquals(306.0, Matrix(listOf(three.rows[1], three.rows[0], three.rows[2])).determinant())
    }

    @Test
    fun determinantOfTinyEntriesIsNotRoundedToZero() =
        assertEquals(1e-14, m(listOf(1e-7, 0.0), listOf(0.0, 1e-7)).determinant(), 1e-26)

    @Test
    fun hilbertDeterminantAndInverse() {
        val hilbert = Matrix.build(3, 3) { i, j -> 1.0 / (i + j + 1) }
        assertEquals(1.0 / 2160, hilbert.determinant(), 1e-12)
        assertNear(
            m(listOf(9.0, -36.0, 30.0), listOf(-36.0, 192.0, -180.0), listOf(30.0, -180.0, 180.0)),
            hilbert.inverse()!!,
        )
    }

    @Test
    fun inverseTimesOriginalIsIdentity() = assertNear(identity(3), three * three.inverse()!!)

    @Test
    fun inverseOfZeroMatrixIsNull() = assertNull(m(listOf(0.0, 0.0), listOf(0.0, 0.0)).inverse())

    @Test
    fun rankOfRectangularAndZero() {
        assertEquals(2, wide.rank())
        assertEquals(2, wide.transpose().rank())
        assertEquals(1, m(listOf(1.0, 2.0), listOf(2.0, 4.0), listOf(3.0, 6.0)).rank())
        assertEquals(0, m(listOf(0.0, 0.0)).rank())
    }
}
