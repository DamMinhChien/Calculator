package com.damminhchien.calculator

import android.content.Context
import android.content.SharedPreferences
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

private const val MAX_DIGITS = 15
private const val MAX_DECIMALS = 9
private const val DEFAULT_DECIMALS = 4

internal fun digitRange(style: NumberStyle) = if (style == NumberStyle.FIX) 0..MAX_DECIMALS else 1..MAX_DIGITS

/** Đổi giữa "số chữ số có nghĩa" và "số chữ số thập phân" thì đặt lại giá trị mặc định của kiểu mới. */
internal fun AppSettings.withStyle(style: NumberStyle): AppSettings {
    val sameMeaning = (style == NumberStyle.FIX) == (numberStyle == NumberStyle.FIX)
    val next = when {
        sameMeaning -> digits
        style == NumberStyle.FIX -> DEFAULT_DECIMALS
        else -> AppSettings().digits
    }
    return copy(numberStyle = style, digits = next.coerceIn(digitRange(style)))
}

class SettingsStore(private val prefs: SharedPreferences) {
    constructor(context: Context) : this(context.getSharedPreferences("settings", Context.MODE_PRIVATE))

    /** Giá trị lưu bị hỏng (sai kiểu, ngoài phạm vi) thì dùng mặc định. */
    fun load(): AppSettings {
        val d = AppSettings()
        val style = NumberStyle.entries.getOrElse(int("style", d.numberStyle.ordinal)) { d.numberStyle }
        return AppSettings(
            angle = AngleUnit.entries.getOrElse(int("angle", d.angle.ordinal)) { d.angle },
            resultAsFraction = boolean("fraction", d.resultAsFraction),
            percentOfAdd = boolean("percentOfAdd", d.percentOfAdd),
            implicitMulTighter = boolean("implicitMul", d.implicitMulTighter),
            numberStyle = style,
            digits = int("digits", d.digits).coerceIn(digitRange(style)),
            groupDigits = boolean("group", d.groupDigits),
            vibrate = boolean("vibrate", d.vibrate),
            keepScreenOn = boolean("keepScreenOn", d.keepScreenOn),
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

    private fun int(key: String, default: Int) = runCatching { prefs.getInt(key, default) }.getOrDefault(default)

    private fun boolean(key: String, default: Boolean) =
        runCatching { prefs.getBoolean(key, default) }.getOrDefault(default)
}
