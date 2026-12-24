package com.damminhchien.calculator.ui.settings

import androidx.compose.runtime.Composable
import com.damminhchien.calculator.AppSettings
import com.damminhchien.calculator.Screen
import com.damminhchien.calculator.ui.ScreenScaffold

@Composable
fun SettingsScreen(settings: AppSettings, onChange: (AppSettings) -> Unit, onBack: () -> Unit) {
    ScreenScaffold(Screen.SETTINGS.title, onBack) {}
}
