package com.damminhchien.calculator.ui.stats

import com.damminhchien.calculator.AppSettings
import com.damminhchien.calculator.core.stats.BinomialProbability
import com.damminhchien.calculator.core.stats.Distributions
import com.damminhchien.calculator.core.stats.OneVariable
import com.damminhchien.calculator.core.stats.Regression
import com.damminhchien.calculator.core.stats.RegressionResult
import com.damminhchien.calculator.core.stats.RegressionType
import com.damminhchien.calculator.core.stats.Summary
import com.damminhchien.calculator.ui.evaluateInput
import com.damminhchien.calculator.ui.formatResult
import kotlin.math.floor

private val separators = Regex("[\\s;,]+")

/** Đọc danh sách số ngăn cách bởi dấu cách, phẩy, chấm phẩy hoặc xuống dòng. */
internal fun parseList(text: String, settings: AppSettings): List<Double> = text.split(separators)
    .filter { it.isNotEmpty() }
    .map { requireNotNull(evaluateInput(it, settings)) { "Giá trị không hợp lệ: $it" } }

internal fun AppSettings.show(value: Double?): String = value?.let { formatResult(it, formatOptions) } ?: "—"

internal fun summarize(data: String, frequencies: String, settings: AppSettings): Summary {
    val counts = parseList(frequencies, settings).map {
        require(it >= 0 && it == floor(it)) { "Tần số phải là số nguyên không âm" }
        it.toLong()
    }
    return OneVariable.summarize(parseList(data, settings), counts.ifEmpty { null })
}

internal fun fitRegression(
    type: RegressionType,
    xs: String,
    ys: String,
    settings: AppSettings,
): Result<RegressionResult> = runCatching { Regression.fit(type, parseList(xs, settings), parseList(ys, settings)) }

/** null khi còn ô chưa nhập hoặc nhập sai. */
internal fun binomialResult(n: String, p: String, k: String, settings: AppSettings): Result<BinomialProbability>? {
    val (trials, probability, successes) = listOf(n, p, k).map { evaluateInput(it, settings) }
    if (trials == null || probability == null || successes == null) return null
    return runCatching {
        require(trials == floor(trials) && successes == floor(successes)) { "n và k phải là số nguyên" }
        Distributions.binomial(trials.toInt(), probability, successes.toInt())
    }
}

/** P(X ≤ a) và P(X ≤ b) (null nếu không nhập b); cả kết quả null khi thiếu μ, σ hoặc a. */
internal fun normalResult(
    mean: String,
    sd: String,
    from: String,
    to: String,
    settings: AppSettings,
): Result<Pair<Double, Double?>>? {
    val mu = evaluateInput(mean, settings)
    val sigma = evaluateInput(sd, settings)
    val a = evaluateInput(from, settings)
    val b = evaluateInput(to, settings)
    if (mu == null || sigma == null || a == null) return null
    return runCatching { Distributions.normalCdf(a, mu, sigma) to b?.let { Distributions.normalCdf(it, mu, sigma) } }
}
