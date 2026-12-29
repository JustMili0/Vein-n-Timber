package net.justmili.mcl.v1.client.events

import net.fabricmc.fabric.api.event.Event
import net.fabricmc.fabric.api.event.EventFactory
import net.minecraft.core.BlockPos
import net.minecraft.world.phys.BlockHitResult

import net.fabricmc.fabric.api.client.rendering.v1./*? if >= 26.1 {*//*level./*? if >= 26.4 {*//*LevelSubmitContext*//*?} else {*/LevelRenderContext/*?}*/*//*?} elif >= 1.21.11 {*//*world.*//*?}*//*? if < 26.1 {*/WorldRenderContext/*?}*/ as RenderContext
import /*? if < 1.21.11 {*/net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext.BlockOutlineContext as /*?} else {*//*net.minecraft.client.renderer.state.*//*?}*//*? if >= 26.1 {*//*level.*//*?}*/BlockOutlineRenderState
/*? if >= 1.21.11 {*//*import net.fabricmc.fabric.api.client.rendering.v1./*? if >= 26.1 {*//*level.LevelExtractionContext*//*?} else {*/world.WorldExtractionContext as LevelExtractionContext/*?}*/*//*?}*/

object BlockOutlineRenderEvent {

    @JvmField
    val RENDER_PRE: Event<RenderPre> = EventFactory.createArrayBacked(RenderPre::class.java, RenderPre { _, _, _ -> true }) { callbacks -> { context, pos, target ->
        callbacks.map { it.onStartRender(context, pos, target) }.all { it } }
    }

    //? if >= 1.21.11 {
    /*@JvmField
    val EXTRACTION_POST: Event<ExtractionPost> = EventFactory.createArrayBacked(ExtractionPost::class.java) { callbacks -> { context, pos, hitResult ->
        callbacks.forEach { it.onEndExtraction(context, pos, hitResult) } }
    }

    fun interface ExtractionPost {
        fun onEndExtraction(context: LevelExtractionContext, pos: BlockPos, hitResult: BlockHitResult)
    }
    *///?} else {
    @JvmField
    val RENDER_POST: Event<RenderPost> = EventFactory.createArrayBacked(RenderPost::class.java, RenderPost { _, _, _ -> true }) { callbacks -> { context, pos, outline ->
        callbacks.map { it.onEndRender(context, pos, outline) }.all { it } }
    }

    fun interface RenderPost {
        fun onEndRender(context: RenderContext, pos: BlockPos, outline: BlockOutlineRenderState): Boolean
    }
    //?}

    fun interface RenderPre {
        fun onStartRender(context: RenderContext, pos: BlockPos, /*? if >= 1.21.11 {*//*outline: BlockOutlineRenderState*//*?} else {*/hitResult: BlockHitResult/*?}*/): Boolean
    }
}