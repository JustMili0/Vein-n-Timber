package net.justmili.vnt.core.registries.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.justmili.mcl.v1.client.util.GameUtil;
import net.justmili.mcl.v1.common.network.util.NetUtil;
import net.justmili.vnt.content.mechanics.logic.client.BreakEffectsPlayer;
import net.justmili.vnt.core.network.BreakEffectsPacket;

@Environment(EnvType.CLIENT)
public class ClientPacketRegistry {

    public static void init() {
        NetUtil.Client.initClientboundPlayReceiver(BreakEffectsPacket.CHANNEL, packet -> BreakEffectsPlayer.play(GameUtil.getLevel(), packet));
    }
}