package net.justmili.mcl.v1.common.datafixer.codec

import com.mojang.serialization.Codec
import net.justmili.mcl.v1.common.util.Colors
import java.awt.Color

object ColorCodec {
    @JvmField val ARGB_HEX: Codec<Color> = ofHex(true)

    @JvmStatic
    fun ofHex(hasAlpha: Boolean): Codec<Color> {
        return Codec.STRING.xmap({ text -> Colors.hexToColor(text, hasAlpha) }, { color -> Colors.colorToHex(color, hasAlpha) })
    }
}