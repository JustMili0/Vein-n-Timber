package net.justmili.mcl.v1.common.configlib.converter

import com.google.gson.JsonElement
import com.google.gson.JsonPrimitive
import com.mojang.serialization.JsonOps
import net.justmili.mcl.v1.common.configlib.MConfigLogger
import net.justmili.mcl.v1.common.configlib.items.CategoryItem
import net.justmili.mcl.v1.common.configlib.options.ConfigOption
import net.justmili.mcl.v1.common.util.Platform
import java.nio.file.Path

class OldConfigLoader {
    private val converters: MutableList<OldConfigConverter> = ArrayList(1)
    private var readable: List<OldConfigConverter> = emptyList()

    fun add(oldPath: Path, deleteOldFile: Boolean) {
        converters.add(OldConfigConverter(Platform.CONFIG_DIR.resolve(oldPath), deleteOldFile))
    }

    fun importInto(root: CategoryItem) {
        readable = converters.filter { it.read() }
        if (readable.isNotEmpty()) importValues(root)
    }

    // Only old files that were read successfully are ever deleted
    fun deleteConverted() {
        for (converter in readable) {
            if (converter.deleteAfter) converter.delete()
        }
    }

    private fun importValues(root: CategoryItem) {
        for (option in root.getChildren()) {
            val oldKey = option.oldKey ?: continue
            val value = findValue(oldKey) ?: continue
            if (!loadOldValue(option, value)) MConfigLogger.invalidValue(option, oldKey)
        }
    }

    private fun findValue(oldKey: String): JsonElement? {
        for (converter in readable) {
            val value = converter.find(oldKey)
            if (value != null) return value
        }
        return null
    }

    // Falls back to text parsing so values stored as text (properties files, "5" instead of 5) still convert
    private fun loadOldValue(option: ConfigOption<*>, value: JsonElement): Boolean {
        return option.load(JsonOps.INSTANCE, value) || (value is JsonPrimitive && option.loadText(value.asString))
    }
}