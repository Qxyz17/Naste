/*
 * Naste
 * A mixin-based injection client for Minecraft Forge 1.8.9.
 */
package net.naste.features.module.modules.movement.flymodes.other

import net.naste.features.module.modules.movement.Fly.neruxVaceTicks
import net.naste.features.module.modules.movement.flymodes.FlyMode

object NeruxVace : FlyMode("NeruxVace") {
    private var tick = 0
    override fun onUpdate() {
        if (!mc.thePlayer.onGround)
            tick++

        if (tick >= neruxVaceTicks && !mc.thePlayer.onGround) {
            tick = 0
            mc.thePlayer.motionY = .015
        }
    }
}
