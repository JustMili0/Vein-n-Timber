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

    /**
     * Breaks block at [pos] with configurable loot table, experience, particles/sound effects, tool damage and correct tool requirement.
     *
     * @param player             player breaking the block. Use `null` for no one or to skips stats and tool wear
     * @param tool               tool used to break the block. Defaults to an empty stack
     * @param state              block to destroy
     * @param nextState          what [state] is replaced with after breaking. Defaults to the destroyed block's fluid or air
     * @param drops              what to do with the drops instead of just dropping them where the block was
     * @param updateFlags        neighbor update flags for placing [nextState], see [Block.UPDATE_ALL]
     * @param requireCorrectTool whether [tool] needs to be a correct tool for drops of the block
     * @param destroyUnbreakable whether to allow destroying unbreakable blocks
     * @param damageTool         whether to damage [tool]. Ignored without a [player]
     * @param breakEffects       whether to play the block's break sound and show break particles
     * @param experience         whether the block should drop experience if it can
     *
     * @return `true` if the block was broken
     */
    @JvmStatic
    @JvmOverloads
    fun ServerLevel.breakBlock(player: ServerPlayer? = null, tool: ItemStack = ItemStack.EMPTY, state: BlockState, nextState: BlockState = state.fluidState.createLegacyBlock(), pos: BlockPos, drops: Consumer<List<ItemStack>>? = null,
                               updateFlags: Int = Block.UPDATE_ALL, requireCorrectTool: Boolean = false, destroyUnbreakable: Boolean = false, damageTool: Boolean = true, breakEffects: Boolean = true, experience: Boolean = true): Boolean {
        // Check states and tool stuff
        if (state.isAir || (!destroyUnbreakable && state.getDestroySpeed(this, pos) < 0)) return false
        if (requireCorrectTool && state.requiresCorrectToolForDrops() && !tool.isCorrectToolForDrops(state)) return false

        // Set block and award stats
        this.setBlock(pos, nextState, updateFlags)
        if (player != null) {
            if (damageTool) tool.mineBlock(this, state, pos, player) else player.awardStat(Stats.ITEM_USED.get(tool.item))
            player.awardStat(Stats.BLOCK_MINED.get(state.block))
        }
        this.gameEvent(GameEvent.BLOCK_DESTROY, pos, GameEvent.Context.of(player, state))

        // Drop resources, exp, sounds, particles
        val blockEntity = this.getBlockEntity(pos)
        if (drops == null) {
            Block.dropResources(state, this, pos, blockEntity, player, tool)
        } else {
            drops.accept(Block.getDrops(state, this, pos, blockEntity, player, tool))
        }
        state.spawnAfterBreak(this, pos, tool, experience)
        if (breakEffects) this.levelEvent(2001, pos, Block.getId(state))

        return true
    }
}