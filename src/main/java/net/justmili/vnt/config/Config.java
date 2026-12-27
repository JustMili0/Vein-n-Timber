package net.justmili.vnt.config;

import net.justmili.mcl.v1.common.configlib.*;
import net.justmili.mcl.v1.common.configlib.options.*;
import net.justmili.vnt.VeinAndTimber;
import net.justmili.vnt.content.mechanics.logic.DropPlacements;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

import net.fabricmc.fabric.api.tag.convention./*? if < 1.21.1 {*/v1/*?} else {*//*v2*//*?}*/.ConventionalBlockTags;

// To be finalized and fully implemented in 1.1 with Millie's Core Libraries
public class Config {
    public static final MConfigBuilder CLIENT = getBuilder(ConfigTypes.CLIENT);
    public static final MConfigBuilder COMMON_CLIENT = getBuilder(ConfigTypes.CLIENT_PRIORITY_COMMON);
    public static final MConfigBuilder COMMON_SERVER = getBuilder(ConfigTypes.SERVER_PRIORITY_COMMON);
    public static ColorConfigOption outlineColor;
    public static ConfigOption<Float> veinBreakVolume;
    public static ConfigOption<Float> trunkBreakVolume;
    public static ConfigOption<Float> leavesBreakVolume;
    public static ConfigOption<Boolean> doVeinBreakParticles;
    public static ConfigOption<Boolean> doTrunkBreakParticles;
    public static ConfigOption<Boolean> doLeafBreakParticles;
    public static HolderSetConfigOption<Item> veinminerTools;
    public static HolderSetConfigOption<Item> timberTools;
    public static HolderSetConfigOption<Block> veinminerBlocks;
    public static HolderSetConfigOption<Block> timberTrunkBlocks;
    public static HolderSetConfigOption<Block> timberRegularLeafBlocks;
    public static HolderSetConfigOption<Block> timberSpecialLeafBlocks;
    public static ConfigOption<DropPlacements> veinDropSpot;
    public static ConfigOption<DropPlacements> trunkDropSpot;
    public static ConfigOption<DropPlacements> leavesDropSpot;
    public static ConfigOption<Integer> maxVeinSize;
    public static ConfigOption<Integer> maxTrunkSize;
    public static ConfigOption<Integer> maxLeavesSize;
    public static ConfigOption<Boolean> enableVeinminer;
    public static ConfigOption<Boolean> enableTimber;
    //public static ConfigOption<Boolean> enableTimberReplant;
    public static ConfigOption<Boolean> shiftToVeinmine;
    public static ConfigOption<Boolean> shiftToTimber;
    public static ConfigOption<Boolean> doNetherTreeTimber;
    public static ConfigOption<Boolean> doLeafBreaking;
    public static ConfigOption<Boolean> doLeavesDamageTool;
    public static ConfigOption<Boolean> doLeafDrops;

    private static MConfigBuilder getBuilder(ConfigTypes type) {
        return new MConfigBuilder(VeinAndTimber.ID, null, type, FileTypes.JSON5, true);
    }


    public static void initClient() {
        CLIENT.create(root -> {

            outlineColor = root.addArgbColorOption("blockOutlineColor")
                .setDefault(0.6f, 1f, 1f, 1f)
                .addComment("Color of the block group highlight outline")
                .buildOption();
        }).build();
    }

    public static void initCommonClient() {
        COMMON_CLIENT.create(root -> {

            root.addCategory("breakEffects", effects -> {

                veinBreakVolume = effects.addFloatOption("veinBreakVolume")
                    .setDefault(1f)
                    .addComment("Percentage share of broken ore blocks that play a break sound")
                    .buildOption();

                trunkBreakVolume = effects.addFloatOption("trunkBreakVolume")
                    .setDefault(0.75f)
                    .addComment("Percentage share of broken logs that play a break sound")
                    .buildOption();

                leavesBreakVolume = effects.addFloatOption("leavesBreakVolume")
                    .setDefault(0.02f)
                    .addComment("Percentage share of broken leaves that play a break sound")
                    .buildOption();

                doVeinBreakParticles = effects.addBoolOption("doVeinParticles")
                    .setDefault(true)
                    .addComment("Whether particles should appear for broken ore veins")
                    .buildOption();

                doTrunkBreakParticles = effects.addBoolOption("doTrunkParticles")
                    .setDefault(false)
                    .addComment("Whether particles should appear for broken tree trunks")
                    .buildOption();

                doLeafBreakParticles = effects.addBoolOption("doLeafParticles")
                    .setDefault(true)
                    .addComment("Whether particles should appear for broken leaves")
                    .buildOption();
            });

        }).build();
    }

