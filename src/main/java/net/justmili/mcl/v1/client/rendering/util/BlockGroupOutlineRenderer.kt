package net.justmili.mcl.v1.client.rendering.util

import com.mojang.blaze3d.vertex.PoseStack
import net.fabricmc.api.EnvType
import net.fabricmc.api.Environment
import net.justmili.mcl.v1.client.util.GameUtil
import net.justmili.mcl.v1.common.search.SearchAlgorithms
import net.minecraft.client.multiplayer.ClientLevel
import net.minecraft.client.player.LocalPlayer
import net.minecraft.core.BlockPos
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.phys.shapes.*
import java.util.function.Predicate

import net.fabricmc.fabric.api.client.rendering.v1./*? if >= 26.1 {*//*level./*? if >= 26.4 {*//*LevelSubmitContext*//*?} else {*/LevelRenderContext/*?}*/*//*?} elif >= 1.21.11 {*//*world.*//*?}*//*? if < 26.1 {*/WorldRenderContext/*?}*/ as RenderContext
import /*? if < 1.21.11 {*/net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext.BlockOutlineContext as /*?} else {*//*net.minecraft.client.renderer.state.*//*?}*//*? if >= 26.1 {*//*level.*//*?}*/BlockOutlineRenderState
import /*? if >= 26.2 {*//*net.minecraft.client.renderer.rendertype.RenderType*//*?} else {*/com.mojang.blaze3d.vertex.VertexConsumer/*?}*/
import net.minecraft.client.renderer./*? if < 1.21.11 {*/LevelRenderer as ShapeRenderer/*?} elif < 26.2 {*//*ShapeRenderer*//*?} else {*//*SubmitNodeCollector*//*?}*/
import net.minecraft.client.renderer./*? if >= 1.21.11 {*//*rendertype.RenderTypes*//*?} else {*/RenderType as RenderTypes/*?}*/
import net.minecraft./*? if >= 1.21.11 {*//*util.ARGB*//*?} else {*/world.phys.Vec3/*?}*/

/**
 * Outlines a group of connected blocks matching [stateTest], including the targeted block.
 *
 * The group shape is cached per instance and refreshed every 10 ticks or when the targeted block changes.
 *
 * Call [render] in a block outline event and return its result.
 */
@Suppress("unused")
@Environment(EnvType.CLIENT)
class BlockGroupOutlineRenderer(private var stateTest: Predicate<BlockState>, private var a: Float, private var r: Float, private var g: Float, private var b: Float, private var maxRadius: Int, private var maxSize: Int, private var shouldRenderOriginal: Boolean) {
    private var originCache: BlockPos? = null
    private var tickBucketCache = 0L
    private var shapeCache: VoxelShape? = null

    // Constructor but uses default vanilla outline color
    constructor(stateTest: Predicate<BlockState>, maxRadius: Int, maxSize: Int, shouldRenderOriginal: Boolean) : this(stateTest, 0.4f, 0f, 0f, 0f, maxRadius, maxSize, shouldRenderOriginal)

    /**
     * Outlines the block group around the targeted block.
     *
     * Does nothing if the targeted block has no group.
     *
     * @return `false` if vanilla's outline should be canceled, `true` to keep it. Always `true` if nothing is outlined
     */
    fun render(context: RenderContext, outline: BlockOutlineRenderState): Boolean {
        val player = GameUtil.player
        val level = GameUtil.level
        if (level == null || player == null) return true

        val pos = outline./*? if >= 1.21.11 {*//*pos*//*?} else {*/blockPos/*?}*/()
        val pose = context./*? if >= 26.1 {*//*poseStack*//*?} elif >= 1.21.11 {*//*matrices*//*?} else {*/matrixStack/*?}*/()
        val camera = /*? if < 1.21.11 {*/Vec3(outline.cameraX(), outline.cameraY(), outline.cameraZ())/*?} else {*//*context.*//*?}*//*? if >= 26.1 {*//*levelState*//*?} elif >= 1.21.11 {*//*worldState*//*?}*//*? if >= 1.21.11 {*//*().cameraRenderState.pos*//*?}*/
        val source = context./*? if >= 26.2 {*//*submitNodeCollector*//*?} elif >= 26.1 {*//*bufferSource*//*?} else {*/consumers/*?}*/()
        /*? if < 1.21.11 {*/if (pose == null || source == null) return true/*?}*/
        val lines = /*? if < 26.2 {*/source.getBuffer(/*?}*/RenderTypes.lines()/*? if < 26.2 {*/)/*?}*/

        val shape = getCachedShape(level, player, pos, level.getBlockState(pos)) ?: return true // single block, vanilla outline is fine
        renderVoxelShape(pose, lines, /*? if >= 26.2 {*//*source, *//*?}*/shape, -camera.x, -camera.y, -camera.z)
        return shouldRenderOriginal
    }

