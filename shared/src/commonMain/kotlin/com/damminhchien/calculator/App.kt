package com.damminhchien.calculator

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.damminhchien.calculator.ui.AppTheme
import com.damminhchien.calculator.ui.convert.ConverterScreen
import com.damminhchien.calculator.ui.equation.EquationScreen
import com.damminhchien.calculator.ui.graph.GraphScreen
import com.damminhchien.calculator.ui.main.CalculatorScreen
import com.damminhchien.calculator.ui.main.StoreStorage
import com.damminhchien.calculator.ui.matrix.MatrixScreen
import com.damminhchien.calculator.ui.settings.SettingsScreen
import com.damminhchien.calculator.ui.stats.StatisticsScreen
import com.damminhchien.calculator.ui.table.TableScreen

@Composable
fun App(settingsStore: KeyValueStore, calculatorStore: KeyValueStore, device: Device, modifier: Modifier = Modifier) {
    val store = remember { SettingsStore(settingsStore) }
    val storage = remember { StoreStorage(calculatorStore) }
    var settings by remember { mutableStateOf(store.load()) }
    var screen by rememberSaveable { mutableStateOf(Screen.CALCULATOR) }
    val holder = rememberSaveableStateHolder()
    val change: (AppSettings) -> Unit = {
        settings = it
        store.save(it)
    }
    val back = { screen = Screen.CALCULATOR }
    val currentDevice by rememberUpdatedState(device)
    LaunchedEffect(settings.keepScreenOn) { currentDevice.keepScreenOn(settings.keepScreenOn) }
    SystemBackHandler(enabled = screen != Screen.CALCULATOR, onBack = back)
    AppTheme {
        Surface(modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            Box(Modifier.safeDrawingPadding().imePadding()) {
                holder.SaveableStateProvider(screen.name) {
                    when (screen) {
                        Screen.CALCULATOR -> CalculatorScreen(settings, change, { screen = it }, storage, device)
                        Screen.EQUATION -> EquationScreen(settings, back)
                        Screen.MATRIX -> MatrixScreen(settings, back)
                        Screen.STATISTICS -> StatisticsScreen(settings, back)
                        Screen.TABLE -> TableScreen(settings, back)
                        Screen.CONVERTER -> ConverterScreen(settings, back)
                        Screen.GRAPH -> GraphScreen(settings, back)
                        Screen.SETTINGS -> SettingsScreen(settings, change, back, device.versionName)
                    }
                }
            }
        }
    }
}
