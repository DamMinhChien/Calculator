package com.damminhchien.calculator.ui.matrix

import com.damminhchien.calculator.AppSettings
import com.damminhchien.calculator.core.matrix.Matrix
import com.damminhchien.calculator.ui.equation.Cells
import com.damminhchien.calculator.ui.equation.with
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class MatrixInputTest {
    private val settings = AppSettings()
    private val square = Matrix(listOf(listOf(1.0, 2.0), listOf(3.0, 4.0)))

    @Test
    fun readsGridOfChosenSize() {
        assertNull(Cells().matrix("A", settings))
        val cells = Cells().with("rowsA", "1").with("columnsA", "3").with("A02", "5")
        assertEquals(Matrix(listOf(listOf(0.0, 0.0, 5.0))), cells.matrix("A", settings))
    }

    @Test
    fun resultsAndMessages() {
        assertEquals(Outcome.Number(-2.0), calculate(Operation.DETERMINANT, square, null, null))
        assertEquals(Outcome.Number(2.0), calculate(Operation.RANK, square, null, null))
        assertEquals(Outcome.Table(square + square), calculate(Operation.ADD, square, square, null))
        assertEquals(Outcome.Table(square * 3.0), calculate(Operation.SCALE, square, null, 3.0))
        assertEquals(Outcome.Message("Nhập số k"), calculate(Operation.SCALE, square, null, null))
        assertEquals(Outcome.Message("Nhập các phần tử của ma trận"), calculate(Operation.ADD, square, null, null))
        val singular = Matrix(listOf(listOf(1.0, 1.0), listOf(1.0, 1.0)))
        assertEquals(Outcome.Message("det A = 0, ma trận không khả nghịch"), calculate(Operation.INVERSE, singular, null, null))
        val row = Matrix(listOf(listOf(1.0, 2.0, 3.0)))
        assertEquals(Outcome.Message("Hai ma trận phải cùng cỡ"), calculate(Operation.ADD, square, row, null))
    }
}
