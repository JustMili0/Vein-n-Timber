package net.justmili.mcl.v1.common.world.util

import net.minecraft.core.Holder
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.sounds.SoundEvent
import net.minecraft.world.level.LevelReader
import net.minecraft.world.level.block./*? if < 26.4 {*/SoundType/*?} else {*//*sounds.BlockSoundSet as SoundType*//*?}*/
import net.minecraft.world.level.block.state.BlockState

object Sounds {

    @JvmStatic
    fun of(state: BlockState, level: LevelReader): SoundType = /*? if < 26.4 {*/state.soundType/*?} else {*//*state.getSounds(level)*//*?}*/

    @JvmStatic
    fun getBreakSound(sound: SoundType): Holder<SoundEvent>? = /*? if < 26.4 {*/BuiltInRegistries.SOUND_EVENT.wrapAsHolder(sound.breakSound)/*?} else {*//*sound.breakSound.orElse(null)*//*?}*/

    @JvmStatic
    fun getBlockPch(sound: SoundType) = sound.pitch * 0.8f

    @JvmStatic
    fun getBlockVol(sound: SoundType) = (sound.volume + 1f) / 2f
}