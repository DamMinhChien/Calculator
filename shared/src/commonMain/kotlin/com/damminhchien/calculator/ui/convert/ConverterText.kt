package com.damminhchien.calculator.ui.convert

import com.damminhchien.calculator.AppSettings
import com.damminhchien.calculator.core.convert.MeasureUnit
import com.damminhchien.calculator.ui.formatResult

internal fun convertedText(value: Double?, from: MeasureUnit, to: MeasureUnit, settings: AppSettings): String =
    value?.let { "${formatResult(from.convert(it, to), settings.formatOptions)} ${to.label}" } ?: "—"
