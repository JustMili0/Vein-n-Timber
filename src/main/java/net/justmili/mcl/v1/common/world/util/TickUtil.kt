package net.justmili.mcl.v1.common.world.util

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents
import net.minecraft.server.MinecraftServer
import java.util.concurrent.ConcurrentLinkedQueue

/**
 * Shorthand helpers for timed code execution.
 */
object TickUtil {
    private val serverQueue = ConcurrentLinkedQueue<WorkItem>()

    internal fun initServerQueue() {
        ServerTickEvents.END_SERVER_TICK.register {
            serverQueue.removeIf {
                if (--it.waitTicks <= 0) {
                    it.task.run()
                    return@removeIf true
                }
                false
            }
        }
    }

    /**
     * Allows running code on the server after a certain amount of ticks.
     *
     * @param ticks ticks to wait
     * @param task  runnable code
     */
    @JvmStatic
    fun runAfterServerTicks(ticks: Int, task: Runnable) {
        serverQueue.add(WorkItem(task, ticks))
    }

    /**
     * Runs code on the next server tick.
     *
     * @param server target client
     * @param task   runnable code
     */
    @JvmStatic
    fun runNextServerTick(server: MinecraftServer?, task: Runnable) {
        server?.execute(task)
    }

    private class WorkItem(var task: Runnable, var waitTicks: Int)
}