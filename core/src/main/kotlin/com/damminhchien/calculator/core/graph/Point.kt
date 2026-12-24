package com.damminhchien.calculator.core.graph

/** Điểm trên mặt phẳng toạ độ. */
data class Point(val x: Double, val y: Double)

/** Hàm số một biến; null (hoặc NaN, vô cực) nghĩa là không xác định tại đó. */
typealias RealFunction = (Double) -> Double?

internal fun RealFunction.finite(x: Double): Double? = invoke(x)?.takeIf { it.isFinite() }
