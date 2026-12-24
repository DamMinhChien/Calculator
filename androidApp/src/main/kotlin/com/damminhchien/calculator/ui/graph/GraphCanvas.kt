package com.damminhchien.calculator.ui.graph

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.damminhchien.calculator.core.graph.Point
import com.damminhchien.calculator.core.graph.RealFunction
import com.damminhchien.calculator.core.graph.sample
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlin.math.abs
import kotlin.math.hypot

private val snapRadius = 20.dp
private const val PIXELS_PER_SAMPLE = 3
private const val SEARCH_DELAY_MS = 150L

/** Điểm đang xem: trên đồ thị số [index]; [kind] khác null nếu bắt trúng điểm đặc biệt. */
internal data class Trace(val point: Point, val index: Int, val kind: PointKind? = null)

/** Kéo để di chuyển, chụm để phóng to, chạm để xem toạ độ. [functions] giữ null cho ô trống để đúng màu. */
@Composable
internal fun GraphCanvas(
    functions: List<RealFunction?>,
    view: GraphView,
    showSpecial: Boolean,
    trace: Trace?,
    onViewChange: (GraphView) -> Unit,
    onTrace: (Trace?) -> Unit,
    modifier: Modifier = Modifier,
) {
    var size by remember { mutableStateOf(IntSize.Zero) }
    val measurer = rememberTextMeasurer()
    val projection = if (size.width > 0 && size.height > 0) Projection(view, size.width.toFloat(), size.height.toFloat()) else null
    val curves = remember(functions, projection) {
        if (projection == null) {
            emptyList()
        } else {
            functions.mapIndexedNotNull { i, f ->
                f?.let { Curve(functionColors[i], sample(it, projection.xMin, projection.xMax, size.width / PIXELS_PER_SAMPLE, projection.ySpan)) }
            }
        }
    }
    val special by produceState(emptyList<SpecialPoint>(), functions, projection, showSpecial) {
        if (projection == null || !showSpecial) {
            value = emptyList()
        } else {
            delay(SEARCH_DELAY_MS)
            value = withContext(Dispatchers.Default) { specialPoints(functions.filterNotNull(), projection) }
        }
    }
    val latest by rememberUpdatedState(projection)
    val changeView by rememberUpdatedState(onViewChange)
    val tap by rememberUpdatedState<(Float, Float, Float) -> Unit> { x, y, radius ->
        latest?.let { onTrace(traceAt(it, functions, special, x, y, radius)) }
    }
    Canvas(
        modifier
            .clipToBounds()
            .onSizeChanged { size = it }
            .pointerInput(Unit) {
                detectTransformGestures { centroid, pan, zoom, _ ->
                    latest?.let { changeView(it.transformed(centroid.x, centroid.y, pan.x, pan.y, zoom)) }
                }
            }
            .pointerInput(Unit) { detectTapGestures { tap(it.x, it.y, snapRadius.toPx()) } },
    ) {
        val p = projection ?: return@Canvas
        drawGrid(p, measurer)
        curves.forEach { drawCurve(p, it) }
        special.forEach { drawSpecialPoint(p, it.point) }
        trace?.let { drawTrace(p, it.point, functionColors[it.index]) }
    }
}

/** Ưu tiên điểm đặc biệt gần chỗ chạm; không có thì lấy đồ thị gần nhất theo phương thẳng đứng. */
private fun traceAt(
    p: Projection,
    functions: List<RealFunction?>,
    special: List<SpecialPoint>,
    x: Float,
    y: Float,
    radius: Float,
): Trace? {
    val values = { at: Double -> functions.mapIndexedNotNull { i, f -> f?.invoke(at)?.takeIf(Double::isFinite)?.let { i to it } } }
    val near = special
        .map { it to hypot(p.px(it.point.x) - x, p.py(it.point.y) - y) }
        .filter { it.second <= radius }
        .minByOrNull { it.second }
        ?.first
    if (near != null) {
        val index = values(near.point.x).minByOrNull { abs(it.second - near.point.y) }?.first ?: return null
        return Trace(near.point, index, near.kind)
    }
    val at = p.x(x)
    return values(at).minByOrNull { abs(p.py(it.second) - y) }?.let { Trace(Point(at, it.second), it.first) }
}
