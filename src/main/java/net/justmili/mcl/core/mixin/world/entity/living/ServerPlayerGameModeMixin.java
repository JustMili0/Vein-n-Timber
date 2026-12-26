package net.justmili.mcl.core.mixin.world.entity.living;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.justmili.mcl.v1.common.events.PlayerEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.*;
import org.spongepowered.asm.mixin.*;

@Mixin(ServerPlayerGameMode.class)
public class ServerPlayerGameModeMixin {

    @Shadow
    protected ServerLevel level;

    @Shadow
    @Final
    protected ServerPlayer player;

    // Hook up own event for block breaking because Fabric API's event doesn't fully provide what we want
    @WrapMethod(method = "destroyBlock")
    private boolean corelibs$blockBrokenEvent(BlockPos pos, Operation<Boolean> original) {
        // Save the BlockState before the block is destroyed, since afterwards it's gone
        var oldState = level.getBlockState(pos);
        boolean wasDestroyed = original.call(pos);
        PlayerEvents.BREAK_BLOCK.invoker().onBlockBroken(level, player, oldState, level.getBlockState(pos), pos, wasDestroyed);
        return wasDestroyed;
    }
}