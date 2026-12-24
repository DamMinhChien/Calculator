package com.damminhchien.calculator.ui.main

/** Biểu thức đang soạn: danh sách token và vị trí con trỏ (tính theo token). Bất biến. */
data class ExpressionEditor(val tokens: List<String> = emptyList(), val cursor: Int = tokens.size) {
    val text: String get() = tokens.joinToString("")

    /** Vị trí con trỏ tính theo ký tự trong [text]. */
    val cursorOffset: Int get() = tokens.take(cursor).sumOf { it.length }

    fun insert(vararg added: String) =
        ExpressionEditor(tokens.take(cursor) + added + tokens.drop(cursor), cursor + added.size)

    fun delete() =
        if (cursor == 0) this else ExpressionEditor(tokens.take(cursor - 1) + tokens.drop(cursor), cursor - 1)

    /** Ở đầu dòng thì vòng về cuối. */
    fun left() = copy(cursor = if (cursor == 0) tokens.size else cursor - 1)

    fun right() = copy(cursor = if (cursor == tokens.size) 0 else cursor + 1)

    /** Đặt con trỏ vào ranh giới token gần [offset] ký tự nhất. */
    fun moveToOffset(offset: Int): ExpressionEditor {
        val boundaries = tokens.runningFold(0) { sum, token -> sum + token.length }
        return copy(cursor = boundaries.indices.minBy { kotlin.math.abs(boundaries[it] - offset) })
    }

    companion object {
        val variableNames = listOf("A", "B", "C", "D", "E", "F", "M", "X", "Y")

        private val words = listOf(
            "sin⁻¹(", "cos⁻¹(", "tan⁻¹(", "sinh⁻¹(", "cosh⁻¹(", "tanh⁻¹(", "sinh(", "cosh(", "tanh(", "sin(", "cos(", "tan(",
            "log(", "ln(", "³√(", "√(", "root(", "abs(", "floor(", "ceil(", "gcd(", "lcm(", "ranint(", "Ran#",
            "∫(", "d/dx(", "Σ(", "Π(", "×10^", "⁻¹", "Ans", "nCr", "nPr", "mod",
        ).sortedByDescending { it.length }

        private const val SINGLE = "0123456789.+-−×÷*/^()!%²³πe,=ABCDEFMXY"

        /** Tách chuỗi (dán, lịch sử) thành token; null nếu có ký tự lạ. */
        fun parse(text: String): ExpressionEditor? {
            val source = text.filterNot { it.isWhitespace() }
            val tokens = mutableListOf<String>()
            var at = 0
            while (at < source.length) {
                val token = words.firstOrNull { source.startsWith(it, at) }
                    ?: source[at].takeIf { it in SINGLE }?.toString()
                    ?: return null
                tokens += token
                at += token.length
            }
            return ExpressionEditor(tokens)
        }
    }
}
