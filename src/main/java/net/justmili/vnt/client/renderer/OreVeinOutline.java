package net.justmili.vnt.client.renderer;

import net.fabricmc.fabric.api.tag.convention.v2.ConventionalBlockTags;
import net.justmili.mcl.v1.client.rendering.util.BlockGroupOutlineRenderer;
import net.justmili.mcl.v1.client.util.GameUtil;
import net.justmili.mcl.v1.common.resources.util.TagUtil;
import net.justmili.vnt.content.mechanics.logic.Veinminer;
import net.justmili.vnt.core.util.client.OutlineRGB;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import java.util.function.Predicate;

public class OreVeinOutline {
    private static Predicate<BlockState> oreMatch = state -> false;
    private static final BlockGroupOutlineRenderer RENDERER = new BlockGroupOutlineRenderer(state -> oreMatch.test(state), Veinminer.RADIUS, Veinminer.SIZE, true);
    private static Block blockCache;

    // Get the outline renderer for the whole ore vein when the player looks at an ore with a pickaxe in hand, otherwise null
    public static BlockGroupOutlineRenderer getRenderer(BlockPos pos) {
        var player = GameUtil.getPlayer();
        var level = GameUtil.getLevel();
        if (player == null || level == null) return null;

        var state = level.getBlockState(pos);
        if (!Veinminer.canSeeVein(player, state)) return null;

        if (state.getBlock() != blockCache) {
            blockCache = state.getBlock();
            oreMatch = TagUtil.hasSimilarBlockTags(state, ConventionalBlockTags.ORES);
        }

        var color = OutlineRGB.get(Veinminer.requireShift(player));
        return RENDERER.setColor(color.a(), color.r(), color.g(), color.b());
    }
}