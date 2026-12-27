package net.justmili.vnt.content.mechanics.logic.client;

import net.justmili.mcl.v1.client.rendering.util.BlockGroupOutlineRenderer;
import net.justmili.mcl.v1.client.util.GameUtil;
import net.justmili.mcl.v1.common.resources.util.TagUtil;
import net.justmili.vnt.config.Config;
import net.justmili.vnt.content.mechanics.logic.Veinminer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import java.util.function.Predicate;

import net.fabricmc.fabric.api.tag.convention./*? if < 1.21.1 {*/v1/*?} else {*//*v2*//*?}*/.ConventionalBlockTags;

public class VeinminerOutline {
    private static Predicate<BlockState> oreMatch = state -> false;
    private static final BlockGroupOutlineRenderer RENDERER = new BlockGroupOutlineRenderer(state -> oreMatch.test(state), Veinminer.RADIUS, Veinminer.SIZE, true);
    private static Block blockCache;

    // Run after config reload
    public static void refresh() {
        RENDERER.setBounds(Veinminer.RADIUS, Veinminer.SIZE);
    }

    // Get the outline renderer for the whole ore vein when the player looks at an ore with a pickaxe in hand, otherwise null
    public static BlockGroupOutlineRenderer getRenderer(BlockPos pos) {
        var player = GameUtil.getPlayer();
        var level = GameUtil.getLevel();
        if (player == null || level == null) return null;

        var state = level.getBlockState(pos);
        if (!Veinminer.canSeeVein(player, state) || !Veinminer.requireShift(player)) return null;

        if (state.getBlock() != blockCache) {
            blockCache = state.getBlock();
            oreMatch = TagUtil.hasSimilarBlockTags(state, ConventionalBlockTags.ORES);
        }

        var color = Config.outlineColor.get().getRGBComponents(null);
        return RENDERER.setColor(color[3], color[0], color[1], color[2]);
    }
}