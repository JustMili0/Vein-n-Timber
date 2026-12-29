package net.justmili.mcl.v1.common.resources.util

import net.minecraft.resources.ResourceLocation

object IdUtil {

    @JvmStatic
    fun asIdOf(modId: String, path: String) = /*? if >= 1.21.1 {*//*ResourceLocation.fromNamespaceAndPath*//*?} else {*/ResourceLocation/*?}*/(modId, path)
}