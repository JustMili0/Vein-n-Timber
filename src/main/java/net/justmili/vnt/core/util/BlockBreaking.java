package net.justmili.vnt.core.util;

import net.justmili.mcl.v1.common.network.util.NetUtil;
import net.justmili.mcl.v1.common.world.util.ItemUtil;
import net.justmili.mcl.v1.common.world.util.LevelUtil;
import net.justmili.mcl.v1.common.world.util.Sounds;
import net.justmili.vnt.content.mechanics.logic.BreakEffectType;
import net.justmili.vnt.content.mechanics.logic.DropPlacements;
import net.justmili.vnt.core.network.BreakEffectsPacket;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundLevelEventPacket;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class BlockBreaking {
    private static final double EFFECTS_RANGE = 64;

    public static boolean canAfford(ItemStack tool) {
        if (!tool.isDamageableItem()) return true;
        return tool.getMaxDamage() - tool.getDamageValue() > 1;
    }

    public static void destroy(ServerLevel level, ServerPlayer player, ItemStack tool, BlockState oldState, BlockState newState, BlockPos origin, BlockPos pos, DropPlacements dropPlace, BreakEffectsBatch effects, boolean damageTool) {
        Consumer<List<ItemStack>> drops = dropPlace == DropPlacements.WHERE_BROKEN? null : stacks -> {
            var dropPos = dropPlace.posByPlace(pos, origin, player);
            for (var stack : stacks) {
                if (dropPlace == DropPlacements.PLAYER_INV) {
                    ItemUtil.give(player, stack);
                } else {
                    Block.popResource(level, dropPos, stack);
                }
            }
        };
        if (!LevelUtil.breakBlock(level, player, tool, oldState, newState, pos, drops, oldState.is(BlockTags.LEAVES)? Block.UPDATE_CLIENTS : Block.UPDATE_ALL, true, false, damageTool, false)) return;
        effects.add(pos, oldState);
    }

    // Send the effects of every block in the batch at once, one packet per client with the mod instead of one per block
    public static void playEffects(ServerLevel level, BreakEffectsBatch effects) {
        var effectType = effects.effectType();
        var positions = effects.positions();
        if (positions.length == 0) return;
        var stateIds = effects.stateIds();

        var packet = new BreakEffectsPacket(effectType, stateIds, positions);
        var vanillaPlayers = new ArrayList<ServerPlayer>();
        for (var player : level.players()) {
            // Clients with the mod play the effects with their own config, the rest get the server defaults
            if (!NetUtil.canSend(player, packet)) {
                vanillaPlayers.add(player);
            } else if (isInEffectsRange(player, positions)) {
                NetUtil.send(player, packet);
            }
        }

        if (!vanillaPlayers.isEmpty()) playVanillaEffects(level, vanillaPlayers, effectType, positions, stateIds);
    }

    private static boolean isInEffectsRange(ServerPlayer player, long[] positions) {
        double rangeSqr = EFFECTS_RANGE * EFFECTS_RANGE;
        for (var position : positions) {
            if (player.distanceToSqr(BlockPos.getX(position), BlockPos.getY(position), BlockPos.getZ(position)) <= rangeSqr) return true;
        }
        return false;
    }

    private static void playVanillaEffects(ServerLevel level, List<ServerPlayer> players, BreakEffectType effectType, long[] positions, int[] stateIds) {
        boolean particles = effectType.particles();
        double rangeSqr = EFFECTS_RANGE * EFFECTS_RANGE;

        for (int index = 0; index < positions.length; index++) {
            boolean sounds = effectType.playAt(index);
            if (!particles && !sounds) continue;

            var pos = BlockPos.of(positions[index]);
            var state = Block.stateById(stateIds[index]);
            int x = pos.getX();
            int y = pos.getY();
            int z = pos.getZ();

            // Build packet once, it's the same for everyone
            Packet<?> packet = null;
            if (particles && sounds) {
                // LevelEvent constant name changed in 26.3 so it's just better to use the numerical value
                packet = new ClientboundLevelEventPacket(2001, pos, stateIds[index], false);
            } else if (sounds) {
                var sound = Sounds.of(state, level);
                var breakSound = Sounds.getBreakSound(sound);
                if (breakSound != null) packet = new ClientboundSoundPacket(
                    breakSound, SoundSource.BLOCKS, x, y, z,
                    Sounds.getBlockVol(sound), Sounds.getBlockPch(sound), level.getRandom().nextLong()
                );
            }
            var particle = !sounds ? new BlockParticleOption(ParticleTypes.BLOCK, state) : null;

            for (var player : players) {
                if (player.distanceToSqr(x, y, z) > rangeSqr) continue;

                if (packet != null) {
                    player.connection.send(packet);
                } else {
                    level.sendParticles(player, particle, false, /*? if >= 1.21.4 {*//*false, *//*?}*/x, y, z, 20, 0.3, 0.3, 0.3, 0.05);
                }
            }
        }
    }
}