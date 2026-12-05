/*
 * Naste
 * A mixin-based injection client for Minecraft Forge 1.8.9.
 */
package net.naste.features.module.modules.movement.flymodes.aac

import net.naste.event.Render3DEvent
import net.naste.features.module.modules.movement.Fly.aacMotion
import net.naste.features.module.modules.movement.flymodes.FlyMode
import net.naste.utils.render.RenderUtils
import org.lwjgl.input.Keyboard
import java.awt.Color

object AAC3312 : FlyMode("AAC3.3.12") {
    override fun onUpdate() {
        if (mc.thePlayer.posY < -70)
            mc.thePlayer.motionY = aacMotion.toDouble()

        mc.timer.timerSpeed = 1f

        if (Keyboard.isKeyDown(Keyboard.KEY_LCONTROL)) {
            mc.timer.timerSpeed = 0.2f
            mc.rightClickDelayTimer = 0
        }
    }

    override fun onRender3D(event: Render3DEvent) {
        RenderUtils.drawPlatform(-70.0, Color(0, 0, 255, 90), 1.0)
    }
}
