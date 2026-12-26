package net.justmili.vnt.core.registries.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.justmili.mcl.v1.client.events.BlockOutlineRenderEvent;
import net.justmili.vnt.client.renderer.OreVeinOutline;
import net.justmili.vnt.client.renderer.TreeTrunkOutline;

@Environment(EnvType.CLIENT)
public class ClientEventRegistry {

    public static void init() {
        BlockOutlineRenderEvent./*? if < 1.21.11 {*/RENDER_POST/*?} else {*//*RENDER_PRE*//*?}*/.register((context, outline) -> {
            var pos = outline./*? if >= 1.21.11 {*//*pos()*//*?} else {*/blockPos()/*?}*/;
            var renderer = OreVeinOutline.getRenderer(pos);
            if (renderer == null) renderer = TreeTrunkOutline.getRenderer(pos);
            return renderer == null || renderer.render(context, outline);
        });
    }
}