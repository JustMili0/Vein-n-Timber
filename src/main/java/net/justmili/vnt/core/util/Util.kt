package net.justmili.vnt.core.util

import net.justmili.mcl.v1.common.configlib.options.ConfigOption
import net.minecraft.core.Holder
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.Item
import net.minecraft.world.level.block.Block

object Util {

    @JvmStatic
    fun getHolder(block: Block): Holder<Block> = BuiltInRegistries.BLOCK.wrapAsHolder(block)

    @JvmStatic
    fun getHolder(item: Item): Holder<Item> = BuiltInRegistries.ITEM.wrapAsHolder(item)

    @JvmStatic
    fun isShiftRequired(player: Player, option: ConfigOption<Boolean>) = option.get() == player.isShiftKeyDown
}