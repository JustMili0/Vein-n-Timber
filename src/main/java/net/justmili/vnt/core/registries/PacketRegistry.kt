package net.justmili.vnt.core.registries

import net.justmili.vnt.core.network.BreakEffectsPacket

object PacketRegistry {

    fun init() {
        BreakEffectsPacket.CHANNEL.initClientboundPayload()
    }
}