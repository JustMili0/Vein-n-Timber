package net.justmili.mcl.v1.common.search;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

public class BreadthFirstSearch implements SearchAlgorithm {

    @Override
    public List<BlockPos> search(Level level, BlockPos origin, Predicate<BlockState> stateMatch, int maxRadius, int maxSize) {
        var found = new ArrayList<BlockPos>();

        // Include origin in traversal so the search can expand from it
        BlockPos.breadthFirstTraversal(origin, maxRadius, maxSize + 1, (current, queue) -> {
            for (var next : withinClosed(current, 1)) {
                queue.accept(next.immutable());
            }
        }, current -> {
            if (current.equals(origin)) return /*? if < 1.21.11 {*/true/*?} else {*//*BlockPos.TraversalNodeStatus.ACCEPT*//*?}*/;
            if (!stateMatch.test(level.getBlockState(current))) return /*? if < 1.21.11 {*/true/*?} else {*//*BlockPos.TraversalNodeStatus.SKIP*//*?}*/;
            found.add(current);
            return /*? if < 1.21.11 {*/true/*?} else {*//*BlockPos.TraversalNodeStatus.ACCEPT*//*?}*/;
        });
        return found;
    }
}