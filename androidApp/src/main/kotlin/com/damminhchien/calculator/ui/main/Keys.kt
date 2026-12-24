package com.damminhchien.calculator.ui.main

import com.damminhchien.calculator.Screen

enum class Command {
    SHIFT,
    ALPHA,
    HYP,
    DELETE,
    CLEAR,
    CLEAR_ALL,
    EQUALS,
    CALC,
    SOLVE,
    UP,
    DOWN,
    LEFT,
    RIGHT,
    STO,
    RCL,
    CLEAR_VARIABLES,
    MEMORY_ADD,
    MEMORY_SUBTRACT,
    ENG,
    FRACTION,
    COPY,
    PASTE,
    HISTORY,
    MENU,
}

sealed interface KeyAction {
    data class Insert(val tokens: List<String>) : KeyAction

    data class Run(val command: Command) : KeyAction

    data class Open(val screen: Screen) : KeyAction
}

data class Face(val label: String, val action: KeyAction)

enum class KeyStyle { SHIFT, ALPHA, FUNCTION, NUMBER, CLEAR }

data class Key(
    val main: Face,
    val shift: Face? = null,
    val alpha: Face? = null,
    val style: KeyStyle = KeyStyle.FUNCTION,
) {
    /** Biến gắn với phím này, dùng khi bấm sau STO/RCL. */
    val variable: String?
        get() = (alpha?.action as? KeyAction.Insert)?.tokens?.singleOrNull()?.takeIf { it in ExpressionEditor.variableNames }
}

private fun put(label: String, vararg tokens: String) =
    Face(label, KeyAction.Insert(tokens.toList().ifEmpty { listOf(label) }))

private fun run(label: String, command: Command) = Face(label, KeyAction.Run(command))

private fun open(label: String, screen: Screen) = Face(label, KeyAction.Open(screen))

private fun number(label: String, shift: Face? = null, alpha: Face? = null) =
    Key(put(label), shift, alpha, KeyStyle.NUMBER)

object Keys {
    val shift = Key(run("SHIFT", Command.SHIFT), style = KeyStyle.SHIFT)
    val alpha = Key(run("ALPHA", Command.ALPHA), style = KeyStyle.ALPHA)
    val menu = Key(run("MODE", Command.MENU))
    val history = Key(run("HIST", Command.HISTORY))
    val calc = Key(run("CALC", Command.CALC), run("SOLVE", Command.SOLVE), put("="))
    val integral = Key(put("∫dx", "∫("), put("d/dx", "d/dx("), put(","))
    val inverse = Key(put("x⁻¹", "⁻¹"), put("x!", "!"))
    val logBase = Key(put("logₐb", "log("), put("Σ", "Σ("), put("Π", "Π("))

    val functionRows: List<List<Key>> = listOf(
        listOf(
            Key(put("x/y", "÷")),
            Key(put("√x", "√("), put("³√", "³√("), put("mod")),
            Key(put("x²", "²"), put("x³", "³")),
            Key(put("xʸ", "^"), put("ˣ√y", "root(")),
            Key(put("log", "log("), put("10ˣ", "1", "0", "^", "(")),
            Key(put("ln", "ln("), put("eˣ", "e", "^", "(")),
        ),
        listOf(
            Key(put("(−)", "-"), alpha = put("A")),
            Key(put(","), alpha = put("B")),
            Key(run("hyp", Command.HYP), put("|x|", "abs("), put("C")),
            Key(put("sin", "sin("), put("sin⁻¹", "sin⁻¹("), put("D")),
            Key(put("cos", "cos("), put("cos⁻¹", "cos⁻¹("), put("E")),
            Key(put("tan", "tan("), put("tan⁻¹", "tan⁻¹("), put("F")),
        ),
        listOf(
            Key(run("RCL", Command.RCL), run("STO", Command.STO), run("CLRv", Command.CLEAR_VARIABLES)),
            Key(run("ENG", Command.ENG)),
            Key(put("("), put("%")),
            Key(put(")"), alpha = put("X")),
            Key(run("S⇔D", Command.FRACTION), alpha = put("Y")),
            Key(run("M+", Command.MEMORY_ADD), run("M−", Command.MEMORY_SUBTRACT), put("M")),
        ),
    )

    val numberRows: List<List<Key>> = listOf(
        listOf(
            number("7"),
            number("8", open("CONV", Screen.CONVERTER)),
            number("9"),
            Key(run("DEL", Command.DELETE), style = KeyStyle.CLEAR),
            Key(run("AC", Command.CLEAR), run("CLR ALL", Command.CLEAR_ALL), style = KeyStyle.CLEAR),
        ),
        listOf(
            number("4", open("MATRIX", Screen.MATRIX)),
            number("5"),
            number("6"),
            number("×", put("nPr"), put("GCD", "gcd(")),
            number("÷", put("nCr"), put("LCM", "lcm(")),
        ),
        listOf(
            number("1", open("STAT", Screen.STATISTICS)),
            number("2"),
            number("3"),
            number("+", alpha = put("Ceil", "ceil(")),
            number("−", alpha = put("Floor", "floor(")),
        ),
        listOf(
            number("0", run("COPY", Command.COPY), run("PASTE", Command.PASTE)),
            number(".", put("Ran#"), put("RanInt", "ranint(")),
            Key(put("Exp", "×10^"), put("π"), put("e"), KeyStyle.NUMBER),
            number("Ans"),
            Key(run("=", Command.EQUALS), run("History", Command.HISTORY), style = KeyStyle.NUMBER),
        ),
    )
}
