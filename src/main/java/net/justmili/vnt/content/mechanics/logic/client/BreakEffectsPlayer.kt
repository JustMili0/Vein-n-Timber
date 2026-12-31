package net.justmili.vnt.content.mechanics.logic.client

import net.fabricmc.api.EnvType
import net.fabricmc.api.Environment
import net.justmili.mcl.v1.common.world.util.Sounds
import net.justmili.vnt.core.network.BreakEffectsPacket
import net.minecraft.client.multiplayer.ClientLevel
import net.minecraft.core.BlockPos
import net.minecraft.sounds.SoundSource
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.state.BlockState

@Environment(EnvType.CLIENT)
object BreakEffectsPlayer {

    fun play(level: ClientLevel?, packet: BreakEffectsPacket) {
        if (level == null) return

        val (effectType, stateIds, positions) = packet
        val particles = effectType.particles()
        if (!particles && effectType.volume() <= 0) return

        for (index in positions.indices) {
            val sounds = effectType.playAt(index)
            if (!particles && !sounds) continue

            val pos = BlockPos.of(positions[index])
            val state = Block.stateById(stateIds[index])
            when {
                // LevelEvent constant name changed in 26.3 so it's just better to use the numerical value
                particles && sounds -> level.levelEvent(2001, pos, stateIds[index])
                sounds -> playBreakSound(level, pos, state)
                else -> level.addDestroyBlockEffect(pos, state)
            }
        }
    }

    private fun playBreakSound(level: ClientLevel, pos: BlockPos, state: BlockState) {
        val sound = Sounds.of(state, level)
        val breakSound = Sounds.getBreakSound(sound) ?: return
        level.playLocalSound(pos, breakSound.value(), SoundSource.BLOCKS, Sounds.getBlockVol(sound), Sounds.getBlockPch(sound), false)
    }
}