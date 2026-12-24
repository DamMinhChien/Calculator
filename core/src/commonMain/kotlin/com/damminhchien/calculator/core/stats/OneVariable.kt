package com.damminhchien.calculator.core.stats

import kotlin.math.sqrt

data class Summary(
    val n: Long,
    val sum: Double,
    val sumSquares: Double,
    val mean: Double,
    val populationVariance: Double,
    /** null khi n < 2. */
    val sampleVariance: Double?,
    val min: Double,
    val q1: Double,
    val median: Double,
    val q3: Double,
    val max: Double,
) {
    val populationSd get() = sqrt(populationVariance)
    val sampleSd get() = sampleVariance?.let(::sqrt)
}

object OneVariable {
    /**
     * Thống kê một biến; [frequencies] null nghĩa là mỗi giá trị xuất hiện một lần.
     * Tứ phân vị theo cách của máy Casio: trung vị của mỗi nửa, bỏ phần tử giữa khi n lẻ.
     * Ném [IllegalArgumentException] khi dữ liệu rỗng hoặc tần số không khớp.
     */
    fun summarize(values: List<Double>, frequencies: List<Long>? = null): Summary {
        val freq = frequencies ?: List(values.size) { 1L }
        require(freq.size == values.size) { "Số tần số phải bằng số giá trị" }
        require(freq.all { it >= 0 }) { "Tần số không được âm" }
        val data = values.zip(freq).filter { it.second > 0 }.sortedBy { it.first }
        val n = data.sumOf { it.second }
        require(n > 0) { "Chưa có dữ liệu" }
        val sum = data.sumOf { (x, f) -> x * f }
        val mean = sum / n
        val squaredDeviations = data.sumOf { (x, f) -> (x - mean) * (x - mean) * f }
        val half = n / 2
        val median = medianOf(data, 0, n)
        return Summary(
            n = n,
            sum = sum,
            sumSquares = data.sumOf { (x, f) -> x * x * f },
            mean = mean,
            populationVariance = squaredDeviations / n,
            sampleVariance = if (n > 1) squaredDeviations / (n - 1) else null,
            min = data.first().first,
            q1 = if (half > 0) medianOf(data, 0, half) else median,
            median = median,
            q3 = if (half > 0) medianOf(data, n - half, half) else median,
            max = data.last().first,
        )
    }

    private fun medianOf(data: List<Pair<Double, Long>>, start: Long, count: Long): Double =
        (valueAt(data, start + (count - 1) / 2) + valueAt(data, start + count / 2)) / 2

    private fun valueAt(data: List<Pair<Double, Long>>, index: Long): Double {
        var seen = 0L
        return data.first { (_, f) ->
            seen += f
            seen > index
        }.first
    }
}
