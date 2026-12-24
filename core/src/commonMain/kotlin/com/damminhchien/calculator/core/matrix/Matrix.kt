package com.damminhchien.calculator.core.matrix

import kotlin.math.abs
import kotlin.math.max
import kotlin.math.round

private const val PIVOT_TOLERANCE = 1e-10
private const val NOISE_TOLERANCE = 1e-12
private const val DECIMAL_SCALE = 1e10

/** Ma trận chữ nhật theo hàng. */
data class Matrix(val rows: List<List<Double>>) {
    init {
        require(rows.isNotEmpty() && rows[0].isNotEmpty() && rows.all { it.size == rows[0].size }) { "Ma trận không hợp lệ" }
    }

    val rowCount get() = rows.size
    val columnCount get() = rows[0].size
    val isSquare get() = rowCount == columnCount

    operator fun get(row: Int, column: Int) = rows[row][column]

    operator fun plus(other: Matrix): Matrix {
        require(rowCount == other.rowCount && columnCount == other.columnCount) { "Hai ma trận phải cùng cỡ" }
        return build(rowCount, columnCount) { i, j -> this[i, j] + other[i, j] }
    }

    operator fun minus(other: Matrix) = this + other * -1.0

    operator fun times(k: Double) = build(rowCount, columnCount) { i, j -> this[i, j] * k }

    operator fun times(other: Matrix): Matrix {
        require(columnCount == other.rowCount) { "Số cột của ma trận trái phải bằng số hàng của ma trận phải" }
        return build(rowCount, other.columnCount) { i, j -> (0 until columnCount).sumOf { this[i, it] * other[it, j] } }
    }

    fun transpose() = build(columnCount, rowCount) { i, j -> this[j, i] }

    fun rank(): Int = reduce(rows, columnCount).pivots.size

    /** Khử Bareiss: ma trận số nguyên cho kết quả đúng tuyệt đối. */
    fun determinant(): Double {
        require(isSquare) { "Định thức chỉ tính cho ma trận vuông" }
        if (rank() < rowCount) return 0.0
        val a = rows.map { it.toDoubleArray() }.toTypedArray()
        var sign = 1.0
        var previous = 1.0
        for (k in 0 until rowCount - 1) {
            val pivot = (k until rowCount).maxBy { abs(a[it][k]) }
            if (pivot != k) {
                a[k] = a[pivot].also { a[pivot] = a[k] }
                sign = -sign
            }
            for (i in k + 1 until rowCount) {
                for (j in k + 1 until rowCount) a[i][j] = (a[i][j] * a[k][k] - a[i][k] * a[k][j]) / previous
            }
            previous = a[k][k]
        }
        val value = sign * a[rowCount - 1][rowCount - 1]
        // Hạng đầy đủ nên định thức khác 0: không để khử nhiễu làm tròn giá trị rất nhỏ về 0.
        return clean(value).takeIf { it != 0.0 } ?: value
    }

    /** null nếu ma trận suy biến. */
    fun inverse(): Matrix? {
        require(isSquare) { "Chỉ ma trận vuông mới có nghịch đảo" }
        val augmented = rows.mapIndexed { i, row -> row + List(rowCount) { if (it == i) 1.0 else 0.0 } }
        val reduced = reduce(augmented, columnCount)
        if (reduced.pivots.size < rowCount) return null
        return Matrix(reduced.rows.map { row -> row.drop(columnCount).map(::clean) })
    }

    companion object {
        fun build(rowCount: Int, columnCount: Int, value: (Int, Int) -> Double) =
            Matrix(List(rowCount) { i -> List(columnCount) { j -> value(i, j) } })
    }
}

/** [magnitudes]: cỡ của các số đã cộng dồn vào cột cuối mỗi hàng, dùng để ước lượng sai số làm tròn. */
internal class Reduced(val rows: List<List<Double>>, val pivots: List<Int>, val magnitudes: List<Double>)

/** Đưa về dạng bậc thang rút gọn; chỉ chọn trụ trong [pivotColumns] cột đầu. */
internal fun reduce(source: List<List<Double>>, pivotColumns: Int): Reduced {
    // Chuẩn hoá từng hàng theo phần hệ số để ngưỡng so sánh không phụ thuộc độ lớn của hàng.
    val a = source.map { row ->
        val scale = row.take(pivotColumns).maxOf(::abs).takeIf { it > 0 } ?: 1.0
        DoubleArray(row.size) { row[it] / scale }
    }.toTypedArray()
    val magnitudes = DoubleArray(a.size) { abs(a[it].last()) }
    val pivots = mutableListOf<Int>()
    for (column in 0 until pivotColumns) {
        val top = pivots.size
        val best = (top until a.size).maxByOrNull { abs(a[it][column]) }
        if (best == null || abs(a[best][column]) <= PIVOT_TOLERANCE) continue
        a[top] = a[best].also { a[best] = a[top] }
        magnitudes[top] = magnitudes[best].also { magnitudes[best] = magnitudes[top] }
        val pivot = a[top][column]
        for (j in a[top].indices) a[top][j] /= pivot
        magnitudes[top] /= abs(pivot)
        for (i in a.indices) {
            val factor = a[i][column]
            if (i == top || factor == 0.0) continue
            for (j in a[i].indices) a[i][j] -= factor * a[top][j]
            magnitudes[i] += abs(factor) * magnitudes[top]
        }
        pivots.add(column)
    }
    return Reduced(a.map { it.toList() }, pivots, magnitudes.toList())
}

/** Khử sai số làm tròn: số sát một số có tối đa 10 chữ số thập phân thì lấy số đó. */
internal fun clean(value: Double): Double {
    val rounded = round(value * DECIMAL_SCALE) / DECIMAL_SCALE
    return if (abs(value - rounded) <= NOISE_TOLERANCE * max(1.0, abs(value))) rounded + 0.0 else value
}
