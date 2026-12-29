package net.justmili.mcl.v1.common.world.util

import net.minecraft.core.BlockPos
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.ServerPlayer
import net.minecraft.stats.Stats
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.gameevent.GameEvent
import java.util.function.Consumer

object LevelUtil {

    @JvmStatic
    @JvmOverloads
    fun ServerLevel.breakBlock(player: ServerPlayer? = null, tool: ItemStack = ItemStack.EMPTY, state: BlockState, nextState: BlockState = state.fluidState.createLegacyBlock(), pos: BlockPos, drops: Consumer<List<ItemStack>>? = null,
                               updateFlags: Int = Block.UPDATE_ALL, requireCorrectTool: Boolean = false, destroyUnbreakable: Boolean = false, damageTool: Boolean = true, breakEffects: Boolean = true, experience: Boolean = true): Boolean {
        // Check states and tool stuff
        if (state.isAir || (!destroyUnbreakable && state.getDestroySpeed(this, pos) < 0)) return false
        if (requireCorrectTool && state.requiresCorrectToolForDrops() && !tool.isCorrectToolForDrops(state)) return false

        // Set block and award stats
        val blockEntity = this.getBlockEntity(pos)
        this.setBlock(pos, if (nextState.isAir || !nextState.fluidState.isEmpty) state.fluidState.createLegacyBlock() else nextState, updateFlags)
        if (player != null) {
            if (damageTool) tool.mineBlock(this, state, pos, player) else player.awardStat(Stats.ITEM_USED.get(tool.item))
            player.awardStat(Stats.BLOCK_MINED.get(state.block))
        }
        this.gameEvent(GameEvent.BLOCK_DESTROY, pos, GameEvent.Context.of(player, state))

        // Drop resources, exp, sounds, particles
        if (drops == null) {
            Block.dropResources(state, this, pos, blockEntity, player, tool)
        } else {
            drops.accept(Block.getDrops(state, this, pos, blockEntity, player, tool))
        }
        state.spawnAfterBreak(this, pos, tool, experience/*? if >= 26.4 {*//*, player*//*?}*/)
        if (breakEffects) this.levelEvent(2001, pos, Block.getId(state))

        return true
    }
}