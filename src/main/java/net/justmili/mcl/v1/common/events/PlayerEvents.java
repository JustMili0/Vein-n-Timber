package net.justmili.mcl.v1.common.events;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.state.BlockState;

public class PlayerEvents {

    public static final Event<BreakBlock> BREAK_BLOCK = EventFactory.createArrayBacked(BreakBlock.class, callbacks -> (level, player, oldState, newState, pos, wasDestroyed) -> {
        for (var event : callbacks) {
            event.onBlockBroken(level, player, oldState, newState, pos, wasDestroyed);
        }
    });

    @FunctionalInterface
    public interface BreakBlock {
        void onBlockBroken(ServerLevel level, ServerPlayer player, BlockState oldState, BlockState newState, BlockPos pos, boolean wasDestroyed);
    }
}
