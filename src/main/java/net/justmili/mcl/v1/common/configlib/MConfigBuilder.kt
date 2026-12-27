package net.justmili.mcl.v1.common.configlib

import com.mojang.serialization.Codec
import net.justmili.mcl.v1.common.configlib.items.CategoryItem
import net.justmili.mcl.v1.common.configlib.items.CommentItem
import net.justmili.mcl.v1.common.configlib.options.*
import net.justmili.mcl.v1.common.configlib.serializers.ConfigIO
import net.minecraft.core.Registry
import net.minecraft.server.MinecraftServer
import java.nio.file.Path
import java.util.function.Consumer

@Suppress("unused")
class MConfigBuilder @JvmOverloads constructor(val modId: String, val customFileName: String? = null, val configType: ConfigTypes, val fileType: FileTypes, val createSubDirectory: Boolean = false) {
    private val loader = MConfigLoader(modId, customFileName, configType, fileType, createSubDirectory)

    fun get() = this

    fun create() = ConfigBuilder(loader, loader.root)

    fun create(content: Consumer<ConfigBuilder>): ConfigBuilder {
        val root = create()
        content.accept(root)
        return root
    }

    fun reload(server: MinecraftServer?) = loader.reload(server)

    @JvmOverloads fun tryConvertOldConfig(oldPath: String, deleteOldFile: Boolean = true): MConfigBuilder {
        loader.addForConversion(Path.of(oldPath), deleteOldFile)
        return this
    }

    open class ConfigBuilder(private val loader: MConfigLoader, private val category: CategoryItem) {

        open fun addComment(comment: String): ConfigBuilder {
            category.add(CommentItem(comment))
            return this
        }

        fun addCategory(name: String, content: Consumer<ConfigBuilder>): CategoryBuilder {
            val child = CategoryItem(name, null)
            category.add(child)
            content.accept(ConfigBuilder(loader, child))
            return CategoryBuilder(loader, category, child)
        }

        fun addBoolOption(key: String) = BooleanOptionBuilder(loader, category, key)
        fun addStringOption(key: String) = StringOptionBuilder(loader, category, key)
        fun addIntOption(key: String) = IntOptionBuilder(loader, category, key)
        fun addLongOption(key: String) = LongOptionBuilder(loader, category, key)
        fun addFloatOption(key: String) = FloatOptionBuilder(loader, category, key)
        fun addDoubleOption(key: String) = DoubleOptionBuilder(loader, category, key)
        fun <E : Enum<E>> addEnumOption(key: String, type: Class<E>) = EnumOptionBuilder(loader, category, key, type)
        fun addRgbColorOption(key: String) = RgbOptionBuilder(loader, category, key)
        fun addArgbColorOption(key: String) = ArgbOptionBuilder(loader, category, key)
        @JvmOverloads fun <E : Any> addListOption(key: String, codec: Codec<E>, collapse: Boolean = false) = ListOptionBuilder(loader, category, key, codec, collapse)
        fun <T : Any> addHolderSetOption(key: String, registry: Registry<T>) = HolderSetOptionBuilder(loader, category, key, registry)
        fun <T : Any> addOption(key: String, codec: Codec<T>) = CodecOptionBuilder(loader, category, key, codec)

        fun build() = loader.buildOrLoad()
    }

    class CategoryBuilder(loader: MConfigLoader, category: CategoryItem, private val child: CategoryItem) : ConfigBuilder(loader, category) {

        override fun addComment(comment: String): CategoryBuilder {
            child.comment = ConfigIO.joinComments(child.comment, comment)
            return this
        }
    }
}