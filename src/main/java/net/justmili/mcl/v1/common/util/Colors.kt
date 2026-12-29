package net.justmili.mcl.v1.common.util

import java.awt.Color

//? if >= 1.21.2 {
/*import net.minecraft.util.ARGB
*///?} else {
import net.minecraft.util.FastColor.ARGB32 as ARGB
//?}

object Colors {

    internal const val HEX = "0123456789ABCDEF"
    private const val OPAQUE = 0xFF000000.toInt()
    private const val INVALID = 0xFFFF00DC.toInt()

    @JvmStatic
    fun colorToHex(color: Color, hasAlpha: Boolean = false): String {
        return intToHex(color.rgb, hasAlpha)
    }

    @JvmStatic
    fun intToColor(value: Int, hasAlpha: Boolean = false): Color {
        return Color(value, hasAlpha)
    }

    @JvmStatic
    fun intToHex(value: Int, hasAlpha: Boolean = false): String {
        val digits = if (hasAlpha) 8 else 6
        val chars = CharArray(digits)
        for (i in 0 until digits) {
            chars[i] = HEX[(value ushr ((digits - 1 - i) * 4)) and 15]
        }
        return String(chars)
    }

    @JvmStatic
    fun hexToColor(text: String, hasAlpha: Boolean = false): Color {
        return intToColor(hexToInt(text, hasAlpha), hasAlpha)
    }

    @JvmStatic
    fun hexToInt(hex: String, hasAlpha: Boolean = false): Int {
        var start = 0
        var end = hex.length
        while (start < end && hex[start].isWhitespace()) start++
        while (end > start && hex[end - 1].isWhitespace()) end--

        if (start < end && hex[start] == '#') {
            start++
        } else if (end - start > 2 && hex[start] == '0' && (hex[start + 1] == 'x' || hex[start + 1] == 'X')) {
            start += 2
        }

        val length = end - start
        if (length != 6 && length != 8) return INVALID

        var value = 0
        for (i in start until end) {
            val digit = hexDigit(hex[i])
            if (digit < 0) return INVALID
            value = (value shl 4) or digit
        }
        return if (hasAlpha && length == 8) value else value or OPAQUE
    }

    @JvmStatic
    fun alpha(color: Int): Int = ARGB.alpha(color)

    @JvmStatic
    fun red(color: Int): Int = ARGB.red(color)

    @JvmStatic
    fun green(color: Int): Int = ARGB.green(color)

    @JvmStatic
    fun blue(color: Int): Int = ARGB.blue(color)

    @JvmStatic
    fun argb(alpha: Int, red: Int, green: Int, blue: Int): Int {
        return ARGB.color(alpha and 0xFF, red and 0xFF, green and 0xFF, blue and 0xFF)
    }

    @JvmStatic
    fun rgb(red: Int, green: Int, blue: Int): Int = argb(255, red, green, blue)

    private fun hexDigit(c: Char): Int {
        return when (c) {
            in '0'..'9' -> c - '0'
            in 'a'..'f' -> c - 'a' + 10
            in 'A'..'F' -> c - 'A' + 10
            else -> -1
        }
    }
}