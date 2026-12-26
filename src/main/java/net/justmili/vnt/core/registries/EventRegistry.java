package net.justmili.vnt.core.registries;

import net.justmili.vnt.content.mechanics.logic.Timber;
import net.justmili.vnt.content.mechanics.logic.Veinminer;
import net.justmili.mcl.v1.common.events.PlayerEvents;

public class EventRegistry {

    public static void init() {
        PlayerEvents.BREAK_BLOCK.register(Veinminer::mineOreVein);
        PlayerEvents.BREAK_BLOCK.register(Timber::chopDownTree);
    }
}