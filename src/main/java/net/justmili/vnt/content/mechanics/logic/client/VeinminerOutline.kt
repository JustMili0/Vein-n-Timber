package net.justmili.vnt.content.mechanics.logic.client

import net.justmili.mcl.v1.client.rendering.util.BlockGroupOutlineRenderer
import net.justmili.mcl.v1.client.util.GameUtil
import net.justmili.vnt.config.Config
import net.justmili.vnt.content.mechanics.logic.Veinminer
import net.justmili.vnt.core.util.Util
import net.minecraft.core.BlockPos
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.state.BlockState
import java.util.function.Predicate

object VeinminerOutline {
    private var blockMatch = Predicate<BlockState> { false }
    private val RENDERER = BlockGroupOutlineRenderer({ blockMatch.test(it) }, Veinminer.RADIUS, Veinminer.SIZE, true)
    private var blockCache: Block? = null

    // Run after config reload
    fun refresh() {
        RENDERER.setBounds(Veinminer.RADIUS, Veinminer.SIZE)
    }

    // Get the outline renderer for the whole ore vein when the player looks at an ore with a pickaxe in hand, otherwise null
    fun getRenderer(pos: BlockPos): BlockGroupOutlineRenderer? {
        val player = GameUtil.player ?: return null
        val level = GameUtil.level ?: return null

        val state = level.getBlockState(pos)
        if (!Veinminer.isVeinVisible(player, state) || !Util.isShiftRequired(player, Config.shiftToVeinmine)) return null

        if (state.block != blockCache) {
            blockCache = state.block
            blockMatch = Veinminer.isInSameVeinAs(state)
        }

        val color = Config.outlineColor
        return RENDERER.setColor(color.getAlpha(), color.getRed(), color.getGreen(), color.getBlue())
    }
}