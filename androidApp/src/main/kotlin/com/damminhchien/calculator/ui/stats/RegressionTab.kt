package com.damminhchien.calculator.ui.stats

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.damminhchien.calculator.AppSettings
import com.damminhchien.calculator.core.stats.Regression
import com.damminhchien.calculator.core.stats.RegressionResult
import com.damminhchien.calculator.core.stats.RegressionType
import com.damminhchien.calculator.ui.NumberField
import com.damminhchien.calculator.ui.convert.ChoiceChips
import com.damminhchien.calculator.ui.evaluateInput

@Composable
internal fun ColumnScope.RegressionTab(settings: AppSettings) {
    var xs by rememberSaveable { mutableStateOf("") }
    var ys by rememberSaveable { mutableStateOf("") }
    var type by rememberSaveable { mutableStateOf(RegressionType.LINEAR) }
    var at by rememberSaveable { mutableStateOf("") }
    ChoiceChips(RegressionType.entries, type, { it.label }, { type = it })
    Text(type.formula)
    ListField(xs, { xs = it }, "Các giá trị x")
    ListField(ys, { ys = it }, "Các giá trị y (cùng thứ tự)")
    if (xs.isBlank() || ys.isBlank()) return
    val result = runCatching { Regression.fit(type, parseList(xs, settings), parseList(ys, settings)) }
    Outcome(result) { fit ->
        Coefficients(fit, settings)
        NumberField(at, { at = it }, "Dự đoán y tại x =")
        evaluateInput(at, settings)?.let { x ->
            ResultRow("ŷ", settings.show(fit.predict(x).takeIf { it.isFinite() }))
        }
    }
}

@Composable
private fun ColumnScope.Coefficients(fit: RegressionResult, settings: AppSettings) {
    ResultRow("a", settings.show(fit.a))
    ResultRow("b", settings.show(fit.b))
    fit.c?.let { ResultRow("c", settings.show(it)) }
    if (fit.type != RegressionType.QUADRATIC) ResultRow("Hệ số tương quan r", settings.show(fit.r))
    ResultRow("R²", settings.show(fit.rSquared))
}
