package net.justmili.mcl.v1.common.network.util

import net.fabricmc.api.EnvType
import net.fabricmc.api.Environment
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking
import net.justmili.mcl.v1.common.network.ModdedPayload
import net.justmili.mcl.v1.common.world.util.TickUtil
import net.minecraft.network.FriendlyByteBuf
import net.minecraft.resources.ResourceLocation
import net.minecraft.server.MinecraftServer
import net.minecraft.server.level.ServerPlayer
import java.util.function.*
import java.util.function.Function
import kotlin.Boolean

//? if >= 1.20.5 {
/*import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.codec.StreamCodec
import net.minecraft.network.protocol.common.custom.CustomPacketPayload
*///?} else {
import io.netty.buffer.Unpooled
//?}

object NetUtil {

    @JvmStatic
    fun canSend(player: ServerPlayer, payload: ModdedPayload): Boolean {
        return ServerPlayNetworking.canSend(player, payload./*? if >= 1.20.5 {*//*type()*//*?} else {*/id()/*?}*/)
    }

    @JvmStatic
    fun send(player: ServerPlayer, payload: ModdedPayload) {
        ServerPlayNetworking.send(player, payload/*? if < 1.20.5 {*/.id(), buffer(payload)/*?}*/)
    }

    @JvmStatic
    fun trySend(player: ServerPlayer, payload: ModdedPayload): Boolean {
        if (!canSend(player, payload)) return false
        send(player, payload)
        return true
    }

    @JvmStatic
    fun trySendToAll(server: MinecraftServer, payload: ModdedPayload) {
        TickUtil.runNextServerTick(server) {
            for (player in server.playerList.players) {
                trySend(player, payload)
            }
        }
    }

    //? if < 1.20.5 {
    internal fun buffer(payload: ModdedPayload): FriendlyByteBuf {
        val buf = FriendlyByteBuf(Unpooled.buffer())
        payload.write(buf)
        return buf
    }
    //?}

    class Channel<T : ModdedPayload>(@JvmField val id: ResourceLocation, private val reader: Function<FriendlyByteBuf, T>) {
        //? if >= 1.20.5 {
        /*@JvmField val type = CustomPacketPayload.Type<T>(id)
        private val codec: StreamCodec<RegistryFriendlyByteBuf, T> = CustomPacketPayload.codec({ payload, buf -> payload.write(buf) }, { buf -> reader.apply(buf) })
        *///?}

        internal fun read(buf: FriendlyByteBuf): T = reader.apply(buf)

        fun initClientboundPayload() {
            /*? if >= 1.20.5 {*//*PayloadTypeRegistry.playS2C().register(type, codec)*//*?}*/
        }
    }

    @Environment(EnvType.CLIENT)
    object Client {

        @JvmStatic
        fun <T : ModdedPayload> initClientboundPlayReceiver(channel: Channel<T>, handler: Consumer<T>) {
            //? if >= 1.20.5 {
            /*ClientPlayNetworking.registerGlobalReceiver(channel.type) { payload, _ -> handler.accept(payload) }
            *///?} else {
            ClientPlayNetworking.registerGlobalReceiver(channel.id) { client, _, buf, _ ->
                val payload = channel.read(buf)
                client.execute { handler.accept(payload) }
            }
            //?}
        }
    }
}