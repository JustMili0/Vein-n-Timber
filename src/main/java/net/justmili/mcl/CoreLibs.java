package net.justmili.mcl;

import net.fabricmc.api.ModInitializer;
import net.justmili.mcl.v1.common.configlib.sync.MConfigSync;
import net.justmili.mcl.v1.common.resources.util.IdUtil;
import net.justmili.mcl.v1.common.util.ModUtil;
import net.justmili.mcl.v1.common.world.util.TickUtil;
import net.minecraft.resources.ResourceLocation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class CoreLibs implements ModInitializer {
    public static final Logger LOGGER = LoggerFactory.getLogger(CoreLibs.class);
    public static final String ID = "corelibs";
    public static final String NAME = "Millie's Core Libraries";
    public static final String BUILD = "1.0.16b";

    @Override
    public void onInitialize() {
        ModUtil.specialInitMessage(LOGGER, NAME, ID, BUILD, ModUtil.VersionType.INTEGRATED);
        TickUtil.INSTANCE.initServerQueue$Vein_n__Timber_VeinAndTimber();
        MConfigSync.initClientbound();
    }

    public static ResourceLocation asId(String path) {
        return IdUtil.asIdOf(ID, path);
    }
}