    public static void initCommonServer() {
        COMMON_SERVER.create(root -> {

            enableVeinminer = root.addBoolOption("enableVeinminer")
                .setDefault(true)
                .addComment("Enables veinmining")
                .buildOption();

            enableTimber = root.addBoolOption("enableTimber")
                .setDefault(true)
                .addComment("Enables Timber (Tree chop)")
                .buildOption();

            // TODO: add the feature for this key
            //enableTimberReplant = root.addBoolOption("enableTimberReplant")
            //    .setDefault(false)
            //    .addComment("Enables auto-replanting for Timber")
            //    .buildOption();

            root.addCategory("veinminer", veinminer -> {

                shiftToVeinmine = veinminer.addBoolOption("requireShift")
                    .setDefault(true)
                    .addComment("Whether pressing shift is required to veinmine")
                    .buildOption();

                veinminerTools = veinminer.addHolderSetOption("allowedTools", BuiltInRegistries.ITEM)
                    .addDefault(ItemTags.PICKAXES)
                    .addFlags(OptionFlags.REQUIRES_DATAPACK_RELOAD)
                    .addComment("Tools usable for veinmining")
                    .buildOption();

                veinminerBlocks = veinminer.addHolderSetOption("allowedBlocks", BuiltInRegistries.BLOCK)
                    .addDefault(ConventionalBlockTags.ORES, ConventionalBlockTags.QUARTZ_ORES,
                        BlockTags.COAL_ORES, BlockTags.COPPER_ORES, BlockTags.GOLD_ORES, BlockTags.IRON_ORES,
                        BlockTags.REDSTONE_ORES, BlockTags.LAPIS_ORES, BlockTags.EMERALD_ORES, BlockTags.DIAMOND_ORES
                    )
                    .addFlags(OptionFlags.REQUIRES_DATAPACK_RELOAD)
                    .addComment("Blocks that can be veinmined")
                    .buildOption();

                veinDropSpot = veinminer.addEnumOption("dropsPlacement", DropPlacements.class)
                    .setDefault(DropPlacements.ORIGIN_POS)
                    .addComment("Where the block drops are all placed")
                    .buildOption();

                maxVeinSize = veinminer.addIntOption("maxVeinSize")
                    .setDefault(64)
                    .addFlags(OptionFlags.REQUIRES_DATAPACK_RELOAD)
                    .addComment("Maximum ore vein size")
                    .buildOption();
            });

            root.addCategory("timber", timber -> {

                shiftToTimber = timber.addBoolOption("requireShift")
                    .setDefault(false)
                    .addComment("Whether pressing shift is required to timber")
                    .buildOption();

                timberTools = timber.addHolderSetOption("allowedTools", BuiltInRegistries.ITEM)
                    .addDefault(ItemTags.AXES)
                    .addFlags(OptionFlags.REQUIRES_DATAPACK_RELOAD)
                    .addComment("Tools that can be used to timber")
                    .buildOption();

                timberTrunkBlocks = timber.addHolderSetOption("allowedTrunkBlocks", BuiltInRegistries.BLOCK)
                    .addDefault(BlockTags.LOGS)
                    .addFlags(OptionFlags.REQUIRES_DATAPACK_RELOAD)
                    .addComment("Blocks that can be chopped down as tree trunks")
                    .buildOption();

                timberRegularLeafBlocks = timber.addHolderSetOption("allowedLeafBlocks", BuiltInRegistries.BLOCK)
                    .addDefault(BlockTags.LEAVES)
                    .addFlags(OptionFlags.REQUIRES_DATAPACK_RELOAD)
                    .addComment("Blocks that can be broken as leaves of regular trees")
                    .buildOption();

                timberSpecialLeafBlocks = timber.addHolderSetOption("allowedSpecialLeafBlocks", BuiltInRegistries.BLOCK)
                    .addDefault(BlockTags.WART_BLOCKS)
                    .addFlags(OptionFlags.REQUIRES_DATAPACK_RELOAD)
                    .addComment("Blocks that can be broken as leaves of Nether trees")
                    .buildOption();

                trunkDropSpot = timber.addEnumOption("dropsPlacement", DropPlacements.class)
                    .setDefault(DropPlacements.ORIGIN_XZ)
                    .addComment("Where the trunk blocks' drops are all placed")
                    .buildOption();

                maxTrunkSize = timber.addIntOption("maxTrunkSize")
                    .setDefault(256)
                    .addFlags(OptionFlags.REQUIRES_DATAPACK_RELOAD)
                    .addComment("Maximum tree trunk size")
                    .buildOption();

                doNetherTreeTimber = timber.addBoolOption("doSpecialTreeTimber")
                    .setDefault(false)
                    .addComment("Whether Timber also affects Nether trees")
                    .addComment("E.g. Big Crimson and Warped fungi")
                    .buildOption();
            });

            root.addCategory("leaves", leaves -> {

                leavesDropSpot = leaves.addEnumOption("dropsPlacement", DropPlacements.class)
                    .setDefault(DropPlacements.WHERE_BROKEN)
                    .addComment("Where the leaf drops are all placed")
                    .buildOption();

                maxLeavesSize = leaves.addIntOption("maxLeavesSize")
                    .setDefault(256)
                    .addFlags(OptionFlags.REQUIRES_DATAPACK_RELOAD)
                    .addComment("Maximum tree leaves size")
                    .buildOption();

                doLeafBreaking = leaves.addBoolOption("doLeafBreaking")
                    .setDefault(true)
                    .addComment("Whether leaves are broken along with the trunk")
                    .buildOption();

                doLeavesDamageTool = leaves.addBoolOption("doLeavesDamageTool")
                    .setDefault(false)
                    .addComment("Whether breaking leaves damages the tool")
                    .buildOption();

                doLeafDrops = leaves.addBoolOption("doLeafDrops")
                    .setDefault(true)
                    .addComment("Whether broken leaves drop their items")
                    .buildOption();
            });
        }).build();
    }
}