package com.damminhchien.calculator.core

private const val MAX_DEPTH = 150

/**
 * Đệ quy xuống, thứ tự ưu tiên từ thấp đến cao: + − ; × ÷ mod ; dấu âm ; nCr nPr ; nhân ngầm ;
 * ^ (kết hợp phải) ; hậu tố. Khi implicitMulTighter = false thì nhân ngầm ngang hàng × ÷.
 */
@Suppress("TooManyFunctions") // Mỗi mức ưu tiên là một hàm.
internal class Parser(private val tokens: List<Token>, private val context: EvalContext) {
    private var position = 0
    private var depth = 0

    private val peek: String? get() = tokens.getOrNull(position)?.text

    fun parse(): Node {
        val node = expression()
        if (position < tokens.size) syntaxError()
        return node
    }

    private fun expression(): Node {
        var node = term()
        while (peek == "+" || peek == "-") {
            val minus = next().text == "-"
            node = sum(node, term(), minus)
        }
        return node
    }

    private fun sum(left: Node, right: Node, minus: Boolean) = Node { scope ->
        val a = left.eval(scope)
        val b =
            if (right is PercentNode && context.percentOfAdd) {
                a * right.ratio(scope)
            } else {
                right.eval(scope)
            }
        add(a, if (minus) -b else b)
    }

    private fun term(): Node {
        var node = signed()
        while (true) {
            val operator = peek
            node =
                when {
                    operator == "×" || operator == "÷" || operator == "mod" -> {
                        position++
                        product(node, signed(), operator)
                    }
                    !context.implicitMulTighter && startsOperand() -> product(node, combination(), "×")
                    else -> return node
                }
        }
    }

    private fun product(left: Node, right: Node, operator: String) = Node { scope ->
        val a = left.eval(scope)
        val b = right.eval(scope)
        finite(
            when (operator) {
                "×" -> a * b
                "÷" -> if (b == 0.0) mathError("Divide by zero") else a / b
                else -> if (b == 0.0) mathError("Divide by zero") else a.mod(b)
            },
        )
    }

    private fun signed(): Node = nested {
        when (peek) {
            "-" -> {
                position++
                negate(signed())
            }
            "+" -> {
                position++
                signed()
            }
            else -> combination()
        }
    }

    private fun negate(child: Node): Node = if (child is PercentNode) {
        PercentNode { -child.eval(it) * HUNDRED }
    } else {
        Node { -child.eval(it) }
    }

    private fun combination(): Node {
        var node = implicitProduct()
        while (peek == "nCr" || peek == "nPr") {
            val choose = next().text == "nCr"
            val n = node
            val r = implicitProduct()
            node = Node { if (choose) combinations(n.eval(it), r.eval(it)) else permutations(n.eval(it), r.eval(it)) }
        }
        return node
    }

    private fun implicitProduct(): Node {
        var node = power()
        while (context.implicitMulTighter && startsOperand()) {
            node = product(node, power(), "×")
        }
        return node
    }

    private fun startsOperand(): Boolean {
        val token = tokens.getOrNull(position) ?: return false
        val text = token.text
        return token.number != null || text.endsWith("(") || text in variableNames || text in constants
    }

    private fun power(): Node {
        val base = postfix()
        if (peek != "^") return base
        position++
        val exponent = exponent()
        return Node { raise(base.eval(it), exponent.eval(it)) }
    }

    private fun exponent(): Node = nested {
        when (peek) {
            "-" -> {
                position++
                negate(exponent())
            }
            "+" -> {
                position++
                exponent()
            }
            else -> power()
        }
    }

    private fun postfix(): Node {
        var node = primary()
        while (true) {
            val child = node
            node =
                when (peek) {
                    "!" -> Node { factorial(child.eval(it)) }
                    "%" -> PercentNode(child)
                    "²" -> Node { finite(child.eval(it).let { v -> v * v }) }
                    "³" -> Node { finite(child.eval(it).let { v -> v * v * v }) }
                    "⁻¹" -> Node { raise(child.eval(it), -1.0) }
                    else -> return node
                }
            position++
        }
    }

    private fun primary(): Node {
        if (position >= tokens.size) syntaxError()
        val token = next()
        val text = token.text
        val number = token.number
        return when {
            number != null -> Node { finite(number) }
            text == "(" -> group()
            text.endsWith("(") -> call(text.dropLast(1))
            text == "X" -> Node { finite(it.x) }
            text in variableNames -> constant(context.variables[text] ?: 0.0)
            text == "π" -> constant(Math.PI)
            text == "e" -> constant(Math.E)
            text == "Ans" -> constant(context.ans)
            text == "Ran#" -> Node { randomFraction() }
            else -> syntaxError()
        }
    }

    private fun constant(value: Double) = Node { finite(value) }

    private fun group(): Node {
        val inner = expression()
        close()
        // Bọc lại để "100+(20%)" không tính theo kiểu phần trăm của vế trái.
        return Node { inner.eval(it) }
    }

    private fun call(name: String): Node {
        val arguments = mutableListOf(expression())
        while (peek == ",") {
            position++
            arguments += expression()
        }
        close()
        return buildFunction(name, arguments, context.angle)
    }

    // Thiếu ngoặc đóng ở cuối biểu thức thì tự bù.
    private fun close() {
        if (position >= tokens.size) return
        if (next().text != ")") syntaxError()
    }

    private fun next(): Token = tokens[position++]

    private fun nested(block: () -> Node): Node {
        if (++depth > MAX_DEPTH) syntaxError()
        val node = block()
        depth--
        return node
    }

    private fun syntaxError(): Nothing = throw CalcException(CalcError.SYNTAX)

    private companion object {
        const val HUNDRED = 100.0
        val constants = setOf("π", "e", "Ans", "Ran#")
    }
}
