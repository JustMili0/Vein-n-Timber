package net.justmili.mcl.v1.common.configlib

import net.justmili.mcl.v1.common.configlib.items.CategoryItem
import net.justmili.mcl.v1.common.configlib.items.CommentItem
import net.justmili.mcl.v1.common.configlib.options.*
import net.justmili.mcl.v1.common.configlib.serializers.ConfigIO
import net.minecraft.core.Registry
import net.minecraft.server.MinecraftServer
import java.util.function.Consumer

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
        fun addIntOption(key: String) = IntOptionBuilder(loader, category, key)
        fun addFloatOption(key: String) = FloatOptionBuilder(loader, category, key)
        fun <E : Enum<E>> addEnumOption(key: String, type: Class<E>) = EnumOptionBuilder(loader, category, key, type)
        fun addArgbColorOption(key: String) = ArgbOptionBuilder(loader, category, key)
        fun <T : Any> addHolderSetOption(key: String, registry: Registry<T>) = HolderSetOptionBuilder(loader, category, key, registry)

        fun build() = loader.buildOrLoad()
    }

    class CategoryBuilder(loader: MConfigLoader, category: CategoryItem, private val child: CategoryItem) : ConfigBuilder(loader, category) {

        override fun addComment(comment: String): CategoryBuilder {
            child.comment = ConfigIO.joinComments(child.comment, comment)
            return this
        }
    }
}