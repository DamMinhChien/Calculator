package com.damminhchien.calculator.ui.equation

import com.damminhchien.calculator.AppSettings

internal fun polynomialKeys(degree: Int) = List(degree + 1) { "p${degree}_$it" }

internal fun systemKeys(size: Int) = List(size) { row -> List(size + 1) { column -> "s${size}_${row}_$column" } }

/** null khi còn hàng bỏ trống hoàn toàn hoặc có ô sai. */
internal fun systemResult(size: Int, cells: Cells, settings: AppSettings): String? {
    val rows = systemKeys(size).map { cells.values(it, settings) }
    return rows.filterNotNull().takeIf { it.size == size }?.let { systemText(it, settings) }
}
