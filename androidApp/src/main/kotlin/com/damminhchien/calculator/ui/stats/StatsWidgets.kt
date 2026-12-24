package com.damminhchien.calculator.ui.stats

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import com.damminhchien.calculator.AppSettings
import com.damminhchien.calculator.core.NumberFormatter
import com.damminhchien.calculator.ui.evaluateInput

private val separators = Regex("[\\s;,]+")

/** Đọc danh sách số ngăn cách bởi dấu cách, phẩy, chấm phẩy hoặc xuống dòng. */
internal fun parseList(text: String, settings: AppSettings): List<Double> = text.split(separators)
    .filter { it.isNotEmpty() }
    .map { requireNotNull(evaluateInput(it, settings)) { "Giá trị không hợp lệ: $it" } }

internal fun AppSettings.show(value: Double?): String = value?.let { NumberFormatter.format(it, formatOptions) } ?: "—"

@Composable
internal fun ListField(value: String, onValueChange: (String) -> Unit, label: String) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
        modifier = Modifier.fillMaxWidth(),
    )
}

@Composable
internal fun ResultRow(name: String, value: String) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(name, color = MaterialTheme.colorScheme.primary)
        SelectionContainer { Text(value) }
    }
}

/** Hiện nội dung khi tính được, ngược lại hiện thông báo lỗi. */
@Composable
internal fun <T : Any> ColumnScope.Outcome(result: Result<T>, content: @Composable ColumnScope.(T) -> Unit) {
    val value = result.getOrNull()
    if (value == null) ErrorText(result.exceptionOrNull()?.message.orEmpty()) else content(value)
}

@Composable
private fun ErrorText(message: String) {
    Text(message, color = MaterialTheme.colorScheme.error)
}
