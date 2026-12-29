package net.justmili.mcl.v1.common.resources.util

import net.minecraft.core.Registry
import net.minecraft.core.registries.Registries
import net.minecraft.resources.ResourceKey
import net.minecraft.resources.ResourceLocation
import net.minecraft.tags.TagKey
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.state.BlockState
import java.util.function.Predicate

object TagUtil {

    @JvmStatic
    fun <T : Any> create(registries: ResourceKey<out Registry<T>>, id: ResourceLocation): TagKey<T> = TagKey.create(registries, id)

    @JvmStatic
    fun block(id: ResourceLocation): TagKey<Block> = create(Registries.BLOCK, id)

    @JvmStatic
    fun hasSimilarBlockTags(state: BlockState, tag: TagKey<Block>): Predicate<BlockState> {
        val tagId = tag.location()
        val suffix = "_" + tagId.path
        val prefix = tagId.path + "/"
        val similarTags = ArrayList<TagKey<Block>>()
        for (key in state.tags/*? if >= 26.1 {*//*()*//*?}*/.iterator()) {
            val id = key.location()
            val path = id.path
            if (path.startsWith(prefix) || path.endsWith(suffix)) similarTags.add(key)
        }
        return Predicate { other -> other.block == state.block || similarTags.any { other.`is`(it) } }
    }
}