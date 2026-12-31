package net.justmili.vnt.core.network

import io.netty.handler.codec.DecoderException
import it.unimi.dsi.fastutil.ints.Int2IntOpenHashMap
import it.unimi.dsi.fastutil.ints.IntArrayList
import net.justmili.mcl.v1.common.network.ModdedPayload
import net.justmili.mcl.v1.common.network.util.NetUtil
import net.justmili.vnt.VeinAndTimber
import net.justmili.vnt.content.mechanics.logic.BreakEffectType
import net.minecraft.core.BlockPos
import net.minecraft.network.FriendlyByteBuf
import net.minecraft.resources.ResourceLocation

// Tells every client with the mod installed to play block break effects using client's config instead of server defaults.
// Broken blocks are carried all at once. Positions are sent as offsets from first, and states though a palette
@Suppress("ArrayInDataClass")
@JvmRecord
data class BreakEffectsPacket(val effectType: BreakEffectType, val stateIds: IntArray, val positions: LongArray) : ModdedPayload {

    override fun write(buf: FriendlyByteBuf) {
        buf.writeVarInt(effectType.ordinal)
        buf.writeVarInt(positions.size)
        if (positions.isEmpty()) return

        val palette = IntArrayList()
        val paletteIndexes = Int2IntOpenHashMap()
        paletteIndexes.defaultReturnValue(-1)
        val blockPaletteIndexes = IntArray(stateIds.size) { blockIndex ->
            var paletteIndex = paletteIndexes.get(stateIds[blockIndex])
            if (paletteIndex < 0) {
                paletteIndex = palette.size
                paletteIndexes.put(stateIds[blockIndex], paletteIndex)
                palette.add(stateIds[blockIndex])
            }
            paletteIndex
        }

        buf.writeVarInt(palette.size)
        for (paletteIndex in palette.indices) {
            buf.writeVarInt(palette.getInt(paletteIndex))
        }

        val first = positions[0]
        val firstX = BlockPos.getX(first)
        val firstY = BlockPos.getY(first)
        val firstZ = BlockPos.getZ(first)
        buf.writeLong(first)
        for (blockIndex in positions.indices) {
            buf.writeVarInt(zigZag(BlockPos.getX(positions[blockIndex]) - firstX))
            buf.writeVarInt(zigZag(BlockPos.getY(positions[blockIndex]) - firstY))
            buf.writeVarInt(zigZag(BlockPos.getZ(positions[blockIndex]) - firstZ))
            buf.writeVarInt(blockPaletteIndexes[blockIndex])
        }
    }

    /*? if >= 1.20.5 {*//*override fun type() = CHANNEL.type*//*?}*/

    override fun id(): ResourceLocation = CHANNEL.id

    companion object {
        @JvmField val CHANNEL = NetUtil.Channel(VeinAndTimber.asId("block_break_effects")) { read(it) }

        private fun read(buf: FriendlyByteBuf): BreakEffectsPacket {
            val effectType = buf.readVarInt().let { BreakEffectType.entries.getOrNull(it) ?: throw DecoderException("Invalid break effect type $it") }
            val count = buf.readVarInt()
            // Throw if block count is larger than what's left to read
            if (count < 0 || count > buf.readableBytes()) throw DecoderException("Invalid block count $count")

            val positions = LongArray(count)
            val stateIds = IntArray(count)
            if (count == 0) return BreakEffectsPacket(effectType, stateIds, positions)

            val paletteSize = buf.readVarInt()
            if (paletteSize !in 1..count) throw DecoderException("Invalid palette size $paletteSize")
            val palette = IntArray(paletteSize) { buf.readVarInt() }

            val first = buf.readLong()
            val firstX = BlockPos.getX(first)
            val firstY = BlockPos.getY(first)
            val firstZ = BlockPos.getZ(first)
            for (blockIndex in 0 until count) {
                val xOffset = unZigZag(buf.readVarInt())
                val yOffset = unZigZag(buf.readVarInt())
                val zOffset = unZigZag(buf.readVarInt())
                positions[blockIndex] = BlockPos.asLong(firstX + xOffset, firstY + yOffset, firstZ + zOffset)
                stateIds[blockIndex] = palette[buf.readVarInt()]
            }
            return BreakEffectsPacket(effectType, stateIds, positions)
        }

        // Folds negative numbers into small positive ones, so offsets towards either side only take a byte
        private fun zigZag(value: Int) = (value shl 1) xor (value shr 31)

        private fun unZigZag(value: Int) = (value ushr 1) xor -(value and 1)
    }
}