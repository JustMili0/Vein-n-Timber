package net.justmili.vnt.content.mechanics.logic;

import net.justmili.mcl.v1.common.search.SearchAlgorithms;
import net.justmili.vnt.config.*;
import net.justmili.vnt.core.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.state.BlockState;

public class Timber {
    public static int TRUNK_SIZE = Config.maxTrunkSize.get();
    public static int TRUNK_RADIUS = TRUNK_SIZE / 4;
    public static int LEAVES_SIZE = Config.maxLeavesSize.get();
    private static HolderSet<Item> tools = HolderSet.direct();

    // Run after config and tags reload
    public static void refresh() {
        TRUNK_SIZE = Config.maxTrunkSize.get();
        TRUNK_RADIUS = TRUNK_SIZE / 4;
        LEAVES_SIZE = Config.maxLeavesSize.get();
        tools = Config.timberTools.getHolderSet();
        TreeUtil.refresh();
    }

    public static boolean isTrunkVisible(Player player, BlockState state) {
        return Config.enableTimber.get() && !player.isCreative() && TreeUtil.isAllowedTrunk(state) && (Config.doNetherTreeTimber.get() || !TreeUtil.isSpecialTrunk(state)) && tools.contains(BuiltInRegistries.ITEM.wrapAsHolder(player.getMainHandItem().getItem()));
    }

    public static boolean isShiftRequired(Player player) {
        return Config.shiftToTimber.get() == player.isShiftKeyDown();
    }

    public static void chopDownTree(ServerLevel level, ServerPlayer player, BlockState oldState, BlockState newState, BlockPos pos, boolean wasDestroyed) {
        if (!wasDestroyed || !(isTrunkVisible(player, oldState) && isShiftRequired(player))) return;

        boolean nether = TreeUtil.isSpecialTrunk(oldState);
        var logs = SearchAlgorithms.BREADTH_FIRST_SEARCH.search(level, pos, TreeUtil.isSameLogKind(oldState), TRUNK_RADIUS, TRUNK_SIZE);
        if (!TreeUtil.isTree(level, pos, logs, nether)) return;
        var leaves = TreeUtil.getConnectedLeaves(level, pos, logs, LEAVES_SIZE, nether);

        var tool = player.getMainHandItem();
        boolean leavesDamageTool = Config.doLeavesDamageTool.get();
        var trunkDropPlace = Config.trunkDropSpot.get();
        var leavesDropPlace = Config.leavesDropSpot.get();
        if (!Config.doLeafDrops.get()
            && (leavesDropPlace == DropPlacements.PLAYER_POS
            || leavesDropPlace == DropPlacements.PLAYER_INV)
        ) {
            leavesDropPlace = DropPlacements.WHERE_BROKEN;
        }

        // Chop tree and play effects
        var trunkEffects = new BreakEffectsBatch(BreakEffectType.TRUNK, logs.size());
        for (var log : logs) {
            if (!level.mayInteract(player, log)) continue;
            if (!BlockBreaking.canAfford(tool)) break; // Stop if tool durability is <= 1
            BlockBreaking.destroy(level, player, tool, level.getBlockState(log), newState, pos, log, trunkDropPlace, trunkEffects, true);
        }
        BlockBreaking.playEffects(level, trunkEffects);
        if (Config.doLeafBreaking.get()) {
            var leavesEffects = new BreakEffectsBatch(BreakEffectType.LEAVES, leaves.size());
            for (var leaf : leaves) {
                if (!level.mayInteract(player, leaf)) continue;
                if (!BlockBreaking.canAfford(tool) && leavesDamageTool) break; // Stop if tool durability is <= 1
                BlockBreaking.destroy(level, player, tool, level.getBlockState(leaf), newState, pos, leaf, leavesDropPlace, leavesEffects, leavesDamageTool);
            }
            BlockBreaking.playEffects(level, leavesEffects);
        }
    }
}