package com.damminhchien.calculator.ui.convert

import androidx.compose.runtime.Composable
import com.damminhchien.calculator.AppSettings
import com.damminhchien.calculator.Screen
import com.damminhchien.calculator.ui.ScreenScaffold

@Composable
fun ConverterScreen(settings: AppSettings, onBack: () -> Unit) {
    ScreenScaffold(Screen.CONVERTER.title, onBack) {}
}
