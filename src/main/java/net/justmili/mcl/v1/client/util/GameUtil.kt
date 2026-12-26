package net.justmili.mcl.v1.client.util

import com.mojang.blaze3d.platform.Window
import net.fabricmc.api.EnvType
import net.fabricmc.api.Environment
import net.minecraft.client.Minecraft
import net.minecraft.client.multiplayer.ClientLevel
import net.minecraft.client.player.LocalPlayer

@Suppress("unused")
@Environment(EnvType.CLIENT)
object GameUtil {
    @JvmField val CLIENT: Minecraft = Minecraft.getInstance()

    @JvmStatic
    val window: Window get() = CLIENT.window

    @JvmStatic
    val player: LocalPlayer? get() = CLIENT.player

    @JvmStatic
    val level: ClientLevel? get() = CLIENT.level
}