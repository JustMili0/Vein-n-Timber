package net.justmili.vnt.core.registries.client

import net.fabricmc.api.EnvType
import net.fabricmc.api.Environment
import net.fabricmc.fabric.api.event.lifecycle.v1.CommonLifecycleEvents
import net.justmili.mcl.v1.common.events.MConfigEvents
import net.justmili.vnt.VeinAndTimber
import net.justmili.vnt.content.mechanics.logic.Timber
import net.justmili.vnt.content.mechanics.logic.Veinminer
import net.justmili.vnt.content.mechanics.logic.client.TimberOutline
import net.justmili.vnt.content.mechanics.logic.client.VeinminerOutline

import net.justmili.mcl.v1.client.events.BlockOutlineRenderEvent./*? if < 1.21.11 {*/RENDER_POST/*?} else {*//*RENDER_PRE*//*?}*/ as OUTLINE_EVENT

@Environment(EnvType.CLIENT)
object ClientEventRegistry {

    fun init() {

        // Config sync
        CommonLifecycleEvents.TAGS_LOADED.register { _, _ -> refresh() }
        MConfigEvents.SYNC_RECEIVED.register { synchronizer ->
            if (synchronizer.id.namespace == VeinAndTimber.ID) {
                Veinminer.refresh()
                Timber.refresh()
                refresh()
            }
        }

        // Outline rendering
        OUTLINE_EVENT.register { context, outline, pos -> (VeinminerOutline.getRenderer(pos) ?: TimberOutline.getRenderer(pos))?.render(context, outline) ?: true }
    }

    private fun refresh() {
        VeinminerOutline.refresh()
        TimberOutline.refresh()
    }
}