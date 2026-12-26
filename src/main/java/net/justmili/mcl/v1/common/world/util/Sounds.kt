package net.justmili.mcl.v1.common.world.util

import net.minecraft.world.level.block.SoundType

/**
 * Shorthand helpers for sounds.
 */
@Suppress("UNUSED")
object Sounds {

    /**
     * Calculates a random pitch for a block sound. Mirrors vanilla game.
     *
     * @param sound sound type of the block
     *
     * @return float value of the pitch
     */
    @JvmStatic
    fun getBlockPch(sound: SoundType) = sound.getPitch() * 0.8f

    /**
     * Calculates a random volume for a block sound. Mirrors vanilla game.
     *
     * @param sound sound type of the block
     *
     * @return float value of the volume
     */
    @JvmStatic
    fun getBlockVol(sound: SoundType) = (sound.getVolume() + 1f) / 2f
}