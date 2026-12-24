package com.damminhchien.calculator.ui.stats

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.damminhchien.calculator.AppSettings
import com.damminhchien.calculator.core.stats.Summary

@Composable
internal fun ColumnScope.OneVariableTab(settings: AppSettings) {
    var data by rememberSaveable { mutableStateOf("") }
    var frequencies by rememberSaveable { mutableStateOf("") }
    ListField(data, { data = it }, "Dữ liệu x (cách nhau bởi dấu cách hoặc phẩy)")
    ListField(frequencies, { frequencies = it }, "Tần số (không bắt buộc)")
    if (data.isBlank()) return
    val result = runCatching { summarize(data, frequencies, settings) }
    Outcome(result) { SummaryRows(it, settings) }
}

@Composable
private fun ColumnScope.SummaryRows(s: Summary, settings: AppSettings) {
    listOf(
        "n" to s.n.toString(),
        "Σx" to settings.show(s.sum),
        "Σx²" to settings.show(s.sumSquares),
        "Trung bình x̄" to settings.show(s.mean),
        "Phương sai σ²" to settings.show(s.populationVariance),
        "Độ lệch chuẩn σ" to settings.show(s.populationSd),
        "Phương sai mẫu s²" to settings.show(s.sampleVariance),
        "Độ lệch chuẩn mẫu s" to settings.show(s.sampleSd),
        "Nhỏ nhất" to settings.show(s.min),
        "Q1" to settings.show(s.q1),
        "Trung vị" to settings.show(s.median),
        "Q3" to settings.show(s.q3),
        "Lớn nhất" to settings.show(s.max),
    ).forEach { (name, value) -> ResultRow(name, value) }
}
