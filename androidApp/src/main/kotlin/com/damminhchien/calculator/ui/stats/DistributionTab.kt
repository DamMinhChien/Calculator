package com.damminhchien.calculator.ui.stats

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.damminhchien.calculator.AppSettings
import com.damminhchien.calculator.core.stats.Distributions
import com.damminhchien.calculator.ui.NumberField
import com.damminhchien.calculator.ui.evaluateInput
import kotlin.math.floor

@Composable
internal fun ColumnScope.DistributionTab(settings: AppSettings) {
    Binomial(settings)
    Normal(settings)
}

@Composable
private fun ColumnScope.Binomial(settings: AppSettings) {
    var n by rememberSaveable { mutableStateOf("") }
    var p by rememberSaveable { mutableStateOf("") }
    var k by rememberSaveable { mutableStateOf("") }
    Text("Nhị thức B(n, p)", style = MaterialTheme.typography.titleMedium)
    NumberField(n, { n = it }, "Số phép thử n")
    NumberField(p, { p = it }, "Xác suất p (ví dụ 1/6)")
    NumberField(k, { k = it }, "Số lần thành công k")
    val inputs = listOf(n, p, k).map { evaluateInput(it, settings) }
    val (trials, probability, successes) = inputs
    if (trials == null || probability == null || successes == null) return
    val result = runCatching {
        require(trials == floor(trials) && successes == floor(successes)) { "n và k phải là số nguyên" }
        Distributions.binomial(trials.toInt(), probability, successes.toInt())
    }
    Outcome(result) {
        ResultRow("P(X = k)", settings.show(it.equal))
        ResultRow("P(X ≤ k)", settings.show(it.atMost))
        ResultRow("P(X ≥ k)", settings.show(it.atLeast))
    }
}

@Composable
private fun ColumnScope.Normal(settings: AppSettings) {
    var mean by rememberSaveable { mutableStateOf("0") }
    var sd by rememberSaveable { mutableStateOf("1") }
    var from by rememberSaveable { mutableStateOf("") }
    var to by rememberSaveable { mutableStateOf("") }
    Text("Chuẩn N(μ, σ²)", style = MaterialTheme.typography.titleMedium)
    NumberField(mean, { mean = it }, "Kỳ vọng μ")
    NumberField(sd, { sd = it }, "Độ lệch chuẩn σ")
    NumberField(from, { from = it }, "a")
    NumberField(to, { to = it }, "b (không bắt buộc)")
    val mu = evaluateInput(mean, settings)
    val sigma = evaluateInput(sd, settings)
    val a = evaluateInput(from, settings)
    val b = evaluateInput(to, settings)
    if (mu == null || sigma == null || a == null) return
    val result =
        runCatching { Distributions.normalCdf(a, mu, sigma) to b?.let { Distributions.normalCdf(it, mu, sigma) } }
    Outcome(result) { (belowA, belowB) ->
        ResultRow("P(X ≤ a)", settings.show(belowA))
        ResultRow("P(X ≥ a)", settings.show(1 - belowA))
        if (belowB != null) ResultRow("P(a ≤ X ≤ b)", settings.show((belowB - belowA).takeIf { it >= 0 }))
    }
}
