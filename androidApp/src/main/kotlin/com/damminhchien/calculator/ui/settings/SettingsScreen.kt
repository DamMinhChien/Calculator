package com.damminhchien.calculator.ui.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.damminhchien.calculator.AppSettings
import com.damminhchien.calculator.Screen
import com.damminhchien.calculator.core.AngleUnit
import com.damminhchien.calculator.core.NumberStyle
import com.damminhchien.calculator.ui.CalcColors
import com.damminhchien.calculator.ui.ScreenScaffold

private val sectionSpacing = 8.dp
private const val MAX_DIGITS = 15
private const val MAX_DECIMALS = 9
private const val DEFAULT_DECIMALS = 4

private fun digitRange(style: NumberStyle) = if (style == NumberStyle.FIX) 0..MAX_DECIMALS else 1..MAX_DIGITS

/** Đổi giữa "số chữ số có nghĩa" và "số chữ số thập phân" thì đặt lại giá trị mặc định của kiểu mới. */
private fun AppSettings.withStyle(style: NumberStyle): AppSettings {
    val sameMeaning = (style == NumberStyle.FIX) == (numberStyle == NumberStyle.FIX)
    val next = when {
        sameMeaning -> digits
        style == NumberStyle.FIX -> DEFAULT_DECIMALS
        else -> AppSettings().digits
    }
    return copy(numberStyle = style, digits = next.coerceIn(digitRange(style)))
}

@Composable
fun SettingsScreen(settings: AppSettings, onChange: (AppSettings) -> Unit, onBack: () -> Unit) {
    ScreenScaffold(Screen.SETTINGS.title, onBack) { SettingsContent(settings, onChange) }
}

@Composable
private fun SettingsContent(settings: AppSettings, onChange: (AppSettings) -> Unit, modifier: Modifier = Modifier) {
    Column(modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(sectionSpacing)) {
        CalculationSection(settings, onChange)
        FormatSection(settings, onChange)
        DeviceSection(settings, onChange)
        OutlinedButton(onClick = { onChange(AppSettings()) }, modifier = Modifier.fillMaxWidth()) { Text("Khôi phục mặc định") }
        AboutSection()
    }
}

@Composable
private fun CalculationSection(settings: AppSettings, onChange: (AppSettings) -> Unit, modifier: Modifier = Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(sectionSpacing)) {
        SectionHeader("Tính toán")
        Choice("Đơn vị góc", AngleUnit.entries, settings.angle, { onChange(settings.copy(angle = it)) }, {
            when (it) {
                AngleUnit.DEG -> "DEGREE"
                AngleUnit.RAD -> "RADIAN"
                AngleUnit.GRAD -> "GRADIAN"
            }
        })
        Choice("Kết quả ở dạng", listOf(true, false), settings.resultAsFraction, { onChange(settings.copy(resultAsFraction = it)) }, { if (it) "Phân số" else "Số thập phân" })
        Choice("Phép nhân ngầm", listOf(false, true), settings.implicitMulTighter, { onChange(settings.copy(implicitMulTighter = it)) }, { if (it) "1÷2π = 1÷(2π)" else "1÷2π = 1÷2×π" })
        Choice("Kiểu tính phần trăm", listOf(false, true), settings.percentOfAdd, { onChange(settings.copy(percentOfAdd = it)) }, { if (it) "100+20% = 120" else "100+20% = 100.2" })
    }
}

@Composable
private fun FormatSection(settings: AppSettings, onChange: (AppSettings) -> Unit, modifier: Modifier = Modifier) {
    val range = digitRange(settings.numberStyle)
    Column(modifier, verticalArrangement = Arrangement.spacedBy(sectionSpacing)) {
        SectionHeader("Định dạng số")
        Choice("Kiểu hiển thị", NumberStyle.entries, settings.numberStyle, { onChange(settings.withStyle(it)) }, { it.name })
        val meaning = if (settings.numberStyle == NumberStyle.FIX) "Số chữ số sau dấu chấm" else "Số chữ số có nghĩa"
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("$meaning: ${settings.digits}", Modifier.weight(1f))
            FilledTonalIconButton(onClick = { onChange(settings.copy(digits = settings.digits - 1)) }, enabled = settings.digits > range.first) {
                Icon(Icons.Filled.Remove, contentDescription = "Giảm số chữ số")
            }
            FilledTonalIconButton(onClick = { onChange(settings.copy(digits = settings.digits + 1)) }, enabled = settings.digits < range.last) {
                Icon(Icons.Filled.Add, contentDescription = "Tăng số chữ số")
            }
        }
        SwitchRow("Nhóm 3 chữ số (123 456 789)", settings.groupDigits, { onChange(settings.copy(groupDigits = it)) })
    }
}

@Composable
private fun DeviceSection(settings: AppSettings, onChange: (AppSettings) -> Unit, modifier: Modifier = Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(sectionSpacing)) {
        SectionHeader("Ứng dụng")
        SwitchRow("Rung khi bấm phím", settings.vibrate, { onChange(settings.copy(vibrate = it)) })
        SwitchRow("Giữ màn hình bật", settings.keepScreenOn, { onChange(settings.copy(keepScreenOn = it)) })
    }
}

@Composable
private fun AboutSection(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val version =
        remember(context) { context.packageManager.getPackageInfo(context.packageName, 0).versionName.orEmpty() }
    Column(modifier.fillMaxWidth().padding(bottom = sectionSpacing), horizontalAlignment = Alignment.CenterHorizontally) {
        SectionHeader("Thông tin")
        Text("Máy tính khoa học", style = MaterialTheme.typography.titleMedium)
        Text("Phiên bản $version", style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
private fun SectionHeader(title: String, modifier: Modifier = Modifier) {
    Column(modifier.fillMaxWidth().padding(top = sectionSpacing)) {
        HorizontalDivider()
        Text(title, color = CalcColors.accent, style = MaterialTheme.typography.titleSmall, modifier = Modifier.padding(top = sectionSpacing))
    }
}

@Composable
private fun <T> Choice(
    title: String,
    options: List<T>,
    selected: T,
    onSelect: (T) -> Unit,
    label: (T) -> String,
    modifier: Modifier = Modifier,
) {
    Column(modifier) {
        Text(title)
        SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
            options.forEachIndexed { i, option ->
                SegmentedButton(
                    selected = option == selected,
                    onClick = { onSelect(option) },
                    shape = SegmentedButtonDefaults.itemShape(i, options.size),
                    icon = {},
                ) { Text(label(option), style = MaterialTheme.typography.labelMedium) }
            }
        }
    }
}

@Composable
private fun SwitchRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier.fillMaxWidth().toggleable(value = checked, role = Role.Switch, onValueChange = onCheckedChange),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(title, Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = null)
    }
}
