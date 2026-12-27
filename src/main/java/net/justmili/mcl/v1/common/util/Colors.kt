package net.justmili.mcl.v1.common.util

import java.awt.Color

//? if >= 1.21.2 {
/*import net.minecraft.util.ARGB
*///?} else {
import net.minecraft.util.FastColor.ARGB32 as ARGB
//?}

/**
 * Shorthand helpers for colors.
 */
@Suppress("UNUSED")
object Colors {
    internal const val HEX = "0123456789ABCDEF"
    private const val OPAQUE = 0xFF000000.toInt()
    private const val INVALID = 0xFFFF00DC.toInt()

    /**
     * Converts a [Color] to a color integer value.
     *
     * @param color    color to convert
     * @param hasAlpha whether to keep the alpha of [color]. Otherwise, the result is opaque. Defaults to `false`
     */
    @JvmStatic
    fun colorToInt(color: Color, hasAlpha: Boolean = false): Int {
        return if (hasAlpha) color.rgb else color.rgb or OPAQUE
    }

    /**
     * Converts a [Color] to a hex string without a prefix.
     *
     * @param color    color to convert
     * @param hasAlpha whether to include the alpha channel. Defaults to `false`
     */
    @JvmStatic
    fun colorToHex(color: Color, hasAlpha: Boolean = false): String {
        return intToHex(color.rgb, hasAlpha)
    }

    /**
     * Creates a [Color] from [a], [r], [g], [b] float channels.
     */
    @JvmStatic
    fun floatToColor(a: Float, r: Float, g: Float, b: Float): Color {
        return Color(r, g, b, a)
    }

    /**
     * Creates a [Color] from [r], [g], [b] float channels.
     */
    @JvmStatic
    fun floatToColor(r: Float, g: Float, b: Float): Color {
        return Color(r, g, b)
    }

    /**
     * Creates a color integer value from [a], [r], [g], [b] float channels.
     *
     * Throws if a channel is outside `0`-`1f`.
     */
    @JvmStatic
    fun floatToInt(a: Float, r: Float, g: Float, b: Float): Int {
        return (channel(a, "Alpha") shl 24) or (channel(r, "Red") shl 16) or (channel(g, "Green") shl 8) or channel(b, "Blue")
    }

    /**
     * Creates an opaque color integer value from [r], [g], [b] float channels.
     *
     * Throws if a channel is outside `0`-`1f`.
     */
    @JvmStatic
    fun floatToInt(r: Float, g: Float, b: Float): Int {
        return floatToInt(1f, r, g, b)
    }

    /**
     * Creates an `AARRGGBB` hex string with no prefix from [a], [r], [g], [b] float channels.
     */
    @JvmStatic
    fun floatToHex(a: Float, r: Float, g: Float, b: Float): String {
        return intToHex(floatToInt(a, r, g, b), true)
    }

    /**
     * Creates an `RRGGBB` hex string with no prefix from [r], [g], [b] float channels.
     */
    @JvmStatic
    fun floatToHex(r: Float, g: Float, b: Float): String {
        return intToHex(floatToInt(r, g, b), false)
    }

    /**
     * Converts a color integer value to a [Color].
     *
     * @param value    color to convert
     * @param hasAlpha whether to keep the alpha of [value]. Defaults to `false`
     */
    @JvmStatic
    fun intToColor(value: Int, hasAlpha: Boolean = false): Color {
        return Color(value, hasAlpha)
    }

    /**
     * Converts a color integer value to a hex string without a prefix.
     *
     * @param value    color to convert
     * @param hasAlpha whether to include the alpha channel. Defaults to `false`
     */
    @JvmStatic
    fun intToHex(value: Int, hasAlpha: Boolean = false): String {
        val digits = if (hasAlpha) 8 else 6
        val chars = CharArray(digits)
        for (i in 0 until digits) {
            chars[i] = HEX[(value ushr ((digits - 1 - i) * 4)) and 15]
        }
        return String(chars)
    }

