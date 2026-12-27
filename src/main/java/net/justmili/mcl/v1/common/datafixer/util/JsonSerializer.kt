package net.justmili.mcl.v1.common.datafixer.util

import com.google.gson.*
import com.mojang.serialization.Codec
import com.mojang.serialization.JsonOps
import net.justmili.mcl.v1.common.util.FileIO
import java.nio.file.Path
import java.util.*
import java.util.function.Consumer
import kotlin.io.path.exists

/**
 * Shorthand helpers for reading and writing JSON files with [Codec]s.
 */
object JsonSerializer {
    private val GSON = GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create()

    /**
     * Reads a JSON file as a raw [JsonElement] tree, without a [Codec].
     *
     * Calls [logger] with the error message. Returns empty without logging if the file doesn't exist.
     *
     * @param path   target file
     * @param logger called with the error message
     *
     * @return the parsed tree, or empty if it failed
     */
    @JvmStatic
    @JvmOverloads
    fun readTree(path: Path, logger: Consumer<String?> = Consumer { msg -> fail(path, "read", msg) }): Optional<JsonElement> {
        if (!path.exists()) return Optional.empty()
        return Optional.ofNullable(FileIO.read(path, { reader -> JsonParser.parseReader(reader) }) { msg -> logger.accept(msg) })
    }

    /**
     * Reads a JSON file through a [Codec].
     *
     * Calls [logger] with every error message. Returns empty without logging if the file doesn't exist.
     *
     * @param path        target file
     * @param codec       codec to parse the file with
     * @param logger      called with every error message
     * @param keepPartial whether to keep what could be parsed if parts of the file are invalid
     *
     * @return the parsed content, or empty if it failed
     */
    @JvmStatic
    @JvmOverloads
    fun <T : Any> read(path: Path, codec: Codec<T>, logger: Consumer<String?> = Consumer { msg -> fail(path, "read", msg) }, keepPartial: Boolean = true): Optional<T> {
        return readTree(path, logger).map { json ->
            val result = codec.parse(JsonOps.INSTANCE, json)
            if (keepPartial) {
                // If keep partial, give full result or partial if something fails...
                result.resultOrPartial { e -> logger.accept(e) }.orElse(null)
            } else {
                // ...Otherwise, return result or null
                result.error().ifPresent { e -> logger.accept(e.message()) }
                result.result().orElse(null)
            }
        }
    }

    /**
     * Writes content to a JSON file through a [Codec]. Creates any missing parent folders and replaces the file if it already exists.
     *
     * Writes wht could be encoded, and fails if the file can't be written to or nothing could be encoded. See [FileIO.write].
     *
     * @param path    target file
     * @param content content to write
     * @param codec   codec to encode [content] with
     *
     * @return `true` if the file was written
     */
    @JvmStatic
    fun <T> write(path: Path, content: T, codec: Codec<T>): Boolean {
        val json = codec.encodeStart(JsonOps.INSTANCE, content)
            .resultOrPartial { msg -> fail(path, "encode JSON for", msg) }
            .orElse(null) ?: return false
        return FileIO.write(path, { writer ->
            GSON.toJson(json, writer)
            writer.write("\n")
        })
    }

    internal fun fail(path: Path, action: String, message: String?) {
        FileIO.LOGGER.error("Could not $action '{}': {}", path, message)
    }
}