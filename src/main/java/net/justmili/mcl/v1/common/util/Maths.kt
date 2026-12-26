package net.justmili.mcl.v1.common.util

/**
 * Shorthand helpers for math equations
 */
@Suppress("unused")
object Maths {

    @JvmStatic
    @JvmOverloads
    fun clamp(value: Float, min: Float = 0f, max: Float = 1f): Float = if (value < min) min else minOf(value, max)

    @JvmStatic fun ceil(value: Float): Int = kotlin.math.ceil(value).toInt()

    @JvmStatic fun floorDiv(dividend: Long, divisor: Long): Long = Math.floorDiv(dividend, divisor)
}