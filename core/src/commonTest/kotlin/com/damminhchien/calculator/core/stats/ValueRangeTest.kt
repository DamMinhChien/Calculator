package com.damminhchien.calculator.core.stats

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class ValueRangeTest {
    @Test
    fun stopsBeforeOvershoot() = assertEquals(listOf(0.0, 2.0, 4.0), ValueRange.values(0.0, 5.0, 2.0))

    @Test
    fun singleRow() = assertEquals(listOf(7.0), ValueRange.values(7.0, 7.0, 1.0))

    @Test
    fun maxRows() = assertEquals(ValueRange.MAX_ROWS, ValueRange.values(1.0, 200.0, 1.0).size)

    @Test
    fun badStep() {
        assertFailsWith<IllegalArgumentException> { ValueRange.values(0.0, 1.0, 0.0) }
        assertFailsWith<IllegalArgumentException> { ValueRange.values(0.0, 1.0, -0.5) }
    }
}
