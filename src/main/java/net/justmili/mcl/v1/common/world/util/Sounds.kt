package net.justmili.mcl.v1.common.world.util

import net.minecraft.world.level.block.SoundType

object Sounds {

    @JvmStatic
    fun getBlockPch(sound: SoundType) = sound.getPitch() * 0.8f

    @JvmStatic
    fun getBlockVol(sound: SoundType) = (sound.getVolume() + 1f) / 2f
}