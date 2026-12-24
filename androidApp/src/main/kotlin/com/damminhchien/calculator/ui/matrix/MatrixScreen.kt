package com.damminhchien.calculator.ui.matrix

import androidx.compose.runtime.Composable
import com.damminhchien.calculator.AppSettings
import com.damminhchien.calculator.Screen
import com.damminhchien.calculator.ui.ScreenScaffold

@Composable
fun MatrixScreen(settings: AppSettings, onBack: () -> Unit) {
    ScreenScaffold(Screen.MATRIX.title, onBack) {}
}
