package net.justmili.mcl.v1.common.resources.util

import net.minecraft.resources.ResourceLocation

/**
 * Shorthand helpers for resource ids.
 */
@Suppress("UNUSED")
object IdUtil {

    /**
     * Creates an id from a namespace and a path.
     */
    @JvmStatic
    fun asIdOf(modId: String, path: String) = /*? if >= 1.21.1 {*//*ResourceLocation.fromNamespaceAndPath*//*?} else {*/ResourceLocation/*?}*/(modId, path)
}