package net.justmili.vnt.content.mechanics.logic.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.justmili.mcl.v1.common.world.util.Sounds;
import net.justmili.vnt.core.network.BreakEffectsPacket;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.Block;

@Environment(EnvType.CLIENT)
public class BreakEffectsPlayer {

    public static void play(ClientLevel level, BreakEffectsPacket packet) {
        if (level == null) return;

        var effects = packet.effectType();
        boolean particles = effects.particles();
        if (!particles && effects.soundPercentage() <= 0) return;

        var positions = packet.positions();
        var stateIds = packet.stateIds();
        for (int index = 0; index < positions.length; index++) {
            boolean sounds = effects.playAt(index);
            if (!particles && !sounds) continue;

            var pos = BlockPos.of(positions[index]);
            var state = Block.stateById(stateIds[index]);

            if (particles && sounds) {
                // LevelEvent constant name changed in 26.3 so it's just better to use the numerical value
                level.levelEvent(2001, pos, stateIds[index]);
            } else if (sounds) {
                var sound = Sounds.of(state, level);
                var breakSound = Sounds.getBreakSound(sound);
                if (breakSound != null) level.playLocalSound(pos, breakSound.value(), SoundSource.BLOCKS, Sounds.getBlockVol(sound), Sounds.getBlockPch(sound), false);
            } else {
                level.addDestroyBlockEffect(pos, state);
            }
        }
    }
}