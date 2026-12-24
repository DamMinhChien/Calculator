package com.damminhchien.calculator.ui.main

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.damminhchien.calculator.AppSettings
import com.damminhchien.calculator.ui.CalcColors
import kotlinx.coroutines.delay

private val displayCorner = RoundedCornerShape(12.dp)
private val displayPadding = 10.dp
private val cursorWidth = 2.5.dp
private val statusPadding = 4.dp
private val expressionStyle =
    TextStyle(color = CalcColors.displayText, fontSize = 26.sp, fontFamily = FontFamily.Monospace)
private val resultStyle =
    TextStyle(color = CalcColors.displayText, fontFamily = FontFamily.Monospace, textAlign = TextAlign.End)
private val minResultSize = 14.sp
private val maxResultSize = 36.sp
private val statusSize = 12.sp
private const val BLINK_MILLIS = 500L
private const val DIMMED = 0.25f

@Composable
internal fun StatusLine(calculator: Calculator, settings: AppSettings, modifier: Modifier = Modifier) {
    val flags = listOf(
        "S" to (calculator.modifier == KeyLayer.SHIFT),
        "A" to (calculator.modifier == KeyLayer.ALPHA),
        "STO" to (calculator.pending == Pending.STO),
        "RCL" to (calculator.pending == Pending.RCL),
        "HYP" to calculator.hyperbolic,
        "M" to ((calculator.memory.variables["M"] ?: 0.0) != 0.0),
    )
    Row(modifier.padding(horizontal = statusPadding)) {
        flags.forEach { (label, on) ->
            Text("$label ", color = CalcColors.text.copy(alpha = if (on) 1f else DIMMED), fontSize = statusSize, maxLines = 1)
        }
        val format = "${settings.numberStyle}-${settings.digits}"
        val mode = if (settings.resultAsFraction) "FRAC" else "DECI"
        Text(" $format $mode ${settings.angle}", color = CalcColors.text, fontSize = statusSize, maxLines = 1)
    }
}

@Composable
internal fun Display(
    editor: ExpressionEditor,
    result: String,
    onTap: (Int) -> Unit,
    onCommand: (Command) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier.fillMaxWidth().background(CalcColors.display, displayCorner).padding(displayPadding)) {
        Row(Modifier.weight(1f)) {
            Box(Modifier.weight(1f).verticalScroll(rememberScrollState())) { Expression(editor, onTap) }
            DisplayMenu(onCommand)
        }
        BasicText(
            text = result,
            style = resultStyle,
            maxLines = 1,
            autoSize = TextAutoSize.StepBased(minResultSize, maxResultSize),
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun Expression(editor: ExpressionEditor, onTap: (Int) -> Unit, modifier: Modifier = Modifier) {
    var layout by remember { mutableStateOf<TextLayoutResult?>(null) }
    var visible by remember { mutableStateOf(true) }
    val requester = remember { BringIntoViewRequester() }
    val tap by rememberUpdatedState(onTap)
    LaunchedEffect(editor) {
        visible = true
        while (true) {
            delay(BLINK_MILLIS)
            visible = !visible
        }
    }
    val offset = editor.cursorOffset
    LaunchedEffect(offset, layout) {
        layout?.takeIf { offset <= it.layoutInput.text.length }?.let { requester.bringIntoView(it.getCursorRect(offset)) }
    }
    BasicText(
        text = editor.text,
        style = expressionStyle,
        onTextLayout = { layout = it },
        modifier = modifier
            .fillMaxWidth()
            .bringIntoViewRequester(requester)
            .pointerInput(Unit) { detectTapGestures { position -> layout?.let { tap(it.getOffsetForPosition(position)) } } }
            .drawWithContent {
                drawContent()
                val rect = layout?.takeIf { offset <= it.layoutInput.text.length }?.getCursorRect(offset)
                if (visible && rect != null) {
                    drawLine(CalcColors.alpha, Offset(rect.left, rect.top), Offset(rect.left, rect.bottom), cursorWidth.toPx())
                }
            },
    )
}

@Composable
private fun DisplayMenu(onCommand: (Command) -> Unit, modifier: Modifier = Modifier) {
    var open by remember { mutableStateOf(false) }
    val items = listOf("Sao chép kết quả" to Command.COPY, "Dán" to Command.PASTE, "Lịch sử" to Command.HISTORY)
    Box(modifier.padding(start = statusPadding), contentAlignment = Alignment.TopEnd) {
        IconButton(onClick = { open = true }) {
            Icon(Icons.Default.MoreVert, contentDescription = "Tùy chọn", tint = CalcColors.displayText)
        }
        DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            items.forEach { (label, command) ->
                DropdownMenuItem(text = { Text(label) }, onClick = {
                    open = false
                    onCommand(command)
                })
            }
        }
    }
}
