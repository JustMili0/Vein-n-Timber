package net.justmili.vnt.content.mechanics.logic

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
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.LeavesBlock
import net.minecraft.world.level.block.state.BlockState
import java.util.function.Predicate

/*? if < 26.2 {*/import net.minecraft.tags.BlockTags/*?} else {*//*import net.minecraft.tags.BlockItemTags*//*?}*/

object Timber {
    @JvmField var TRUNK_SIZE = Config.maxTrunkSize.get()
    @JvmField var TRUNK_RADIUS = TRUNK_SIZE / 4
    @JvmField var LEAVES_SIZE = Config.maxLeavesSize.get()
    private var tools: HolderSet<Item> = HolderSet.direct()
    private var trunkBlocks: HolderSet<Block> = HolderSet.direct()
    private var regularLeafBlocks: HolderSet<Block> = HolderSet.direct()
    private var specialLeafBlocks: HolderSet<Block> = HolderSet.direct()

    // Run after config and tags reload
    fun refresh() {
        TRUNK_SIZE = Config.maxTrunkSize.get()
        TRUNK_RADIUS = TRUNK_SIZE / 4
        LEAVES_SIZE = Config.maxLeavesSize.get()
        tools = Config.timberTools.getHolderSet()
        trunkBlocks = Config.timberTrunkBlocks.getHolderSet()
        regularLeafBlocks = Config.timberRegularLeafBlocks.getHolderSet()
        specialLeafBlocks = Config.timberSpecialLeafBlocks.getHolderSet()
    }

    private fun isAllowedTrunk(state: BlockState) = state in trunkBlocks

    @JvmStatic
    fun isSpecialTrunk(state: BlockState) = state.`is`(/*? if < 26.2 {*/BlockTags.CRIMSON_STEMS/*?} else {*//*BlockItemTags.CRIMSON_STEMS.block()*//*?}*/) || state.`is`(/*? if < 26.2 {*/BlockTags.WARPED_STEMS/*?} else {*//*BlockItemTags.WARPED_STEMS.block()*//*?}*/)

    // Matches logs of the same kind as log, so special and regular trees don't mix when touching
    @JvmStatic
    fun isSameLogKind(log: BlockState) = Predicate<BlockState> { isAllowedTrunk(it) && isSpecialTrunk(it) == isSpecialTrunk(log) }

    @JvmStatic
    fun isTrunkVisible(player: Player, state: BlockState) = Config.enableTimber.get() && !player.isCreative && isAllowedTrunk(state) && (Config.doNetherTreeTimber.get() || !isSpecialTrunk(state)) && player.mainHandItem.item in tools

    @JvmStatic
    fun isTree(level: Level, origin: BlockPos, logs: List<BlockPos>, special: Boolean): Boolean {
        if (isNaturalLeafConnected(level, origin, special)) return true
        // Go from the furthest first since leaves are likely to be far away from origin
        return logs.asReversed().any { isNaturalLeafConnected(level, it, special) }
    }

    private fun getConnectedLeaves(level: Level, origin: BlockPos, logs: List<BlockPos>, maxSize: Int, special: Boolean): List<BlockPos> {
        val origins = ArrayList(logs)
        origins.add(origin)
        return SearchAlgorithms.SPREAD_SEARCH.biSearch(level, origins, { from, to -> canSpread(from, to, special) }, maxSize)
    }

    private fun canSpread(from: BlockState, to: BlockState, special: Boolean): Boolean {
        if (!isNaturalLeaf(to, special)) return false
        if (!from.hasProperty(LeavesBlock.DISTANCE) || !to.hasProperty(LeavesBlock.DISTANCE)) return true
        return to.getValue(LeavesBlock.DISTANCE) > from.getValue(LeavesBlock.DISTANCE)
    }

    private fun isNaturalLeafConnected(level: Level, center: BlockPos, special: Boolean) = BlockPos.betweenClosed(center.offset(-1, -1, -1), center.offset(1, 1, 1)).any { isNaturalLeaf(level.getBlockState(it), special) }

    // Nether trees grow wart blocks instead of leaves
    private fun isNaturalLeaf(state: BlockState, special: Boolean): Boolean {
        if (special) return state in specialLeafBlocks
        return state in regularLeafBlocks && state.hasProperty(LeavesBlock.PERSISTENT) && !state.getValue(LeavesBlock.PERSISTENT)
    }

    fun chopDownTree(level: ServerLevel, player: ServerPlayer, oldState: BlockState, newState: BlockState, pos: BlockPos, wasDestroyed: Boolean) {
        if (!wasDestroyed || !(isTrunkVisible(player, oldState) && Util.isShiftRequired(player, Config.shiftToTimber))) return

        val nether = isSpecialTrunk(oldState)
        val logs = SearchAlgorithms.BREADTH_FIRST_SEARCH.search(level, pos, isSameLogKind(oldState), TRUNK_RADIUS, TRUNK_SIZE)
        if (!isTree(level, pos, logs, nether)) return
        val leaves = getConnectedLeaves(level, pos, logs, LEAVES_SIZE, nether)

        var leavesDropPlace = Config.leavesDropSpot.get()
        if (!Config.doLeafDrops.get() && (leavesDropPlace == DropsSpot.PLAYER_POS || leavesDropPlace == DropsSpot.PLAYER_INV)) leavesDropPlace = DropsSpot.BLOCK_POS

        // Chop tree and play effects
        val tool = player.mainHandItem
        Util.destroyAll(level, player, tool, newState, pos, logs, BreakEffectType.TRUNK, Config.trunkDropSpot.get())
        if (Config.doLeafBreaking.get()) Util.destroyAll(level, player, tool, newState, pos, leaves, BreakEffectType.LEAVES, leavesDropPlace, Config.doLeavesDamageTool.get())
    }
}