package com.damminhchien.calculator.ui.table

import com.damminhchien.calculator.AppSettings
import com.damminhchien.calculator.core.CalcError
import com.damminhchien.calculator.core.CalcException
import com.damminhchien.calculator.core.Evaluator
import com.damminhchien.calculator.core.NumberFormatter
import com.damminhchien.calculator.core.stats.ValueRange
import com.damminhchien.calculator.ui.evaluateInput

internal data class TableData(val rows: List<List<String>>, val message: String?)

/** [functions] = f, g (g để trống thì bỏ); [bounds] = đầu, cuối, bước. */
internal fun buildTable(functions: List<String>, bounds: List<String>, settings: AppSettings): TableData {
    val used = functions.filter { it.isNotBlank() }
    if (functions.first().isBlank()) return TableData(emptyList(), "Nhập f(X) để lập bảng")
    val (start, end, step) = bounds.map { evaluateInput(it, settings) }
    if (start == null || end == null || step == null) return TableData(emptyList(), "Đầu, cuối hoặc bước không hợp lệ")
    return try {
        val rows = ValueRange.values(start, end, step).map { x ->
            listOf(NumberFormatter.format(x, settings.formatOptions)) + used.map { cell(it, x, settings) }
        }
        TableData(rows, null)
    } catch (expected: IllegalArgumentException) {
        TableData(emptyList(), expected.message)
    }
}

private fun cell(expression: String, x: Double, settings: AppSettings): String = try {
    NumberFormatter.format(Evaluator.evaluate(expression, settings.evalContext(mapOf("X" to x))), settings.formatOptions)
} catch (expected: CalcException) {
    when (expected.error) {
        CalcError.SYNTAX -> "Lỗi cú pháp"
        CalcError.MATH -> "Không xác định"
        CalcError.ARGUMENT -> "Sai đối số"
    }
}
