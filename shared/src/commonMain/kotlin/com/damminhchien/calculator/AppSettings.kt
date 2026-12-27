package com.damminhchien.calculator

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
    val autoCheckUpdate: Boolean = true,
    val notifyUpdate: Boolean = false,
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

class SettingsStore(private val store: KeyValueStore) {
    /** Giá trị lưu bị hỏng (sai kiểu, ngoài phạm vi) thì dùng mặc định. */
    fun load(): AppSettings {
        val d = AppSettings()
        val style = NumberStyle.entries.getOrElse(store.int("style") ?: d.numberStyle.ordinal) { d.numberStyle }
        return AppSettings(
            angle = AngleUnit.entries.getOrElse(store.int("angle") ?: d.angle.ordinal) { d.angle },
            resultAsFraction = store.boolean("fraction") ?: d.resultAsFraction,
            percentOfAdd = store.boolean("percentOfAdd") ?: d.percentOfAdd,
            implicitMulTighter = store.boolean("implicitMul") ?: d.implicitMulTighter,
            numberStyle = style,
            digits = (store.int("digits") ?: d.digits).coerceIn(digitRange(style)),
            groupDigits = store.boolean("group") ?: d.groupDigits,
            vibrate = store.boolean("vibrate") ?: d.vibrate,
            keepScreenOn = store.boolean("keepScreenOn") ?: d.keepScreenOn,
            autoCheckUpdate = store.boolean("autoCheckUpdate") ?: d.autoCheckUpdate,
            notifyUpdate = store.boolean("notifyUpdate") ?: d.notifyUpdate,
        )
    }

    fun save(s: AppSettings) = store.put(
        mapOf(
            "angle" to s.angle.ordinal,
            "fraction" to s.resultAsFraction,
            "percentOfAdd" to s.percentOfAdd,
            "implicitMul" to s.implicitMulTighter,
            "style" to s.numberStyle.ordinal,
            "digits" to s.digits,
            "group" to s.groupDigits,
            "vibrate" to s.vibrate,
            "keepScreenOn" to s.keepScreenOn,
            "autoCheckUpdate" to s.autoCheckUpdate,
            "notifyUpdate" to s.notifyUpdate,
        ),
    )
}
