package net.justmili.mcl.v1.common.world.util

import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.item.ItemStack

/*? if >= 26.3 {*//*import net.minecraft.util.Prediction*//*?}*/

object ItemUtil {

    @JvmStatic
    fun ServerPlayer.give(stack: ItemStack) {
        this.inventory.placeItemBackInInventory(stack/*? if >= 26.3 {*//*, Prediction.PREDICTED*//*?}*/)
    }
}