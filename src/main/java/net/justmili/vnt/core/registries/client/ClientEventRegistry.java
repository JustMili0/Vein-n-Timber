package net.justmili.vnt.core.registries.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.CommonLifecycleEvents;
import net.justmili.mcl.v1.client.events.BlockOutlineRenderEvent;
import net.justmili.mcl.v1.common.events.MConfigEvents;
import net.justmili.vnt.VeinAndTimber;
import net.justmili.vnt.content.mechanics.logic.Timber;
import net.justmili.vnt.content.mechanics.logic.Veinminer;
import net.justmili.vnt.content.mechanics.logic.client.TimberOutline;
import net.justmili.vnt.content.mechanics.logic.client.VeinminerOutline;

@Environment(EnvType.CLIENT)
public class ClientEventRegistry {

    public static void init() {

        // Config sync
        CommonLifecycleEvents.TAGS_LOADED.register((registries, client) -> refresh());
        MConfigEvents.SYNC_RECEIVED.register(synchronizer -> {
            if (!synchronizer.getId().getNamespace().equals(VeinAndTimber.ID)) return;
            Veinminer.refresh();
            Timber.refresh();
            refresh();
        });

        // Outline rendering
        BlockOutlineRenderEvent./*? if < 1.21.11 {*/RENDER_POST/*?} else {*//*RENDER_PRE*//*?}*/.register((context, outline) -> {
            var pos = outline./*? if >= 1.21.11 {*//*pos()*//*?} else {*/blockPos()/*?}*/;
            var renderer = VeinminerOutline.getRenderer(pos);
            if (renderer == null) renderer = TimberOutline.getRenderer(pos);
            return renderer == null || renderer.render(context, outline);
        });
    }

    private static void refresh() {
        VeinminerOutline.refresh();
        TimberOutline.refresh();
    }
}