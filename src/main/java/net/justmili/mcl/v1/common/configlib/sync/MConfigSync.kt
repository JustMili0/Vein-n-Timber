package net.justmili.mcl.v1.common.configlib.sync

import com.google.gson.JsonParseException
import com.google.gson.JsonParser
import com.mojang.serialization.JsonOps
import io.netty.buffer.ByteBufUtil
import net.fabricmc.api.EnvType
import net.fabricmc.api.Environment
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents
import net.justmili.mcl.v1.client.util.GameUtil
import net.justmili.mcl.v1.common.configlib.MConfigLogger
import net.justmili.mcl.v1.common.configlib.codecs.ConfigCodec
import net.justmili.mcl.v1.common.configlib.items.CategoryItem
import net.justmili.mcl.v1.common.events.MConfigEvents
import net.justmili.mcl.v1.common.network.util.NetUtil
import net.minecraft.resources.ResourceLocation
import net.minecraft.server.MinecraftServer
import java.util.concurrent.CopyOnWriteArrayList

import net.minecraft.network.protocol./*? if >= 1.20.5 {*//*common*//*?} else {*/game/*?}*/.ClientboundCustomPayloadPacket

class MConfigSync(val id: ResourceLocation, private val root: CategoryItem, private val lock: Any) {
    private var sent: String? = null

    init {
        SYNCS.add(this)
    }

    fun apply(json: String) {
        val tree = try {
            JsonParser.parseString(json)
        } catch (e: JsonParseException) {
            return MConfigLogger.syncFail(id, e.message)
        }
        ConfigCodec.of(root, true).parse(JsonOps.INSTANCE, tree).error().ifPresent { MConfigLogger.syncFail(id, it.message()) }
    }

    // Goes back to the client's own values
    fun clear() = root.getChildren().forEach { it.clearSynced() }

    // Sends the current values of the config to everyone online
    fun sendToAll(server: MinecraftServer?) {
        if (server == null) return
        val json = synchronized(lock) { encode()?.takeIf { it != sent }?.also { sent = it } } ?: return
        val packet = packetOf(json) ?: return

        NetUtil.trySendToAll(server, packet)
    }

    private fun encode(): String? = synchronized(lock) {
        ConfigCodec.of(root).encodeStart(JsonOps.INSTANCE, root).resultOrPartial { MConfigLogger.syncFail(id, it) }.map { it.toString() }.orElse(null)
    }

    private fun packetOf(json: String): ConfigSyncPacket? {
        if (ByteBufUtil.utf8Bytes(json) <= ClientboundCustomPayloadPacket.MAX_PAYLOAD_SIZE) return ConfigSyncPacket(id, json)
        MConfigLogger.syncFail(id, "Over byte limit")
        return null
    }

    companion object {
        private val SYNCS = CopyOnWriteArrayList<MConfigSync>()

        @JvmStatic
        fun initClientbound() {
            ConfigSyncPacket.CHANNEL.initClientboundPayload()

            // Everything is sent when the client can receive it, anything after is sent on reload
            ServerPlayConnectionEvents.JOIN.register { handler, _, _ ->
                val player = handler.player
                for (sync in SYNCS) {
                    val packet = sync.encode()?.let { sync.packetOf(it) } ?: continue
                    NetUtil.trySend(player, packet)
                }
            }
        }

        @JvmStatic
        @Environment(EnvType.CLIENT)
        fun initClientboundReceiver() {
            NetUtil.Client.initClientboundPlayReceiver(ConfigSyncPacket.CHANNEL) { (id, content) ->

                // Singleplayer host already has server's values. They are the server
                if (GameUtil.CLIENT.hasSingleplayerServer()) return@initClientboundPlayReceiver
                val sync = SYNCS.firstOrNull { it.id == id } ?: return@initClientboundPlayReceiver
                sync.apply(content)
                MConfigEvents.SYNC_RECEIVED.invoker().onReceived(sync)
            }
            ClientPlayConnectionEvents.DISCONNECT.register { _, _ -> SYNCS.forEach { it.clear() } }
        }
    }
}