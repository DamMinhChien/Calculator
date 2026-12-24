package com.damminhchien.calculator.core

internal data class Token(val text: String, val number: Double? = null)

private val functionNames =
    listOf(
        "sin", "cos", "tan", "sin⁻¹", "cos⁻¹", "tan⁻¹", "sinh", "cosh", "tanh", "sinh⁻¹", "cosh⁻¹", "tanh⁻¹",
        "log", "ln", "√", "³√", "root", "abs", "floor", "ceil", "gcd", "lcm", "ranint",
        "∫", "d/dx", "Σ", "Π",
    )

internal val variableNames = setOf("A", "B", "C", "D", "E", "F", "M", "X", "Y")

// Token hàm kèm luôn dấu "(", so khớp chuỗi dài nhất trước.
private val symbols: List<String> =
    (
        functionNames.map { "$it(" } +
            listOf("+", "-", "−", "×", "*", "÷", "/", "^", "(", ")", ",", "!", "%", "²", "³", "⁻¹") +
            listOf("π", "e", "Ans", "Ran#", "nCr", "nPr", "mod") + variableNames
        ).sortedByDescending { it.length }

private val aliases = mapOf("*" to "×", "/" to "÷", "−" to "-")

internal fun tokenize(source: String): List<Token> {
    val tokens = mutableListOf<Token>()
    var i = 0
    while (i < source.length) {
        val c = source[i]
        if (c.isWhitespace()) {
            i++
        } else if (c.isNumberChar()) {
            var end = i
            while (end < source.length && source[end].isNumberChar()) end++
            tokens += numberToken(source.substring(i, end), tokens.lastOrNull())
            i = end
        } else {
            val symbol =
                symbols.firstOrNull { source.startsWith(it, i) }
                    ?: throw CalcException(CalcError.SYNTAX, "Unknown symbol at $i")
            tokens += Token(aliases[symbol] ?: symbol)
            i += symbol.length
        }
    }
    return tokens
}

private fun Char.isNumberChar() = this in '0'..'9' || this == '.'

private fun numberToken(text: String, previous: Token?): Token {
    // Hai số đứng cạnh nhau ("1 000") không được hiểu ngầm là phép nhân.
    val value = text.toDoubleOrNull()
    if (value == null || previous?.number != null) throw CalcException(CalcError.SYNTAX, "Bad number")
    return Token(text, value)
}
