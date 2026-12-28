package net.justmili.vnt.core.registries

import net.fabricmc.fabric.api.event.lifecycle.v1.CommonLifecycleEvents
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents
import net.justmili.mcl.v1.common.events.PlayerEvents
import net.justmili.vnt.config.Config
import net.justmili.vnt.content.mechanics.logic.Timber
import net.justmili.vnt.content.mechanics.logic.Veinminer

object EventRegistry {

    fun init() {

        // Config sync
        CommonLifecycleEvents.TAGS_LOADED.register { _, _ -> refresh() }
        ServerLifecycleEvents.END_DATA_PACK_RELOAD.register { server, _, _ ->
            Config.reloadCommon(server)
            refresh()
        }

        // Feature execution
        PlayerEvents.BREAK_BLOCK.register { level, player, oldState, newState, pos, wasDestroyed ->
            Veinminer.mineOreVein(level, player, oldState, newState, pos, wasDestroyed)
            Timber.chopDownTree(level, player, oldState, newState, pos, wasDestroyed)
        }
    }

    private fun refresh() {
        Veinminer.refresh()
        Timber.refresh()
    }
}