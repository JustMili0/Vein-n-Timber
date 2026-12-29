package net.justmili.mcl.v1.common.resources.util

import net.minecraft.resources.Identifier

object IdUtil {

    @JvmStatic
    fun asIdOf(modId: String, path: String) = /*? if >= 1.21.1 {*/Identifier.fromNamespaceAndPath/*?} else {*//*Identifier*//*?}*/(modId, path)
}