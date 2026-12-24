package com.damminhchien.calculator.ui.stats

import androidx.compose.runtime.Composable
import com.damminhchien.calculator.AppSettings
import com.damminhchien.calculator.Screen
import com.damminhchien.calculator.ui.ScreenScaffold

@Composable
fun StatisticsScreen(settings: AppSettings, onBack: () -> Unit) {
    ScreenScaffold(Screen.STATISTICS.title, onBack) {}
}
