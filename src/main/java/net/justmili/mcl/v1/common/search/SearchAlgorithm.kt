package net.justmili.mcl.v1.common.search

import net.minecraft.core.BlockPos
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.state.BlockState
import java.util.function.BiPredicate
import java.util.function.Predicate

interface SearchAlgorithm {

    fun withinClosed(center: BlockPos, radius: Int): Iterable<BlockPos> = BlockPos.betweenClosed(center.offset(-radius, -radius, -radius), center.offset(radius, radius, radius))

    fun search(level: Level, origin: BlockPos, stateMatch: Predicate<BlockState>, maxRadius: Int, maxSize: Int): MutableList<BlockPos> = mutableListOf()

    fun biSearch(level: Level, origins: MutableCollection<BlockPos>, canSpread: BiPredicate<BlockState, BlockState>, maxSize: Int): MutableList<BlockPos> = mutableListOf()
}