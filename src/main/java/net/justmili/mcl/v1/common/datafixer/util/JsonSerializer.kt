package net.justmili.mcl.v1.common.datafixer.util

import com.google.gson.*
import com.mojang.serialization.Codec
import com.mojang.serialization.JsonOps
import net.justmili.mcl.v1.common.util.FileIO
import java.nio.file.Path
import java.util.*
import java.util.function.Consumer
import kotlin.io.path.exists

object JsonSerializer {

    @JvmStatic
    @JvmOverloads
    fun readTree(path: Path, logger: Consumer<String?> = Consumer { msg -> fail(path, "read", msg) }): Optional<JsonElement> {
        if (!path.exists()) return Optional.empty()
        return Optional.ofNullable(FileIO.read(path, { reader -> JsonParser.parseReader(reader) }) { msg -> logger.accept(msg) })
    }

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

    internal fun fail(path: Path, action: String, message: String?) {
        FileIO.LOGGER.error("Could not $action '{}': {}", path, message)
    }
}