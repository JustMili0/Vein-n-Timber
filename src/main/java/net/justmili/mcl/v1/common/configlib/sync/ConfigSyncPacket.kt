package net.justmili.mcl.v1.common.configlib.sync

import net.justmili.mcl.CoreLibs
import net.justmili.mcl.v1.common.network.ModdedPayload
import net.justmili.mcl.v1.common.network.util.NetUtil
import net.minecraft.network.FriendlyByteBuf
import net.minecraft.resources.Identifier

//? if >= 1.20.5 {
import net.minecraft.network.protocol.common.ClientboundCustomPayloadPacket
import net.minecraft.network.protocol.common.custom.CustomPacketPayload
//?} else {
/*import net.minecraft.network.protocol.game.ClientboundCustomPayloadPacket
*///?}

data class ConfigSyncPacket(val id: Identifier, val content: String) : ModdedPayload {

    //? if >= 1.20.5 {
    override fun type(): CustomPacketPayload.Type<ConfigSyncPacket> = CHANNEL.type
    //?}

    override fun id(): Identifier = CHANNEL.id

    override fun write(buf: FriendlyByteBuf) {
        buf.writeIdentifier(id)
        buf.writeUtf(content, ClientboundCustomPayloadPacket.MAX_PAYLOAD_SIZE)
    }

    companion object {

        @JvmField val CHANNEL = NetUtil.Channel(CoreLibs.asId("config_sync")) {
            ConfigSyncPacket(it.readIdentifier(), it.readUtf(ClientboundCustomPayloadPacket.MAX_PAYLOAD_SIZE))
        }
    }
}