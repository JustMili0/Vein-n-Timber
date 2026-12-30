package net.justmili.vnt.content.mechanics.logic

import net.minecraft.core.BlockPos
import net.minecraft.world.entity.player.Player

enum class DropsSpot {
    BLOCK_POS,
    ORIGIN_POS,
    ORIGIN_POS_X,
    ORIGIN_POS_XZ,
    PLAYER_POS,
    PLAYER_INV;

    // Return position where block drop should be
    fun posByPlace(broken: BlockPos, origin: BlockPos, player: Player): BlockPos = when (this) {
        BLOCK_POS -> broken
        ORIGIN_POS -> origin
        ORIGIN_POS_X -> BlockPos(origin.x, broken.y, broken.z)
        ORIGIN_POS_XZ -> BlockPos(origin.x, broken.y, origin.z)
        PLAYER_POS, PLAYER_INV -> player.blockPosition()
    }
}