package net.justmili.mcl.v1.common.configlib.items

import net.justmili.mcl.v1.common.configlib.options.ConfigOption

class CategoryItem(val name: String, var comment: String?) : ConfigItem {
    val children: MutableList<ConfigItem> = ArrayList()

    fun add(item: ConfigItem) {
        val itemName = getItemName(item)
        if (itemName != null) {
            for (child in children) {
                require(getItemName(child) != itemName) { "Config option or category '$itemName' already exists in category '$name'." }
            }
        }
        children.add(item)
    }

    // All options in this category and its subcategories
    fun getChildren(): Sequence<ConfigOption<*>> = children.asSequence().flatMap { item ->
        when (item) {
            is ConfigOption<*> -> sequenceOf(item)
            is CategoryItem -> item.getChildren()
            else -> emptySequence()
        }
    }

    // Item name by type
    private fun getItemName(item: ConfigItem): String? {
        return when (item) {
            is ConfigOption<*> -> item.key
            is CategoryItem -> item.name
            else -> null
        }
    }
}