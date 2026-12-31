package net.justmili.vnt.core.util

import net.justmili.mcl.v1.common.network.util.NetUtil
import net.justmili.mcl.v1.common.world.util.ItemUtil.give
import net.justmili.mcl.v1.common.world.util.LevelUtil.breakBlock
import net.justmili.mcl.v1.common.world.util.Sounds
import net.justmili.vnt.content.mechanics.logic.BreakEffectType
import net.justmili.vnt.content.mechanics.logic.DropsSpot
import net.justmili.vnt.core.network.BreakEffectsPacket
import net.minecraft.core.BlockPos
import net.minecraft.core.particles.BlockParticleOption
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.network.protocol.Packet
import net.minecraft.network.protocol.game.ClientboundLevelEventPacket
import net.minecraft.network.protocol.game.ClientboundSoundPacket
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.ServerPlayer
import net.minecraft.sounds.SoundSource
import net.minecraft.tags.BlockTags
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.state.BlockState
import java.util.function.Consumer

object BlockBreaking {
    private const val EFFECTS_RANGE_SQR = 4096

    fun canAfford(tool: ItemStack) = !tool.isDamageableItem || tool.maxDamage - tool.damageValue > 1

    fun destroy(level: ServerLevel, player: ServerPlayer, tool: ItemStack, oldState: BlockState, newState: BlockState, origin: BlockPos, pos: BlockPos, dropPlace: DropsSpot, effects: BreakEffectsBatch, damageTool: Boolean) {
        val drops = if (dropPlace == DropsSpot.BLOCK_POS) null else Consumer<List<ItemStack>> { stacks ->
            val dropPos = dropPlace.posByPlace(pos, origin, player)
            for (stack in stacks) {
                if (dropPlace == DropsSpot.PLAYER_INV) player.give(stack) else Block.popResource(level, dropPos, stack)
            }
        }
        val updateFlags = if (oldState.`is`(BlockTags.LEAVES)) Block.UPDATE_CLIENTS else Block.UPDATE_ALL
        if (level.breakBlock(player, tool, oldState, newState, pos, drops, updateFlags, requireCorrectTool = true, destroyUnbreakable = false, damageTool = damageTool, breakEffects = false)) effects.add(pos, oldState)
    }

    // Send the effects of every block in the batch at once, one packet per client with the mod instead of one per block
    fun playEffects(level: ServerLevel, effects: BreakEffectsBatch) {
        val effectType = effects.effectType()
        val positions = effects.positions()
        if (positions.isEmpty()) return
        val stateIds = effects.stateIds()

        val packet = BreakEffectsPacket(effectType, stateIds, positions)
        // Clients with the mod play the effects with their own config, the rest get the server defaults
        val [modded, vanilla] = level.players().partition { NetUtil.canSend(it, packet) }
        for (player in modded) {
            if (isInEffectsRange(player, positions)) NetUtil.send(player, packet)
        }

        if (vanilla.isNotEmpty()) playVanillaEffects(level, vanilla, effectType, positions, stateIds)
    }

    private fun isInEffectsRange(player: ServerPlayer, positions: LongArray) = positions.any { player.distanceToSqr(BlockPos.getX(it).toDouble(), BlockPos.getY(it).toDouble(), BlockPos.getZ(it).toDouble()) <= EFFECTS_RANGE_SQR }

    private fun playVanillaEffects(level: ServerLevel, players: List<ServerPlayer>, effectType: BreakEffectType, positions: LongArray, stateIds: IntArray) {
        val particles = effectType.particles()

        for (index in positions.indices) {
            val sounds = effectType.playAt(index)
            if (!particles && !sounds) continue

            val pos = BlockPos.of(positions[index])
            val state = Block.stateById(stateIds[index])
            val x = pos.x.toDouble()
            val y = pos.y.toDouble()
            val z = pos.z.toDouble()

            // Build packet once, it's the same for everyone
            val packet: Packet<*>? = when {
                // LevelEvent constant name changed in 26.3 so it's just better to use the numerical value
                particles && sounds -> ClientboundLevelEventPacket(2001, pos, stateIds[index], false)
                sounds -> {
                    val sound = Sounds.of(state, level)
                    Sounds.getBreakSound(sound)?.let { ClientboundSoundPacket(it, SoundSource.BLOCKS, x, y, z, Sounds.getBlockVol(sound), Sounds.getBlockPch(sound), level.getRandom().nextLong()) }
                }
                else -> null
            }
            val particle = if (sounds) null else BlockParticleOption(ParticleTypes.BLOCK, state)

            for (player in players) {
                if (player.distanceToSqr(x, y, z) > EFFECTS_RANGE_SQR) continue
                if (packet != null) {
                    player.connection.send(packet)
                } else if (particle != null) {
                    level.sendParticles(player, particle, false, /*? if >= 1.21.4 {*//*false, *//*?}*/x, y, z, 20, 0.3, 0.3, 0.3, 0.05)
                }
            }
        }
    }
}