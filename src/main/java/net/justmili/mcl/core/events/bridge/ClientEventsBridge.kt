package net.justmili.mcl.core.events.bridge

import net.justmili.mcl.v1.client.events.BlockOutlineRenderEvent
import net.minecraft.world.phys.BlockHitResult

import net.fabricmc.fabric.api.client.rendering.v1./*? if >= 26.1 {*//*level.LevelRenderEvents*//*?} elif >= 1.21.11 {*//*world.*//*?}*//*? if < 26.1 {*/WorldRenderEvents as LevelRenderEvents/*?}*/
/*? if >= 26.2 {*//*import net.fabricmc.fabric.api.client.rendering.v1.level.LevelExtractionEvents*//*?}*/

object ClientEventsBridge {

    fun init() {
        LevelRenderEvents.BEFORE_BLOCK_OUTLINE.register { context, outline -> /*? if >= 1.21.11 {*//*BlockOutlineRenderEvent.RENDER_PRE.invoker().onStartRender(context, outline.pos(), outline)*//*?} else {*/outline !is BlockHitResult || BlockOutlineRenderEvent.RENDER_PRE.invoker().onStartRender(context, outline.blockPos, outline)/*?}*/ }
        //? if >= 1.21.11 {
        /*/*? if >= 26.2 {*//*LevelExtractionEvents*//*?} else {*/LevelRenderEvents/*?}*/.AFTER_BLOCK_OUTLINE_EXTRACTION.register { context, hitResult -> if (hitResult is BlockHitResult) BlockOutlineRenderEvent.EXTRACTION_POST.invoker().onEndExtraction(context, hitResult.blockPos, hitResult) }
        *///?} else {
        LevelRenderEvents.BLOCK_OUTLINE.register { context, outline -> BlockOutlineRenderEvent.RENDER_POST.invoker().onEndRender(context, outline.blockPos(), outline) }
        //?}
    }
}