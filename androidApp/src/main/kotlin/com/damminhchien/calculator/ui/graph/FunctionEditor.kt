package com.damminhchien.calculator.ui.graph

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp

internal val functionColors = listOf(Color(0xFF5AA9FF), Color(0xFFFF6B6B), Color(0xFF5FD38D), Color(0xFFFFB347))
private val maxListHeight = 168.dp
private val keySpacing = 6.dp
private val quickKeys =
    listOf("X", "^", "²", "√(", "(", ")", "+", "-", "×", "÷", "sin(", "cos(", "tan(", "ln(", "log(", "abs(", "π", "e")

/** Danh sách ô nhập hàm kèm hàng phím chèn nhanh cho ô đang chọn. */
@Composable
internal fun FunctionEditor(
    functions: List<String>,
    errors: List<Boolean>,
    onChange: (List<String>) -> Unit,
    modifier: Modifier = Modifier,
) {
    var focused by remember { mutableIntStateOf(0) }
    var field by remember { mutableStateOf(TextFieldValue()) }
    val active = focused.coerceIn(functions.indices)
    // Giữ vị trí con trỏ của ô đang chọn; nội dung đổi từ bên ngoài thì đặt con trỏ về cuối.
    val current = if (field.text == functions[active]) field else TextFieldValue(functions[active], TextRange(functions[active].length))
    val edit: (TextFieldValue) -> Unit = { value ->
        field = value
        onChange(functions.toMutableList().also { it[active] = value.text })
    }
    Column(modifier) {
        Column(Modifier.heightIn(max = maxListHeight).verticalScroll(rememberScrollState())) {
            functions.forEachIndexed { i, text ->
                FunctionField(
                    index = i,
                    value = if (i == active) current else TextFieldValue(text),
                    isError = errors[i],
                    onValueChange = { if (i == active) edit(it) },
                    onFocus = {
                        focused = i
                        field = TextFieldValue(text, TextRange(text.length))
                    },
                    onRemove = {
                        focused = 0
                        onChange(if (functions.size == 1) listOf("") else functions.filterIndexed { j, _ -> j != i })
                    },
                )
            }
        }
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(keySpacing)) {
            quickKeys.forEach { key -> AssistChip(onClick = { edit(current.insert(key)) }, label = { Text(key) }) }
        }
        if (functions.size < functionColors.size) {
            TextButton(onClick = { onChange(functions + "") }) { Text("+ Thêm hàm") }
        }
    }
}

private fun TextFieldValue.insert(key: String): TextFieldValue {
    val start = selection.min
    return TextFieldValue(text.replaceRange(start, selection.max, key), TextRange(start + key.length))
}

@Composable
private fun FunctionField(
    index: Int,
    value: TextFieldValue,
    isError: Boolean,
    onValueChange: (TextFieldValue) -> Unit,
    onFocus: () -> Unit,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val color = functionColors[index]
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(if (isError) "y${index + 1}: sai cú pháp" else "y${index + 1} = f(X)") },
        isError = isError,
        singleLine = true,
        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.None, autoCorrectEnabled = false),
        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = color, unfocusedBorderColor = color, focusedLabelColor = color, unfocusedLabelColor = color),
        trailingIcon = { IconButton(onClick = onRemove) { Icon(Icons.Filled.Close, contentDescription = "Xoá hàm") } },
        modifier = modifier.fillMaxWidth().onFocusChanged { if (it.isFocused) onFocus() },
    )
}
