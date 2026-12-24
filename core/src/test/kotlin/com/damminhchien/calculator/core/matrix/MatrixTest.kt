package com.damminhchien.calculator.core.matrix

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class MatrixTest {
    private val a = Matrix(listOf(listOf(1.0, 2.0), listOf(3.0, 4.0)))

    @Test
    fun operations() {
        assertEquals(Matrix(listOf(listOf(7.0, 10.0), listOf(15.0, 22.0))), a * a)
        assertEquals(Matrix(listOf(listOf(2.0, 4.0), listOf(6.0, 8.0))), a + a)
        assertEquals(Matrix(listOf(listOf(1.0, 3.0), listOf(2.0, 4.0))), a.transpose())
        assertEquals(-2.0, a.determinant())
        assertEquals(Matrix(listOf(listOf(-2.0, 1.0), listOf(1.5, -0.5))), a.inverse())
        assertEquals(2, a.rank())
    }

    @Test
    fun singular() {
        val s = Matrix(listOf(listOf(1.0, 2.0, 3.0), listOf(4.0, 5.0, 6.0), listOf(7.0, 8.0, 9.0)))
        assertEquals(0.0, s.determinant())
        assertEquals(2, s.rank())
        assertNull(s.inverse())
    }
}
