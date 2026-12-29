package net.justmili.vnt.config

import net.justmili.mcl.v1.common.configlib.*
import net.justmili.mcl.v1.common.configlib.options.*
import net.justmili.vnt.VeinAndTimber
import net.justmili.vnt.content.mechanics.logic.DropPlacements
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.server.MinecraftServer
import net.minecraft.tags.BlockTags
import net.minecraft.tags.ItemTags
import net.minecraft.world.item.Item
import net.minecraft.world.level.block.Block

import net.fabricmc.fabric.api.tag.convention./*? if < 1.21.1 {*/v1/*?} else {*//*v2*//*?}*/.ConventionalBlockTags
/*? if >= 26.2 {*//*import net.minecraft.tags.BlockItemTags*//*?}*/

object Config {
    val CLIENT: MConfigBuilder = getBuilder(ConfigTypes.CLIENT)
    val COMMON_CLIENT: MConfigBuilder = getBuilder(ConfigTypes.CLIENT_PRIORITY_COMMON)
    val COMMON_SERVER: MConfigBuilder = getBuilder(ConfigTypes.SERVER_PRIORITY_COMMON)

    lateinit var outlineColor: ColorConfigOption
    lateinit var veinBreakVolume: ConfigOption<Float>
    lateinit var trunkBreakVolume: ConfigOption<Float>
    lateinit var leavesBreakVolume: ConfigOption<Float>
    lateinit var doVeinBreakParticles: ConfigOption<Boolean>
    lateinit var doTrunkBreakParticles: ConfigOption<Boolean>
    lateinit var doLeafBreakParticles: ConfigOption<Boolean>
    lateinit var veinminerTools: HolderSetConfigOption<Item>
    lateinit var timberTools: HolderSetConfigOption<Item>
    lateinit var veinminerBlocks: HolderSetConfigOption<Block>
    lateinit var timberTrunkBlocks: HolderSetConfigOption<Block>
    lateinit var timberRegularLeafBlocks: HolderSetConfigOption<Block>
    lateinit var timberSpecialLeafBlocks: HolderSetConfigOption<Block>
    lateinit var veinDropSpot: ConfigOption<DropPlacements>
    lateinit var trunkDropSpot: ConfigOption<DropPlacements>
    lateinit var leavesDropSpot: ConfigOption<DropPlacements>
    lateinit var maxVeinSize: ConfigOption<Int>
    lateinit var maxTrunkSize: ConfigOption<Int>
    lateinit var maxLeavesSize: ConfigOption<Int>
    lateinit var enableVeinminer: ConfigOption<Boolean>
    lateinit var enableTimber: ConfigOption<Boolean>

    //lateinit var enableTimberReplant: ConfigOption<Boolean>
    lateinit var shiftToVeinmine: ConfigOption<Boolean>
    lateinit var shiftToTimber: ConfigOption<Boolean>
    lateinit var doNetherTreeTimber: ConfigOption<Boolean>
    lateinit var doLeafBreaking: ConfigOption<Boolean>
    lateinit var doLeavesDamageTool: ConfigOption<Boolean>
    lateinit var doLeafDrops: ConfigOption<Boolean>

    private fun getBuilder(type: ConfigTypes): MConfigBuilder {
        return MConfigBuilder(VeinAndTimber.ID, null, type, FileTypes.JSON5, true)
    }

    fun reloadCommon(server: MinecraftServer) {
        COMMON_CLIENT.reload(server)
        COMMON_SERVER.reload(server)
    }

    fun initClient() {
        CLIENT.create { root ->

            outlineColor = root.addArgbColorOption("blockOutlineColor")
                .setDefault(0.6f, 1f, 1f, 1f)
                .addComment("Color of the block group highlight outline")
                .buildOption()
        }.build()
    }

