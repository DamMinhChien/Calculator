package com.damminhchien.calculator.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.damminhchien.calculator.AppSettings
import com.damminhchien.calculator.core.CalcException
import com.damminhchien.calculator.core.Evaluator
import com.damminhchien.calculator.core.FormatOptions
import com.damminhchien.calculator.core.NumberFormatter

private val screenPadding = 16.dp
private val itemSpacing = 8.dp

/** Khung chung của các màn hình chức năng. Nội dung tự quyết định cuộn (verticalScroll hoặc LazyColumn). */
@Composable
fun ScreenScaffold(
    title: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(modifier.fillMaxSize()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Quay lại") }
            Text(title, style = MaterialTheme.typography.titleLarge)
        }
        Column(Modifier.fillMaxSize().padding(horizontal = screenPadding), verticalArrangement = Arrangement.spacedBy(itemSpacing), content = content)
    }
}

/** Giá trị của ô nhập: chấp nhận biểu thức như "1/2", "√(2)", "-3". null nếu rỗng hoặc sai. */
fun evaluateInput(text: String, settings: AppSettings): Double? = try {
    if (text.isBlank()) null else Evaluator.evaluate(text, settings.evalContext())
} catch (expected: CalcException) {
    null
}

/** Như [NumberFormatter.format] nhưng kết quả tràn số thì báo chữ thay vì ném lỗi làm sập app. */
internal fun formatResult(value: Double, options: FormatOptions): String =
    if (value.isFinite()) NumberFormatter.format(value, options) else "Vượt phạm vi"

@Composable
fun NumberField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier.fillMaxWidth(),
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
        modifier = modifier,
    )
}
