package net.justmili.vnt.content.mechanics.logic;

import net.justmili.mcl.v1.common.resources.util.TagUtil;
import net.justmili.mcl.v1.common.search.SearchAlgorithms;
import net.justmili.vnt.config.BreakEffectType;
import net.justmili.vnt.config.Config;
import net.justmili.vnt.core.util.BlockBreaking;
import net.justmili.vnt.core.util.BreakEffectsBatch;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;

import net.fabricmc.fabric.api.tag.convention./*? if < 1.21.1 {*/v1/*?} else {*//*v2*//*?}*/.ConventionalBlockTags;

public class Veinminer {
    public static final int SIZE = Config.maxVeinSize.get();
    public static final int RADIUS = (int) (SIZE * 1.5f);

    public static boolean canSeeVein(Player player, BlockState state) {
        return !player.isCreative() && state.is(ConventionalBlockTags.ORES) && player.getMainHandItem().isCorrectToolForDrops(state);
    }

    public static boolean requireShift(Player player) {
        return Config.shiftToVeinmine.get() == player.isShiftKeyDown();
    }

    public static void mineOreVein(ServerLevel level, ServerPlayer player, BlockState oldState, BlockState newState, BlockPos pos, boolean wasDestroyed) {
        if (!wasDestroyed || !(canSeeVein(player, oldState) && requireShift(player))) return;

        // Mine ore vein and play effects
        var tool = player.getMainHandItem();
        var ores = SearchAlgorithms.BREADTH_FIRST_SEARCH.search(level, pos, TagUtil.hasSimilarBlockTags(oldState, ConventionalBlockTags.ORES), RADIUS, SIZE);
        var effects = new BreakEffectsBatch(BreakEffectType.VEIN, ores.size());
        for (var ore : ores) {
            if (!level.mayInteract(player, ore)) continue;
            if (!BlockBreaking.canAfford(tool)) break; // Stop if tool durability is <= 1
            BlockBreaking.destroy(level, player, tool, level.getBlockState(ore), pos, ore, Config.veinDropSpot.get(), effects, true);
        }
        BlockBreaking.playEffects(level, effects);
    }
}