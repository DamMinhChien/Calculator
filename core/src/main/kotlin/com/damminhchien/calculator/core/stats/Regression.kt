package com.damminhchien.calculator.core.stats

import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.ln
import kotlin.math.pow
import kotlin.math.sqrt

enum class RegressionType(val label: String, val formula: String) {
    LINEAR("Tuyến tính", "y = a + bx"),
    QUADRATIC("Bậc hai", "y = a + bx + cx²"),
    EXPONENTIAL("Mũ", "y = a·e^(bx)"),
    LOGARITHMIC("Logarit", "y = a + b·ln x"),
    POWER("Lũy thừa", "y = a·x^b"),
}

data class RegressionResult(
    val type: RegressionType,
    val a: Double,
    val b: Double,
    /** Chỉ có ở hồi quy bậc hai. */
    val c: Double?,
    /** Hệ số tương quan trên dữ liệu đã tuyến tính hóa; bậc hai thì null. null cả khi y không đổi. */
    val r: Double?,
    /** Hệ số xác định. */
    val rSquared: Double?,
) {
    fun predict(x: Double): Double = when (type) {
        RegressionType.LINEAR -> a + b * x
        RegressionType.QUADRATIC -> a + b * x + (c ?: 0.0) * x * x
        RegressionType.EXPONENTIAL -> a * exp(b * x)
        RegressionType.LOGARITHMIC -> a + b * ln(x)
        RegressionType.POWER -> a * x.pow(b)
    }
}

object Regression {
    private const val SINGULAR_TOLERANCE = 1e-12
    private const val QUADRATIC_MIN_POINTS = 3

    /** Ném [IllegalArgumentException] khi dữ liệu không đủ hoặc không hợp với dạng hồi quy. */
    fun fit(type: RegressionType, x: List<Double>, y: List<Double>): RegressionResult {
        require(x.size == y.size) { "Số giá trị x và y phải bằng nhau" }
        require(x.size >= 2) { "Cần ít nhất 2 cặp số" }
        val logX = type == RegressionType.LOGARITHMIC || type == RegressionType.POWER
        val logY = type == RegressionType.EXPONENTIAL || type == RegressionType.POWER
        require(!logX || x.all { it > 0 }) { "Dạng này yêu cầu x > 0" }
        require(!logY || y.all { it > 0 }) { "Dạng này yêu cầu y > 0" }
        if (type == RegressionType.QUADRATIC) return quadratic(x, y)
        val u = if (logX) x.map(::ln) else x
        val v = if (logY) y.map(::ln) else y
        val meanU = u.average()
        val meanV = v.average()
        val suu = u.sumOf { (it - meanU) * (it - meanU) }
        val svv = v.sumOf { (it - meanV) * (it - meanV) }
        val suv = u.indices.sumOf { (u[it] - meanU) * (v[it] - meanV) }
        require(suu > SINGULAR_TOLERANCE * u.sumOf { it * it }) { "Các giá trị x phải khác nhau" }
        val slope = suv / suu
        val intercept = meanV - slope * meanU
        val r = if (svv > 0) (suv / sqrt(suu * svv)).coerceIn(-1.0, 1.0) else null
        return RegressionResult(type, if (logY) exp(intercept) else intercept, slope, null, r, r?.let { it * it })
    }

    private fun quadratic(x: List<Double>, y: List<Double>): RegressionResult {
        require(x.distinct().size >= QUADRATIC_MIN_POINTS) { "Hồi quy bậc hai cần ít nhất 3 giá trị x khác nhau" }
        // Dời và co x về quanh 0 để hệ phương trình ổn định số.
        val shift = x.average()
        val scale = x.maxOf { abs(it - shift) }
        val t = x.map { (it - shift) / scale }
        val meanY = y.average()
        val meanT2 = t.sumOf { it * it } / t.size
        val p = t
        val q = t.map { it * it - meanT2 }
        val spp = p.sumOf { it * it }
        val sqq = q.sumOf { it * it }
        val spq = p.indices.sumOf { p[it] * q[it] }
        val spy = p.indices.sumOf { p[it] * (y[it] - meanY) }
        val sqy = q.indices.sumOf { q[it] * (y[it] - meanY) }
        val det = spp * sqq - spq * spq
        require(det > SINGULAR_TOLERANCE * spp * sqq) { "Dữ liệu không đủ để hồi quy bậc hai" }
        val linear = (spy * sqq - sqy * spq) / det
        val square = (sqy * spp - spy * spq) / det
        val constant = meanY - square * meanT2
        val c = square / (scale * scale)
        val b = linear / scale - 2 * c * shift
        val a = constant - linear * shift / scale + c * shift * shift
        val result = RegressionResult(RegressionType.QUADRATIC, a, b, c, null, null)
        val total = y.sumOf { (it - meanY) * (it - meanY) }
        val residual = x.indices.sumOf { (y[it] - result.predict(x[it])).pow(2) }
        return result.copy(rSquared = if (total > 0) (1 - residual / total).coerceIn(0.0, 1.0) else null)
    }
}
