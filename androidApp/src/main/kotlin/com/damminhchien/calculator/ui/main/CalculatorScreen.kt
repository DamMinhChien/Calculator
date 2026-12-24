package com.damminhchien.calculator.ui.main

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.damminhchien.calculator.AppSettings
import com.damminhchien.calculator.Screen

@Composable
fun CalculatorScreen(
    settings: AppSettings,
    onSettingsChange: (AppSettings) -> Unit,
    onOpen: (Screen) -> Unit,
    modifier: Modifier = Modifier,
) {
    Text(Screen.CALCULATOR.title, modifier)
}
