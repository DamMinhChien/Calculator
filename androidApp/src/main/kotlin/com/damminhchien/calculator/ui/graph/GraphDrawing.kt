package com.damminhchien.calculator.ui.graph

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.damminhchien.calculator.core.graph.Point
import com.damminhchien.calculator.core.graph.formatCoordinate
import com.damminhchien.calculator.core.graph.niceStep
import com.damminhchien.calculator.core.graph.ticks
import com.damminhchien.calculator.ui.CalcColors

private val tickSpacing = 56.dp
private val curveWidth = 2.dp
private val axisWidth = 1.5.dp
private val gridWidth = 1.dp
private val arrowSize = 8.dp
private val labelGap = 3.dp
private val dotRadius = 4.dp
private val traceRadius = 6.dp
private val gridColor = Color(0xFF34383F)
private val axisColor = Color(0xFFA9ADB6)
private val labelStyle = TextStyle(color = axisColor, fontSize = 11.sp)

internal data class Curve(val color: Color, val segments: List<List<Point>>)

internal fun DrawScope.drawGrid(p: Projection, measurer: TextMeasurer) {
    val step = niceStep(p.view.span, (size.width / tickSpacing.toPx()).toInt().coerceAtLeast(2))
    val xs = ticks(p.xMin, p.xMax, step)
    val ys = ticks(p.yMin, p.yMax, step)
    val line = gridWidth.toPx()
    xs.forEach { drawLine(gridColor, Offset(p.px(it), 0f), Offset(p.px(it), size.height), line) }
    ys.forEach { drawLine(gridColor, Offset(0f, p.py(it)), Offset(size.width, p.py(it)), line) }
    drawAxes(p)
    drawLabels(p, measurer, xs, ys)
}

private fun DrawScope.drawAxes(p: Projection) {
    val width = axisWidth.toPx()
    val arrow = arrowSize.toPx()
    val x = p.px(0.0)
    val y = p.py(0.0)
    if (y in 0f..size.height) {
        val tip = Offset(size.width, y)
        drawLine(axisColor, Offset(0f, y), tip, width)
        drawLine(axisColor, tip, Offset(tip.x - arrow, y - arrow / 2), width)
        drawLine(axisColor, tip, Offset(tip.x - arrow, y + arrow / 2), width)
    }
    if (x in 0f..size.width) {
        val tip = Offset(x, 0f)
        drawLine(axisColor, Offset(x, size.height), tip, width)
        drawLine(axisColor, tip, Offset(x - arrow / 2, arrow), width)
        drawLine(axisColor, tip, Offset(x + arrow / 2, arrow), width)
    }
}

/** Số trên trục; trục ra khỏi khung thì nhãn bám theo mép. */
private fun DrawScope.drawLabels(p: Projection, measurer: TextMeasurer, xs: List<Double>, ys: List<Double>) {
    val gap = labelGap.toPx()
    fun label(value: Double, place: (width: Int, height: Int) -> Offset) {
        val layout = measurer.measure(formatCoordinate(value), labelStyle)
        drawText(layout, topLeft = place(layout.size.width, layout.size.height))
    }
    xs.filter { it != 0.0 }.forEach { value ->
        label(value) { w, h -> Offset(p.px(value) - w / 2f, (p.py(0.0) + gap).coerceIn(0f, (size.height - h).coerceAtLeast(0f))) }
    }
    ys.forEach { value ->
        label(value) { w, h ->
            val top = if (value == 0.0) p.py(0.0) + gap else p.py(value) - h / 2f
            Offset((p.px(0.0) - w - gap).coerceIn(gap, (size.width - w - gap).coerceAtLeast(gap)), top)
        }
    }
}

internal fun DrawScope.drawCurve(p: Projection, curve: Curve) {
    val path = Path()
    curve.segments.forEach { segment ->
        segment.forEachIndexed { i, point ->
            val x = p.px(point.x)
            val y = p.clampedPy(point.y)
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
    }
    drawPath(path, curve.color, style = Stroke(curveWidth.toPx()))
}

internal fun DrawScope.drawSpecialPoint(p: Projection, point: Point) {
    val center = Offset(p.px(point.x), p.py(point.y))
    drawCircle(CalcColors.background, dotRadius.toPx(), center)
    drawCircle(CalcColors.text, dotRadius.toPx(), center, style = Stroke(axisWidth.toPx()))
}

internal fun DrawScope.drawTrace(p: Projection, point: Point, color: Color) {
    val center = Offset(p.px(point.x), p.py(point.y))
    drawLine(color, Offset(center.x, 0f), Offset(center.x, size.height), gridWidth.toPx())
    drawCircle(color, traceRadius.toPx(), center)
}
