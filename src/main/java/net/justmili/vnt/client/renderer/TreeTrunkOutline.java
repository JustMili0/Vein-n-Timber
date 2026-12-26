package net.justmili.vnt.client.renderer;

import net.justmili.mcl.v1.client.rendering.util.BlockGroupOutlineRenderer;
import net.justmili.mcl.v1.client.util.GameUtil;
import net.justmili.mcl.v1.common.util.Maths;
import net.justmili.vnt.content.mechanics.logic.Timber;
import net.justmili.vnt.core.util.BlockBreaking;
import net.justmili.vnt.core.util.TreeUtil;
import net.justmili.vnt.core.util.client.OutlineRGB;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

public class TreeTrunkOutline {
    private static final BlockGroupOutlineRenderer RENDERER = new BlockGroupOutlineRenderer(TreeUtil::isLog, Timber.TRUNK_RADIUS, Timber.TRUNK_SIZE, true);
    private static BlockPos originCache;
    private static long tickBucketCache;
    private static boolean treeCache;

    // Get the outline renderer for the whole tree trunk when the player looks at a log with an axe in hand, otherwise null
    public static BlockGroupOutlineRenderer getRenderer(BlockPos pos) {
        var player = GameUtil.getPlayer();
        var level = GameUtil.getLevel();
        if (player == null || level == null) return null;

        var state = level.getBlockState(pos);
        if (!Timber.canSeeTree(player, state)) return null;
        if (!isTree(level, pos)) return null;

        var color = OutlineRGB.get(Timber.requireShift(player));
        return RENDERER.setColor(color.a(), color.r(), color.g(), color.b());
    }

    private static boolean isTree(Level level, BlockPos origin) {
        long tickBucket = Maths.floorDiv(level.getGameTime(), 10);
        if (!origin.equals(originCache) || tickBucket != tickBucketCache) {
            originCache = origin.immutable();
            tickBucketCache = tickBucket;
            treeCache = TreeUtil.isTree(level, origin, BlockBreaking.breadthFirstSearch(level, origin, TreeUtil::isLog, Timber.TRUNK_RADIUS, Timber.TRUNK_SIZE));
        }
        return treeCache;
    }
}