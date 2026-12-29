package net.justmili.mcl.v1.common.events;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.justmili.mcl.v1.common.configlib.sync.MConfigSync;

public class MConfigEvents {

    public static final Event<SyncReceived> SYNC_RECEIVED = EventFactory.createArrayBacked(SyncReceived.class, callbacks -> synchronizer -> {
        for (var event : callbacks) {
            event.onReceived(synchronizer);
        }
    });

    @FunctionalInterface
    public interface SyncReceived {
        void onReceived(MConfigSync synchronizer);
    }
}