package net.justmili.mcl.v1.common.search

import net.minecraft.core.BlockPos
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.state.BlockState
import java.util.function.BiPredicate
import java.util.function.Predicate

enum class SearchAlgorithms(private val algorithm: SearchAlgorithm) {
    BREADTH_FIRST_SEARCH(BreadthFirstSearch()),
    DEPTH_FIRST_SEARCH(DepthFirstSearch()),
    SPREAD_SEARCH(SpreadSearch()),
    CUBE_SEARCH(CubeSearch());

    fun search(level: Level, origin: BlockPos, stateMatch: Predicate<BlockState>, maxRadius: Int, maxSize: Int): MutableList<BlockPos> {
        return algorithm.search(level, origin, stateMatch, maxRadius, maxSize)
    }

    fun biSearch(level: Level, origins: MutableCollection<BlockPos>, canSpread: BiPredicate<BlockState, BlockState>, maxSize: Int): MutableList<BlockPos> {
        return algorithm.biSearch(level, origins, canSpread, maxSize)
    }
}