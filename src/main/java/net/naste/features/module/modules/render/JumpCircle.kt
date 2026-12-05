/*
 * Naste
 * A mixin-based injection client for Minecraft Forge 1.8.9.
 */
package net.naste.features.module.modules.render

import net.naste.event.EventState
import net.naste.event.JumpEvent
import net.naste.event.Render3DEvent
import net.naste.event.handler
import net.naste.features.module.Category
import net.naste.features.module.Module
import net.naste.utils.client.ClientUtils.runTimeTicks
import net.naste.utils.extensions.currPos
import net.naste.utils.extensions.lerpWith
import net.naste.utils.render.ColorUtils.shiftHue
import net.naste.utils.render.ColorUtils.withAlpha
import net.naste.utils.render.RenderUtils.drawHueCircle
import net.minecraft.util.Vec3
import java.awt.Color

/**
 * @author Original by Ell1ott (Nextgen)
 * @author Modified by EclipsesDev
 */
object JumpCircle : Module("JumpCircle", Category.RENDER) {
    private val circleRadius by floatRange("CircleRadius", 0.15F..0.8F, 0F..3F)
    private val innerColor = color("InnerColor", Color(0, 0, 0, 50))
    private val outerColor = color("OuterColor", Color(0, 111, 255, 255))
    private val hueOffsetAnim by int("HueOffsetAnim", 63, -360..360)
    private val lifeTime by int("LifeTime", 20, 1..50, "Ticks")
    private val blackHole by boolean("BlackHole", false)

    private val circles = ArrayDeque<JumpData>()

    val onJump = handler<JumpEvent> {
        if (it.eventState === EventState.POST) {
            circles += JumpData(mc.thePlayer.currPos, runTimeTicks + if (blackHole) lifeTime else 0)
        }
    }

    val onRender3D = handler<Render3DEvent> {
        val partialTick = it.partialTicks

        circles.removeIf {
            val progress = ((runTimeTicks + partialTick) - it.endTime) / lifeTime
            val radius = circleRadius.lerpWith(progress)

            drawHueCircle(
                it.pos,
                radius,
                animateColor(innerColor.selectedColor(), progress),
                animateColor(outerColor.selectedColor(), progress)
            )

            progress >= 1F
        }
    }

    override fun onDisable() {
        circles.clear()
    }

    private fun animateColor(baseColor: Color, progress: Float): Color {
        val color = baseColor.withAlpha((baseColor.alpha * (1 - progress)).toInt().coerceIn(0, 255))

        if (hueOffsetAnim == 0) {
            return color
        }

        return shiftHue(color, (hueOffsetAnim * progress).toInt())
    }

    data class JumpData(val pos: Vec3, val endTime: Int)
}