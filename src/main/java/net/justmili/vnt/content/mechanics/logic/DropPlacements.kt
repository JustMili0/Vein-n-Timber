package net.justmili.vnt.content.mechanics.logic

import net.minecraft.core.BlockPos
import net.minecraft.world.entity.player.Player

enum class DropPlacements {
    WHERE_BROKEN,
    ORIGIN_POS,
    ORIGIN_XZ,
    PLAYER_POS,
    PLAYER_INV;

    // Return position where block drop should be
    fun posByPlace(broken: BlockPos, origin: BlockPos, player: Player): BlockPos = when (this) {
        WHERE_BROKEN -> broken
        ORIGIN_POS -> origin
        ORIGIN_XZ -> BlockPos(origin.x, broken.y, origin.z)
        PLAYER_POS, PLAYER_INV -> player.blockPosition()
    }
}