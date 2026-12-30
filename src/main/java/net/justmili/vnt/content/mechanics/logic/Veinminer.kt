package net.justmili.vnt.content.mechanics.logic

import net.justmili.mcl.v1.common.resources.util.TagUtil
import net.justmili.mcl.v1.common.search.SearchAlgorithms
import net.justmili.vnt.config.Config
import net.justmili.vnt.core.util.Util
import net.justmili.vnt.core.util.Util.contains
import net.minecraft.core.BlockPos
import net.minecraft.core.HolderSet
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.Item
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.state.BlockState
import java.util.function.Predicate

import net.fabricmc.fabric.api.tag.convention./*? if < 1.21.1 {*/v1/*?} else {*//*v2*//*?}*/.ConventionalBlockTags

object Veinminer {
    @JvmField var SIZE = Config.maxVeinSize.get()
    @JvmField var RADIUS = (SIZE * 1.5f).toInt()
    private var blocks: HolderSet<Block> = HolderSet.direct()
    private var tools: HolderSet<Item> = HolderSet.direct()

    // Run after config and tags reload
    fun refresh() {
        SIZE = Config.maxVeinSize.get()
        RADIUS = (SIZE * 1.5f).toInt()
        blocks = Config.veinminerBlocks.getHolderSet()
        tools = Config.veinminerTools.getHolderSet()
    }

    private fun isAllowedBlock(state: BlockState) = state in blocks

    // Blocks that belong to the same vein as origin, which are the configured blocks similar to it
    @JvmStatic
    fun isInSameVeinAs(origin: BlockState): Predicate<BlockState> {
        val similar = TagUtil.hasSimilarBlockTags(origin, ConventionalBlockTags.ORES)
        return Predicate { isAllowedBlock(it) && similar.test(it) }
    }

    @JvmStatic
    fun isVeinVisible(player: Player, state: BlockState): Boolean {
        val tool = player.mainHandItem
        return Config.enableVeinminer.get() && !player.isCreative && isAllowedBlock(state) && tool.item in tools && tool.isCorrectToolForDrops(state)
    }

    fun mineOreVein(level: ServerLevel, player: ServerPlayer, oldState: BlockState, newState: BlockState, pos: BlockPos, wasDestroyed: Boolean) {
        if (!wasDestroyed || !(isVeinVisible(player, oldState) && Util.isShiftRequired(player, Config.shiftToVeinmine))) return

        // Mine ore vein and play effects
        val ores = SearchAlgorithms.BREADTH_FIRST_SEARCH.search(level, pos, isInSameVeinAs(oldState), RADIUS, SIZE)
        Util.destroyAll(level, player, player.mainHandItem, newState, pos, ores, BreakEffectType.VEIN, Config.veinDropSpot.get())
    }
}