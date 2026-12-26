package net.justmili.mcl.v1.common.resources.util

import net.minecraft.tags.TagKey
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.state.BlockState
import java.util.function.Predicate

@Suppress("UNUSED")
object TagUtil {

    /**
     * Creates a predicate for blocks similar to [state].
     *
     * A block matches if it is the same block as [state], or has a tag that [state] has from the group of [tag].
     * The tags in a group are the ones in the same namespace named `<name>_<path>` or `<path>/<name>`, where `<path>` is the path of [tag].
     *
     * @param state block state to find similar blocks for
     * @param tag   tag naming the group. Only its id is used, [state] does not have to be in it
     *
     * @return predicate that is `true` for blocks similar to [state]
     */
    @JvmStatic
    fun hasSimilarBlockTags(state: BlockState, tag: TagKey<Block>): Predicate<BlockState> {
        val tagId = tag.location()
        val namespace = tagId.namespace
        val suffix = "_" + tagId.path
        val prefix = tagId.path + "/"
        val similarTags = ArrayList<TagKey<Block>>()
        for (key in state.tags/*? if >= 26.1 {*//*()*//*?}*/.iterator()) {
            val id = key.location()
            val path = id.path
            if (id.namespace == namespace && (path.startsWith(prefix) || path.endsWith(suffix))) similarTags.add(key)
        }
        return Predicate { other -> other.block == state.block || similarTags.any { other.`is`(it) } }
    }
}