package net.justmili.mcl.v1.common.util

import com.google.gson.JsonParseException
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import java.io.*
import java.nio.file.Path
import java.nio.file.StandardOpenOption
import java.util.function.Consumer
import kotlin.io.path.*

/**
 * Shorthand helpers for reading and writing files.
 */
@Suppress("UNUSED")
object FileIO {
    internal val LOGGER: Logger = LoggerFactory.getLogger(FileIO.javaClass)

    /**
     * Open options for reading a file. Fails if the file doesn't exist.
     */
    @JvmField val READ_ONLY = arrayOf(StandardOpenOption.READ)

    /**
     * Open options for reading a file, and creating it if it doesn't exist.
     */
    @JvmField val READ_AND_CREATE = arrayOf(StandardOpenOption.CREATE, StandardOpenOption.READ)

    /**
     * Open options for writing to a file. Fails if the file doesn't exist.
     */
    @JvmField val WRITE_ONLY = arrayOf(StandardOpenOption.WRITE, StandardOpenOption.TRUNCATE_EXISTING)

    /**
     * Open options for writing to a file, and creating it if it doesn't exist.
     */
    @JvmField val WRITE_AND_CREATE = arrayOf(StandardOpenOption.CREATE, StandardOpenOption.WRITE, StandardOpenOption.TRUNCATE_EXISTING)

    /**
     * Writes to a file, creates any missing parent folders and replaces the file if it already exists.
     *
     * Calls [logger] with the error message and returns `false` instead of throwing if the file can't be written.
     *
     * @param path   target file
     * @param writer file content write interface through [BufferedWriter]
     * @param logger called with the error message
     *
     * @return `true` if the file was written, `false` if it failed
     */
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

    /**
     * Writes the content of a file through a [BufferedWriter]. Used by [write].
     */
    fun interface FileWrite {
        @Throws(IOException::class) fun accept(writer: BufferedWriter)
    }

    /**
     * Reads from a file.
     *
     * Calls [logger] with the error message and returns `null` instead of throwing if the file can't be read or parsed.
     *
     * @param path   target file
     * @param reader file content read interface through [BufferedReader]
     * @param logger called with the error message
     *
     * @return [reader]'s returned content, or `null` if it failed
     */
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

    /**
     * Reads the content of a file through a [BufferedReader] and returns what it parsed. Used by [read].
     */
    fun interface FileRead<T> {
        @Throws(IOException::class) fun accept(reader: BufferedReader): T
    }

    /**
     * Opens a buffered reader for a file.
     *
     * Throws [IOException] if the file doesn't exist or can't be opened. See [read] for a version that doesn't throw.
     */
    @JvmStatic
    fun bufferedReader(path: Path): BufferedReader = path.bufferedReader(options = READ_ONLY)

    /**
     * Opens a buffered writer for a file. Creates the file if it doesn't exist, and replaces its content if it does.
     *
     * Doesn't create missing parent folders. Throws [IOException] if they don't exist or the file can't be opened. See [write] for a version that creates them and doesn't throw.
     */
    @JvmStatic
    fun bufferedWriter(path: Path): BufferedWriter = path.bufferedWriter(options = WRITE_AND_CREATE)

    internal fun fail(path: Path, action: String, message: String?) {
        LOGGER.error("Could not $action '{}': {}", path, message)
    }
}