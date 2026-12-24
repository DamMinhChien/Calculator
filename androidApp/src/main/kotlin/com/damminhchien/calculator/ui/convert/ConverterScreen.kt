package com.damminhchien.calculator.ui.convert

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.damminhchien.calculator.AppSettings
import com.damminhchien.calculator.Screen
import com.damminhchien.calculator.core.NumberFormatter
import com.damminhchien.calculator.core.convert.MeasureUnit
import com.damminhchien.calculator.core.convert.UnitCategory
import com.damminhchien.calculator.ui.NumberField
import com.damminhchien.calculator.ui.ScreenScaffold
import com.damminhchien.calculator.ui.evaluateInput

private val itemSpacing = 8.dp

@Composable
fun ConverterScreen(settings: AppSettings, onBack: () -> Unit, modifier: Modifier = Modifier) {
    var category by rememberSaveable { mutableStateOf(UnitCategory.LENGTH) }
    var input by rememberSaveable { mutableStateOf("1") }
    var from by rememberSaveable { mutableStateOf(MeasureUnit.METER) }
    var to by rememberSaveable { mutableStateOf(MeasureUnit.KILOMETER) }
    val value = evaluateInput(input, settings)
    val show = { unit: MeasureUnit ->
        value?.let { "${NumberFormatter.format(from.convert(it, unit), settings.formatOptions)} ${unit.label}" } ?: "—"
    }
    ScreenScaffold(Screen.CONVERTER.title, onBack, modifier) {
        Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(itemSpacing)) {
            ChoiceChips(UnitCategory.entries, category, { it.label }, {
                category = it
                from = it.units[0]
                to = it.units[1]
            })
            NumberField(input, { input = it }, "Giá trị")
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                UnitPicker(from, { from = it }, Modifier.weight(1f))
                IconButton(onClick = { from = to.also { to = from } }) { Icon(Icons.Filled.SwapHoriz, contentDescription = "Đảo chiều") }
                UnitPicker(to, { to = it }, Modifier.weight(1f))
            }
            if (input.isNotBlank() && value == null) Text("Giá trị không hợp lệ", color = MaterialTheme.colorScheme.error)
            SelectionContainer { Text(show(to), style = MaterialTheme.typography.headlineMedium) }
            Text("Tất cả đơn vị", style = MaterialTheme.typography.titleMedium)
            SelectionContainer {
                Column(Modifier.padding(bottom = itemSpacing), verticalArrangement = Arrangement.spacedBy(itemSpacing)) {
                    category.units.forEach { Text(show(it)) }
                }
            }
        }
    }
}

@Composable
private fun UnitPicker(selected: MeasureUnit, onSelect: (MeasureUnit) -> Unit, modifier: Modifier = Modifier) {
    var expanded by remember { mutableStateOf(false) }
    Box(modifier) {
        OutlinedButton(onClick = { expanded = true }, modifier = Modifier.fillMaxWidth()) { Text(selected.label) }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            selected.category.units.forEach { unit ->
                DropdownMenuItem(
                    text = { Text(unit.label) },
                    onClick = {
                        onSelect(unit)
                        expanded = false
                    },
                )
            }
        }
    }
}
