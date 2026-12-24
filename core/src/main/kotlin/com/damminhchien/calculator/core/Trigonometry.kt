package com.damminhchien.calculator.core

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.ulp

private const val QUARTERS = 4
private const val ULP_TOLERANCE = 4
private const val LARGEST_NOISE = 1e-9

private val AngleUnit.halfTurn: Double
    get() =
        when (this) {
            AngleUnit.DEG -> 180.0
            AngleUnit.RAD -> PI
            AngleUnit.GRAD -> 200.0
        }

/** quarter = 0 cho sin, 1 cho cos (cos x = sin(x + 90°)). */
private fun wave(value: Double, unit: AngleUnit, quarter: Int): Double {
    if (unit == AngleUnit.RAD) {
        val result = if (quarter == 0) sin(value) else cos(value)
        // sin(π), cos(π÷2) phải ra đúng 0.
        return if (abs(result) <= minOf(ULP_TOLERANCE * value.ulp, LARGEST_NOISE)) 0.0 else result
    }
    val right = unit.halfTurn / 2
    val reduced = value % (right * QUARTERS)
    if (reduced % right == 0.0) {
        return when (((reduced / right).toInt() + quarter).mod(QUARTERS)) {
            1 -> 1.0
            QUARTERS - 1 -> -1.0
            else -> 0.0
        }
    }
    val radians = reduced * PI / unit.halfTurn
    return if (quarter == 0) sin(radians) else cos(radians)
}

internal fun sine(value: Double, unit: AngleUnit) = significant(wave(value, unit, 0))

internal fun cosine(value: Double, unit: AngleUnit) = significant(wave(value, unit, 1))

internal fun tangent(value: Double, unit: AngleUnit): Double {
    // Chia giá trị chưa làm tròn rồi mới làm tròn, để tan(45) = 1.
    val cosine = wave(value, unit, 1)
    if (cosine == 0.0) mathError("tan undefined")
    return significant(wave(value, unit, 0) / cosine)
}

private fun fromRadians(radians: Double, unit: AngleUnit) = significant(finite(radians) * unit.halfTurn / PI)

internal fun arcSine(value: Double, unit: AngleUnit) = fromRadians(asin(value), unit)

internal fun arcCosine(value: Double, unit: AngleUnit) = fromRadians(acos(value), unit)

internal fun arcTangent(value: Double, unit: AngleUnit) = fromRadians(atan(value), unit)
