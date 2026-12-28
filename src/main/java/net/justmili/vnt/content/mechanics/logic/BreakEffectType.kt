package net.justmili.vnt.content.mechanics.logic;

import net.justmili.mcl.v1.common.util.Maths;
import net.justmili.vnt.config.Config;

public enum BreakEffectType {
    VEIN,
    TRUNK,
    LEAVES;

    public boolean particles() {
        return switch (this) {
            case VEIN -> Config.doVeinBreakParticles.get();
            case TRUNK -> Config.doTrunkBreakParticles.get();
            case LEAVES -> Config.doLeafBreakParticles.get();
        };
    }

    public float soundPercentage() {
        return switch (this) {
            case VEIN -> Config.veinBreakVolume.get();
            case TRUNK -> Config.trunkBreakVolume.get();
            case LEAVES -> Config.leavesBreakVolume.get();
        };
    }

    // Return whether the block at this index plays its break sound, spreading the sounds evenly over the group
    public boolean playAt(int index) {
        float soundPercentage = soundPercentage();
        return soundPercentage > 0 && Maths.ceil((index + 1) * soundPercentage) > Maths.ceil(index * soundPercentage);
    }
}