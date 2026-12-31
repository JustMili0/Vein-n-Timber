package net.justmili.vnt.content.mechanics.logic.client;

import net.justmili.mcl.v1.client.rendering.util.BlockGroupOutlineRenderer;
import net.justmili.mcl.v1.client.util.GameUtil;
import net.justmili.vnt.config.Config;
import net.justmili.vnt.content.mechanics.logic.Veinminer;
import net.justmili.vnt.core.util.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import java.util.function.Predicate;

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
        if (!Veinminer.isVeinVisible(player, state) || !Util.isShiftRequired(player, Config.shiftToVeinmine)) return null;

        if (state.getBlock() != blockCache) {
            blockCache = state.getBlock();
            oreMatch = Veinminer.isInSameVeinAs(state);
        }

        return RENDERER.setColor(Config.outlineColor.getAlpha(), Config.outlineColor.getRed(), Config.outlineColor.getGreen(), Config.outlineColor.getBlue());
    }
}