    /**
     * Parses a hex string to a [Color]. See [hexToInt] for the accepted formats.
     *
     * @param text     hex string to parse
     * @param hasAlpha whether to keep the alpha of [text]. Defaults to `false`
     */
    @JvmStatic
    fun hexToColor(text: String, hasAlpha: Boolean = false): Color {
        return intToColor(hexToInt(text, hasAlpha), hasAlpha)
    }

    /**
     * Parses a hex string to a color integer value.
     *
     * Surrounding whitespaces as well as `#` and `0x` prefixes are ignored.
     * Returns missing source magenta if the string can't be parsed.
     *
     * @param hex      hex string to parse
     * @param hasAlpha whether to keep the alpha of [hex]. Otherwise, the result is opaque. Defaults to `false`
     */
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

    /**
     * Gets the alpha channel of [color], from `0`-`255`.
     */
    @JvmStatic
    fun alpha(color: Int): Int = ARGB.alpha(color)

    /**
     * Gets the red channel of [color], from `0`-`255`.
     */
    @JvmStatic
    fun red(color: Int): Int = ARGB.red(color)

    /**
     * Gets the green channel of [color], from `0`-`255`.
     */
    @JvmStatic
    fun green(color: Int): Int = ARGB.green(color)

    /**
     * Gets the blue channel of [color], from `0`-`255`.
     */
    @JvmStatic
    fun blue(color: Int): Int = ARGB.blue(color)

    /**
     * Gets the alpha channel of [color] as a float, from `0`-`1f`.
     */
    @JvmStatic
    fun alphaFloat(color: Int): Float = alpha(color) / 255f

    /**
     * Gets the red channel of [color] as a float, from `0`-`1f`.
     */
    @JvmStatic
    fun redFloat(color: Int): Float = red(color) / 255f

    /**
     * Gets the green channel of [color] as a float, from `0`-`1f`.
     */
    @JvmStatic
    fun greenFloat(color: Int): Float = green(color) / 255f

    /**
     * Gets the blue channel of [color] as a float, from `0`-`1f`.
     */
    @JvmStatic
    fun blueFloat(color: Int): Float = blue(color) / 255f

    /**
     * Creates a color integer value from [alpha], [red], [green], [blue] channels.
     *
     * Channels outside `0`-`255` are cut down to their lowest 8 bits.
     */
    @JvmStatic
    fun argb(alpha: Int, red: Int, green: Int, blue: Int): Int {
        return ARGB.color(alpha and 0xFF, red and 0xFF, green and 0xFF, blue and 0xFF)
    }

    /**
     * Creates an opaque color integer value from [red], [green], [blue] channels.
     *
     * Channels outside `0`-`255` are cut down to their lowest 8 bits.
     */
    @JvmStatic
    fun rgb(red: Int, green: Int, blue: Int): Int = argb(255, red, green, blue)

    /**
     * Replaces the alpha channel of [color] with [alpha], from `0`-`255`.
     */
    @JvmStatic
    fun withAlpha(color: Int, alpha: Int): Int {
        //? if >= 1.21 {
        /*return ARGB.color(alpha and 0xFF, color)
        *///?} else {
        return ((alpha and 0xFF) shl 24) or (color and 0xFFFFFF)
        //?}
    }

    /**
     * Replaces the alpha channel of [color] with [alpha], from `0`-`1f`.
     *
     * Throws if [alpha] is outside `0`-`1f`.
     */
    @JvmStatic
    fun withAlpha(color: Int, alpha: Float): Int = withAlpha(color, channel(alpha, "Alpha"))

    /**
     * Makes [color] fully opaque.
     */
    @JvmStatic
    fun opaque(color: Int): Int {
        //? if >= 1.21 {
        /*return ARGB.opaque(color)
        *///?} else {
        return color or OPAQUE
        //?}
    }

