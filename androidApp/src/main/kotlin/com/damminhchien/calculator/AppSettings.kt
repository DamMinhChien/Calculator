package com.damminhchien.calculator

import android.content.Context
import androidx.core.content.edit
import com.damminhchien.calculator.core.AngleUnit
import com.damminhchien.calculator.core.EvalContext
import com.damminhchien.calculator.core.FormatOptions
import com.damminhchien.calculator.core.NumberStyle

data class AppSettings(
    val angle: AngleUnit = AngleUnit.DEG,
    val resultAsFraction: Boolean = false,
    val percentOfAdd: Boolean = true,
    val implicitMulTighter: Boolean = true,
    val numberStyle: NumberStyle = NumberStyle.NORM,
    val digits: Int = 10,
    val groupDigits: Boolean = true,
    val vibrate: Boolean = true,
    val keepScreenOn: Boolean = false,
) {
    val formatOptions get() = FormatOptions(numberStyle, digits, groupDigits)

    fun evalContext(variables: Map<String, Double> = emptyMap(), ans: Double = 0.0) =
        EvalContext(angle, variables, ans, percentOfAdd, implicitMulTighter)
}

class SettingsStore(context: Context) {
    private val prefs = context.getSharedPreferences("settings", Context.MODE_PRIVATE)

    fun load(): AppSettings {
        val d = AppSettings()
        return AppSettings(
            angle = AngleUnit.entries[prefs.getInt("angle", d.angle.ordinal)],
            resultAsFraction = prefs.getBoolean("fraction", d.resultAsFraction),
            percentOfAdd = prefs.getBoolean("percentOfAdd", d.percentOfAdd),
            implicitMulTighter = prefs.getBoolean("implicitMul", d.implicitMulTighter),
            numberStyle = NumberStyle.entries[prefs.getInt("style", d.numberStyle.ordinal)],
            digits = prefs.getInt("digits", d.digits),
            groupDigits = prefs.getBoolean("group", d.groupDigits),
            vibrate = prefs.getBoolean("vibrate", d.vibrate),
            keepScreenOn = prefs.getBoolean("keepScreenOn", d.keepScreenOn),
        )
    }

    fun save(s: AppSettings) = prefs.edit {
        putInt("angle", s.angle.ordinal)
        putBoolean("fraction", s.resultAsFraction)
        putBoolean("percentOfAdd", s.percentOfAdd)
        putBoolean("implicitMul", s.implicitMulTighter)
        putInt("style", s.numberStyle.ordinal)
        putInt("digits", s.digits)
        putBoolean("group", s.groupDigits)
        putBoolean("vibrate", s.vibrate)
        putBoolean("keepScreenOn", s.keepScreenOn)
    }
}
