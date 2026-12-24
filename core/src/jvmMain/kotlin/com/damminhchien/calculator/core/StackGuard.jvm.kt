package com.damminhchien.calculator.core

internal actual fun <T> guardStack(block: () -> T): T = try {
    block()
} catch (e: StackOverflowError) {
    throw CalcException(CalcError.SYNTAX, "Expression nested too deeply").apply { initCause(e) }
}
