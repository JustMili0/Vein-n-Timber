package net.justmili.vnt.core.registries;

import net.justmili.vnt.core.network.BreakEffectsPacket;

public class PacketRegistry {

    public static void init() {
        BreakEffectsPacket.CHANNEL.initClientboundPayload();
    }
}