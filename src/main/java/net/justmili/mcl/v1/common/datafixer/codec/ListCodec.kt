package net.justmili.mcl.v1.common.datafixer.codec

import com.mojang.datafixers.util.Pair
import com.mojang.serialization.*
import java.util.List.copyOf

object ListCodec {

    @JvmStatic
    fun <E : Any> of(entry: Codec<E>, collapse: Boolean): Codec<List<E>> = Codec.of(entry.listOf(), object : Decoder<List<E>> {
        override fun <T : Any> decode(ops: DynamicOps<T>, input: T): DataResult<Pair<List<E>, T>> {
            val entries = ops.getList(input)
            if (!entries.result().isPresent) return entry.decode(ops, input).map { pair -> pair.mapFirst { normalize(listOf(it), collapse) } }

            return entries.map { consumer ->
                val valid = ArrayList<E>()
                consumer.accept { element -> entry.parse(ops, element).result().ifPresent { valid.add(it) } }
                Pair.of(normalize(valid, collapse), input)
            }
        }
    })

    @JvmStatic
    fun <E : Any> normalize(list: List<E>, collapse: Boolean): List<E> {
        if (!collapse) return copyOf(list)
        val unique = LinkedHashSet(list)
        return copyOf(if (unique.size == list.size) list else unique)
    }
}