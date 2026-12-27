package net.justmili.mcl.v1.common.util

import net.fabricmc.api.EnvType
import net.fabricmc.loader.api.FabricLoader
import net.fabricmc.loader.api.ModContainer
import net.minecraft.SharedConstants
import java.nio.file.Path
import java.util.*
import kotlin.collections.map
import kotlin.collections.toList

@Suppress("unused")
object Platform {
    const val PLATFORM: String = "fabric"
    private val LOADER: FabricLoader = FabricLoader.getInstance()
    @JvmField val GAME_VERSION: String = SharedConstants.getCurrentVersion().id
    @JvmField val IS_DEV_ENV: Boolean = LOADER.isDevelopmentEnvironment
    @JvmField val GAME_ENV: EnvType = LOADER.environmentType
    @JvmField val GAME_DIR: Path = LOADER.gameDir
    @JvmField val CONFIG_DIR: Path = LOADER.configDir
    @JvmField val MODS_DIR: Path = GAME_DIR.resolve("mods")
    @JvmField val MODS: Collection<ModContainer> = LOADER.allMods
    @JvmField val MOD_IDS: Collection<String> = MODS.map { it.metadata.id }.toList()
    @JvmField val MOD_COUNT: Int = MODS.size

    fun isModLoaded(modId: String): Boolean = LOADER.isModLoaded(modId)

    fun getMod(modId: String): Optional<ModContainer> = LOADER.getModContainer(modId)
}