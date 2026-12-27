package net.justmili.mcl.client;

import net.fabricmc.api.ClientModInitializer;
import net.justmili.mcl.core.events.bridge.ClientEventsBridge;

public class FabricClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        ClientEventsBridge.INSTANCE.init();
    }
}