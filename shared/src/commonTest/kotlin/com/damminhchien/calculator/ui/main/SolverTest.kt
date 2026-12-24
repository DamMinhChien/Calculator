package com.damminhchien.calculator.ui.main

import kotlin.math.abs
import kotlin.math.ln
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class SolverTest {
    @Test
    fun findsRoots() {
        assertEquals(2.0, Solver.solve({ x -> x * x - 4 }, 1.0)!!, 1e-9)
        assertEquals(1.0, Solver.solve({ x -> if (x > 0) ln(x) else null })!!, 1e-9)
        assertTrue(abs(Solver.solve({ x -> x * x })!!) < 1e-6)
    }

    @Test
    fun noRoot() {
        assertNull(Solver.solve({ x -> x * x + 1 }))
        assertNull(Solver.solve({ x -> if (x == 0.0) null else 1 / x }))
    }
}
