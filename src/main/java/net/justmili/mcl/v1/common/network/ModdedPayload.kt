package net.justmili.mcl.v1.common.network

import net.minecraft.network.FriendlyByteBuf
import net.minecraft.resources.ResourceLocation

/*? if >= 1.20.5 {*//*import net.minecraft.network.protocol.common.custom.CustomPacketPayload*//*?}*/

/**
 * Any-version packet payload. Extends `CustomPacketPayload` since 1.20.5.
 */
interface ModdedPayload/*? if >= 1.20.5 {*/ /*: CustomPacketPayload*//*?}*/ {
    fun id(): ResourceLocation
    fun write(buf: FriendlyByteBuf)
}