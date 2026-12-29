package net.justmili.mcl.v1.common.world.util

import net.minecraft.server.MinecraftServer

object TickUtil {

    @JvmStatic
    fun runNextServerTick(server: MinecraftServer?, task: Runnable) {
        server?.execute(task)
    }
}