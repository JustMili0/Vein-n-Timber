package net.justmili.mcl.v1.common.events;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.justmili.mcl.v1.common.configlib.sync.MConfigSync;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

/**
 * Events related to Millie's Core Libraries' config library.
 */
public class MConfigEvents {

    public static final Event<Sync> SYNC_CLIENTBOUND = EventFactory.createArrayBacked(Sync.class, callbacks -> (synchronizer, player) -> {
        for (var event : callbacks) {
            event.onSync(synchronizer, player);
        }
    });

    public static final Event<SyncAll> SYNC_ALL_CLIENTBOUND = EventFactory.createArrayBacked(SyncAll.class, callbacks -> (synchronizer, server) -> {
        for (var event : callbacks) {
            event.onSync(synchronizer, server);
        }
    });

    public static final Event<SyncReceived> SYNC_RECEIVED = EventFactory.createArrayBacked(SyncReceived.class, callbacks -> synchronizer -> {
        for (var event : callbacks) {
            event.onReceived(synchronizer);
        }
    });

    @FunctionalInterface
    public interface Sync {
        void onSync(MConfigSync synchronizer, ServerPlayer player);
    }

    @FunctionalInterface
    public interface SyncAll {
        void onSync(MConfigSync synchronizer, MinecraftServer server);
    }

    @FunctionalInterface
    public interface SyncReceived {
        void onReceived(MConfigSync synchronizer);
    }
}