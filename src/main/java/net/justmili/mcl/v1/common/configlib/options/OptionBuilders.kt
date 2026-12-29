package net.justmili.mcl.v1.common.configlib.options

import com.mojang.serialization.Codec
import net.justmili.mcl.v1.common.configlib.MConfigLoader
import net.justmili.mcl.v1.common.configlib.items.CategoryItem
import net.justmili.mcl.v1.common.configlib.serializers.ConfigIO
import net.justmili.mcl.v1.common.datafixer.codec.*
import net.justmili.mcl.v1.common.util.Colors
import net.minecraft.core.Registry
import net.minecraft.tags.TagKey
import net.minecraft.util.ExtraCodecs
import net.minecraft.util.ExtraCodecs.TagOrElementLocation
import java.awt.Color

abstract class OptionBuilder<O : Any, B : OptionBuilder<O, B>>(protected val loader: MConfigLoader, private val category: CategoryItem, protected val key: String, protected val codec: Codec<O>) {
    private var defaultValue: O? = null
    protected var flagId = 0
    private var comment: String? = null

    protected fun self() = this as B

    protected fun setDefaultValue(value: O): B {
        this.defaultValue = value
        return self()
    }

    protected open fun getLimit(): OptionBounds<O>? = null

    protected open fun create(value: O, limit: OptionBounds<O>?) = ConfigOption(key, value, codec, limit, flagId, loader)

    fun addFlags(vararg flags: OptionFlags): B {
        for (flag in flags) {
            flagId = flagId or flag.id
        }
        return self()
    }

    fun addComment(comment: String): B {
        this.comment = ConfigIO.joinComments(this.comment, comment)
        return self()
    }

    open fun buildOption(): ConfigOption<O> {
        val value = checkNotNull(defaultValue) { "Config option '$key' has no default value." }
        val limit = getLimit()
        require(limit == null || limit.clamp(value) == value) { "Default value '$value' of config option '$key' does not meet its own limits." }

        val option = create(value, limit)
        option.comment = comment

        category.add(option)
        return option
    }
}

class BooleanOptionBuilder(loader: MConfigLoader, cat: CategoryItem, key: String) : OptionBuilder<Boolean, BooleanOptionBuilder>(loader, cat, key, Codec.BOOL) {
    override fun getLimit() = BooleanBounds
    fun setDefault(value: Boolean) = setDefaultValue(value)
}

class IntOptionBuilder(loader: MConfigLoader, cat: CategoryItem, key: String) : OptionBuilder<Int, IntOptionBuilder>(loader, cat, key, Codec.INT) {
    fun setDefault(value: Int) = setDefaultValue(value)
}

class FloatOptionBuilder(loader: MConfigLoader, cat: CategoryItem, key: String) : OptionBuilder<Float, FloatOptionBuilder>(loader, cat, key, Codec.FLOAT) {
    fun setDefault(value: Float) = setDefaultValue(value)
}

class EnumOptionBuilder<E : Enum<E>>(loader: MConfigLoader, cat: CategoryItem, key: String, private val enum: Class<E>) : OptionBuilder<E, EnumOptionBuilder<E>>(loader, cat, key, EnumCodec.of(enum)) {
    override fun getLimit() = EnumBounds(enum)
    fun setDefault(value: E) = setDefaultValue(value)
}

class ArgbOptionBuilder(loader: MConfigLoader, cat: CategoryItem, key: String) : OptionBuilder<Color, ArgbOptionBuilder>(loader, cat, key, ColorCodec.ARGB_HEX) {
    override fun getLimit() = ArgbBounds
    override fun create(value: Color, limit: OptionBounds<Color>?) = ColorConfigOption(key, value, codec, limit, flagId, loader)
    override fun buildOption() = super.buildOption() as ColorConfigOption
    fun setDefault(hex: String) = setDefaultValue(Colors.hexToColor(hex, true))
    fun setDefault(argb: Int) = setDefaultValue(Color(argb, true))
    fun setDefault(a: Float, r: Float, g: Float, b: Float) = setDefaultValue(Color(r, g, b, a))
}

class HolderSetOptionBuilder<T : Any>(loader: MConfigLoader, cat: CategoryItem, key: String, private val registry: Registry<T>) :
    OptionBuilder<@JvmSuppressWildcards List<TagOrElementLocation>, HolderSetOptionBuilder<T>>(loader, cat, key, ListCodec.of(ExtraCodecs.TAG_OR_ELEMENT_ID, true)) {
    private val defaults = ArrayList<TagOrElementLocation>()

    override fun getLimit() = UniqueBounds<TagOrElementLocation>()
    override fun create(value: List<TagOrElementLocation>, limit: OptionBounds<List<TagOrElementLocation>>?) = HolderSetConfigOption(key, ListCodec.normalize(value, true), codec, limit, flagId, loader, registry)

    override fun buildOption(): HolderSetConfigOption<T> {
        setDefaultValue(defaults.toList())
        return super.buildOption() as HolderSetConfigOption<T>
    }

    @SafeVarargs
    fun addDefault(vararg tags: TagKey<T>): HolderSetOptionBuilder<T> {
        for (tag in tags) defaults.add(TagOrElementLocation(tag.location(), true))
        return this
    }
}