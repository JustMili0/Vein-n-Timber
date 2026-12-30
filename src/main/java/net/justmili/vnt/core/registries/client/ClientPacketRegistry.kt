package net.justmili.vnt.core.registries.client

import net.fabricmc.api.EnvType
import net.fabricmc.api.Environment
import net.justmili.mcl.v1.client.util.GameUtil.level
import net.justmili.mcl.v1.common.network.util.NetUtil.Client.initClientboundPlayReceiver
import net.justmili.vnt.content.mechanics.logic.client.BreakEffectsPlayer
import net.justmili.vnt.core.network.BreakEffectsPacket

@Environment(EnvType.CLIENT)
object ClientPacketRegistry {

    fun init() {
        initClientboundPlayReceiver(BreakEffectsPacket.CHANNEL) { packet -> BreakEffectsPlayer.play(level, packet) }
    }
}