package com.damminhchien.calculator.ui.matrix

import com.damminhchien.calculator.AppSettings
import com.damminhchien.calculator.core.matrix.Matrix
import com.damminhchien.calculator.ui.equation.Cells
import com.damminhchien.calculator.ui.equation.values

private const val DEFAULT_SIZE = 2

internal enum class Operation(val label: String, val usesB: Boolean = false) {
    ADD("A + B", true),
    SUBTRACT("A − B", true),
    MULTIPLY("A × B", true),
    MULTIPLY_BA("B × A", true),
    SCALE("kA"),
    TRANSPOSE("Aᵀ"),
    DETERMINANT("det A"),
    INVERSE("A⁻¹"),
    RANK("Hạng A"),
}

/** Kết quả là ma trận, một số hoặc một thông báo. */
internal sealed interface Outcome {
    data class Table(val matrix: Matrix) : Outcome
    data class Number(val value: Double) : Outcome
    data class Message(val text: String) : Outcome
}

internal fun calculate(operation: Operation, a: Matrix?, b: Matrix?, k: Double?): Outcome = when {
    a == null || (operation.usesB && b == null) -> Outcome.Message("Nhập các phần tử của ma trận")
    operation == Operation.SCALE && k == null -> Outcome.Message("Nhập số k")
    else -> try {
        if (b != null) Outcome.Table(combine(operation, a, b)) else single(operation, a, k ?: 0.0)
    } catch (invalid: IllegalArgumentException) {
        Outcome.Message(invalid.message.orEmpty())
    }
}

private fun combine(operation: Operation, a: Matrix, b: Matrix) = when (operation) {
    Operation.ADD -> a + b
    Operation.SUBTRACT -> a - b
    Operation.MULTIPLY -> a * b
    else -> b * a
}

private fun single(operation: Operation, a: Matrix, k: Double): Outcome = when (operation) {
    Operation.SCALE -> Outcome.Table(a * k)
    Operation.TRANSPOSE -> Outcome.Table(a.transpose())
    Operation.DETERMINANT -> Outcome.Number(a.determinant())
    Operation.INVERSE -> a.inverse()?.let(Outcome::Table) ?: Outcome.Message("det A = 0, ma trận không khả nghịch")
    else -> Outcome.Number(a.rank().toDouble())
}

internal fun Cells.size(key: String) = this[key]?.toInt() ?: DEFAULT_SIZE

internal fun Cells.matrixKeys(name: String) =
    List(size("rows$name")) { i -> List(size("columns$name")) { j -> "$name$i$j" } }

/** Ma trận đang nhập, null nếu chưa nhập hay nhập sai. */
internal fun Cells.matrix(name: String, settings: AppSettings): Matrix? {
    val keys = matrixKeys(name)
    return values(keys.flatten(), settings)?.let { Matrix(it.chunked(keys[0].size)) }
}
