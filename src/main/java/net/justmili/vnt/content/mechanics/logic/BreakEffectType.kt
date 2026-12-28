package net.justmili.vnt.content.mechanics.logic

import net.justmili.mcl.v1.common.util.Maths.ceil
import net.justmili.vnt.config.Config

enum class BreakEffectType {
    VEIN,
    TRUNK,
    LEAVES;

    fun particles(): Boolean = when (this) {
        VEIN -> Config.doVeinBreakParticles.get()
        TRUNK -> Config.doTrunkBreakParticles.get()
        LEAVES -> Config.doLeafBreakParticles.get()
    }

    fun soundPercentage(): Float = when (this) {
        VEIN -> Config.veinBreakVolume.get()
        TRUNK -> Config.trunkBreakVolume.get()
        LEAVES -> Config.leavesBreakVolume.get()
    }

    // Return whether the block at this index plays its break sound, spreading the sounds evenly over the group
    fun playAt(index: Int): Boolean {
        val soundPercentage = soundPercentage()
        return soundPercentage > 0 && ceil((index + 1) * soundPercentage) > ceil(index * soundPercentage)
    }
}