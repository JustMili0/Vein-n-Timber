package net.justmili.mcl.v1.common.configlib.options

import net.justmili.mcl.v1.common.datafixer.codec.EnumCodec
import java.awt.Color

interface OptionBounds<O> {
    fun clamp(value: O): O = value
    fun info(): String
    fun info(value: O): String? = null
}

object BooleanBounds : OptionBounds<Boolean> {
    override fun info() = "Allowed values: true, false"
}

class EnumBounds<E : Enum<E>>(private val enum: Class<E>) : OptionBounds<E> {
    override fun info() = "Allowed values: " + EnumCodec.names(enum)
    override fun info(value: E) = "other=" + enum.enumConstants.filter { it != value }.joinToString(", ", "[", "]") { EnumCodec.nameOf(it) }
}

object ArgbBounds : OptionBounds<Color> {
    override fun info() = "Format: AARRGGBB"
    override fun info(value: Color) = "argb=[${value.alpha}, ${value.red}, ${value.green}, ${value.blue}]"
}

class UniqueBounds<E> : OptionBounds<List<E>> {
    override fun info() = "Entry duplicates aren't kept"
}