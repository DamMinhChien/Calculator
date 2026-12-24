@file:Suppress("MatchingDeclarationName")

package com.damminhchien.calculator.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

object CalcColors {
    val background = Color(0xFF1C1F24)
    val panel = Color(0xFF2A2E35)
    val functionKey = Color(0xFF4C4A50)
    val numberKey = Color(0xFF262A31)
    val accent = Color(0xFFB18CFF)
    val shift = Color(0xFFFFC224)
    val alpha = Color(0xFF6F67AC)
    val clear = Color(0xFFE88B4E)
    val display = Color(0xFFD5E5E4)
    val displayText = Color(0xFF15181C)
    val text = Color(0xFFE8E8EC)
}

@Composable
fun AppTheme(content: @Composable () -> Unit) {
    val scheme = darkColorScheme(
        primary = CalcColors.accent,
        onPrimary = Color.Black,
        background = CalcColors.background,
        onBackground = CalcColors.text,
        surface = CalcColors.background,
        onSurface = CalcColors.text,
        surfaceVariant = CalcColors.panel,
    )
    MaterialTheme(colorScheme = scheme, content = content)
}
