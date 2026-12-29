package net.justmili.mcl.v1.common.util

import net.fabricmc.loader.api.FabricLoader
import java.nio.file.Path

object Platform {

    private val LOADER: FabricLoader = FabricLoader.getInstance()
    @JvmField val IS_DEV_ENV: Boolean = LOADER.isDevelopmentEnvironment
    @JvmField val CONFIG_DIR: Path = LOADER.configDir
}