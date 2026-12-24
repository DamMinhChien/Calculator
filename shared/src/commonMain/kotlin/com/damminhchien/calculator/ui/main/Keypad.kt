package com.damminhchien.calculator.ui.main

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.damminhchien.calculator.ui.CalcColors

private val keyCorner = RoundedCornerShape(10.dp)
private val padCorner = RoundedCornerShape(24.dp)
private val keyGap = 3.dp
private val labelHeight = 14.dp
private val labelSize = 10.sp
private val labelLineHeight = 12.sp
private val functionSize = 16.sp
private val numberSize = 24.sp
private const val PAD_WEIGHT = 2f
private const val NUMBER_ROW_WEIGHT = 1.2f

/** Khối phím chức năng: hàng trên có D-pad, dưới là 3 hàng 6 phím. */
@Composable
internal fun FunctionPad(onKey: (Key) -> Unit, modifier: Modifier = Modifier) {
    Column(modifier) {
        Row(Modifier.weight(2f).fillMaxWidth()) {
            Column(Modifier.weight(2f)) {
                KeyRow(listOf(Keys.shift, Keys.alpha), onKey, Modifier.weight(1f))
                KeyRow(listOf(Keys.calc, Keys.integral), onKey, Modifier.weight(1f))
            }
            DirectionPad(onKey, Modifier.weight(PAD_WEIGHT).fillMaxHeight().padding(keyGap))
            Column(Modifier.weight(2f)) {
                KeyRow(listOf(Keys.menu, Keys.history), onKey, Modifier.weight(1f))
                KeyRow(listOf(Keys.inverse, Keys.logBase), onKey, Modifier.weight(1f))
            }
        }
        Keys.functionRows.forEach { KeyRow(it, onKey, Modifier.weight(1f)) }
    }
}

@Composable
internal fun NumberPad(onKey: (Key) -> Unit, modifier: Modifier = Modifier) {
    Column(modifier) {
        Keys.numberRows.forEach { KeyRow(it, onKey, Modifier.weight(NUMBER_ROW_WEIGHT)) }
    }
}

@Composable
private fun KeyRow(keys: List<Key>, onKey: (Key) -> Unit, modifier: Modifier = Modifier) {
    Row(modifier.fillMaxWidth()) {
        keys.forEach { KeyButton(it, onKey) }
    }
}

@Composable
private fun RowScope.KeyButton(key: Key, onKey: (Key) -> Unit, modifier: Modifier = Modifier) {
    val color = when (key.style) {
        KeyStyle.SHIFT -> CalcColors.shift
        KeyStyle.ALPHA -> CalcColors.alpha
        KeyStyle.FUNCTION -> CalcColors.functionKey
        KeyStyle.NUMBER -> CalcColors.numberKey
        KeyStyle.CLEAR -> CalcColors.clear
    }
    val content = if (key.style == KeyStyle.SHIFT || key.style == KeyStyle.CLEAR) Color.Black else CalcColors.text
    Column(modifier.weight(1f).fillMaxHeight().padding(horizontal = keyGap)) {
        Row(Modifier.fillMaxWidth().height(labelHeight), horizontalArrangement = Arrangement.spacedBy(keyGap, Alignment.CenterHorizontally)) {
            key.shift?.let { SecondaryLabel(it.label, CalcColors.shift) }
            key.alpha?.let { SecondaryLabel(it.label, CalcColors.accent) }
        }
        Box(
            Modifier.fillMaxWidth().weight(1f).padding(bottom = keyGap).clip(keyCorner).background(color).clickable { onKey(key) },
            contentAlignment = Alignment.Center,
        ) {
            if (key.main.label == "DEL") {
                Icon(Icons.AutoMirrored.Filled.Backspace, contentDescription = "DEL", tint = content)
            } else {
                val size = if (key.style == KeyStyle.NUMBER || key.style == KeyStyle.CLEAR) numberSize else functionSize
                Text(key.main.label, color = content, fontSize = size, maxLines = 1, softWrap = false)
            }
        }
    }
}

@Composable
private fun SecondaryLabel(text: String, color: Color, modifier: Modifier = Modifier) {
    Text(text, modifier, color = color, fontSize = labelSize, lineHeight = labelLineHeight, maxLines = 1, softWrap = false)
}

@Composable
private fun DirectionPad(onKey: (Key) -> Unit, modifier: Modifier = Modifier) {
    Column(modifier.clip(padCorner).background(CalcColors.functionKey)) {
        Arrow(Icons.Default.KeyboardArrowUp, "Lịch sử trước", Command.UP, onKey, Modifier.weight(1f).fillMaxWidth())
        Row(Modifier.weight(1f).fillMaxWidth()) {
            Arrow(Icons.AutoMirrored.Filled.KeyboardArrowLeft, "Sang trái", Command.LEFT, onKey, Modifier.weight(1f).fillMaxHeight())
            Arrow(Icons.AutoMirrored.Filled.KeyboardArrowRight, "Sang phải", Command.RIGHT, onKey, Modifier.weight(1f).fillMaxHeight())
        }
        Arrow(Icons.Default.KeyboardArrowDown, "Lịch sử sau", Command.DOWN, onKey, Modifier.weight(1f).fillMaxWidth())
    }
}

@Composable
private fun Arrow(
    icon: ImageVector,
    description: String,
    command: Command,
    onKey: (Key) -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(modifier.clickable { onKey(Key(Face(description, KeyAction.Run(command)))) }, contentAlignment = Alignment.Center) {
        Icon(icon, contentDescription = description, tint = CalcColors.text)
    }
}
