package com.damminhchien.calculator.ui.graph

import com.damminhchien.calculator.core.graph.Point

private const val MIN_SPAN = 1e-4
private const val MAX_SPAN = 1e6
internal const val DEFAULT_SPAN = 14.0

/** Khung nhìn: tâm (cx, cy) và bề rộng theo đơn vị toạ độ; hai trục cùng tỉ lệ. */
internal data class GraphView(val cx: Double = 0.0, val cy: Double = 0.0, val span: Double = DEFAULT_SPAN) {
    fun zoomed(factor: Double) = copy(span = (span / factor).coerceIn(MIN_SPAN, MAX_SPAN))
}

/** Đổi qua lại giữa toạ độ đồ thị và điểm ảnh của khung vẽ cỡ [width] × [height]. */
internal data class Projection(val view: GraphView, val width: Float, val height: Float) {
    private val unitsPerPixel = view.span / width
    val xMin = view.cx - view.span / 2
    val xMax = view.cx + view.span / 2
    val ySpan = height * unitsPerPixel
    val yMin = view.cy - ySpan / 2
    val yMax = view.cy + ySpan / 2

    fun px(x: Double) = ((x - xMin) / unitsPerPixel).toFloat()

    fun py(y: Double) = ((yMax - y) / unitsPerPixel).toFloat()

    fun x(px: Float) = xMin + px * unitsPerPixel

    /** Toạ độ y được kẹp gần khung để không vẽ những số quá lớn gần tiệm cận. */
    fun clampedPy(y: Double) = py(y.coerceIn(yMin - ySpan, yMax + ySpan))

    fun contains(p: Point) = p.x in xMin..xMax && p.y in yMin..yMax

    /** Khung nhìn sau khi chụm quanh tâm (centerX, centerY) rồi kéo đi (panX, panY) điểm ảnh. */
    fun transformed(centerX: Float, centerY: Float, panX: Float, panY: Float, zoom: Float): GraphView {
        val next = view.zoomed(zoom.toDouble())
        val scale = next.span / width
        val dx = centerX - width / 2
        val dy = centerY - height / 2
        val cx = view.cx + dx * (unitsPerPixel - scale) - panX * scale
        val cy = view.cy - dy * (unitsPerPixel - scale) + panY * scale
        return next.copy(cx = cx, cy = cy)
    }
}
