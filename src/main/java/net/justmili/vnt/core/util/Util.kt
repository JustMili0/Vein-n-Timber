package net.justmili.vnt.core.util

import net.justmili.mcl.v1.common.configlib.options.ConfigOption
import net.justmili.vnt.content.mechanics.logic.BreakEffectType
import net.justmili.vnt.content.mechanics.logic.DropsSpot
import net.minecraft.core.BlockPos
import net.minecraft.core.Holder
import net.minecraft.core.HolderSet
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.state.BlockState

object Util {

    @JvmStatic
    fun getHolder(block: Block): Holder<Block> = BuiltInRegistries.BLOCK.wrapAsHolder(block)

    @JvmStatic
    fun getHolder(item: Item): Holder<Item> = BuiltInRegistries.ITEM.wrapAsHolder(item)

    operator fun HolderSet<Block>.contains(state: BlockState) = contains(getHolder(state.block))

    operator fun HolderSet<Item>.contains(item: Item) = contains(getHolder(item))

    @JvmStatic
    fun isShiftRequired(player: Player, option: ConfigOption<Boolean>) = option.get() == player.isShiftKeyDown

    // Destroys blocks one by one until the tool cannot afford more, then plays the break effects
    fun destroyAll(level: ServerLevel, player: ServerPlayer, tool: ItemStack, newState: BlockState, origin: BlockPos, positions: List<BlockPos>, effectType: BreakEffectType, dropSpot: DropsSpot, damageTool: Boolean = true) {
        val effects = BreakEffectsBatch(effectType, positions.size)
        for (pos in positions) {
            if (!level.mayInteract(player, pos)) continue
            if (damageTool && !BlockBreaking.canAfford(tool)) break // Stop if tool durability is <= 1
            BlockBreaking.destroy(level, player, tool, level.getBlockState(pos), newState, origin, pos, dropSpot, effects, damageTool)
        }
        BlockBreaking.playEffects(level, effects)
    }
}