    fun initCommonClient() {
        COMMON_CLIENT.create { root ->

            root.addCategory("breakEffects") { effects ->
                veinBreakVolume = effects.addFloatOption("veinBreakVolume")
                    .setDefault(1f)
                    .addComment("Percentage share of broken ore blocks that play a break sound")
                    .buildOption()
                trunkBreakVolume = effects.addFloatOption("trunkBreakVolume")
                    .setDefault(0.75f)
                    .addComment("Percentage share of broken logs that play a break sound")
                    .buildOption()

                leavesBreakVolume = effects.addFloatOption("leavesBreakVolume")
                    .setDefault(0.02f)
                    .addComment("Percentage share of broken leaves that play a break sound")
                    .buildOption()

                doVeinBreakParticles = effects.addBoolOption("doVeinParticles")
                    .setDefault(true)
                    .addComment("Whether particles should appear for broken ore veins")
                    .buildOption()

                doTrunkBreakParticles = effects.addBoolOption("doTrunkParticles")
                    .setDefault(false)
                    .addComment("Whether particles should appear for broken tree trunks")
                    .buildOption()

                doLeafBreakParticles = effects.addBoolOption("doLeafParticles")
                    .setDefault(true)
                    .addComment("Whether particles should appear for broken leaves")
                    .buildOption()
            }
        }.build()
    }

