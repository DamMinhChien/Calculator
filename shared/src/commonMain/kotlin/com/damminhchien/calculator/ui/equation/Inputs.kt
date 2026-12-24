package com.damminhchien.calculator.ui.equation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.damminhchien.calculator.AppSettings
import com.damminhchien.calculator.core.NumberFormatter
import com.damminhchien.calculator.ui.evaluateInput
import com.damminhchien.calculator.ui.formatResult

private val chipSpacing = 8.dp
private const val MAX_DENOMINATOR = 10_000L

/** Giá trị các ô nhập theo khoá; HashMap để rememberSaveable lưu được vào Bundle. */
internal typealias Cells = HashMap<String, String>

internal fun Cells.with(key: String, value: String): Cells = Cells(this).also { it[key] = value }

/** Ô trống tính là 0; null nếu tất cả đều trống hoặc có ô sai biểu thức. */
internal fun Cells.values(keys: List<String>, settings: AppSettings): List<Double>? {
    val texts = keys.map { this[it].orEmpty() }
    val numbers = texts.mapNotNull { if (it.isBlank()) 0.0 else evaluateInput(it, settings) }
    return numbers.takeIf { it.size == texts.size && texts.any(String::isNotBlank) }
}

/** Phân số tối giản nếu có, ngược lại số thập phân theo cài đặt. */
internal fun formatNumber(value: Double, settings: AppSettings): String {
    val fraction = NumberFormatter.toFraction(value, MAX_DENOMINATOR)
    return if (fraction != null && fraction.denominator != 1L) {
        "${fraction.numerator}/${fraction.denominator}"
    } else {
        formatResult(value, settings.formatOptions)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun ChipRow(labels: List<String>, selected: Int, onSelect: (Int) -> Unit, modifier: Modifier = Modifier) {
    FlowRow(modifier, horizontalArrangement = Arrangement.spacedBy(chipSpacing)) {
        labels.forEachIndexed { index, label ->
            FilterChip(selected = index == selected, onClick = { onSelect(index) }, label = { Text(label) })
        }
    }
}
