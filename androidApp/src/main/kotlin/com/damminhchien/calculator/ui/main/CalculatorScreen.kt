package com.damminhchien.calculator.ui.main

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.view.HapticFeedbackConstants
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import com.damminhchien.calculator.AppSettings
import com.damminhchien.calculator.Screen
import com.damminhchien.calculator.core.AngleUnit
import com.damminhchien.calculator.ui.CalcColors

private val edge = 6.dp
private val toolbarHeight = 40.dp
private val buttonPadding = PaddingValues(horizontal = 4.dp)
private const val DISPLAY_WEIGHT = 0.28f
private const val LANDSCAPE_DISPLAY_WEIGHT = 0.34f

@Composable
fun CalculatorScreen(
    settings: AppSettings,
    onSettingsChange: (AppSettings) -> Unit,
    onOpen: (Screen) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val view = LocalView.current
    val calculator = remember { Calculator(PrefsStorage(context)) }
    var menuOpen by remember { mutableStateOf(false) }
    var historyOpen by remember { mutableStateOf(false) }
    var asked by remember { mutableStateOf<List<String>?>(null) }
    val toggleFraction = { onSettingsChange(settings.copy(resultAsFraction = !settings.resultAsFraction)) }
    val onKey: (Key) -> Unit = { key ->
        if (settings.vibrate) view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
        calculator.press(key, settings)?.let { effect ->
            when (effect) {
                is Effect.Open -> onOpen(effect.screen)
                is Effect.AskValues -> asked = effect.variables
                Effect.Menu -> menuOpen = true
                Effect.History -> historyOpen = true
                Effect.ToggleFraction -> toggleFraction()
                Effect.Copy, Effect.Paste -> useClipboard(context, calculator, settings, effect)
            }
        }
    }
    val preview =
        remember(calculator.editor, calculator.memory.variables, calculator.memory.ans, settings) { calculator.preview(settings) }
    val display: @Composable (Modifier) -> Unit = {
        Display(
            editor = calculator.editor,
            result = calculator.resultText(settings, preview),
            onTap = calculator::moveToOffset,
            onCommand = { onKey(Key(Face("", KeyAction.Run(it)))) },
            modifier = it,
        )
    }
    val toolbar: @Composable () -> Unit = {
        Toolbar(settings, onSettingsChange, toggleFraction, onOpen, menuOpen, { menuOpen = it })
    }

    BoxWithConstraints(modifier.fillMaxSize().background(CalcColors.background).padding(edge)) {
        if (maxWidth > maxHeight) {
            Column {
                StatusLine(calculator, settings)
                display(Modifier.weight(LANDSCAPE_DISPLAY_WEIGHT))
                toolbar()
                Row(Modifier.weight(1f - LANDSCAPE_DISPLAY_WEIGHT), horizontalArrangement = Arrangement.spacedBy(edge)) {
                    FunctionPad(onKey, Modifier.weight(1f))
                    NumberPad(onKey, Modifier.weight(1f))
                }
            }
        } else {
            Column {
                StatusLine(calculator, settings)
                display(Modifier.weight(DISPLAY_WEIGHT))
                toolbar()
                Column(Modifier.weight(1f - DISPLAY_WEIGHT)) {
                    FunctionPad(onKey, Modifier.weight(FUNCTION_WEIGHT))
                    NumberPad(onKey, Modifier.weight(1f - FUNCTION_WEIGHT))
                }
            }
        }
    }

    if (historyOpen) {
        HistoryDialog(
            history = calculator.memory.history,
            onPick = {
                calculator.recall(it)
                historyOpen = false
            },
            onClear = calculator::clearHistory,
            onDismiss = { historyOpen = false },
        )
    }
    asked?.let { variables ->
        ValuesDialog(
            variables = variables,
            current = calculator.memory.variables,
            settings = settings,
            onConfirm = {
                calculator.calculateWith(it, settings)
                asked = null
            },
            onDismiss = { asked = null },
        )
    }
}

private fun useClipboard(context: Context, calculator: Calculator, settings: AppSettings, effect: Effect) {
    val clipboard = context.getSystemService(ClipboardManager::class.java)
    if (effect == Effect.Copy) {
        calculator.copyText(settings)?.let { clipboard.setPrimaryClip(ClipData.newPlainText("result", it)) }
    } else {
        clipboard.primaryClip?.getItemAt(0)?.text?.let { calculator.paste(it.toString()) }
    }
}

private const val FUNCTION_WEIGHT = 0.53f

@Composable
private fun Toolbar(
    settings: AppSettings,
    onSettingsChange: (AppSettings) -> Unit,
    onToggleFraction: () -> Unit,
    onOpen: (Screen) -> Unit,
    menuOpen: Boolean,
    onMenuChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(modifier.fillMaxWidth().height(toolbarHeight), horizontalArrangement = Arrangement.spacedBy(edge)) {
        Box(Modifier.weight(1f)) {
            ToolButton({ onMenuChange(true) }, Modifier.fillMaxWidth()) { Icon(Icons.Default.Menu, contentDescription = "Menu") }
            ScreenMenu(menuOpen, { onMenuChange(false) }, onOpen)
        }
        ToolButton({ onOpen(Screen.SETTINGS) }, Modifier.weight(1f)) { Icon(Icons.Default.Settings, contentDescription = "Cài đặt") }
        ToolButton({
            val next = AngleUnit.entries[(settings.angle.ordinal + 1) % AngleUnit.entries.size]
            onSettingsChange(settings.copy(angle = next))
        }, Modifier.weight(1f)) { Text(settings.angle.name, maxLines = 1) }
        ToolButton(onToggleFraction, Modifier.weight(1f)) { Text(if (settings.resultAsFraction) "a/b" else "0.5", maxLines = 1) }
    }
}

@Composable
private fun ToolButton(onClick: () -> Unit, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    FilledTonalButton(onClick = onClick, modifier = modifier, contentPadding = buttonPadding) { content() }
}

@Composable
private fun ScreenMenu(
    expanded: Boolean,
    onDismiss: () -> Unit,
    onOpen: (Screen) -> Unit,
    modifier: Modifier = Modifier,
) {
    DropdownMenu(expanded = expanded, onDismissRequest = onDismiss, modifier = modifier) {
        Screen.entries.filter { it != Screen.CALCULATOR }.forEach { screen ->
            DropdownMenuItem(text = { Text(screen.title) }, onClick = {
                onDismiss()
                onOpen(screen)
            })
        }
    }
}
