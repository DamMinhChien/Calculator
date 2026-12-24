package com.damminhchien.calculator.ui.graph

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.damminhchien.calculator.AppSettings
import com.damminhchien.calculator.Screen
import com.damminhchien.calculator.core.AngleUnit
import com.damminhchien.calculator.core.graph.formatCoordinate
import com.damminhchien.calculator.ui.ScreenScaffold

private const val ZOOM_STEP = 1.5
private val chipSpacing = 8.dp
private val buttonPadding = 8.dp

private val viewSaver = listSaver<GraphView, Double>(
    save = { listOf(it.cx, it.cy, it.span) },
    restore = { GraphView(it[0], it[1], it[2]) },
)

@Composable
fun GraphScreen(settings: AppSettings, onBack: () -> Unit) {
    ScreenScaffold(Screen.GRAPH.title, onBack) { GraphContent(settings) }
}

@Composable
private fun ColumnScope.GraphContent(settings: AppSettings) {
    var expressions by rememberSaveable { mutableStateOf(arrayListOf("")) }
    var view by rememberSaveable(stateSaver = viewSaver) { mutableStateOf(GraphView()) }
    var degrees by rememberSaveable { mutableStateOf(false) }
    var showSpecial by rememberSaveable { mutableStateOf(true) }
    var showEditor by rememberSaveable { mutableStateOf(true) }
    val angle = if (degrees) AngleUnit.DEG else AngleUnit.RAD
    val functions = remember(expressions, settings, angle) {
        expressions.map { text -> functionOf(text) { x -> settings.evalContext(mapOf("X" to x)).copy(angle = angle) } }
    }
    val errors = remember(expressions, settings, angle) {
        expressions.map { hasSyntaxError(it, settings.evalContext(mapOf("X" to 1.0)).copy(angle = angle)) }
    }
    var trace by remember(functions) { mutableStateOf<Trace?>(null) }

    if (showEditor) {
        FunctionEditor(expressions, errors, onChange = { expressions = ArrayList(it) })
    }
    Row(horizontalArrangement = Arrangement.spacedBy(chipSpacing)) {
        FilterChip(selected = showEditor, onClick = { showEditor = !showEditor }, label = { Text("Hàm số") })
        FilterChip(selected = degrees, onClick = { degrees = !degrees }, label = { Text(if (degrees) "DEG" else "RAD") })
        FilterChip(selected = showSpecial, onClick = { showSpecial = !showSpecial }, label = { Text("Điểm đặc biệt") })
    }
    Text(trace?.describe() ?: "Chạm vào đồ thị để xem toạ độ", style = MaterialTheme.typography.bodyMedium)
    Box(Modifier.fillMaxWidth().weight(1f)) {
        GraphCanvas(functions, view, showSpecial, trace, onViewChange = { view = it }, onTrace = { trace = it }, modifier = Modifier.fillMaxSize())
        ZoomButtons(
            onZoom = { view = view.zoomed(it) },
            onReset = { view = GraphView() },
            modifier = Modifier.align(Alignment.BottomEnd).padding(buttonPadding),
        )
    }
}

private fun Trace.describe(): String {
    val name = kind?.label ?: "y${index + 1}"
    return "$name:  x = ${formatCoordinate(point.x)},  y = ${formatCoordinate(point.y)}"
}

@Composable
private fun ZoomButtons(onZoom: (Double) -> Unit, onReset: () -> Unit, modifier: Modifier = Modifier) {
    Column(modifier) {
        FilledTonalIconButton(onClick = { onZoom(ZOOM_STEP) }) { Icon(Icons.Filled.Add, contentDescription = "Phóng to") }
        FilledTonalIconButton(onClick = { onZoom(1 / ZOOM_STEP) }) { Icon(Icons.Filled.Remove, contentDescription = "Thu nhỏ") }
        FilledTonalIconButton(onClick = onReset) { Icon(Icons.Filled.Refresh, contentDescription = "Đặt lại khung nhìn") }
    }
}
