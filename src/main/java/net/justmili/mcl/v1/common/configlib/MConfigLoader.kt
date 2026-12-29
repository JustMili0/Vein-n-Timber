package net.justmili.mcl.v1.common.configlib

import net.justmili.mcl.v1.common.configlib.items.CategoryItem
import net.justmili.mcl.v1.common.configlib.serializers.*
import net.justmili.mcl.v1.common.configlib.sync.MConfigSync
import net.justmili.mcl.v1.common.resources.util.IdUtil
import net.justmili.mcl.v1.common.util.Platform
import net.minecraft.server.MinecraftServer
import java.nio.file.Path
import kotlin.io.path.exists
import kotlin.io.path.nameWithoutExtension

class MConfigLoader(val modId: String, val customFileName: String?, val configType: ConfigTypes, val fileType: FileTypes, val createSubDirectory: Boolean) {
    val path: Path
    val sync: MConfigSync?
    val root = CategoryItem("root", null)
    private val serializer = Json5IO

    init {
        val configDir = Platform.CONFIG_DIR
        val directory = if (createSubDirectory) configDir.resolve(modId) else configDir
        val usesSuffix = customFileName != null || !createSubDirectory
        val fileName = customFileName ?: modId

        this.path = getPath(directory, fileName, configType.type, fileType.extension, usesSuffix)
        if (!CLAIMED_PATHS.add(path)) MConfigLogger.pathInUse(path)

        // The id is the same on both sides as long as both have the same mod and file name
        this.sync = if (configType == ConfigTypes.SERVER_PRIORITY_COMMON) MConfigSync(IdUtil.asIdOf(modId, path.nameWithoutExtension), root, path) else null
    }

    internal fun tryWrite(): Boolean {
        return synchronized(path) { serializer.write(path, root) }
    }

    internal fun tryRead(): Boolean {
        return synchronized(path) { serializer.read(path, root) }
    }

    fun reload(server: MinecraftServer?): Boolean {
        val read = if (path.exists()) tryRead() else {
            tryWrite()
            false
        }

        // Send updated values to players
        if (read) sync?.sendToAll(server)
        return read
    }

    internal fun buildOrLoad() {
        serializer.validate(path, root)
        if (path.exists()) {
            if (tryRead()) tryWrite()
        } else {
            tryWrite()
        }
    }

    private fun getPath(directory: Path, fileName: String, suffix: String, extension: String, usesSuffix: Boolean): Path {
        val file = if (usesSuffix) "$fileName-$suffix" else suffix
        return directory.resolve(file + extension)
    }

    companion object {
        private val CLAIMED_PATHS: MutableSet<Path> = HashSet()
    }
}