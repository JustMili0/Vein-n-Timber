package net.justmili.mcl.v1.common.configlib

import net.justmili.mcl.v1.common.configlib.converter.OldConfigLoader
import net.justmili.mcl.v1.common.configlib.items.CategoryItem
import net.justmili.mcl.v1.common.configlib.serializers.*
import net.justmili.mcl.v1.common.configlib.sync.MConfigSync
import net.justmili.mcl.v1.common.events.MConfigEvents
import net.justmili.mcl.v1.common.util.Platform
import net.minecraft.server.MinecraftServer
import java.nio.file.Path
import kotlin.io.path.exists
import kotlin.io.path.nameWithoutExtension

class MConfigLoader(val modId: String, val customFileName: String?, val configType: ConfigTypes, val fileType: FileTypes, val createSubDirectory: Boolean) {
    val path: Path
    val sync: MConfigSync?
    val root = CategoryItem("root", null)
    private val serializer = getSerializer(fileType)
    private var convertLoader: OldConfigLoader? = null

    init {
        val configDir = Platform.CONFIG_DIR
        val directory = if (createSubDirectory) configDir.resolve(modId) else configDir
        val usesSuffix = customFileName != null || !createSubDirectory
        val fileName = customFileName ?: modId

        this.path = getPath(directory, fileName, configType.type, fileType.extension, usesSuffix)
        if (!CLAIMED_PATHS.add(path)) MConfigLogger.pathInUse(path)

        // The id is the same on both sides as long as both have the same mod and file name
        this.sync = if (configType == ConfigTypes.SERVER_PRIORITY_COMMON) MConfigSync("$modId:${path.nameWithoutExtension}", root, path) else null
    }

    internal fun addForConversion(oldPath: Path, deleteOldFile: Boolean) {
        val oldConfigs = convertLoader ?: OldConfigLoader().also { this.convertLoader = it }
        oldConfigs.add(oldPath, deleteOldFile)
    }

    internal fun tryWrite(): Boolean {
        val write = synchronized(path) { serializer.write(path, root) }
        MConfigEvents.WRITE.invoker().onWrite(this, write)
        return write
    }

    internal fun tryRead(): Boolean {
        val read = synchronized(path) { serializer.read(path, root) }
        MConfigEvents.READ.invoker().onRead(this, read)
        return read
    }

    fun reload(server: MinecraftServer?): Boolean {
        val read = if (path.exists()) tryRead() else {
            tryWrite()
            false
        }
        MConfigEvents.RELOAD.invoker().onReload(this, read)

        // Send updated values to players
        if (read) sync?.sendToAll(server)
        return read
    }

    internal fun buildOrLoad() {
        serializer.validate(path, root)
        if (path.exists()) {
            if (tryRead()) tryWrite()
        } else {
            convertLoader?.importInto(root)
            if (tryWrite()) convertLoader?.deleteConverted()
        }
        convertLoader = null
        MConfigEvents.LOAD.invoker().onLoad(this)
    }

    private fun getSerializer(fileType: FileTypes): ConfigIO {
        return when (fileType) {
            FileTypes.JSON -> JsonIO
            FileTypes.JSON5 -> Json5IO
            FileTypes.PROPERTIES -> PropertiesIO
            FileTypes.TOML -> TomlIO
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