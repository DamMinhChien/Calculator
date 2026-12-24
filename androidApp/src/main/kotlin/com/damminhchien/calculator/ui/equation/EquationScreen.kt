package com.damminhchien.calculator.ui.equation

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
import androidx.compose.ui.unit.dp
import com.damminhchien.calculator.AppSettings
import com.damminhchien.calculator.Screen
import com.damminhchien.calculator.core.solve.Relation
import com.damminhchien.calculator.ui.NumberField
import com.damminhchien.calculator.ui.ScreenScaffold

private val fieldSpacing = 6.dp
private val contentSpacing = 8.dp

private enum class Kind { POLYNOMIAL, SYSTEM, INEQUALITY }

private enum class Mode(val label: String, val kind: Kind, val size: Int) {
    QUADRATIC("Bậc 2", Kind.POLYNOMIAL, 2),
    CUBIC("Bậc 3", Kind.POLYNOMIAL, 3),
    QUARTIC("Bậc 4", Kind.POLYNOMIAL, 4),
    SYSTEM2("Hệ 2 ẩn", Kind.SYSTEM, 2),
    SYSTEM3("Hệ 3 ẩn", Kind.SYSTEM, 3),
    SYSTEM4("Hệ 4 ẩn", Kind.SYSTEM, 4),
    INEQUALITY2("BPT bậc 2", Kind.INEQUALITY, 2),
    INEQUALITY3("BPT bậc 3", Kind.INEQUALITY, 3),
}

@Composable
fun EquationScreen(settings: AppSettings, onBack: () -> Unit, modifier: Modifier = Modifier) {
    var modeIndex by rememberSaveable { mutableIntStateOf(0) }
    var relationIndex by rememberSaveable { mutableIntStateOf(0) }
    var cells by rememberSaveable { mutableStateOf(Cells()) }
    val mode = Mode.entries[modeIndex]
    val relation = Relation.entries[relationIndex]
    val onChange = { key: String, value: String -> cells = cells.with(key, value) }

    ScreenScaffold(Screen.EQUATION.title, onBack, modifier) {
        Column(Modifier.verticalScroll(rememberScrollState()).padding(bottom = contentSpacing), verticalArrangement = Arrangement.spacedBy(contentSpacing)) {
            ChipRow(Mode.entries.map { it.label }, modeIndex, { modeIndex = it })
            Text(formula(mode, relation), style = MaterialTheme.typography.titleMedium)
            if (mode.kind == Kind.INEQUALITY) ChipRow(Relation.entries.map { it.symbol }, relationIndex, { relationIndex = it })
            val result = if (mode.kind == Kind.SYSTEM) {
                SystemInputs(mode.size, cells, onChange)
                val rows = systemKeys(mode.size).map { cells.values(it, settings) }
                // Hàng bỏ trống hoàn toàn thì chưa giải.
                rows.filterNotNull().takeIf { it.size == mode.size }?.let { systemText(it, settings) }
            } else {
                val keys = List(mode.size + 1) { "p${mode.size}_$it" }
                PolynomialInputs(keys, cells, onChange)
                cells.values(keys, settings)?.let {
                    if (mode.kind == Kind.POLYNOMIAL) polynomialText(it, settings) else inequalityText(it, relation, settings)
                }
            }
            Text("Ô để trống được tính là 0. Nhập được biểu thức như 1/2, √(2).", style = MaterialTheme.typography.bodySmall)
            SelectionContainer { Text(result ?: "Nhập hệ số để xem kết quả", style = MaterialTheme.typography.headlineSmall) }
        }
    }
}

private fun systemKeys(size: Int) = List(size) { row -> List(size + 1) { column -> "s${size}_${row}_$column" } }

private fun formula(mode: Mode, relation: Relation): String {
    if (mode.kind == Kind.SYSTEM) {
        return "Mỗi phương trình: " + List(mode.size) { "a${it + 1}·${unknownNames[it]}" }.joinToString(" + ") + " = c"
    }
    val powers = listOf("", "x", "x²", "x³", "x⁴")
    val left = List(mode.size + 1) { "${'a' + it}${powers[mode.size - it]}" }.joinToString(" + ")
    return "$left ${if (mode.kind == Kind.INEQUALITY) relation.symbol else "="} 0"
}

@Composable
private fun PolynomialInputs(keys: List<String>, cells: Cells, onChange: (String, String) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(fieldSpacing)) {
        keys.forEachIndexed { i, key -> NumberField(cells[key].orEmpty(), { onChange(key, it) }, "${'a' + i}") }
    }
}

@Composable
private fun SystemInputs(size: Int, cells: Cells, onChange: (String, String) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(fieldSpacing)) {
        systemKeys(size).forEachIndexed { row, keys ->
            Text("Phương trình ${row + 1}", style = MaterialTheme.typography.labelLarge)
            Row(horizontalArrangement = Arrangement.spacedBy(fieldSpacing), modifier = Modifier.fillMaxWidth()) {
                keys.forEachIndexed { column, key ->
                    val label = if (column == size) "c" else "a${column + 1}"
                    NumberField(cells[key].orEmpty(), { onChange(key, it) }, label, Modifier.weight(1f))
                }
            }
        }
    }
}
