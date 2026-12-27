package net.justmili.vnt.config;

import net.justmili.mcl.v1.common.configlib.*;
import net.justmili.mcl.v1.common.configlib.options.ConfigOption;
import net.justmili.mcl.v1.common.configlib.options.HolderSetConfigOption;
import net.justmili.vnt.VeinAndTimber;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

import java.awt.*;

// To be finalized and fully implemented in 1.1 with Millie's Core Libraries
public class Config {
    public static final MConfigBuilder CLIENT = getBuilder(ConfigTypes.CLIENT);
    public static final MConfigBuilder COMMON_CLIENT = getBuilder(ConfigTypes.CLIENT_PRIORITY_COMMON);
    public static final MConfigBuilder COMMON_SERVER = getBuilder(ConfigTypes.SERVER_PRIORITY_COMMON);

    // Client
    public static ConfigOption<Color> outlineColor;

    // Client priority common
    public static ConfigOption<Float> veinBreakVolume;
    public static ConfigOption<Float> trunkBreakVolume;
    public static ConfigOption<Float> leavesBreakVolume;
    public static ConfigOption<Boolean> doVeinBreakParticles;
    public static ConfigOption<Boolean> doTrunkBreakParticles;
    public static ConfigOption<Boolean> doLeafBreakParticles;

    // Server priority common
    public static HolderSetConfigOption<Item> veinminerTools;
    public static HolderSetConfigOption<Item> timberTools;
    public static HolderSetConfigOption<Block> veinminerBreakable;
    public static HolderSetConfigOption<Block> timberBreakable;
    public static ConfigOption<DropPlacements> veinDropSpot;
    public static ConfigOption<DropPlacements> trunkDropSpot;
    public static ConfigOption<DropPlacements> leavesDropSpot;
    public static ConfigOption<Integer> maxVeinSize;
    public static ConfigOption<Integer> maxTrunkSize;
    public static ConfigOption<Integer> maxLeavesSize;
    public static ConfigOption<Boolean> enableVeinminer;
    public static ConfigOption<Boolean> enableTimber;
    public static ConfigOption<Boolean> enableTimberReplant;
    public static ConfigOption<Boolean> shiftToVeinmine;
    public static ConfigOption<Boolean> shiftToTimber;
    public static ConfigOption<Boolean> doNetherTreeTimber;
    public static ConfigOption<Boolean> doLeafBreaking;
    public static ConfigOption<Boolean> doToolDamageForLeaves;
    public static ConfigOption<Boolean> doLeafDrops;

    private static MConfigBuilder getBuilder(ConfigTypes type) {
        return new MConfigBuilder(VeinAndTimber.ID, null, type, FileTypes.JSON5, true);
    }


    public static void initClient() {
        CLIENT.create(root -> {

            outlineColor = root.addArgbColorOption("blockOutlineColor")
                .setDefault(0.6f, 1f, 1f, 1f)
                .buildOption();
        }).build();
    }

    public static void initCommonClient() {
        COMMON_CLIENT.create(root -> {

        }).build();
    }

    public static void initCommonServer() {
        COMMON_SERVER.create(root -> {

            enableVeinminer = root.addBoolOption("enableVeinminer")
                .setDefault(true)
                .buildOption();

            enableTimber = root.addBoolOption("enableTimber")
                .setDefault(true)
                .buildOption();

            // TODO: add the feature for this key
            //enableTimberReplant = root.addBoolOption("enableTimberReplant")
            //    .setDefault(false)
            //    .buildOption();
        }).build();
    }
}
