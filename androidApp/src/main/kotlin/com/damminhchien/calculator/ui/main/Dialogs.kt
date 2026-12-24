package com.damminhchien.calculator.ui.main

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.damminhchien.calculator.AppSettings
import com.damminhchien.calculator.core.FormatOptions
import com.damminhchien.calculator.core.NumberFormatter
import com.damminhchien.calculator.ui.NumberField
import com.damminhchien.calculator.ui.evaluateInput

private val rowPadding = 8.dp

@Composable
internal fun HistoryDialog(
    history: List<HistoryEntry>,
    onPick: (HistoryEntry) -> Unit,
    onClear: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = modifier,
        title = { Text("Lịch sử") },
        text = {
            if (history.isEmpty()) Text("Chưa có phép tính nào")
            LazyColumn {
                items(history) { entry ->
                    Column(Modifier.fillMaxWidth().clickable { onPick(entry) }.padding(vertical = rowPadding)) {
                        Text(entry.expression)
                        Text("= ${entry.result}", Modifier.fillMaxWidth(), textAlign = TextAlign.End)
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Đóng") } },
        dismissButton = { TextButton(onClick = onClear) { Text("Xóa hết") } },
    )
}

private val editable = FormatOptions(digits = 15, groupDigits = false)

/** Giữ đủ chữ số, không theo cài đặt hiển thị: bấm "Tính" không được làm tròn mất giá trị biến. */
internal fun variableText(value: Double): String = NumberFormatter.format(value, editable)

/** Hộp thoại CALC: nhập giá trị cho các biến có trong biểu thức. */
@Composable
internal fun ValuesDialog(
    variables: List<String>,
    current: Map<String, Double>,
    settings: AppSettings,
    onConfirm: (Map<String, Double>) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val inputs = remember(variables) {
        mutableStateMapOf<String, String>().apply {
            variables.forEach { name -> put(name, variableText(current[name] ?: 0.0)) }
        }
    }
    val values = variables.associateWith { evaluateInput(inputs[it].orEmpty(), settings) }
    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = modifier,
        title = { Text("Nhập giá trị biến") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(rowPadding)) {
                variables.forEach { name -> NumberField(inputs[name].orEmpty(), { inputs[name] = it }, name) }
            }
        },
        confirmButton = {
            TextButton(
                enabled = values.values.all { it != null },
                onClick = { onConfirm(values.mapValues { it.value ?: 0.0 }) },
            ) { Text("Tính") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Hủy") } },
    )
}