    /**
     * Multiplies [first] and [second] channel by channel, alpha included.
     */
    @JvmStatic
    fun multiply(first: Int, second: Int): Int = ARGB.multiply(first, second)

    /**
     * Scales the red, green and blue channels of [color] by [factor], keeping alpha.
     *
     * A [factor] of `1f` changes nothing. Channels are kept between `0`-`255`.
     */
    @JvmStatic
    fun scale(color: Int, factor: Float): Int {
        //? if >= 1.21.2 {
        /*return ARGB.scaleRGB(color, factor)
        *///?} else {
        return argb(
            alpha(color),
            (red(color) * factor).toInt().coerceIn(0, 255),
            (green(color) * factor).toInt().coerceIn(0, 255),
            (blue(color) * factor).toInt().coerceIn(0, 255)
        )
        //?}
    }

    /**
     * Averages [first] and [second] channel by channel, alpha included.
     */
    @JvmStatic
    fun average(first: Int, second: Int): Int {
        //? if >= 1.21 {
        /*return ARGB.average(first, second)
        *///?} else {
        return argb(
            (alpha(first) + alpha(second)) / 2,
            (red(first) + red(second)) / 2,
            (green(first) + green(second)) / 2,
            (blue(first) + blue(second)) / 2
        )
        //?}
    }

    /**
     * Interpolates between [start] and [end] channel by channel, alpha included.
     *
     * [delta] is how far to go from [start] to [end], from `0`-`1f`.
     */
    @JvmStatic
    fun lerp(delta: Float, start: Int, end: Int): Int = ARGB./*? if >= 1.21.11 {*//*srgbLerp*//*?} else {*/lerp/*?}*/(delta, start, end)

    /**
     * Draws [source] over [destination], taking both alphas into account.
     */
    @JvmStatic
    fun blend(destination: Int, source: Int): Int {
        //? if >= 1.21.11 {
        /*return ARGB.alphaBlend(destination, source)
        *///?} else {
        val sourceAlpha = alpha(source)
        if (sourceAlpha == 255) return source
        if (sourceAlpha == 0) return destination

        val resultAlpha = sourceAlpha + alpha(destination) * (255 - sourceAlpha) / 255
        return argb(
            resultAlpha,
            blendChannel(resultAlpha, sourceAlpha, red(destination), red(source)),
            blendChannel(resultAlpha, sourceAlpha, green(destination), green(source)),
            blendChannel(resultAlpha, sourceAlpha, blue(destination), blue(source))
        )
        //?}
    }

    /**
     * Converts [color] to greyscale, keeping alpha.
     */
    @JvmStatic
    fun greyscale(color: Int): Int {
        val gray = (red(color) * 0.3f + green(color) * 0.59f + blue(color) * 0.11f).toInt()
        return argb(alpha(color), gray, gray, gray)
    }

    /**
     * Sets the HSB brightness of [color] to [brightness], from `0`-`1f`, keeping hue, saturation and alpha.
     */
    @JvmStatic
    fun withBrightness(color: Int, brightness: Float): Int {
        val hsb = Color.RGBtoHSB(red(color), green(color), blue(color), null)
        return withAlpha(Color.HSBtoRGB(hsb[0], hsb[1], brightness.coerceIn(0f, 1f)), alpha(color))
    }

    private fun channel(value: Float, name: String): Int {
        require(value in 0f..1f) { "Color parameter outside of expected range: $name" }
        return (value * 255 + 0.5).toInt()
    }

    private fun blendChannel(resultAlpha: Int, sourceAlpha: Int, destination: Int, source: Int): Int {
        return (source * sourceAlpha + destination * (resultAlpha - sourceAlpha)) / resultAlpha
    }

    private fun hexDigit(c: Char): Int {
        return when (c) {
            in '0'..'9' -> c - '0'
            in 'a'..'f' -> c - 'a' + 10
            in 'A'..'F' -> c - 'A' + 10
            else -> -1
        }
    }
}