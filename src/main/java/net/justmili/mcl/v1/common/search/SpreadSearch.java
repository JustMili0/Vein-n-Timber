package net.justmili.mcl.v1.common.search;

import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

import java.util.*;
import java.util.function.BiPredicate;

public class SpreadSearch implements SearchAlgorithm {

    @Override
    public List<BlockPos> biSearch(Level level, Collection<BlockPos> origins, BiPredicate<BlockState, BlockState> canSpread, int maxSize) {
        var found = new ArrayList<BlockPos>();
        var visited = new LongOpenHashSet();
        var queue = new ArrayDeque<BlockPos>();

        // Mark every origin as visited so the spread never walks back into them
        for (var pos : origins) {
            visited.add(pos.asLong());
            queue.add(pos);
        }

        while (!queue.isEmpty() && found.size() < maxSize) {
            var current = queue.poll();
            var currentState = level.getBlockState(current);

            for (var direction : Direction.values()) {
                if (found.size() >= maxSize) break;

                var next = current.relative(direction);
                if (!visited.add(next.asLong())) continue;
                if (!canSpread.test(currentState, level.getBlockState(next))) continue;

                found.add(next);
                queue.add(next);
            }
        }
        return found;
    }
}