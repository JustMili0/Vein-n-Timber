package net.justmili.vnt.core.util

import it.unimi.dsi.fastutil.ints.IntArrayList
import it.unimi.dsi.fastutil.longs.LongArrayList
import net.justmili.vnt.content.mechanics.logic.BreakEffectType
import net.minecraft.core.BlockPos
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.state.BlockState

// Gets broken blocks all at once to send with one packet instead of multiple
class BreakEffectsBatch(private val effectType: BreakEffectType, expectedSize: Int) {
    private val positions = LongArrayList(expectedSize)
    private val stateIds = IntArrayList(expectedSize)

    fun add(pos: BlockPos, state: BlockState) {
        positions.add(pos.asLong())
        stateIds.add(Block.getId(state))
    }

    fun effectType() = effectType

    fun positions(): LongArray = positions.toLongArray()

    fun stateIds(): IntArray = stateIds.toIntArray()
}