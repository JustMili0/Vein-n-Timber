package net.justmili.vnt;

import net.fabricmc.api.ModInitializer;
import net.justmili.mcl.v1.common.resources.util.IdUtil;
import net.justmili.mcl.v1.common.util.ModUtil;
import net.justmili.vnt.config.Config;
import net.justmili.vnt.core.registries.EventRegistry;
import net.justmili.vnt.core.registries.PacketRegistry;
import net.minecraft.resources.ResourceLocation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class VeinAndTimber implements ModInitializer {
    public static final Logger LOGGER = LoggerFactory.getLogger(VeinAndTimber.class);
    public static final String ID = "vein_n_timber";
    public static final String NAME = "Vein n' Timber";
    public static final String BUILD = "1.1.0-beta.4";

    @Override
    public void onInitialize() {
        ModUtil.specialInitMessage(LOGGER, NAME, ID, BUILD, ModUtil.VersionType.CUSTOM);
        Config.INSTANCE.initCommonClient();
        Config.INSTANCE.initCommonServer();
        PacketRegistry.INSTANCE.init();
        EventRegistry.INSTANCE.init();
    }

    public static ResourceLocation asId(String path) {
        return IdUtil.asIdOf(ID, path);
    }
}