package com.damminhchien.calculator.core.graph

import kotlin.math.abs

private const val BISECTIONS = 30

/** Chênh lệch giữa hai mẫu liên tiếp lớn hơn phần này của chiều cao khung thì phải kiểm tra gián đoạn. */
private const val SUSPECT_JUMP = 0.02

/** Sau khi chia đôi mà bước nhảy vẫn còn hơn phần này thì coi là gián đoạn. */
private const val REMAINING_JUMP = 0.5

/**
 * Lấy [count] khoảng mẫu đều trên [xMin, xMax] và cắt thành các đoạn liền nét: đứt ở chỗ không xác định
 * hoặc gián đoạn (tiệm cận đứng, bước nhảy). [height] là chiều cao khung nhìn theo đơn vị toạ độ.
 */
fun sample(function: RealFunction, xMin: Double, xMax: Double, count: Int, height: Double): List<List<Point>> {
    val sampler = Sampler(function, height * SUSPECT_JUMP)
    for (i in 0..count) {
        sampler.add(xMin + (xMax - xMin) * i / count)
    }
    return sampler.finish()
}

private class Sampler(private val function: RealFunction, private val suspect: Double) {
    private val segments = mutableListOf<List<Point>>()
    private var current = mutableListOf<Point>()
    private var previousX = Double.NaN
    private var previous: Point? = null

    fun add(x: Double) {
        val point = function.finite(x)?.let { Point(x, it) }
        val last = previous
        if (point == null) {
            if (last != null) current.add(edge(last, x))
            cut()
        } else {
            if (last != null) {
                join(last, point)
            } else if (!previousX.isNaN()) {
                current.add(edge(point, previousX))
            }
            current.add(point)
        }
        previousX = x
        previous = point
    }

    fun finish(): List<List<Point>> {
        cut()
        return segments
    }

    private fun cut() {
        if (current.size > 1) segments.add(current)
        current = mutableListOf()
    }

    /** Điểm xác định xa nhất từ [inside] về phía [outsideX] (mép miền xác định). */
    private fun edge(inside: Point, outsideX: Double): Point {
        var good = inside
        var bad = outsideX
        repeat(BISECTIONS) {
            val mid = (good.x + bad) / 2
            val y = function.finite(mid)
            if (y == null) bad = mid else good = Point(mid, y)
        }
        return good
    }

    /** Nếu giữa [from] và [to] là chỗ gián đoạn thì kéo mỗi nhánh tới sát đó rồi cắt. */
    private fun join(from: Point, to: Point) {
        val jump = abs(to.y - from.y)
        if (jump <= suspect) return
        var left = from
        var right = to
        repeat(BISECTIONS) {
            val x = (left.x + right.x) / 2
            val y = function.finite(x)
            if (y == null) {
                current.add(edge(left, x))
                cut()
                current.add(edge(right, x))
                return
            }
            if (abs(y - left.y) > abs(right.y - y)) right = Point(x, y) else left = Point(x, y)
        }
        if (abs(right.y - left.y) > jump * REMAINING_JUMP) {
            current.add(left)
            cut()
            current.add(right)
        }
    }
}
