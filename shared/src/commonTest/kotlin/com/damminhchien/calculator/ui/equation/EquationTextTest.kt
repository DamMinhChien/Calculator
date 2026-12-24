package com.damminhchien.calculator.ui.equation

import com.damminhchien.calculator.AppSettings
import com.damminhchien.calculator.core.solve.Relation
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class EquationTextTest {
    private val settings = AppSettings()

    private fun polynomial(vararg c: Double) = polynomialText(c.toList(), settings)

    @Test
    fun cellsTreatBlankAsZeroButNotAllBlank() {
        val keys = polynomialKeys(2)
        assertNull(Cells().values(keys, settings))
        val cells = Cells().with(keys[0], "1/2")
        assertEquals(listOf(0.5, 0.0, 0.0), cells.values(keys, settings))
        assertNull(cells.with(keys[1], "1+").values(keys, settings))
    }

    @Test
    fun quadraticRootsAndVertex() {
        assertEquals(listOf("x₁ = 1", "x₂ = 2", "Đỉnh parabol: (3/2; -1/4)"), polynomial(1.0, -3.0, 2.0).lines())
        assertEquals("Hệ số a phải khác 0", polynomial(0.0, 1.0, 1.0))
    }

    @Test
    fun complexRoots() {
        assertEquals(
            listOf("Không có nghiệm thực. Nghiệm phức:", "x₁ = i", "x₂ = −i"),
            polynomial(1.0, 0.0, 1.0).lines().take(3),
        )
        assertEquals(listOf("x₁ = -1 + 2i", "x₂ = -1 − 2i"), polynomial(1.0, 2.0, 5.0).lines().subList(1, 3))
        assertTrue("(1/2)i" in polynomial(4.0, 0.0, 1.0))
    }

    @Test
    fun cubicAndQuartic() {
        assertEquals(listOf("x₁ = 1", "x₂ = 2", "x₃ = 3"), polynomial(1.0, -6.0, 11.0, -6.0).lines())
        assertEquals(listOf("x₁ = -2", "x₂ = -1", "x₃ = 1", "x₄ = 2"), polynomial(1.0, 0.0, -5.0, 0.0, 4.0).lines())
    }

    @Test
    fun hugeCoefficientsDoNotCrash() {
        polynomial(1e-300, 1e300, 1.0)
        polynomial(1.0, 1e200, 1.0)
        inequalityText(listOf(1e-300, 1e300, 1.0), Relation.entries.first(), settings)
    }

    @Test
    fun inequalities() {
        val coefficients = listOf(1.0, -3.0, 2.0)
        val texts = Relation.entries.map { inequalityText(coefficients, it, settings) }.toSet()
        assertEquals(
            setOf("x ∈ (-∞; 1) ∪ (2; +∞)", "x ∈ (-∞; 1] ∪ [2; +∞)", "x ∈ (1; 2)", "x ∈ [1; 2]").map { it.replace("-∞", "−∞") }.toSet(),
            texts,
        )
        val positive = listOf(1.0, 0.0, 1.0)
        assertTrue(Relation.entries.any { inequalityText(positive, it, settings) == "Vô nghiệm" })
        val square = listOf(1.0, -2.0, 1.0)
        assertTrue(Relation.entries.any { inequalityText(square, it, settings) == "x ∈ {1}" })
        assertEquals("Hệ số a phải khác 0", inequalityText(listOf(0.0, 1.0, 1.0), Relation.entries.first(), settings))
    }

    @Test
    fun systems() {
        assertEquals(listOf("x = 2", "y = 1"), systemText(listOf(listOf(1.0, 1.0, 3.0), listOf(1.0, -1.0, 1.0)), settings).lines())
        assertEquals("Hệ vô nghiệm", systemText(listOf(listOf(1.0, 1.0, 1.0), listOf(1.0, 1.0, 2.0)), settings))
        assertEquals("Hệ có vô số nghiệm", systemText(listOf(listOf(1.0, 1.0, 1.0), listOf(2.0, 2.0, 2.0)), settings))
    }

    @Test
    fun systemWaitsForEveryRow() {
        val keys = systemKeys(2)
        val first = Cells().with(keys[0][0], "1").with(keys[0][2], "4")
        assertNull(systemResult(2, first, settings))
        val full = first.with(keys[1][1], "1").with(keys[1][2], "2")
        assertEquals(listOf("x = 4", "y = 2"), systemResult(2, full, settings)?.lines())
    }
}
