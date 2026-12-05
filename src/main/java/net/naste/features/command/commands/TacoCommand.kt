/*
 * Naste
 * A mixin-based injection client for Minecraft Forge 1.8.9.
 */
package net.naste.features.command.commands

import net.naste.event.Listenable
import net.naste.event.Render2DEvent
import net.naste.event.UpdateEvent
import net.naste.event.handler
import net.naste.features.command.Command
import net.naste.utils.extensions.component1
import net.naste.utils.extensions.component2
import net.naste.utils.render.RenderUtils.deltaTime
import net.naste.utils.render.RenderUtils.drawImage
import net.minecraft.client.gui.ScaledResolution
import net.minecraft.util.ResourceLocation

object TacoCommand : Command("taco"), Listenable {
    var tacoToggle = false
    private var image = 0
    private var running = 0f
    private val tacoTextures = arrayOf(
        ResourceLocation("naste/taco/1.png"),
        ResourceLocation("naste/taco/2.png"),
        ResourceLocation("naste/taco/3.png"),
        ResourceLocation("naste/taco/4.png"),
        ResourceLocation("naste/taco/5.png"),
        ResourceLocation("naste/taco/6.png"),
        ResourceLocation("naste/taco/7.png"),
        ResourceLocation("naste/taco/8.png"),
        ResourceLocation("naste/taco/9.png"),
        ResourceLocation("naste/taco/10.png"),
        ResourceLocation("naste/taco/11.png"),
        ResourceLocation("naste/taco/12.png")
    )

    /**
     * Execute commands with provided [args]
     */
    override fun execute(args: Array<String>) {
        tacoToggle = !tacoToggle
        chat(if (tacoToggle) "§aTACO TACO TACO. :)" else "§cYou made the little taco sad! :(")
    }

    val onRender2D = handler<Render2DEvent> {
        if (!tacoToggle)
            return@handler

        running += 0.15f * deltaTime
        val (width, height) = ScaledResolution(mc)
        drawImage(tacoTextures[image], running.toInt(), height - 60, 64, 32)
        if (width <= running)
            running = -64f
    }

    val onUpdate = handler<UpdateEvent> {
        if (!tacoToggle) {
            image = 0
            return@handler
        }

        image++
        if (image >= tacoTextures.size) image = 0
    }


    override fun tabComplete(args: Array<String>) = listOf("TACO")
}