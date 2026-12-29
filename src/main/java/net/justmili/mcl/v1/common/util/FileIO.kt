package net.justmili.mcl.v1.common.util

import com.google.gson.JsonParseException
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import java.io.*
import java.nio.file.Path
import java.nio.file.StandardOpenOption
import java.util.function.Consumer
import kotlin.io.path.*

object FileIO {

    internal val LOGGER: Logger = LoggerFactory.getLogger(FileIO.javaClass)

    @JvmField val READ_ONLY = arrayOf(StandardOpenOption.READ)

    @JvmField val WRITE_AND_CREATE = arrayOf(StandardOpenOption.CREATE, StandardOpenOption.WRITE, StandardOpenOption.TRUNCATE_EXISTING)

    @JvmStatic
    @JvmOverloads
    fun write(path: Path, writer: FileWrite, logger: Consumer<String?> = Consumer { msg -> fail(path, "write", msg) }): Boolean {
        try {
            val parent = path.toAbsolutePath().parent
            if (parent != null) parent.createDirectories()
            bufferedWriter(path).use { content -> writer.accept(content) }
            return true
        } catch (e: IOException) {
            logger.accept(e.message)
            return false
        }
    }

    @JvmStatic
    @JvmOverloads
    fun <T : Any> read(path: Path, reader: FileRead<T>, logger: Consumer<String?> = Consumer { msg -> fail(path, "read", msg) }): T? {
        return try {
            path.bufferedReader(options = READ_ONLY).use { reader.accept(it) }
        } catch (e: IOException) {
            logger.accept(e.message)
            null
        } catch (e: JsonParseException) {
            logger.accept(e.message)
            null
        } catch (e: IllegalArgumentException) {
            logger.accept(e.message)
            null
        }
    }

    @JvmStatic
    fun bufferedReader(path: Path): BufferedReader = path.bufferedReader(options = READ_ONLY)

    @JvmStatic
    fun bufferedWriter(path: Path): BufferedWriter = path.bufferedWriter(options = WRITE_AND_CREATE)

    internal fun fail(path: Path, action: String, message: String?) {
        LOGGER.error("Could not $action '{}': {}", path, message)
    }

    fun interface FileWrite {
        @Throws(IOException::class) fun accept(writer: BufferedWriter)
    }

    fun interface FileRead<T> {
        @Throws(IOException::class) fun accept(reader: BufferedReader): T
    }
}