    fun initCommonServer() {
        COMMON_SERVER.create { root ->

            enableVeinminer = root.addBoolOption("enableVeinminer")
                .setDefault(true)
                .addComment("Enables veinmining")
                .buildOption()

            enableTimber = root.addBoolOption("enableTimber")
                .setDefault(true)
                .addComment("Enables Timber (Tree chop)")
                .buildOption()

            // TODO: add the feature for this key
            //enableTimberReplant = root.addBoolOption("enableTimberReplant")
            //    .setDefault(false)
            //    .addComment("Enables auto-replanting for Timber")
            //    .buildOption();

            root.addCategory("veinminer") { veinminer ->
                shiftToVeinmine = veinminer.addBoolOption("requireShift")
                    .setDefault(true)
                    .addComment("Whether pressing shift is required to veinmine")
                    .buildOption()

                veinminerTools = veinminer.addHolderSetOption("allowedTools", BuiltInRegistries.ITEM)
                    .addDefault(ItemTags.PICKAXES)
                    .addFlags(OptionFlags.REQUIRES_DATAPACK_RELOAD)
                    .addComment("Tools usable for veinmining")
                    .buildOption()

                veinminerBlocks = veinminer.addHolderSetOption("allowedBlocks", BuiltInRegistries.BLOCK)
                    .addDefault(ConventionalBlockTags.ORES, ConventionalBlockTags.QUARTZ_ORES,
                        /*? if >= 26.3 {*//*BlockTags.ORES*//*?}*/
                        /*? if < 26.3 {*/BlockTags/*?} else {*//*BlockItemTags*//*?}*/.COPPER_ORES/*? if >= 26.3 {*//*.block()*//*?}*/,
                        BlockTags.GOLD_ORES,
                        BlockTags.IRON_ORES,
                        /*? if < 26.2 {*/BlockTags/*?} else {*//*BlockItemTags*//*?}*/.COAL_ORES/*? if >= 26.2 {*//*.block()*//*?}*/,
                        /*? if < 26.2 {*/BlockTags/*?} else {*//*BlockItemTags*//*?}*/.REDSTONE_ORES/*? if >= 26.2 {*//*.block()*//*?}*/,
                        /*? if < 26.2 {*/BlockTags/*?} else {*//*BlockItemTags*//*?}*/.LAPIS_ORES/*? if >= 26.2 {*//*.block()*//*?}*/,
                        /*? if < 26.2 {*/BlockTags/*?} else {*//*BlockItemTags*//*?}*/.EMERALD_ORES/*? if >= 26.2 {*//*.block()*//*?}*/,
                        /*? if < 26.2 {*/BlockTags/*?} else {*//*BlockItemTags*//*?}*/.DIAMOND_ORES/*? if >= 26.2 {*//*.block()*//*?}*/
                    )
                    .addFlags(OptionFlags.REQUIRES_DATAPACK_RELOAD)
                    .addComment("Blocks that can be veinmined")
                    .buildOption()

                veinDropSpot = veinminer.addEnumOption("dropsPlacement", DropPlacements::class.java)
                    .setDefault(DropPlacements.ORIGIN_POS)
                    .addComment("Where the block drops are all placed")
                    .buildOption()
                maxVeinSize = veinminer.addIntOption("maxVeinSize")
                    .setDefault(64)
                    .addFlags(OptionFlags.REQUIRES_DATAPACK_RELOAD)
                    .addComment("Maximum ore vein size")
                    .buildOption()
            }

            root.addCategory("timber") { timber ->

                shiftToTimber = timber.addBoolOption("requireShift")
                    .setDefault(false)
                    .addComment("Whether pressing shift is required to timber")
                    .buildOption()

                timberTools = timber.addHolderSetOption("allowedTools", BuiltInRegistries.ITEM)
                    .addDefault(ItemTags.AXES)
                    .addFlags(OptionFlags.REQUIRES_DATAPACK_RELOAD)
                    .addComment("Tools that can be used to timber")
                    .buildOption()

                timberTrunkBlocks = timber.addHolderSetOption("allowedTrunkBlocks", BuiltInRegistries.BLOCK)
                    .addDefault(BlockTags.LOGS)
                    .addFlags(OptionFlags.REQUIRES_DATAPACK_RELOAD)
                    .addComment("Blocks that can be chopped down as tree trunks")
                    .buildOption()

                timberRegularLeafBlocks = timber.addHolderSetOption("allowedLeafBlocks", BuiltInRegistries.BLOCK)
                    .addDefault(BlockTags.LEAVES)
                    .addFlags(OptionFlags.REQUIRES_DATAPACK_RELOAD)
                    .addComment("Blocks that can be broken as leaves of regular trees")
                    .buildOption()

                timberSpecialLeafBlocks = timber.addHolderSetOption("allowedSpecialLeafBlocks", BuiltInRegistries.BLOCK)
                    .addDefault(BlockTags.WART_BLOCKS)
                    .addFlags(OptionFlags.REQUIRES_DATAPACK_RELOAD)
                    .addComment("Blocks that can be broken as leaves of Nether trees")
                    .buildOption()

                trunkDropSpot = timber.addEnumOption("dropsPlacement", DropPlacements::class.java)
                    .setDefault(DropPlacements.ORIGIN_XZ)
                    .addComment("Where the trunk blocks' drops are all placed")
                    .buildOption()

                maxTrunkSize = timber.addIntOption("maxTrunkSize")
                    .setDefault(256)
                    .addFlags(OptionFlags.REQUIRES_DATAPACK_RELOAD)
                    .addComment("Maximum tree trunk size")
                    .buildOption()

                doNetherTreeTimber = timber.addBoolOption("doSpecialTreeTimber")
                    .setDefault(false)
                    .addComment("Whether Timber also affects Nether trees")
                    .addComment("E.g. Big Crimson and Warped fungi")
                    .buildOption()
            }

            root.addCategory("leaves") { leaves ->

                leavesDropSpot = leaves.addEnumOption("dropsPlacement", DropPlacements::class.java)
                    .setDefault(DropPlacements.WHERE_BROKEN)
                    .addComment("Where the leaf drops are all placed")
                    .buildOption()

                maxLeavesSize = leaves.addIntOption("maxLeavesSize")
                    .setDefault(256)
                    .addFlags(OptionFlags.REQUIRES_DATAPACK_RELOAD)
                    .addComment("Maximum tree leaves size")
                    .buildOption()

                doLeafBreaking = leaves.addBoolOption("doLeafBreaking")
                    .setDefault(true)
                    .addComment("Whether leaves are broken along with the trunk")
                    .buildOption()

                doLeavesDamageTool = leaves.addBoolOption("doLeavesDamageTool")
                    .setDefault(false)
                    .addComment("Whether breaking leaves damages the tool")
                    .buildOption()

                doLeafDrops = leaves.addBoolOption("doLeafDrops")
                    .setDefault(true)
                    .addComment("Whether broken leaves drop their items")
                    .buildOption()
            }
        }.build()
    }
}