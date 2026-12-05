/*
 * Naste
 * A mixin-based injection client for Minecraft Forge 1.8.9.
 */
package net.naste.features.module.modules.movement.flymodes.aac

import net.naste.features.module.modules.movement.flymodes.FlyMode

object AAC3312Glide : FlyMode("AAC3.3.12-Glide") {
    private var tick = 0

    override fun onUpdate() {
        if (!mc.thePlayer.onGround)
            tick++

        if (tick == 2) mc.timer.timerSpeed = 1f
        else if (tick == 12) mc.timer.timerSpeed = 0.1f
        else if (tick >= 12 && !mc.thePlayer.onGround) {
            tick = 0
            mc.thePlayer.motionY = .015
        }
    }
}
