package com.damminhchien.calculator.ui.stats

import com.damminhchien.calculator.AppSettings
import com.damminhchien.calculator.core.stats.RegressionType
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull

class StatsInputTest {
    private val settings = AppSettings()

    @Test
    fun listSeparators() {
        assertEquals(listOf(1.0, 2.0, 3.0, 0.5, -4.0), parseList(" 1, 2;3\n1/2  -4,", settings))
        assertEquals(emptyList(), parseList("  ", settings))
        val error = assertFailsWith<IllegalArgumentException> { parseList("1 a", settings) }
        assertEquals("Giá trị không hợp lệ: a", error.message)
    }

    @Test
    fun summaryWithFrequencies() {
        val summary = summarize("1 2 3", "1 2 1", settings)
        assertEquals(4, summary.n)
        assertEquals(2.0, summary.mean)
        assertEquals(3, summarize("1 2 3", "", settings).n)
        listOf("1 -1 1", "1 1.5 1", "1 1", "0 0 0").forEach {
            assertFailsWith<IllegalArgumentException>(it) { summarize("1 2 3", it, settings) }
        }
    }

    @Test
    fun overflowIsShownNotThrown() {
        assertEquals("Vượt phạm vi", settings.show(summarize("10^200", "", settings).sumSquares))
        assertEquals("—", settings.show(null))
    }

    @Test
    fun regression() {
        val fit = fitRegression(RegressionType.LINEAR, "1 2 3", "3 5 7", settings).getOrThrow()
        assertEquals(2.0, fit.a + fit.b - 1.0, 1e-9)
        val error = fitRegression(RegressionType.LINEAR, "1", "2", settings).exceptionOrNull()
        assertEquals("Cần ít nhất 2 cặp số", error?.message)
    }

    @Test
    fun binomial() {
        assertNull(binomialResult("10", "", "1", settings))
        assertEquals(0.5, binomialResult("1", "1/2", "1", settings)!!.getOrThrow().equal, 1e-12)
        assertEquals("n và k phải là số nguyên", binomialResult("1.5", "0.5", "1", settings)!!.exceptionOrNull()?.message)
        assertEquals("p phải từ 0 đến 1", binomialResult("2", "2", "1", settings)!!.exceptionOrNull()?.message)
    }

    @Test
    fun normal() {
        assertNull(normalResult("0", "1", "", "1", settings))
        val (below, upper) = normalResult("0", "1", "0", "", settings)!!.getOrThrow()
        assertEquals(0.5, below, 1e-9)
        assertNull(upper)
        assertEquals("σ phải lớn hơn 0", normalResult("0", "0", "1", "2", settings)!!.exceptionOrNull()?.message)
    }
}
