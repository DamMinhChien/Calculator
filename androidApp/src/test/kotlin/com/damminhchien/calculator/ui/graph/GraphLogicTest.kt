package com.damminhchien.calculator.ui.graph

import com.damminhchien.calculator.core.EvalContext
import com.damminhchien.calculator.core.graph.Point
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class GraphLogicTest {
    private val context = { x: Double -> EvalContext(variables = mapOf("X" to x)) }

    @Test
    fun functionsAcceptLowercaseXAndSkipUndefinedPoints() {
        assertNull(functionOf(" ", context))
        val f = functionOf("1÷x", context)!!
        assertEquals(0.5, f(2.0))
        assertNull(f(0.0))
    }

    @Test
    fun onlySyntaxErrorsAreFlagged() {
        assertTrue(hasSyntaxError("x+", context(1.0)))
        assertEquals(false, hasSyntaxError("1÷(x-1)", context(1.0)))
        assertEquals(false, hasSyntaxError("", context(1.0)))
    }

    @Test
    fun projectionAndZoom() {
        val projection = Projection(GraphView(span = 10.0), 100f, 50f)
        assertEquals(50f, projection.px(0.0))
        assertEquals(25f, projection.py(0.0))
        assertEquals(-5.0, projection.x(0f))
        assertTrue(projection.contains(Point(5.0, 2.5)))
        assertEquals(5.0, GraphView(span = 10.0).zoomed(2.0).span)
        assertEquals(1e6, GraphView().zoomed(1e-12).span)
        assertEquals(-1.0, projection.transformed(50f, 25f, 10f, 0f, 1f).cx, 1e-9)
    }

    @Test
    fun specialPointsInsideView() {
        val projection = Projection(GraphView(span = 10.0), 100f, 100f)
        val functions = listOf(functionOf("x²-1", context)!!, functionOf("x+1", context)!!)
        val kinds = specialPoints(functions, projection).map { it.kind }.toSet()
        assertEquals(PointKind.entries.toSet(), kinds)
    }
}
