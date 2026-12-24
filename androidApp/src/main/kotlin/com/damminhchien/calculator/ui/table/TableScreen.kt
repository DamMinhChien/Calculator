package com.damminhchien.calculator.ui.table

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.damminhchien.calculator.AppSettings
import com.damminhchien.calculator.Screen
import com.damminhchien.calculator.core.CalcError
import com.damminhchien.calculator.core.CalcException
import com.damminhchien.calculator.core.Evaluator
import com.damminhchien.calculator.core.NumberFormatter
import com.damminhchien.calculator.core.stats.ValueRange
import com.damminhchien.calculator.ui.NumberField
import com.damminhchien.calculator.ui.ScreenScaffold
import com.damminhchien.calculator.ui.evaluateInput

private val itemSpacing = 8.dp

private data class TableData(val rows: List<List<String>>, val message: String?)

@Composable
fun TableScreen(settings: AppSettings, onBack: () -> Unit, modifier: Modifier = Modifier) {
    var f by rememberSaveable { mutableStateOf("") }
    var g by rememberSaveable { mutableStateOf("") }
    var start by rememberSaveable { mutableStateOf("1") }
    var end by rememberSaveable { mutableStateOf("10") }
    var step by rememberSaveable { mutableStateOf("1") }
    val data =
        remember(f, g, start, end, step, settings) { buildTable(listOf(f, g), listOf(start, end, step), settings) }
    ScreenScaffold(Screen.TABLE.title, onBack, modifier) {
        LazyColumn(verticalArrangement = Arrangement.spacedBy(itemSpacing)) {
            item { FunctionField(f, { f = it }, "f(X)") }
            item { FunctionField(g, { g = it }, "g(X) (không bắt buộc)") }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(itemSpacing)) {
                    NumberField(start, { start = it }, "Đầu", Modifier.weight(1f))
                    NumberField(end, { end = it }, "Cuối", Modifier.weight(1f))
                    NumberField(step, { step = it }, "Bước", Modifier.weight(1f))
                }
            }
            data.message?.let { item { Text(it, color = MaterialTheme.colorScheme.error) } }
            if (data.rows.isNotEmpty()) {
                item { TableRow(listOfNotNull("X", "f(X)", "g(X)".takeIf { g.isNotBlank() }), bold = true) }
                items(data.rows) {
                    TableRow(it)
                    HorizontalDivider()
                }
            }
        }
    }
}

@Composable
private fun FunctionField(value: String, onValueChange: (String) -> Unit, label: String) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        supportingText = { Text("Ví dụ: X^2 - 3X + √(X). Biến là X hoa.") },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Ascii, autoCorrectEnabled = false),
        modifier = Modifier.fillMaxWidth(),
    )
}

@Composable
private fun TableRow(cells: List<String>, bold: Boolean = false) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(itemSpacing)) {
        cells.forEach { Text(it, Modifier.weight(1f), fontWeight = if (bold) FontWeight.Bold else null) }
    }
}

private fun buildTable(functions: List<String>, bounds: List<String>, settings: AppSettings): TableData {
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
