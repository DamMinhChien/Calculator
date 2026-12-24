package com.damminhchien.calculator.ui.table

import com.damminhchien.calculator.AppSettings
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class TableDataTest {
    private fun table(f: String, g: String = "", start: String = "1", end: String = "3", step: String = "1") =
        buildTable(listOf(f, g), listOf(start, end, step), AppSettings())

    @Test
    fun oneAndTwoFunctions() {
        assertEquals(listOf(listOf("1", "1"), listOf("2", "4"), listOf("3", "9")), table("X²").rows)
        assertEquals(listOf("2", "4", "3"), table("2X", "X+1").rows[1])
    }

    @Test
    fun descendingAndFractionalSteps() {
        assertEquals(listOf("3", "2", "1"), table("X", start = "3", end = "1", step = "-1").rows.map { it[0] })
        assertEquals(3, table("X", start = "0", end = "1", step = "1/2").rows.size)
    }

    @Test
    fun cellErrors() {
        assertEquals("Không xác định", table("1÷(X-1)").rows[0][1])
        assertEquals("Lỗi cú pháp", table("X+").rows[0][1])
    }

    @Test
    fun inputMessages() {
        assertEquals("Nhập f(X) để lập bảng", table("", "X").message)
        assertEquals("Đầu, cuối hoặc bước không hợp lệ", table("X", end = "").message)
        assertEquals("Bước phải khác 0", table("X", step = "0").message)
        assertEquals("Bước phải cùng chiều từ đầu đến cuối", table("X", step = "-1").message)
        assertTrue(table("X", end = "1000").message!!.startsWith("Tối đa"))
        assertTrue(table("X", step = "0").rows.isEmpty())
    }
}
