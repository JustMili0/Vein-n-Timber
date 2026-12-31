package net.justmili.vnt.content.mechanics.logic.client

import net.justmili.mcl.v1.client.rendering.util.BlockGroupOutlineRenderer
import net.justmili.mcl.v1.client.util.GameUtil
import net.justmili.mcl.v1.common.search.SearchAlgorithms
import net.justmili.mcl.v1.common.util.Maths
import net.justmili.vnt.config.Config
import net.justmili.vnt.content.mechanics.logic.Timber
import net.justmili.vnt.core.util.Util
import net.minecraft.core.BlockPos
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.state.BlockState
import java.util.function.Predicate

object TimberOutline {
    private var blockMatch = Predicate<BlockState> { false }
    private val RENDERER = BlockGroupOutlineRenderer({ blockMatch.test(it) }, Timber.TRUNK_RADIUS, Timber.TRUNK_SIZE, true)
    private var blockCache: Block? = null
    private var originCache: BlockPos? = null
    private var tickBucketCache = 0L
    private var treeCache = false

    // Run after config reload
    fun refresh() {
        RENDERER.setBounds(Timber.TRUNK_RADIUS, Timber.TRUNK_SIZE)
    }

    // Get the outline renderer for the whole tree trunk when the player looks at a log with an axe in hand, otherwise null
    fun getRenderer(pos: BlockPos): BlockGroupOutlineRenderer? {
        val player = GameUtil.player ?: return null
        val level = GameUtil.level ?: return null

        val state = level.getBlockState(pos)
        if (!Timber.isTrunkVisible(player, state) || !Util.isShiftRequired(player, Config.shiftToTimber)) return null

        if (state.block != blockCache) {
            blockCache = state.block
            blockMatch = Timber.isSameLogKind(state)
        }
        if (!isTree(level, pos, state)) return null

        val color = Config.outlineColor
        return RENDERER.setColor(color.getAlpha(), color.getRed(), color.getGreen(), color.getBlue())
    }

    // Cache because recalculating this every tick would be bad
    private fun isTree(level: Level, origin: BlockPos, state: BlockState): Boolean {
        val tickBucket = Maths.floorDiv(level.gameTime, 10L)
        if (origin != originCache || tickBucket != tickBucketCache) {
            originCache = origin.immutable()
            tickBucketCache = tickBucket
            treeCache = Timber.isTree(level, origin, SearchAlgorithms.BREADTH_FIRST_SEARCH.search(level, origin, blockMatch, Timber.TRUNK_RADIUS, Timber.TRUNK_SIZE), Timber.isSpecialTrunk(state))
        }
        return treeCache
    }
}