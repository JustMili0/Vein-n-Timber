package net.justmili.vnt.content.mechanics.logic.client;

import net.justmili.mcl.v1.client.rendering.util.BlockGroupOutlineRenderer;
import net.justmili.mcl.v1.client.util.GameUtil;
import net.justmili.mcl.v1.common.search.SearchAlgorithms;
import net.justmili.mcl.v1.common.util.Maths;
import net.justmili.vnt.config.Config;
import net.justmili.vnt.content.mechanics.logic.Timber;
import net.justmili.vnt.core.util.TreeUtil;
import net.justmili.vnt.core.util.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import java.util.function.Predicate;

public class TimberOutline {
    private static Predicate<BlockState> logMatch = state -> false;
    private static final BlockGroupOutlineRenderer RENDERER = new BlockGroupOutlineRenderer(state -> logMatch.test(state), Timber.TRUNK_RADIUS, Timber.TRUNK_SIZE, true);
    private static Block blockCache;
    private static BlockPos originCache;
    private static long tickBucketCache;
    private static boolean treeCache;

    // Run after config reload
    public static void refresh() {
        RENDERER.setBounds(Timber.TRUNK_RADIUS, Timber.TRUNK_SIZE);
    }

    // Get the outline renderer for the whole tree trunk when the player looks at a log with an axe in hand, otherwise null
    public static BlockGroupOutlineRenderer getRenderer(BlockPos pos) {
        var player = GameUtil.getPlayer();
        var level = GameUtil.getLevel();
        if (player == null || level == null) return null;

        var state = level.getBlockState(pos);
        if (!Timber.isTrunkVisible(player, state) || !Util.isShiftRequired(player, Config.shiftToTimber)) return null;

        if (state.getBlock() != blockCache) {
            blockCache = state.getBlock();
            logMatch = TreeUtil.isSameLogKind(state);
        }
        if (!isTree(level, pos, state)) return null;

        return RENDERER.setColor(Config.outlineColor.getAlpha(), Config.outlineColor.getRed(), Config.outlineColor.getGreen(), Config.outlineColor.getBlue());
    }

    private static boolean isTree(Level level, BlockPos origin, BlockState state) {
        long tickBucket = Maths.floorDiv(level.getGameTime(), 10);
        if (!origin.equals(originCache) || tickBucket != tickBucketCache) {
            originCache = origin.immutable();
            tickBucketCache = tickBucket;
            treeCache = TreeUtil.isTree(level, origin, SearchAlgorithms.BREADTH_FIRST_SEARCH.search(level, origin, logMatch, Timber.TRUNK_RADIUS, Timber.TRUNK_SIZE), TreeUtil.isSpecialTrunk(state));
        }
        return treeCache;
    }
}