    // Get shape of block group
    private fun buildVoxelShape(level: ClientLevel, player: LocalPlayer, origin: BlockPos, state: BlockState): VoxelShape? {
        val found = SearchAlgorithms.BREADTH_FIRST_SEARCH.search(level, origin, stateTest, maxRadius, maxSize)
        if (found.isEmpty()) return null

        val collision = CollisionContext.of(player)
        var shape = state.getShape(level, origin, collision).move(origin.x.toDouble(), origin.y.toDouble(), origin.z.toDouble())
        for (pos in found) {
            shape = Shapes.or(shape, level.getBlockState(pos).getShape(level, pos, collision).move(pos.x.toDouble(), pos.y.toDouble(), pos.z.toDouble()))
        }
        return shape
    }

    // Get cached group shape, rebuild it every 10 ticks or if the targeted block changed
    private fun getCachedShape(level: ClientLevel, player: LocalPlayer, origin: BlockPos, state: BlockState): VoxelShape? {
        val tickBucket = level.gameTime / 10L

        // Build new shape, get new origin and reset timer if needed
        if (origin != originCache || tickBucket != tickBucketCache) {
            originCache = origin.immutable()
            tickBucketCache = tickBucket
            shapeCache = buildVoxelShape(level, player, origin, state)
        }

        return shapeCache
    }

    // Draw group outlines
    private fun renderVoxelShape(pose: PoseStack, lines: /*? if < 26.2 {*/VertexConsumer/*?} else {*//*RenderType*//*?}*/, /*? if >= 26.2 {*//*collector: SubmitNodeCollector, *//*?}*/shape: VoxelShape, cameraX: Double, cameraY: Double, cameraZ: Double) {
        //? if >= 1.21.11 {
        /*val color = ARGB.colorFromFloat(a, r, g, b)
        val lineWidth = GameUtil.window.appropriateLineWidth
        *///?}

        //? if < 26.2 {
        ShapeRenderer.renderShape(pose, lines, shape, cameraX, cameraY, cameraZ, /*? if < 1.21.11 {*/r, g, b, a/*?} else {*//*color, lineWidth*//*?}*/)
        //?} else {
        /*pose.pushPose()
        pose.translate(cameraX, cameraY, cameraZ)
        collector.submitShapeOutline(pose, shape, lines, color, lineWidth, false)
        pose.popPose()
        *///?}
    }

    fun setStateTest(stateTest: Predicate<BlockState>): BlockGroupOutlineRenderer {
        this.stateTest = stateTest
        originCache = null
        return this
    }

    fun setColor(a: Float, r: Float, g: Float, b: Float): BlockGroupOutlineRenderer {
        this.a = a
        this.r = r
        this.g = g
        this.b = b
        return this
    }

    fun setBounds(maxRadius: Int, maxSize: Int): BlockGroupOutlineRenderer {
        this.maxRadius = maxRadius
        this.maxSize = maxSize
        originCache = null
        return this
    }

    fun shouldRenderOriginalOutline(shouldRenderOriginal: Boolean): BlockGroupOutlineRenderer {
        this.shouldRenderOriginal = shouldRenderOriginal
        return this
    }
}