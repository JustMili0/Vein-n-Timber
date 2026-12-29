package net.justmili.vnt.core.util;

import net.justmili.mcl.v1.common.search.SearchAlgorithms;
import net.justmili.vnt.config.Config;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

/*? if >= 26.2 {*//*import net.minecraft.tags.BlockItemTags;*//*?}*/

public class TreeUtil {
    private static HolderSet<Block> trunkBlocks = HolderSet.direct();
    private static HolderSet<Block> regularLeafBlocks = HolderSet.direct();
    private static HolderSet<Block> specialLeafBlocks = HolderSet.direct();

    // Run after config and tags reload
    public static void refresh() {
        trunkBlocks = Config.timberTrunkBlocks.getHolderSet();
        regularLeafBlocks = Config.timberRegularLeafBlocks.getHolderSet();
        specialLeafBlocks = Config.timberSpecialLeafBlocks.getHolderSet();
    }

    public static boolean isTree(Level level, BlockPos origin, List<BlockPos> logs, boolean special) {
        if (isNaturalLeafConnected(level, origin, special)) return true;
        // Go from the furthest first since leaves are likely to be far away from origin
        for (int logIndex = logs.size() - 1; logIndex >= 0; logIndex--) {
            if (isNaturalLeafConnected(level, logs.get(logIndex), special)) return true;
        }
        return false;
    }

    public static boolean isAllowedTrunk(BlockState state) {
        return trunkBlocks.contains(BuiltInRegistries.BLOCK.wrapAsHolder(state.getBlock()));
    }

    public static boolean isSpecialTrunk(BlockState state) {
        return state.is(/*? if < 26.2 {*/BlockTags.CRIMSON_STEMS/*?} else {*//*BlockItemTags.CRIMSON_STEMS.block()*//*?}*/) || state.is(/*? if < 26.2 {*/BlockTags.WARPED_STEMS/*?} else {*//*BlockItemTags.WARPED_STEMS.block()*//*?}*/);
    }

    // Matches logs of the same kind as log, so special and regular trees don't mix when touching
    public static Predicate<BlockState> isSameLogKind(BlockState log) {
        boolean special = isSpecialTrunk(log);
        return state -> isAllowedTrunk(state) && isSpecialTrunk(state) == special;
    }

    public static List<BlockPos> getConnectedLeaves(Level level, BlockPos origin, List<BlockPos> logs, int maxSize, boolean special) {
        var origins = new ArrayList<>(logs);
        origins.add(origin);
        return SearchAlgorithms.SPREAD_SEARCH.biSearch(level, origins, (from, to) -> canSpread(from, to, special), maxSize);
    }

    public static boolean canSpread(BlockState from, BlockState to, boolean special) {
        if (!isNaturalLeaf(to, special)) return false;
        if (!from.hasProperty(LeavesBlock.DISTANCE) || !to.hasProperty(LeavesBlock.DISTANCE)) return true;
        return to.getValue(LeavesBlock.DISTANCE) > from.getValue(LeavesBlock.DISTANCE);
    }

    public static boolean isNaturalLeafConnected(Level level, BlockPos center, boolean special) {
        for (var pos : BlockPos.betweenClosed(center.offset(-1, -1, -1), center.offset(1, 1, 1))) {
            var state = level.getBlockState(pos);
            if (isNaturalLeaf(state, special)) return true;
        }
        return false;
    }

    // Nether trees grow wart blocks instead of leaves
    public static boolean isNaturalLeaf(BlockState state, boolean special) {
        if (special) return specialLeafBlocks.contains(BuiltInRegistries.BLOCK.wrapAsHolder(state.getBlock()));
        return regularLeafBlocks.contains(BuiltInRegistries.BLOCK.wrapAsHolder(state.getBlock())) && state.hasProperty(LeavesBlock.PERSISTENT) && !state.getValue(LeavesBlock.PERSISTENT);
    }
}