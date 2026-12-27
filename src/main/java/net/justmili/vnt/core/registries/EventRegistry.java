package net.justmili.vnt.core.registries;

import net.fabricmc.fabric.api.event.lifecycle.v1.CommonLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.justmili.mcl.v1.common.events.PlayerEvents;
import net.justmili.vnt.config.Config;
import net.justmili.vnt.content.mechanics.logic.Timber;
import net.justmili.vnt.content.mechanics.logic.Veinminer;

public class EventRegistry {

    public static void init() {
        PlayerEvents.BREAK_BLOCK.register(Veinminer::mineOreVein);
        PlayerEvents.BREAK_BLOCK.register(Timber::chopDownTree);

        CommonLifecycleEvents.TAGS_LOADED.register((registries, client) -> refresh());
        ServerLifecycleEvents.END_DATA_PACK_RELOAD.register((server, resources, success) -> {
            Config.COMMON_CLIENT.reload(server);
            Config.COMMON_SERVER.reload(server);
            refresh();
        });
    }

    private static void refresh() {
        Veinminer.refresh();
        Timber.refresh();
    }
}