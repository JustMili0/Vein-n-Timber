package net.justmili.mcl.v1.common.util

import kotlin.math.*

object Maths {

    @JvmStatic fun ceil(value: Float): Int = kotlin.math.ceil(value).toInt()

    @JvmStatic fun ceil(value: Double): Int = kotlin.math.ceil(value).toInt()

    @JvmStatic fun floorDiv(dividend: Int, divisor: Int): Int = Math.floorDiv(dividend, divisor)

    @JvmStatic fun floorDiv(dividend: Long, divisor: Long): Long = Math.floorDiv(dividend, divisor)
}