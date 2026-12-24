package com.damminhchien.calculator.ui.matrix

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.damminhchien.calculator.AppSettings
import com.damminhchien.calculator.Screen
import com.damminhchien.calculator.core.matrix.Matrix
import com.damminhchien.calculator.ui.NumberField
import com.damminhchien.calculator.ui.ScreenScaffold
import com.damminhchien.calculator.ui.equation.Cells
import com.damminhchien.calculator.ui.equation.ChipRow
import com.damminhchien.calculator.ui.equation.formatNumber
import com.damminhchien.calculator.ui.equation.values
import com.damminhchien.calculator.ui.equation.with
import com.damminhchien.calculator.ui.evaluateInput

private val fieldSpacing = 6.dp
private val contentSpacing = 8.dp
private const val MAX_SIZE = 4
private const val DEFAULT_SIZE = 2

private enum class Operation(val label: String, val usesB: Boolean = false) {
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

@Composable
fun MatrixScreen(settings: AppSettings, onBack: () -> Unit, modifier: Modifier = Modifier) {
    var operationIndex by rememberSaveable { mutableIntStateOf(0) }
    var cells by rememberSaveable { mutableStateOf(Cells()) }
    val operation = Operation.entries[operationIndex]
    val onChange = { key: String, value: String -> cells = cells.with(key, value) }

    ScreenScaffold(Screen.MATRIX.title, onBack, modifier) {
        Column(Modifier.verticalScroll(rememberScrollState()).padding(bottom = contentSpacing), verticalArrangement = Arrangement.spacedBy(contentSpacing)) {
            ChipRow(Operation.entries.map { it.label }, operationIndex, { operationIndex = it })
            MatrixInput("A", cells, onChange)
            if (operation.usesB) MatrixInput("B", cells, onChange)
            if (operation == Operation.SCALE) NumberField(cells["k"].orEmpty(), { onChange("k", it) }, "k")
            Text("Ô để trống được tính là 0.", style = MaterialTheme.typography.bodySmall)
            Text("Kết quả", style = MaterialTheme.typography.titleMedium)
            val k = evaluateInput(cells["k"].orEmpty(), settings)
            val a = cells.matrix("A", settings)
            val b = if (operation.usesB) cells.matrix("B", settings) else null
            MatrixResult(calculate(operation, a, b, k), settings)
        }
    }
}

/** Kết quả là ma trận, một số hoặc một thông báo. */
private sealed interface Outcome {
    data class Table(val matrix: Matrix) : Outcome
    data class Number(val value: Double) : Outcome
    data class Message(val text: String) : Outcome
}

private fun calculate(operation: Operation, a: Matrix?, b: Matrix?, k: Double?): Outcome = when {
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

private fun Cells.size(key: String) = this[key]?.toInt() ?: DEFAULT_SIZE

private fun Cells.matrixKeys(name: String) =
    List(size("rows$name")) { i -> List(size("columns$name")) { j -> "$name$i$j" } }

/** Ma trận đang nhập, null nếu chưa nhập hay nhập sai. */
private fun Cells.matrix(name: String, settings: AppSettings): Matrix? {
    val keys = matrixKeys(name)
    return values(keys.flatten(), settings)?.let { Matrix(it.chunked(keys[0].size)) }
}

/** Ô chọn cỡ và lưới nhập. */
@Composable
private fun MatrixInput(name: String, cells: Cells, onChange: (String, String) -> Unit, modifier: Modifier = Modifier) {
    val rows = cells.size("rows$name")
    val columns = cells.size("columns$name")
    Column(modifier, verticalArrangement = Arrangement.spacedBy(fieldSpacing)) {
        Text("Ma trận $name ($rows×$columns)", style = MaterialTheme.typography.titleMedium)
        SizeSelector("Số hàng", rows, { onChange("rows$name", it.toString()) })
        SizeSelector("Số cột", columns, { onChange("columns$name", it.toString()) })
        cells.matrixKeys(name).forEachIndexed { i, row ->
            Row(horizontalArrangement = Arrangement.spacedBy(fieldSpacing)) {
                row.forEachIndexed { j, key ->
                    NumberField(cells[key].orEmpty(), { onChange(key, it) }, "${name.lowercase()}${i + 1}${j + 1}", Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun SizeSelector(label: String, size: Int, onSelect: (Int) -> Unit, modifier: Modifier = Modifier) {
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(contentSpacing)) {
        Text(label, Modifier.padding(top = contentSpacing + fieldSpacing))
        ChipRow(List(MAX_SIZE) { "${it + 1}" }, size - 1, { onSelect(it + 1) })
    }
}

@Composable
private fun MatrixResult(outcome: Outcome, settings: AppSettings) {
    SelectionContainer {
        when (outcome) {
            is Outcome.Message -> Text(outcome.text)
            is Outcome.Number -> Text(formatNumber(outcome.value, settings), style = MaterialTheme.typography.headlineSmall)
            is Outcome.Table -> Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(contentSpacing)) {
                outcome.matrix.rows.forEach { row ->
                    Row(Modifier.fillMaxWidth()) {
                        row.forEach { Text(formatNumber(it, settings), Modifier.weight(1f), textAlign = TextAlign.Center, style = MaterialTheme.typography.titleMedium) }
                    }
                }
            }
        }
    }
}
